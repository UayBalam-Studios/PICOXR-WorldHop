#!/usr/bin/env python3
"""GlobeHop's landmark editor (D37): a local web page for a destination's landmark props.

It edits the app's landmark manifest, app/src/main/assets/landmarks/landmarks.json, and the GLB models beside it in
landmarks/models/. Changes ship with the next build: the editor saves into the repo only (the human's choice).

    python3 -I tools/landmark_editor/landmark_editor.py            # serves http://127.0.0.1:8770
    python3 -I tools/landmark_editor/landmark_editor.py --self-test

Standard library only. The manifest's rules are mirrored in :core's LandmarkCodec, so a change goes in both.
"""

import argparse
import http.server
import json
import math
import os
import re
import socketserver
import struct
import sys
import tempfile
import threading
import unittest
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
WEB = Path(__file__).resolve().parent / "web"
DEFAULT_ASSETS = REPO / "app" / "src" / "main" / "assets"
DEFAULT_PORT = 8770

# The manifest's rules, as :core's LandmarkConfig and LandmarkCodec state them.
MANIFEST_VERSION = 1
IATA = re.compile(r"^[A-Z]{3}$")
SLUG = re.compile(r"^[a-z0-9-]+$")
MODEL = re.compile(r"^models/[A-Za-z0-9_.-]+\.glb$")
MODEL_NAME = re.compile(r"^[A-Za-z0-9_.-]+\.glb$")
MAX_PER_DESTINATION = 6
MIN_HEIGHT_M = 0.05
MAX_HEIGHT_M = 500.0
MAX_DISTANCE_M = 300.0

# The editor's own limits and warnings.
MAX_MODEL_BYTES = 20 * 1024 * 1024
MAX_MANIFEST_BYTES = 1024 * 1024
TRIANGLE_BUDGET = 100_000
SCALE_TOLERANCE = 0.01
AIRPORT_RESULTS = 20
BASE_TOLERANCE = 0.01  # of a model's height: how far its lowest point may sit from its origin
CENTER_TOLERANCE = 0.25  # of its footprint: how far its origin may sit from its middle
MIN_MODEL_HEIGHT = 1e-6  # model units: anything flatter has no height to size by
FILE_MODE = 0o644  # a new manifest's or model's mode, as the repo's other files
LANDMARK_KEYS = ("id", "name", "model", "heightM", "scale", "position", "yawDeg")

# glTF extensions the PICO Spatial SDK 6.1 loader supports (knowledge base, spatial-sdk_resource-management_model.md).
SUPPORTED_EXTENSIONS = {
    "KHR_materials_pbrSpecularGlossiness",
    "KHR_materials_unlit",
    "KHR_materials_sheen",
    "KHR_materials_clearcoat",
    "KHR_materials_ior",
    "KHR_materials_emissive_strength",
    "KHR_texture_transform",
    "KHR_texture_basisu",
    "EXT_texture_webp",
    "KHR_draco_mesh_compression",
    "KHR_mesh_quantization",
    "EXT_meshopt_compression",
    "EXT_mesh_gpu_instancing",
    "KHR_animation_pointer",
}

GLB_MAGIC = 0x46546C67
GLB_JSON = 0x4E4F534A
GLB_BIN = 0x004E4942
NORMALIZED_MAX = {5120: 127.0, 5121: 255.0, 5122: 32767.0, 5123: 65535.0}


# ---------------------------------------------------------------------------------------------------------------------
# The manifest


def validate(manifest):
    """Every rule [manifest] breaks, each with its path; an empty list when it's valid."""
    if not isinstance(manifest, dict):
        return ["manifest: not an object"]
    errors = []
    if manifest.get("version") != MANIFEST_VERSION:
        errors.append(f"version: must be {MANIFEST_VERSION}")
    destinations = manifest.get("destinations")
    if not isinstance(destinations, dict):
        return errors + ["destinations: not an object"]
    for iata, landmarks in destinations.items():
        at = f"destinations.{iata}"
        if not IATA.match(iata):
            errors.append(f"{at}: not an IATA code")
        if not isinstance(landmarks, list):
            errors.append(f"{at}: not a list")
            continue
        if len(landmarks) > MAX_PER_DESTINATION:
            errors.append(f"{at}: more than {MAX_PER_DESTINATION} landmarks")
        ids = set()
        for i, landmark in enumerate(landmarks):
            errors += landmark_problems(f"{at}[{i}]", landmark, ids)
    return errors


def _number(value):
    return isinstance(value, (int, float)) and not isinstance(value, bool) and math.isfinite(value)


def landmark_problems(at, landmark, ids):
    if not isinstance(landmark, dict):
        return [f"{at}: not an object"]
    problems = []
    lid = landmark.get("id")
    if not isinstance(lid, str) or not SLUG.match(lid):
        problems.append(f"{at}.id: not a lowercase slug")
    elif lid in ids:
        problems.append(f"{at}.id: used twice")
    else:
        ids.add(lid)
    name = landmark.get("name")
    if not isinstance(name, str) or not name.strip():
        problems.append(f"{at}.name: blank")
    model = landmark.get("model")
    if not isinstance(model, str) or not MODEL.match(model):
        problems.append(f"{at}.model: not models/<name>.glb")
    height = landmark.get("heightM")
    if not _number(height) or not (MIN_HEIGHT_M <= height <= MAX_HEIGHT_M):
        problems.append(f"{at}.heightM: not within {MIN_HEIGHT_M}..{MAX_HEIGHT_M}")
    scale = landmark.get("scale")
    if not _number(scale) or scale <= 0:
        problems.append(f"{at}.scale: not above 0")
    position = landmark.get("position")
    if not isinstance(position, list) or len(position) != 3:
        problems.append(f"{at}.position: not [x, y, z]")
    elif not all(_number(v) and abs(v) <= MAX_DISTANCE_M for v in position):
        problems.append(f"{at}.position: beyond {MAX_DISTANCE_M} m")
    yaw = landmark.get("yawDeg", 0.0)
    if not _number(yaw):
        problems.append(f"{at}.yawDeg: not a number")
    return problems


def canonical(manifest):
    """A valid [manifest] as the repo keeps it: destinations sorted and empty ones dropped, each landmark's keys in
    LANDMARK_KEYS' order, its name trimmed and every number a float."""
    destinations = {}
    for iata in sorted(manifest["destinations"]):
        landmarks = manifest["destinations"][iata]
        if landmarks:
            destinations[iata] = [
                {
                    "id": lm["id"],
                    "name": lm["name"].strip(),
                    "model": lm["model"],
                    "heightM": float(lm["heightM"]),
                    "scale": float(lm["scale"]),
                    "position": [float(v) for v in lm["position"]],
                    "yawDeg": float(lm.get("yawDeg", 0.0)),
                }
                for lm in landmarks
            ]
    return {"version": manifest["version"], "destinations": destinations}


def manifest_text(manifest):
    """A valid [manifest] in the repo's format: 2-space JSON, canonical, with each position on one line."""
    m = canonical(manifest)
    lines = ["{", f'  "version": {m["version"]},', '  "destinations": {']
    destinations = list(m["destinations"].items())
    for di, (iata, landmarks) in enumerate(destinations):
        lines.append(f"    {json.dumps(iata)}: [")
        for li, landmark in enumerate(landmarks):
            lines.append("      {")
            for ki, key in enumerate(LANDMARK_KEYS):
                value = landmark[key]
                text = "[" + ", ".join(json.dumps(v) for v in value) + "]" if key == "position" else json.dumps(value, ensure_ascii=False)
                lines.append(f"        {json.dumps(key)}: {text}" + ("," if ki < len(LANDMARK_KEYS) - 1 else ""))
            lines.append("      }" + ("," if li < len(landmarks) - 1 else ""))
        lines.append("    ]" + ("," if di < len(destinations) - 1 else ""))
    lines += ["  }", "}"]
    return "\n".join(lines) + "\n"


def write_atomically(path, data):
    """Writes [data] to a temporary file beside [path], then moves it into place, keeping [path]'s mode (mkstemp's
    files are 0600; a new file gets FILE_MODE)."""
    path.parent.mkdir(parents=True, exist_ok=True)
    mode = path.stat().st_mode & 0o777 if path.exists() else FILE_MODE
    fd, tmp = tempfile.mkstemp(dir=path.parent, prefix="." + path.name + ".", suffix=".tmp")
    try:
        with os.fdopen(fd, "wb") as out:
            out.write(data)
            out.flush()
            os.fsync(out.fileno())
        os.chmod(tmp, mode)
        os.replace(tmp, path)
    except BaseException:
        if os.path.exists(tmp):
            os.unlink(tmp)
        raise


# ---------------------------------------------------------------------------------------------------------------------
# GLB facts


def _identity():
    return [1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0]


def _multiply(a, b):
    """a · b for column-major 4×4 matrices, as glTF stores them."""
    out = [0.0] * 16
    for col in range(4):
        for row in range(4):
            out[col * 4 + row] = sum(a[k * 4 + row] * b[col * 4 + k] for k in range(4))
    return out


def _local_matrix(node):
    if "matrix" in node:
        return [float(v) for v in node["matrix"]]
    tx, ty, tz = node.get("translation", [0.0, 0.0, 0.0])
    qx, qy, qz, qw = node.get("rotation", [0.0, 0.0, 0.0, 1.0])
    sx, sy, sz = node.get("scale", [1.0, 1.0, 1.0])
    # R from the unit quaternion, column-major, then T · R · S.
    r = [
        1 - 2 * (qy * qy + qz * qz), 2 * (qx * qy + qz * qw), 2 * (qx * qz - qy * qw), 0.0,
        2 * (qx * qy - qz * qw), 1 - 2 * (qx * qx + qz * qz), 2 * (qy * qz + qx * qw), 0.0,
        2 * (qx * qz + qy * qw), 2 * (qy * qz - qx * qw), 1 - 2 * (qx * qx + qy * qy), 0.0,
        0.0, 0.0, 0.0, 1.0,
    ]
    s = [sx, 0.0, 0.0, 0.0, 0.0, sy, 0.0, 0.0, 0.0, 0.0, sz, 0.0, 0.0, 0.0, 0.0, 1.0]
    t = _identity()
    t[12], t[13], t[14] = tx, ty, tz
    return _multiply(t, _multiply(r, s))


def _transform(m, p):
    x, y, z = p
    return (
        m[0] * x + m[4] * y + m[8] * z + m[12],
        m[1] * x + m[5] * y + m[9] * z + m[13],
        m[2] * x + m[6] * y + m[10] * z + m[14],
    )


def _triangles(primitive, accessors):
    mode = primitive.get("mode", 4)
    source = primitive["indices"] if "indices" in primitive else primitive["attributes"]["POSITION"]
    count = accessors[source]["count"]
    if mode == 4:
        return count // 3
    if mode in (5, 6):
        return max(count - 2, 0)
    return 0


def _corners(accessor):
    """The 8 corners of a POSITION accessor's box, in model units."""
    lo, hi = accessor.get("min"), accessor.get("max")
    if not lo or not hi:
        return []
    if accessor.get("normalized"):
        top = NORMALIZED_MAX.get(accessor.get("componentType"), 1.0)
        lo, hi = [max(v / top, -1.0) for v in lo], [max(v / top, -1.0) for v in hi]
    return [(x, y, z) for x in (lo[0], hi[0]) for y in (lo[1], hi[1]) for z in (lo[2], hi[2])]


def glb_facts(data):
    """A GLB's facts and warnings, from its JSON chunk. Raises ValueError for anything that isn't a glTF 2 binary."""
    if len(data) < 20:
        raise ValueError("too short for a glb")
    magic, version, length = struct.unpack_from("<III", data, 0)
    if magic != GLB_MAGIC:
        raise ValueError("not a glb (no glTF magic)")
    if version != 2:
        raise ValueError(f"glTF {version}, not 2")
    if length != len(data):
        raise ValueError("its header's length doesn't match the file")
    chunk_length, chunk_type = struct.unpack_from("<II", data, 12)
    if chunk_type != GLB_JSON or 20 + chunk_length > len(data):
        raise ValueError("its first chunk isn't JSON")
    try:
        gltf = json.loads(data[20:20 + chunk_length].decode("utf-8"))
    except (UnicodeDecodeError, json.JSONDecodeError) as e:
        raise ValueError(f"its JSON doesn't parse: {e}") from e
    try:
        return _facts(gltf, len(data))
    except RecursionError as e:
        raise ValueError("its node tree loops") from e
    except (KeyError, IndexError, TypeError, ValueError, AttributeError) as e:
        raise ValueError(f"its glTF JSON is malformed ({type(e).__name__}: {e})") from e


def _facts(gltf, size):
    accessors = gltf.get("accessors", [])
    meshes = gltf.get("meshes", [])
    nodes = gltf.get("nodes", [])
    low = [math.inf] * 3
    high = [-math.inf] * 3
    drawn = {"triangles": 0, "primitives": 0}

    def visit(index, parent):
        node = nodes[index]
        world = _multiply(parent, _local_matrix(node))
        if "mesh" in node:
            for primitive in meshes[node["mesh"]].get("primitives", []):
                drawn["triangles"] += _triangles(primitive, accessors)
                drawn["primitives"] += 1
                for corner in _corners(accessors[primitive["attributes"]["POSITION"]]):
                    p = _transform(world, corner)
                    for k in range(3):
                        low[k] = min(low[k], p[k])
                        high[k] = max(high[k], p[k])
        for child in node.get("children", []):
            visit(child, world)

    scenes = gltf.get("scenes", [])
    roots = scenes[gltf.get("scene", 0)].get("nodes", []) if scenes else range(len(nodes))
    for root in roots:
        visit(root, _identity())

    bounds = None if math.isinf(low[0]) else {"min": low, "max": high}
    height = None if bounds is None or high[1] - low[1] <= MIN_MODEL_HEIGHT else high[1] - low[1]
    extensions = sorted(gltf.get("extensionsUsed", []))
    warnings = []
    unsupported = [e for e in extensions if e not in SUPPORTED_EXTENSIONS]
    if unsupported:
        warnings.append("The headset ignores " + ", ".join(unsupported) + ".")
    if drawn["triangles"] > TRIANGLE_BUDGET:
        warnings.append(f"{drawn['triangles']:,} triangles, over the {TRIANGLE_BUDGET:,} budget.")
    if gltf.get("cameras") or any("camera" in n for n in nodes):
        warnings.append("The headset ignores its cameras.")
    if "KHR_lights_punctual" in extensions:
        warnings.append("The headset ignores its lights.")
    if height is None:
        warnings.append("It has no height, so it can't be sized.")
    else:
        if low[1] > BASE_TOLERANCE * height:
            warnings.append(f"Its lowest point is {low[1]:.3g} above its origin, so it floats above the floor.")
        elif low[1] < -BASE_TOLERANCE * height:
            warnings.append(f"Its lowest point is {-low[1]:.3g} below its origin, so it sinks into the floor.")
        footprint = max(high[0] - low[0], high[2] - low[2])
        middle = math.hypot((low[0] + high[0]) / 2, (low[2] + high[2]) / 2)
        if footprint > 0 and middle > CENTER_TOLERANCE * footprint:
            warnings.append("Its origin isn't under its middle, so turning it swings it around.")
    return {
        "bytes": size,
        "triangles": drawn["triangles"],
        "primitives": drawn["primitives"],
        "materials": len(gltf.get("materials", [])),
        "nodes": len(nodes),
        "bounds": bounds,
        "height": height,
        "extensions": extensions,
        "warnings": warnings,
    }


# ---------------------------------------------------------------------------------------------------------------------
# The repo's files


class Workspace:
    """The assets folder the editor works in: the manifest, the models and the airports."""

    def __init__(self, assets):
        self.assets = Path(assets)
        self.landmarks = self.assets / "landmarks"
        self.manifest_path = self.landmarks / "landmarks.json"
        self.models = self.landmarks / "models"
        self._airports = None

    def info(self):
        def shown(path):
            try:
                return str(path.resolve().relative_to(REPO))
            except ValueError:
                return str(path)

        return {
            "manifest": shown(self.manifest_path),
            "models": shown(self.models),
            "maxPerDestination": MAX_PER_DESTINATION,
            "minHeightM": MIN_HEIGHT_M,
            "maxHeightM": MAX_HEIGHT_M,
            "maxDistanceM": MAX_DISTANCE_M,
            "maxModelBytes": MAX_MODEL_BYTES,
            "triangleBudget": TRIANGLE_BUDGET,
        }

    def manifest(self):
        if not self.manifest_path.is_file():
            return {"version": MANIFEST_VERSION, "destinations": {}}
        return json.loads(self.manifest_path.read_text(encoding="utf-8"))

    def problems(self, manifest):
        """The rules [manifest] breaks, and the models it names that aren't in landmarks/models."""
        errors = validate(manifest)
        destinations = manifest.get("destinations") if isinstance(manifest, dict) else None
        if isinstance(destinations, dict):
            for iata, landmarks in destinations.items():
                for i, lm in enumerate(landmarks if isinstance(landmarks, list) else []):
                    model = lm.get("model") if isinstance(lm, dict) else None
                    if isinstance(model, str) and MODEL.match(model) and not (self.landmarks / model).is_file():
                        errors.append(f"destinations.{iata}[{i}].model: {model} isn't in landmarks/models")
        return errors

    def save_manifest(self, manifest):
        errors = self.problems(manifest)
        if not errors:
            write_atomically(self.manifest_path, manifest_text(manifest).encode("utf-8"))
        return errors

    def model_names(self):
        if not self.models.is_dir():
            return []
        return sorted(p.name for p in self.models.iterdir() if p.is_file() and MODEL_NAME.match(p.name))

    def model_facts(self, name):
        try:
            return glb_facts((self.models / name).read_bytes())
        except (OSError, ValueError) as e:
            return {"error": str(e), "warnings": []}

    def used_models(self):
        try:
            manifest = self.manifest()
        except (OSError, ValueError):
            return set()
        destinations = manifest.get("destinations", {}) if isinstance(manifest, dict) else {}
        return {
            lm.get("model")
            for landmarks in (destinations.values() if isinstance(destinations, dict) else [])
            if isinstance(landmarks, list)
            for lm in landmarks
            if isinstance(lm, dict)
        }

    def _all_airports(self):
        if self._airports is None:
            self._airports = []
            path = self.assets / "data" / "airports.tsv"
            if path.is_file():
                lines = path.read_text(encoding="utf-8").splitlines()
                header = lines[0].split("\t")
                for line in lines[1:]:
                    row = dict(zip(header, line.split("\t")))
                    self._airports.append({k: row.get(k, "") for k in ("iata", "name", "city", "country_name", "tier")})
        return self._airports

    def airports(self, query="", codes=()):
        """The airports with [codes], else up to AIRPORT_RESULTS matching [query] by code, city or name."""
        rows = self._all_airports()
        if codes:
            wanted = {c.strip().upper() for c in codes}
            return [a for a in rows if a["iata"] in wanted]
        q = query.strip().lower()
        if not q:
            return []
        exact = [a for a in rows if a["iata"].lower() == q]
        rest = [
            a for a in rows
            if a not in exact and (q in a["city"].lower() or q in a["name"].lower() or a["iata"].lower().startswith(q))
        ]
        rest.sort(key=lambda a: (not a["city"].lower().startswith(q), a["tier"] or "9", a["city"]))
        return (exact + rest)[:AIRPORT_RESULTS]


# ---------------------------------------------------------------------------------------------------------------------
# The server


class Handler(http.server.BaseHTTPRequestHandler):
    workspace = None
    server_version = "GlobeHopLandmarkEditor/1"

    def log_message(self, fmt, *args):
        if not getattr(self.server, "quiet", False):
            super().log_message(fmt, *args)

    def _host_ok(self):
        """Only this machine's own pages: a page elsewhere that rebinds its name to 127.0.0.1 sends its own Host."""
        port = self.server.server_address[1]
        if self.headers.get("Host") in (f"127.0.0.1:{port}", f"localhost:{port}"):
            return True
        self._json(403, {"errors": ["the editor only answers http://127.0.0.1 and http://localhost"]})
        return False

    def _json(self, status, payload):
        body = json.dumps(payload).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(body)

    def _bytes(self, status, body, content_type):
        self.send_response(status)
        self.send_header("Content-Type", content_type)
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(body)

    def _body(self, limit):
        length = int(self.headers.get("Content-Length") or 0)
        if length > limit:
            raise ValueError(f"more than {limit // 1024} KB")
        return self.rfile.read(length)

    def _manifest_body(self):
        try:
            return json.loads(self._body(MAX_MANIFEST_BYTES).decode("utf-8")), None
        except (ValueError, UnicodeDecodeError) as e:
            return None, f"manifest: {e}"

    def do_GET(self):
        if not self._host_ok():
            return
        url = urllib.parse.urlparse(self.path)
        params = urllib.parse.parse_qs(url.query)
        ws = self.workspace
        if url.path == "/api/info":
            return self._json(200, ws.info())
        if url.path == "/api/manifest":
            try:
                return self._json(200, ws.manifest())
            except (OSError, ValueError) as e:
                return self._json(500, {"errors": [f"{ws.manifest_path.name} doesn't parse: {e}"]})
        if url.path == "/api/airports":
            codes = [c for value in params.get("iata", []) for c in value.split(",") if c]
            return self._json(200, ws.airports(params.get("q", [""])[0], codes))
        if url.path == "/api/models":
            used = ws.used_models()
            return self._json(
                200, [dict(ws.model_facts(n), name=n, used=f"models/{n}" in used) for n in ws.model_names()]
            )
        if url.path.startswith("/models/"):
            name = url.path[len("/models/"):]
            path = ws.models / name
            if not MODEL_NAME.match(name) or not path.is_file():
                return self._json(404, {"errors": ["no such model"]})
            return self._bytes(200, path.read_bytes(), "model/gltf-binary")
        return self._static(url.path)

    def _static(self, path):
        if path == "/favicon.ico":  # the page's icon is inline; browsers ask anyway
            self.send_response(204)
            self.end_headers()
            return None
        relative = "index.html" if path in ("", "/") else path.lstrip("/")
        target = (WEB / relative).resolve()
        if WEB.resolve() not in target.parents or not target.is_file():
            return self._json(404, {"errors": ["not found"]})
        types = {
            ".html": "text/html; charset=utf-8",
            ".js": "text/javascript; charset=utf-8",
            ".css": "text/css; charset=utf-8",
            ".svg": "image/svg+xml",
        }
        return self._bytes(200, target.read_bytes(), types.get(target.suffix, "application/octet-stream"))

    def do_POST(self):
        if not self._host_ok():
            return
        url = urllib.parse.urlparse(self.path)
        if url.path == "/api/validate":
            manifest, error = self._manifest_body()
            if error:
                return self._json(400, {"errors": [error]})
            return self._json(200, {"errors": self.workspace.problems(manifest)})
        return self._json(404, {"errors": ["not found"]})

    def do_PUT(self):
        if not self._host_ok():
            return
        url = urllib.parse.urlparse(self.path)
        ws = self.workspace
        if url.path == "/api/manifest":
            manifest, error = self._manifest_body()
            if error:
                return self._json(400, {"errors": [error]})
            errors = ws.save_manifest(manifest)
            if errors:
                return self._json(400, {"errors": errors})
            return self._json(200, ws.manifest())
        if url.path.startswith("/api/models/"):
            name = url.path[len("/api/models/"):]
            if not MODEL_NAME.match(name):
                return self._json(400, {"errors": ["a model's name is letters, digits, '.', '_' or '-', ending in .glb"]})
            replace = urllib.parse.parse_qs(url.query).get("replace", ["0"])[0] == "1"
            if (ws.models / name).exists() and not replace:
                return self._json(409, {"errors": [f"{name} already exists"]})
            try:
                data = self._body(MAX_MODEL_BYTES)
                facts = glb_facts(data)
            except ValueError as e:
                return self._json(400, {"errors": [f"{name}: {e}"]})
            write_atomically(ws.models / name, data)
            return self._json(200, dict(facts, name=name, used=f"models/{name}" in ws.used_models()))
        return self._json(404, {"errors": ["not found"]})

    def do_DELETE(self):
        if not self._host_ok():
            return
        url = urllib.parse.urlparse(self.path)
        ws = self.workspace
        if url.path.startswith("/api/models/"):
            name = url.path[len("/api/models/"):]
            path = ws.models / name
            if not MODEL_NAME.match(name) or not path.is_file():
                return self._json(404, {"errors": ["no such model"]})
            if f"models/{name}" in ws.used_models():
                return self._json(409, {"errors": [f"{name} is used by a saved landmark"]})
            path.unlink()
            return self._json(200, {"deleted": name})
        return self._json(404, {"errors": ["not found"]})


class Server(socketserver.ThreadingMixIn, http.server.HTTPServer):
    daemon_threads = True
    allow_reuse_address = True


def make_server(assets, port, quiet=False):
    handler = type("BoundHandler", (Handler,), {"workspace": Workspace(assets)})
    server = Server(("127.0.0.1", port), handler)
    server.quiet = quiet
    return server


# ---------------------------------------------------------------------------------------------------------------------
# The self-test


def build_glb(positions, indices=None, node=None, extensions=(), camera=False):
    """A small GLB around one mesh, for the tests."""
    blob = struct.pack(f"<{len(positions) * 3}f", *[c for p in positions for c in p])
    accessors = [{
        "bufferView": 0, "componentType": 5126, "count": len(positions), "type": "VEC3",
        "min": [min(p[k] for p in positions) for k in range(3)], "max": [max(p[k] for p in positions) for k in range(3)],
    }]
    views = [{"buffer": 0, "byteOffset": 0, "byteLength": len(blob)}]
    primitive = {"attributes": {"POSITION": 0}}
    if indices is not None:
        index_blob = struct.pack(f"<{len(indices)}H", *indices)
        index_blob += b"\0" * (-len(index_blob) % 4)
        views.append({"buffer": 0, "byteOffset": len(blob), "byteLength": len(indices) * 2})
        accessors.append({"bufferView": 1, "componentType": 5123, "count": len(indices), "type": "SCALAR"})
        primitive["indices"] = 1
        blob += index_blob
    gltf = {
        "asset": {"version": "2.0"}, "scene": 0, "scenes": [{"nodes": [0]}], "nodes": [dict(node or {}, mesh=0)],
        "meshes": [{"primitives": [primitive]}], "accessors": accessors, "bufferViews": views,
        "buffers": [{"byteLength": len(blob)}], "materials": [{}],
    }
    if extensions:
        gltf["extensionsUsed"] = list(extensions)
    if camera:
        gltf["cameras"] = [{"type": "perspective", "perspective": {"yfov": 1.0, "znear": 0.1}}]
    text = json.dumps(gltf).encode("utf-8")
    text += b" " * (-len(text) % 4)
    total = 12 + 8 + len(text) + 8 + len(blob)
    return (
        struct.pack("<III", GLB_MAGIC, 2, total)
        + struct.pack("<II", len(text), GLB_JSON) + text
        + struct.pack("<II", len(blob), GLB_BIN) + blob
    )


# Two units tall, its base on its origin and centered over it.
TRIANGLE = [(-0.5, 0.0, 0.0), (0.5, 0.0, 0.0), (0.0, 2.0, 0.0)]


def landmark(**changes):
    base = {
        "id": "space-needle", "name": "Space Needle", "model": "models/a.glb",
        "heightM": 2.0, "scale": 1.0, "position": [0.9, 0.0, -3.0], "yawDeg": 0.0,
    }
    base.update(changes)
    return base


class RulesTest(unittest.TestCase):
    def manifest(self, *landmarks, iata="SEA", version=1):
        return {"version": version, "destinations": {iata: list(landmarks)}}

    def test_a_valid_manifest(self):
        self.assertEqual([], validate(self.manifest(landmark())))
        self.assertEqual([], validate({"version": 1, "destinations": {}}))

    def test_each_rule(self):
        cases = [
            (self.manifest(landmark(), version=2), "version: must be 1"),
            (self.manifest(landmark(), iata="sea"), "destinations.sea: not an IATA code"),
            (self.manifest(landmark(id="Space Needle")), "destinations.SEA[0].id: not a lowercase slug"),
            (self.manifest(landmark(), landmark()), "destinations.SEA[1].id: used twice"),
            (self.manifest(landmark(name=" ")), "destinations.SEA[0].name: blank"),
            (self.manifest(landmark(model="../a.glb")), "destinations.SEA[0].model: not models/<name>.glb"),
            (self.manifest(landmark(heightM=0.01)), "destinations.SEA[0].heightM: not within 0.05..500.0"),
            (self.manifest(landmark(scale=0)), "destinations.SEA[0].scale: not above 0"),
            (self.manifest(landmark(position=[0.9, 0.0])), "destinations.SEA[0].position: not [x, y, z]"),
            (self.manifest(landmark(position=[0.9, 0.0, -301])), "destinations.SEA[0].position: beyond 300.0 m"),
            (self.manifest(landmark(yawDeg="north")), "destinations.SEA[0].yawDeg: not a number"),
        ]
        for manifest, error in cases:
            self.assertEqual([error], validate(manifest), error)
        seven = [landmark(id=f"needle-{i}") for i in range(7)]
        self.assertEqual(["destinations.SEA: more than 6 landmarks"], validate(self.manifest(*seven)))

    def test_the_repo_format(self):
        manifest = {
            "version": 1,
            "destinations": {"TIJ": [landmark(heightM=2, position=[1, 0, -3], name=" Arch ", extra=True)], "SEA": [landmark()], "LAX": []},
        }
        text = manifest_text(manifest)
        self.assertLess(text.index('"SEA"'), text.index('"TIJ"'))
        self.assertNotIn('"LAX"', text)
        self.assertNotIn("extra", text)
        self.assertIn('"heightM": 2.0,', text)
        self.assertIn('"position": [1.0, 0.0, -3.0],', text)
        self.assertIn('"name": "Arch",', text)
        self.assertTrue(text.endswith("}\n"))
        self.assertEqual(canonical(manifest), json.loads(text))
        self.assertEqual('{\n  "version": 1,\n  "destinations": {\n  }\n}\n', manifest_text({"version": 1, "destinations": {}}))


class GlbTest(unittest.TestCase):
    def test_facts(self):
        facts = glb_facts(build_glb(TRIANGLE, indices=[0, 1, 2]))
        self.assertEqual(1, facts["triangles"])
        self.assertEqual(1, facts["primitives"])
        self.assertAlmostEqual(2.0, facts["height"])
        self.assertEqual([], facts["warnings"])

    def test_node_transforms_count(self):
        facts = glb_facts(build_glb(TRIANGLE, node={"translation": [0, 1, 0], "scale": [3, 3, 3]}))
        self.assertAlmostEqual(6.0, facts["height"])
        self.assertAlmostEqual(1.0, facts["bounds"]["min"][1])
        self.assertIn("Its lowest point is 1 above its origin, so it floats above the floor.", facts["warnings"])
        # A quarter turn about x lays the triangle down: its height becomes 0 (4e-16 in floats).
        quarter = math.sqrt(0.5)
        flat = glb_facts(build_glb(TRIANGLE, node={"rotation": [quarter, 0, 0, quarter]}))
        self.assertIsNone(flat["height"])
        self.assertAlmostEqual(2.0, flat["bounds"]["max"][2])
        self.assertEqual(["It has no height, so it can't be sized."], flat["warnings"])

    def test_warnings(self):
        facts = glb_facts(build_glb(TRIANGLE, extensions=["KHR_materials_specular", "KHR_materials_unlit"], camera=True))
        self.assertIn("The headset ignores KHR_materials_specular.", facts["warnings"])
        self.assertIn("The headset ignores its cameras.", facts["warnings"])
        aside = glb_facts(build_glb([(x + 3, y, z) for x, y, z in TRIANGLE]))
        self.assertIn("Its origin isn't under its middle, so turning it swings it around.", aside["warnings"])

    def test_not_a_glb(self):
        broken = build_glb(TRIANGLE).replace(b'"POSITION"', b'"POSITIO_"')
        for data in (b"", b"hello world, not a glb at all", build_glb(TRIANGLE)[:-4], broken):
            with self.assertRaises(ValueError):
                glb_facts(data)


class ApiTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        assets = Path(self.tmp.name)
        (assets / "landmarks" / "models").mkdir(parents=True)
        (assets / "landmarks" / "models" / "a.glb").write_bytes(build_glb(TRIANGLE, indices=[0, 1, 2]))
        (assets / "data").mkdir()
        (assets / "data" / "airports.tsv").write_text(
            "iata\ticao\ttier\tkind\tlat\tlon\tname\tcity\tcountry_code\tcountry_name\tregion\n"
            "SEA\tKSEA\t1\tL\t47.4\t-122.3\tSeattle-Tacoma International Airport\tSeattle\tUS\tUnited States\tUS-WA\n"
            "BFI\tKBFI\t2\tM\t47.5\t-122.3\tBoeing Field\tSeattle\tUS\tUnited States\tUS-WA\n"
            "TIJ\tMMTJ\t1\tL\t32.5\t-116.9\tTijuana International Airport\tTijuana\tMX\tMexico\tMX-BCN\n",
            encoding="utf-8",
        )
        self.assets = assets
        self.server = make_server(assets, 0, quiet=True)
        self.base = f"http://127.0.0.1:{self.server.server_address[1]}"
        threading.Thread(target=self.server.serve_forever, daemon=True).start()

    def tearDown(self):
        self.server.shutdown()
        self.server.server_close()
        self.tmp.cleanup()

    def call(self, method, path, body=None, headers=None):
        request = urllib.request.Request(self.base + path, data=body, method=method, headers=headers or {})
        try:
            with urllib.request.urlopen(request) as response:
                return response.status, response.read()
        except urllib.error.HTTPError as e:
            return e.code, e.read()

    def put_manifest(self, manifest):
        return self.call("PUT", "/api/manifest", json.dumps(manifest).encode())

    def test_the_round_trip(self):
        status, body = self.call("GET", "/api/manifest")
        self.assertEqual((200, {"version": 1, "destinations": {}}), (status, json.loads(body)))
        manifest = {"version": 1, "destinations": {"SEA": [landmark()]}}
        status, body = self.put_manifest(manifest)
        self.assertEqual(200, status, body)
        written = (self.assets / "landmarks" / "landmarks.json").read_text()
        self.assertEqual(manifest_text(manifest), written)
        self.assertEqual(manifest, json.loads(body))
        self.assertEqual(FILE_MODE, (self.assets / "landmarks" / "landmarks.json").stat().st_mode & 0o777)
        status, body = self.put_manifest({"version": 1, "destinations": {"SEA": [landmark(scale=-1)]}})
        self.assertEqual((400, ["destinations.SEA[0].scale: not above 0"]), (status, json.loads(body)["errors"]))
        status, body = self.put_manifest({"version": 1, "destinations": {"SEA": [landmark(model="models/gone.glb")]}})
        self.assertEqual(
            (400, ["destinations.SEA[0].model: models/gone.glb isn't in landmarks/models"]), (status, json.loads(body)["errors"])
        )
        self.assertEqual(written, (self.assets / "landmarks" / "landmarks.json").read_text())

    def test_validate_writes_nothing(self):
        status, body = self.call("POST", "/api/validate", json.dumps({"version": 1, "destinations": {"SEA": [landmark(name="")]}}).encode())
        self.assertEqual((200, ["destinations.SEA[0].name: blank"]), (status, json.loads(body)["errors"]))
        status, body = self.call("POST", "/api/validate", json.dumps({"version": 1, "destinations": {"SEA": [landmark()]}}).encode())
        self.assertEqual((200, []), (status, json.loads(body)["errors"]))
        self.assertEqual(400, self.call("POST", "/api/validate", b"{not json")[0])
        self.assertFalse((self.assets / "landmarks" / "landmarks.json").exists())

    def test_models(self):
        status, body = self.call("GET", "/api/models")
        self.assertEqual(200, status)
        self.assertEqual([("a.glb", 1, False)], [(m["name"], m["triangles"], m["used"]) for m in json.loads(body)])
        status, body = self.call("PUT", "/api/models/b.glb", build_glb(TRIANGLE))
        self.assertEqual(200, status, body)
        self.assertEqual(FILE_MODE, (self.assets / "landmarks" / "models" / "b.glb").stat().st_mode & 0o777)
        self.assertEqual(409, self.call("PUT", "/api/models/b.glb", build_glb(TRIANGLE))[0])
        self.assertEqual(200, self.call("PUT", "/api/models/b.glb?replace=1", build_glb(TRIANGLE, indices=[0, 1, 2]))[0])
        self.assertEqual(400, self.call("PUT", "/api/models/c.glb", b"not a glb, really not")[0])
        self.assertEqual(400, self.call("PUT", "/api/models/..%2Fescape.glb", build_glb(TRIANGLE))[0])
        self.assertEqual(200, self.call("GET", "/models/b.glb")[0])
        self.put_manifest({"version": 1, "destinations": {"SEA": [landmark(model="models/b.glb")]}})
        self.assertEqual(409, self.call("DELETE", "/api/models/b.glb")[0])
        self.assertEqual(200, self.call("DELETE", "/api/models/a.glb")[0])
        self.assertFalse((self.assets / "landmarks" / "models" / "a.glb").exists())

    def test_airports_info_and_static(self):
        status, body = self.call("GET", "/api/airports?q=seattle")
        self.assertEqual(["SEA", "BFI"], [a["iata"] for a in json.loads(body)])
        status, body = self.call("GET", "/api/airports?q=sea")
        self.assertEqual("SEA", json.loads(body)[0]["iata"])
        status, body = self.call("GET", "/api/airports?iata=tij,SEA")
        self.assertEqual(["SEA", "TIJ"], [a["iata"] for a in json.loads(body)])
        status, body = self.call("GET", "/api/info")
        self.assertEqual(MAX_PER_DESTINATION, json.loads(body)["maxPerDestination"])
        self.assertEqual(200, self.call("GET", "/")[0])
        self.assertEqual(404, self.call("GET", "/../landmark_editor.py")[0])

    def test_other_hosts_are_refused(self):
        for method, path in (("GET", "/api/manifest"), ("PUT", "/api/manifest"), ("DELETE", "/api/models/a.glb")):
            status, _ = self.call(method, path, b"{}" if method == "PUT" else None, {"Host": "rebound.example:8770"})
            self.assertEqual(403, status, f"{method} {path}")
        self.assertTrue((self.assets / "landmarks" / "models" / "a.glb").exists())


class CommittedManifestTest(unittest.TestCase):
    """The repo's own manifest and models, when they're there."""

    def setUp(self):
        self.ws = Workspace(DEFAULT_ASSETS)
        if not self.ws.manifest_path.is_file():
            self.skipTest("no committed manifest yet")

    def test_rules_models_and_scales(self):
        manifest = self.ws.manifest()
        self.assertEqual([], self.ws.problems(manifest))
        for iata, landmarks in manifest["destinations"].items():
            for lm in landmarks:
                facts = glb_facts((self.ws.landmarks / lm["model"]).read_bytes())
                self.assertTrue(facts["height"] and facts["height"] > 0, f"{iata} {lm['id']}: {lm['model']} has no height")
                expected = lm["heightM"] / facts["height"]
                self.assertAlmostEqual(1.0, lm["scale"] / expected, delta=SCALE_TOLERANCE, msg=f"{iata} {lm['id']}'s scale")

    def test_the_format(self):
        """The editor's first save of an unchanged manifest changes nothing."""
        text = self.ws.manifest_path.read_text(encoding="utf-8")
        self.assertEqual(manifest_text(json.loads(text)), text)

    def test_unused_models(self):
        unused = [n for n in self.ws.model_names() if f"models/{n}" not in self.ws.used_models()]
        if unused:
            print("\nUnused models: " + ", ".join(unused), file=sys.stderr)


def self_test():
    suite = unittest.defaultTestLoader.loadTestsFromModule(sys.modules[__name__])
    result = unittest.TextTestRunner(verbosity=1).run(suite)
    return 0 if result.wasSuccessful() else 1


def main():
    parser = argparse.ArgumentParser(description="GlobeHop's local landmark editor (D37).")
    parser.add_argument("--assets", type=Path, default=DEFAULT_ASSETS, help="the app's assets folder")
    parser.add_argument("--port", type=int, default=DEFAULT_PORT)
    parser.add_argument("--self-test", action="store_true", help="run the tests and check the committed manifest")
    args = parser.parse_args()
    if args.self_test:
        return self_test()
    server = make_server(args.assets, args.port)
    print(f"GlobeHop landmark editor: http://127.0.0.1:{args.port}  (assets: {args.assets})  Ctrl-C stops it.", flush=True)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()
    return 0


if __name__ == "__main__":
    sys.exit(main())
