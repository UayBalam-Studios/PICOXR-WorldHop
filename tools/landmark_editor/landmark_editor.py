#!/usr/bin/env python3
"""GlobeHop's landmark editor (D37): a local web page for a destination's landmark props.

It edits the app's landmark manifest, app/src/main/assets/landmarks/landmarks.json, and the GLB models beside it in
landmarks/models/. Changes ship with the next build: the editor saves into the repo only (the human's choice). The
shelf's cities and facts (D43), landmarks/shelf.json, follow each save: a city's landmarks are its airports'.

    python3 -I tools/landmark_editor/landmark_editor.py            # serves http://127.0.0.1:8770
    python3 -I tools/landmark_editor/landmark_editor.py --self-test
    python3 -I tools/landmark_editor/landmark_editor.py add Model.glb --iata SEA   # the editor's Add landmark
    python3 -I tools/landmark_editor/landmark_editor.py find tokyo                 # GlobeHop's airports
    python3 -I tools/landmark_editor/landmark_editor.py thumbs                     # the shelf's pictures (D43)

Standard library only. The manifest's rules are mirrored in :core's LandmarkCodec, and the shelf's in ShelfCodec, so a
change goes in both.
"""

import argparse
import contextlib
import copy
import hashlib
import http.server
import io
import json
import math
import os
import re
import socketserver
import struct
import subprocess
import sys
import tempfile
import threading
import unicodedata
import unittest
import urllib.error
import urllib.parse
import urllib.request
import zlib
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

# The shelf's rules (D43), as :core's ShelfConfig and ShelfCodec state them. shelf.json lives beside the manifest; a
# folder without one (the tests', an older copy) is edited as before.
SHELF_VERSION = 1
REGIONS = ("americas", "europe", "asia", "middle_east", "africa", "oceania")
MAX_AIRPORTS = 8
MAX_CITY_LANDMARKS = MAX_PER_DESTINATION
MAX_NAME = 32
MAX_PLACE = 48
MAX_LABEL = 24
MAX_FACT = 60

# The shelf's pictures (D43): one PNG per model in landmarks/thumbs/, twice the shelf card's picture (about 124 × 88 dp
# at 2 px a dp, as 3:2), stamped with its model's SHA-256 so the self-test sees one drawn from an older model. The
# thumbs command draws them in headless Chrome (thumbs.html), with WebGL in SwiftShader.
THUMB_W = 264
THUMB_H = 176
MAX_THUMB_BYTES = 512 * 1024
THUMB_NAME = re.compile(r"^[A-Za-z0-9_.-]+\.png$")
THUMB_KEY = "GlobeHop-model-sha256"
PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"
CHROME = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
THUMBS_BASE_S = 60  # Chrome's start, and three.js and its decoders from the CDN
THUMBS_PER_MODEL_S = 20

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

# A new landmark, as the editor's Add landmark and the add command make it (the committed ones too): DEFAULT_HEIGHT_M
# tall with its scale from the model's own height, at the first of SLOTS (x, z on the floor) at least SLOT_GAP_M from
# the destination's others, unturned. editor.js reads these through /api/info.
DEFAULT_HEIGHT_M = 2.0
SLOTS = ((0.9, -3.0), (-0.9, -3.0), (2.1, -2.4), (-2.1, -2.4), (0.0, -4.2), (2.9, -1.2), (-2.9, -1.2))
SLOT_GAP_M = 1.0
SCALE_DIGITS = 6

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
        try:
            os.chmod(tmp, mode)
        except OSError:
            pass  # some shared folders (a Cowork session's, for one) don't take modes
        os.replace(tmp, path)
    except BaseException:
        if os.path.exists(tmp):
            os.unlink(tmp)
        raise


# ---------------------------------------------------------------------------------------------------------------------
# The shelf (D43)


def _text(value):
    return value if isinstance(value, str) else ""


def validate_shelf(shelf, manifest):
    """Every rule [shelf] breaks against [manifest], with :core's ShelfCodec's messages; an empty list when it's valid.
    Lengths count code points, as Python's do."""
    if not isinstance(shelf, dict):
        return ["shelf: not an object"]
    errors = []
    if shelf.get("version") != SHELF_VERSION:
        errors.append(f"version: must be {SHELF_VERSION}")
    cities, facts = shelf.get("cities", []), shelf.get("facts", {})
    if not isinstance(cities, list):
        return errors + ["cities: not a list"]
    if not isinstance(facts, dict):
        return errors + ["facts: not an object"]
    destinations = manifest.get("destinations") if isinstance(manifest, dict) else None
    destinations = destinations if isinstance(destinations, dict) else {}
    city_ids, airport_city, landmark_city = set(), {}, {}
    for i, city in enumerate(cities):
        at = f"cities[{i}]"
        if not isinstance(city, dict):
            errors.append(f"{at}: not an object")
            continue
        cid, name, place = _text(city.get("id")), _text(city.get("name")), _text(city.get("place"))
        airports = city.get("airports") if isinstance(city.get("airports"), list) else []
        landmarks = city.get("landmarks") if isinstance(city.get("landmarks"), list) else []
        if not SLUG.match(cid):
            errors.append(f"{at}.id: not a lowercase slug")
        if cid in city_ids:
            errors.append(f"{at}.id: used twice")
        city_ids.add(cid)
        if not name.strip():
            errors.append(f"{at}.name: blank")
        if len(name) > MAX_NAME:
            errors.append(f"{at}.name: longer than {MAX_NAME}")
        if not place.strip():
            errors.append(f"{at}.place: blank")
        if len(place) > MAX_PLACE:
            errors.append(f"{at}.place: longer than {MAX_PLACE}")
        if city.get("region") not in REGIONS:
            errors.append(f"{at}.region: not one of {', '.join(REGIONS)}")
        if not 1 <= len(airports) <= MAX_AIRPORTS:
            errors.append(f"{at}.airports: not 1–{MAX_AIRPORTS} airports")
        if not 1 <= len(landmarks) <= MAX_CITY_LANDMARKS:
            errors.append(f"{at}.landmarks: not 1–{MAX_CITY_LANDMARKS} landmarks")
        wanted = {lid for lid in landmarks if isinstance(lid, str)}
        for j, airport in enumerate(airports):
            where = f"{at}.airports[{j}]"
            airport = airport if isinstance(airport, dict) else {}
            iata, label = _text(airport.get("iata")), _text(airport.get("label"))
            if not IATA.match(iata):
                errors.append(f"{where}.iata: not an IATA code")
            if len(label) > MAX_LABEL:
                errors.append(f"{where}.label: longer than {MAX_LABEL}")
            other = airport_city.get(iata)
            airport_city[iata] = cid
            if other is not None:
                errors.append(f"{where}: {iata} is in {other} too")
            listed = destinations.get(iata)
            if listed is None:
                errors.append(f"{where}: {iata} has no landmarks in landmarks.json")
            elif {lm.get("id") for lm in listed if isinstance(lm, dict)} != wanted:
                errors.append(f"{where}: {iata}'s landmarks in landmarks.json aren't the city's")
        seen = set()
        for j, lid in enumerate(landmarks):
            where = f"{at}.landmarks[{j}]"
            if lid in seen:
                errors.append(f"{where}: {lid} used twice")
            seen.add(lid)
            other = landmark_city.get(lid)
            landmark_city[lid] = cid
            if other is not None and other != cid:
                errors.append(f"{where}: {lid} is in {other} too")
    for iata in destinations:
        if iata not in airport_city:
            errors.append(f"cities: {iata} (landmarks.json) is in no city")
    for lid, fact in facts.items():
        at, fact = f"facts.{lid}", _text(fact)
        if lid not in landmark_city:
            errors.append(f"{at}: not a landmark of any city")
        if not fact.strip():
            errors.append(f"{at}: blank")
        if len(fact) > MAX_FACT:
            errors.append(f"{at}: longer than {MAX_FACT}")
    return errors


def sync_shelf(shelf, manifest):
    """[shelf] following [manifest] after an edit, as a new object: airports that left the manifest leave their city, a
    city with no airport left goes, a city's landmarks become its airports' when they all agree (the kept ones in the
    city's order, then new ones in the manifest's), and the facts of landmarks no city has go. A city whose airports
    disagree is left as it was, for validate_shelf to report."""
    if not isinstance(shelf, dict):
        return shelf
    out = copy.deepcopy(shelf)
    destinations = manifest.get("destinations") if isinstance(manifest, dict) else None
    if not isinstance(destinations, dict) or not isinstance(out.get("cities"), list):
        return out
    cities = []
    for city in out["cities"]:
        if not isinstance(city, dict) or not isinstance(city.get("airports"), list):
            cities.append(city)
            continue
        city["airports"] = [a for a in city["airports"] if not isinstance(a, dict) or a.get("iata") in destinations]
        if not city["airports"]:
            continue
        lists = [
            [lm.get("id") for lm in destinations[a["iata"]] if isinstance(lm, dict)]
            for a in city["airports"]
            if isinstance(a, dict) and isinstance(destinations.get(a.get("iata")), list)
        ]
        if lists and all(set(ids) == set(lists[0]) for ids in lists):
            old = city.get("landmarks") if isinstance(city.get("landmarks"), list) else []
            kept = list(dict.fromkeys(lid for lid in old if lid in lists[0]))
            city["landmarks"] = kept + [lid for lid in lists[0] if lid not in kept]
        cities.append(city)
    out["cities"] = cities
    if isinstance(out.get("facts"), dict):
        kept = {lid for c in cities if isinstance(c, dict) and isinstance(c.get("landmarks"), list) for lid in c["landmarks"]}
        out["facts"] = {k: v for k, v in out["facts"].items() if k in kept}
    return out


def canonical_shelf(shelf):
    """A valid [shelf] as the repo keeps it: each city's keys in order, its name, place and labels trimmed, and the
    facts in the cities' order, trimmed."""
    cities = [
        {
            "id": c["id"],
            "name": c["name"].strip(),
            "place": c["place"].strip(),
            "region": c["region"],
            "airports": [{"iata": a["iata"], "label": _text(a.get("label")).strip()} for a in c["airports"]],
            "landmarks": list(c["landmarks"]),
        }
        for c in shelf["cities"]
    ]
    facts = shelf.get("facts", {})
    order = [lid for c in cities for lid in c["landmarks"]]
    return {"version": shelf["version"], "cities": cities, "facts": {lid: facts[lid].strip() for lid in order if lid in facts}}


def shelf_text(shelf):
    """A valid [shelf] in the repo's format: 2-space JSON, canonical, each airport and each city's landmarks on one line."""
    s = canonical_shelf(shelf)

    def j(value):
        return json.dumps(value, ensure_ascii=False)

    lines = ["{", f'  "version": {s["version"]},']
    if not s["cities"]:
        lines.append('  "cities": [],')
    else:
        lines.append('  "cities": [')
        for ci, city in enumerate(s["cities"]):
            lines.append("    {")
            lines += [f'      "{key}": {j(city[key])},' for key in ("id", "name", "place", "region")]
            lines.append('      "airports": [')
            for ai, a in enumerate(city["airports"]):
                lines.append(f'        {{"iata": {j(a["iata"])}, "label": {j(a["label"])}}}' + ("," if ai < len(city["airports"]) - 1 else ""))
            lines.append("      ],")
            lines.append(f'      "landmarks": [{", ".join(j(lid) for lid in city["landmarks"])}]')
            lines.append("    }" + ("," if ci < len(s["cities"]) - 1 else ""))
        lines.append("  ],")
    if not s["facts"]:
        lines.append('  "facts": {}')
    else:
        lines.append('  "facts": {')
        items = list(s["facts"].items())
        for fi, (lid, fact) in enumerate(items):
            lines.append(f"    {j(lid)}: {j(fact)}" + ("," if fi < len(items) - 1 else ""))
        lines.append("  }")
    lines.append("}")
    return "\n".join(lines) + "\n"


def unique_city_id(base, shelf):
    """[base], or base-2, base-3… when a city of [shelf] already has it."""
    taken = {c.get("id") for c in shelf.get("cities", []) if isinstance(c, dict)}
    candidate, n = base, 2
    while candidate in taken:
        candidate, n = f"{base}-{n}", n + 1
    return candidate


def shelf_cities_by_airport(shelf):
    """Each airport of [shelf]'s cities, to its city."""
    if not isinstance(shelf, dict) or not isinstance(shelf.get("cities"), list):
        return {}
    return {
        a.get("iata"): c
        for c in shelf["cities"]
        if isinstance(c, dict) and isinstance(c.get("airports"), list)
        for a in c["airports"]
        if isinstance(a, dict)
    }


# ---------------------------------------------------------------------------------------------------------------------
# The shelf's pictures (D43)


def thumb_for(model):
    """A model's picture's file name: models/SpaceNeedle.glb (or SpaceNeedle.glb) is SpaceNeedle.png."""
    return re.sub(r"\.glb$", ".png", model.rsplit("/", 1)[-1], flags=re.IGNORECASE)


def png_chunks(data):
    """[data]'s PNG chunks as (type, payload) up to IEND; ValueError when it isn't a whole PNG."""
    if not data.startswith(PNG_SIGNATURE):
        raise ValueError("not a PNG")
    chunks, at = [], len(PNG_SIGNATURE)
    while at + 8 <= len(data):
        length, kind = struct.unpack(">I4s", data[at:at + 8])
        payload = data[at + 8:at + 8 + length]
        if len(payload) != length:
            raise ValueError("a cut-off PNG")
        chunks.append((kind.decode("latin-1"), payload))
        at += 12 + length
        if kind == b"IEND":
            return chunks
    raise ValueError("a PNG without its end")


def png_size(data):
    """A PNG's (width, height)."""
    kind, payload = png_chunks(data)[0]
    if kind != "IHDR" or len(payload) < 8:
        raise ValueError("a PNG without its header")
    return struct.unpack(">II", payload[:8])


def png_stamp(data):
    """The model hash a picture carries (its THUMB_KEY text chunk); None without one."""
    for kind, payload in png_chunks(data):
        if kind == "tEXt":
            key, _, value = payload.partition(b"\0")
            if key.decode("latin-1") == THUMB_KEY:
                return value.decode("latin-1")
    return None


def _png_chunk(kind, payload):
    body = kind + payload
    return struct.pack(">I", len(payload)) + body + struct.pack(">I", zlib.crc32(body) & 0xFFFFFFFF)


def with_stamp(data, digest):
    """[data] with a text chunk holding [digest] just before its end, in place of an older stamp."""
    out = bytearray(PNG_SIGNATURE)
    for kind, payload in png_chunks(data):
        if kind == "tEXt" and payload.split(b"\0", 1)[0].decode("latin-1") == THUMB_KEY:
            continue
        if kind == "IEND":
            out += _png_chunk(b"tEXt", THUMB_KEY.encode("latin-1") + b"\0" + digest.encode("latin-1"))
        out += _png_chunk(kind.encode("latin-1"), payload)
    return bytes(out)


def sha256_of(path):
    return hashlib.sha256(Path(path).read_bytes()).hexdigest()


class ThumbError(Exception):
    """Why no picture could be drawn at all."""


def render_thumbs(ws, models=None, force=False, chrome=CHROME):
    """Draws the pictures of [models] (file names; default: every model a landmark uses) that aren't current, or all of
    them with [force]: headless Chrome opens thumbs.html on a server of its own, which saves each picture it sends.
    Returns {"rendered", "current", "failed"}; raises ThumbError without Chrome."""
    wanted = list(models) if models else ws.used_model_files()
    todo = [m for m in wanted if force or ws.thumb_state(m) != "current"]
    result = {"rendered": [], "current": [m for m in wanted if m not in todo], "failed": []}
    if not todo:
        return result
    if not Path(chrome).is_file():
        raise ThumbError(f"Google Chrome isn't at {chrome}: pass --chrome with its path")
    server = make_server(ws.assets, 0, quiet=True)
    server.thumbs_done = threading.Event()
    threading.Thread(target=server.serve_forever, daemon=True).start()
    query = urllib.parse.urlencode({"models": ",".join(todo), "w": THUMB_W, "h": THUMB_H})
    url = f"http://127.0.0.1:{server.server_address[1]}/thumbs.html?{query}"
    try:
        with tempfile.TemporaryDirectory() as profile:
            browser = subprocess.Popen(
                [
                    chrome, "--headless=new", "--use-angle=swiftshader", "--enable-unsafe-swiftshader", "--hide-scrollbars",
                    "--force-device-scale-factor=1", "--user-data-dir=" + profile, f"--window-size={THUMB_W * 2},{THUMB_H * 2}", url,
                ],
                stdout=subprocess.DEVNULL,
                stderr=subprocess.DEVNULL,
            )
            try:
                server.thumbs_done.wait(THUMBS_BASE_S + THUMBS_PER_MODEL_S * len(todo))
            finally:
                browser.terminate()
                try:
                    browser.wait(10)
                except subprocess.TimeoutExpired:
                    browser.kill()
    finally:
        server.shutdown()
        server.server_close()
    for m in todo:
        result["rendered" if ws.thumb_state(m) == "current" else "failed"].append(m)
    return result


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
        self.shelf_path = self.landmarks / "shelf.json"
        # D59: the shelf's Simplified Chinese, written by tools/l10n/build_l10n.py; add can put a new landmark's in.
        self.shelf_zh_path = self.landmarks / "shelf.zh-Hans.json"
        self.models = self.landmarks / "models"
        self.thumbs = self.landmarks / "thumbs"
        self._airports = None

    def info(self):
        def shown(path):
            try:
                return str(path.resolve().relative_to(REPO))
            except ValueError:
                return str(path)

        return {
            "manifest": shown(self.manifest_path),
            "shelf": shown(self.shelf_path) if self.shelf_path.is_file() else None,
            "models": shown(self.models),
            "maxPerDestination": MAX_PER_DESTINATION,
            "minHeightM": MIN_HEIGHT_M,
            "maxHeightM": MAX_HEIGHT_M,
            "maxDistanceM": MAX_DISTANCE_M,
            "maxModelBytes": MAX_MODEL_BYTES,
            "triangleBudget": TRIANGLE_BUDGET,
            "defaultHeightM": DEFAULT_HEIGHT_M,
            "slots": [list(slot) for slot in SLOTS],
            "slotGapM": SLOT_GAP_M,
        }

    def manifest(self):
        if not self.manifest_path.is_file():
            return {"version": MANIFEST_VERSION, "destinations": {}}
        return json.loads(self.manifest_path.read_text(encoding="utf-8"))

    def shelf(self):
        """shelf.json (D43), or None in a folder without one."""
        if not self.shelf_path.is_file():
            return None
        return json.loads(self.shelf_path.read_text(encoding="utf-8"))

    def problems(self, manifest, shelf=None):
        """The rules [manifest] breaks, the models it names that aren't in landmarks/models, and the rules the shelf
        breaks once it follows the manifest (sync_shelf): [shelf], else shelf.json's, if there is one. The shelf's
        problems start with "shelf.json: "."""
        errors = validate(manifest)
        destinations = manifest.get("destinations") if isinstance(manifest, dict) else None
        if isinstance(destinations, dict):
            for iata, landmarks in destinations.items():
                for i, lm in enumerate(landmarks if isinstance(landmarks, list) else []):
                    model = lm.get("model") if isinstance(lm, dict) else None
                    if isinstance(model, str) and MODEL.match(model) and not (self.landmarks / model).is_file():
                        errors.append(f"destinations.{iata}[{i}].model: {model} isn't in landmarks/models")
            if shelf is None:
                try:
                    shelf = self.shelf()
                except (OSError, ValueError) as e:
                    return errors + [f"shelf.json: doesn't parse: {e}"]
            if shelf is not None:
                errors += ["shelf.json: " + e for e in validate_shelf(sync_shelf(shelf, manifest), manifest)]
        return errors

    def save_manifest(self, manifest, shelf=None):
        """Saves [manifest], then the shelf following it ([shelf], else shelf.json's), when there is one and it
        changed. Nothing is written when either breaks a rule."""
        errors = self.problems(manifest, shelf)
        if errors:
            return errors
        if shelf is None:
            shelf = self.shelf()
        write_atomically(self.manifest_path, manifest_text(manifest).encode("utf-8"))
        if shelf is not None:
            text = shelf_text(sync_shelf(shelf, manifest))
            if not self.shelf_path.is_file() or self.shelf_path.read_text(encoding="utf-8") != text:
                write_atomically(self.shelf_path, text.encode("utf-8"))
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

    def used_model_files(self):
        """The file names of the models a landmark uses, sorted."""
        return sorted(m[len("models/"):] for m in self.used_models() if isinstance(m, str) and MODEL.match(m))

    def thumb_state(self, model_file):
        """"current", "stale" (drawn from another version of the model, or the wrong size) or "missing"."""
        path = self.thumbs / thumb_for(model_file)
        if not path.is_file():
            return "missing"
        try:
            data = path.read_bytes()
            current = png_size(data) == (THUMB_W, THUMB_H) and png_stamp(data) == sha256_of(self.models / model_file)
        except (OSError, ValueError):
            return "stale"
        return "current" if current else "stale"

    def save_thumb(self, name, data):
        """Checks a picture thumbs.html sent and saves it stamped with its model's hash; returns the problems."""
        if not THUMB_NAME.match(name):
            return ["a picture's name is its model's, ending in .png"]
        model = self.models / re.sub(r"\.png$", ".glb", name)
        if not model.is_file():
            return [f"{name}: no model {model.name} in landmarks/models"]
        try:
            width, height = png_size(data)
        except ValueError as e:
            return [f"{name}: {e}"]
        if (width, height) != (THUMB_W, THUMB_H):
            return [f"{name}: {width} x {height}, not {THUMB_W} x {THUMB_H}"]
        write_atomically(self.thumbs / name, with_stamp(data, sha256_of(model)))
        return []

    def orphan_thumbs(self):
        """Pictures in landmarks/thumbs whose model no landmark uses: they'd ship for nothing."""
        if not self.thumbs.is_dir():
            return []
        wanted = {thumb_for(m) for m in self.used_model_files()}
        return sorted(p.name for p in self.thumbs.iterdir() if p.is_file() and p.name not in wanted)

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
# Adding a landmark from the command line (the editor's Add landmark; the Cowork skill runs it)


def safe_model_name(file_name):
    """[file_name] as a model's file name (letters, digits, '.', '_' or '-', ending in .glb), as the editor's upload
    makes it: "Arch Copy.glb" is Arch_Copy.glb. None for a name that doesn't end in .glb."""
    match = re.match(r"^(.*)\.glb$", file_name.strip(), re.IGNORECASE)
    if not match:
        return None
    base = "".join(c for c in unicodedata.normalize("NFKD", match.group(1)) if not unicodedata.combining(c))
    base = re.sub(r"[^A-Za-z0-9_.-]+", "_", base).strip("_.")
    return f"{base}.glb" if base else None


def title_from_file(file_name):
    """A landmark's default name from its model's file name, as the editor makes it: "SpaceNeedle.glb" is "Space
    Needle" and "tijuana_arch.glb" is "Tijuana Arch"."""
    title = re.sub(r"\.glb$", "", file_name.strip(), flags=re.IGNORECASE)
    title = re.sub(r"[_-]+", " ", title)
    title = re.sub(r"([a-z])([A-Z])", r"\1 \2", title)
    title = re.sub(r"\s+", " ", title).strip()
    return re.sub(r"\b\w", lambda m: m.group(0).upper(), title) or "Landmark"


def slugify(text):
    """A landmark's id from its name, as the editor makes it: lowercase letters, digits and dashes."""
    plain = "".join(c for c in unicodedata.normalize("NFKD", str(text)) if not unicodedata.combining(c)).lower()
    return re.sub(r"[^a-z0-9]+", "-", plain).strip("-") or "landmark"


def unique_id(base, landmarks):
    """[base], or base-2, base-3… when a landmark of the destination already has it."""
    taken = {lm.get("id") for lm in landmarks if isinstance(lm, dict)}
    candidate, n = base, 2
    while candidate in taken:
        candidate, n = f"{base}-{n}", n + 1
    return candidate


def _position(value):
    return isinstance(value, list) and len(value) == 3 and all(_number(v) for v in value)


def free_spot(landmarks):
    """The first of SLOTS at least SLOT_GAP_M from each of [landmarks], on the floor."""
    taken = [lm["position"] for lm in landmarks if isinstance(lm, dict) and _position(lm.get("position"))]
    for x, z in SLOTS:
        if all(math.hypot(p[0] - x, p[2] - z) >= SLOT_GAP_M for p in taken):
            return [x, 0.0, z]
    return [SLOTS[0][0], 0.0, SLOTS[0][1]]


def scale_for(height_m, model_height):
    """The scale that stands a model [model_height] units tall [height_m] meters tall, to SCALE_DIGITS digits."""
    return float(f"{height_m / model_height:.{SCALE_DIGITS}g}")


def normalize_yaw(degrees):
    """[degrees] within (-180, 180]."""
    d = (degrees + 180.0) % 360.0 - 180.0
    return 180.0 if d == -180.0 else d + 0.0


class AddError(Exception):
    """Why a landmark wasn't added: every problem found."""

    def __init__(self, problems):
        super().__init__("; ".join(problems))
        self.problems = list(problems)


def add_landmark(ws, glb_path, iatas, name=None, lid=None, height=DEFAULT_HEIGHT_M, position=None, yaw=0.0,
                 model_name=None, replace=False, any_airport=False, dry_run=False, city=None, place=None, region=None,
                 labels=None, fact=None, name_zh=None, fact_zh=None, city_zh=None, place_zh=None, labels_zh=None):
    """Adds the GLB at [glb_path] as a landmark of each destination in [iatas], as the editor's Add landmark does.

    The model goes into landmarks/models under a safe name; an identical file already there is reused. Each
    destination gets an entry named after the file, [height] meters tall (the scale from the model's own height), at
    the first free floor spot and unturned, unless [name], [lid], [position] or [yaw] say otherwise.

    With a shelf (D43), the landmark joins a city: an airport's city gives it to every airport of that city, since they
    share their landmarks, and airports in no city start one from [city], [place], [region] and [labels] (code →
    label). [fact] is its line on the preview's card. Its id is then unique among all the landmarks.

    D59: [name_zh] and [fact_zh] (and a new city's [city_zh], [place_zh] and [labels_zh]) go into the shelf's Chinese,
    shelf.zh-Hans.json, each with the hash of the English it translates, as tools/l10n/build_l10n.py writes them. What
    stays without Chinese is listed in the report: the app's tests fail until it's translated (`--export --stale`).

    Every rule is checked before anything is written; then the model is written, then the manifest and the shelf.
    Returns a report; raises AddError."""
    source = Path(glb_path)
    try:
        data = source.read_bytes()
    except OSError as e:
        raise AddError([f"{source}: {e.strerror or e}"]) from e
    if len(data) > MAX_MODEL_BYTES:
        raise AddError([f"{source.name}: more than {MAX_MODEL_BYTES // (1024 * 1024)} MB"])
    try:
        facts = glb_facts(data)
    except ValueError as e:
        raise AddError([f"{source.name}: {e}"]) from e
    if facts["height"] is None:
        raise AddError([f"{source.name}: it has no height, so it can't be sized"])
    file = model_name or safe_model_name(source.name)
    if not file or not MODEL_NAME.match(file):
        raise AddError([f"{model_name or source.name}: a model's name is letters, digits, '.', '_' or '-', ending in .glb"])
    target = ws.models / file
    if not target.exists():
        action = "copied"
    elif target.read_bytes() == data:
        action = "reused"
    elif replace:
        action = "replaced"
    else:
        raise AddError([
            f"models/{file} is already there with different content: pass --replace to replace it (its landmarks keep "
            "their heights) or --model-name to add this one under another name"
        ])
    try:
        manifest = ws.manifest()
    except (OSError, ValueError) as e:
        raise AddError([f"{ws.manifest_path.name} doesn't parse: {e}"]) from e
    if not isinstance(manifest, dict) or not isinstance(manifest.get("destinations"), dict):
        raise AddError([f"{ws.manifest_path.name}: " + "; ".join(validate(manifest))])

    destinations = manifest["destinations"]
    codes = list(dict.fromkeys(c.strip().upper() for c in iatas if c.strip()))
    model = f"models/{file}"
    title = (name or title_from_file(source.name)).strip()
    problems = [] if codes else ["no destination: pass --iata"]
    try:
        shelf = ws.shelf()
    except (OSError, ValueError) as e:
        raise AddError([f"{ws.shelf_path.name} doesn't parse: {e}"]) from e
    joined, new_city = None, False
    if shelf is not None and codes:
        by_airport = shelf_cities_by_airport(shelf)
        hit = list({id(c): c for c in (by_airport[code] for code in codes if code in by_airport)}.values())
        loose = [code for code in codes if code not in by_airport]
        if len(hit) > 1:
            problems.append(f"{', '.join(codes)}: these airports are in different cities ({', '.join(_text(c.get('name')) for c in hit)}) in shelf.json; add the landmark to one city at a time")
        elif hit and loose:
            problems.append(f"{', '.join(loose)}: not one of {_text(hit[0].get('name'))}'s airports in shelf.json; add the landmark to the city alone, or put the airport in the city in shelf.json first")
        elif hit:
            joined = hit[0]
            codes = [a.get("iata") for a in joined.get("airports", []) if isinstance(a, dict)]
        else:
            missing = [flag for flag, value in (("--city", city), ("--place", place), ("--region", region)) if not (value or "").strip()]
            if missing:
                problems.append(f"{', '.join(codes)}: in no city of shelf.json yet; pass {', '.join(missing)} to start one")
            else:
                new_city = True
                joined = {
                    "id": unique_city_id(slugify(city), shelf),
                    "name": city.strip(),
                    "place": place.strip(),
                    "region": region,
                    "airports": [{"iata": code, "label": (labels or {}).get(code, "")} for code in codes],
                    "landmarks": [],
                }
                shelf.setdefault("cities", []).append(joined)
    airports = {a["iata"]: a for a in ws.airports(codes=codes)} if codes else {}
    # With a shelf, a new landmark's id is unique among them all: an id names one landmark of one city.
    shared_id = lid or (unique_id(slugify(title), [lm for ls in destinations.values() if isinstance(ls, list) for lm in ls]) if shelf is not None else None)
    added = []
    for code in codes:
        if not IATA.match(code):
            problems.append(f"{code}: not an IATA code")
            continue
        if code not in airports and not any_airport:
            problems.append(f"{code}: not one of GlobeHop's airports, so no trip lands there (check it with find, or pass --any-airport)")
            continue
        landmarks = destinations.setdefault(code, [])
        if not isinstance(landmarks, list):
            problems.append(f"destinations.{code}: not a list")
            continue
        if len(landmarks) >= MAX_PER_DESTINATION:
            problems.append(f"{code}: already has {len(landmarks)} landmarks, the most a destination can have")
            continue
        entry = {
            "id": shared_id or unique_id(slugify(title), landmarks),
            "name": title,
            "model": model,
            "heightM": float(height),
            "scale": scale_for(height, facts["height"]),
            "position": [float(v) + 0.0 for v in position] if position is not None else free_spot(landmarks),
            "yawDeg": normalize_yaw(float(yaw)),
        }
        landmarks.append(entry)
        added.append((code, entry))
    if action == "replaced":
        # As the editor's Replace: the model's other landmarks keep their heights, and their scales follow it.
        for landmarks in destinations.values():
            for lm in landmarks if isinstance(landmarks, list) else []:
                if isinstance(lm, dict) and lm.get("model") == model and _number(lm.get("heightM")):
                    lm["scale"] = scale_for(lm["heightM"], facts["height"])
    if shelf is not None and fact and added:
        shelf.setdefault("facts", {})[added[0][1]["id"]] = fact.strip()
    problems += validate(manifest)
    if shelf is not None and not problems:
        problems += ["shelf.json: " + e for e in validate_shelf(sync_shelf(shelf, manifest), manifest)]
    if problems:
        raise AddError(problems)

    # D59: the Chinese given, and the shelf texts this add leaves without Chinese.
    chinese, untranslated = {}, []
    if shelf is not None and added:
        lid0 = added[0][1]["id"]
        wanted = [("landmarks", lid0, title, name_zh, "--name-zh")]
        if fact and fact.strip():
            wanted.append(("facts", lid0, fact.strip(), fact_zh, "--fact-zh"))
        if new_city and joined is not None:
            wanted.append(("cities", (joined["id"], "name"), joined["name"], city_zh, "--city-zh"))
            wanted.append(("cities", (joined["id"], "place"), joined["place"], place_zh, "--place-zh"))
            for a in joined["airports"]:
                if a.get("label"):
                    wanted.append(("cities", (joined["id"], "label:" + a["iata"]), a["label"], (labels_zh or {}).get(a["iata"]), "--label-zh " + a["iata"] + "="))
        for section, key, english, zh, flag in wanted:
            if zh and zh.strip():
                chinese[(section, key)] = {"zh": zh.strip(), "src": source_hash(english)}
            else:
                untranslated.append(flag)

    report = {
        "dryRun": dry_run,
        "manifest": ws.info()["manifest"],
        "model": dict(
            {k: facts[k] for k in ("bytes", "triangles", "primitives", "materials", "height", "extensions", "warnings")},
            file=model,
            action=action,
        ),
        "added": [
            {"iata": code, "airport": airports.get(code), "count": len(destinations[code]), "landmark": entry}
            for code, entry in added
        ],
        "city": None if joined is None else {
            "id": joined["id"],
            "name": joined["name"],
            "new": new_city,
            "airports": [a.get("iata") for a in joined.get("airports", []) if isinstance(a, dict)],
        },
        "fact": (fact or "").strip() or None,
        "chinese": len(chinese),
        "untranslated": untranslated,
    }
    if dry_run:
        return report
    previous = target.read_bytes() if action == "replaced" else None
    if action in ("copied", "replaced"):
        write_atomically(target, data)
    errors = ws.save_manifest(manifest, shelf)
    if errors:
        # The models go back as they were.
        if action == "copied":
            target.unlink()
        elif action == "replaced":
            write_atomically(target, previous)
        raise AddError(errors)
    if chinese:
        save_chinese(ws, chinese)
    return report


def source_hash(text):
    """The first 8 hex digits of SHA-256 over [text]'s UTF-8: a translation's record of its English (D59, SourceHash)."""
    return hashlib.sha256(text.encode("utf-8")).hexdigest()[:8]


def save_chinese(ws, entries):
    """Writes [entries] ({(section, key): {zh, src}}) into shelf.zh-Hans.json, in tools/l10n/build_l10n.py's format."""
    path = ws.shelf_zh_path
    data = json.loads(path.read_text(encoding="utf-8")) if path.is_file() else {"version": 1, "language": "zh-Hans", "cities": {}, "landmarks": {}, "facts": {}}
    for (section, key), cell in entries.items():
        if section == "cities":
            cid, field = key
            city = data.setdefault("cities", {}).setdefault(cid, {})
            if field.startswith("label:"):
                city.setdefault("labels", {})[field.split(":", 1)[1]] = cell
            else:
                city[field] = cell
        else:
            data.setdefault(section, {})[key] = cell
    write_atomically(path, (json.dumps(data, ensure_ascii=False, indent=2) + "\n").encode("utf-8"))


def _size(n):
    return f"{n / 1048576:.1f} MB" if n >= 1048576 else f"{max(1, round(n / 1024))} KB"


def describe_add(report):
    """The add command's report, for people."""
    lines = []
    for item in report["added"]:
        lm, airport = item["landmark"], item["airport"]
        where = f"{item['iata']} ({airport['city']}, {airport['name']})" if airport else item["iata"]
        x, y, z = lm["position"]
        lines.append(
            f"{'Would add' if report['dryRun'] else 'Added'} {lm['name']} to {where}: "
            f"landmark {item['count']} of {MAX_PER_DESTINATION}, id {lm['id']}"
        )
        lines.append(f"  {lm['heightM']:g} m tall (scale {lm['scale']:g}) at x {x:g}, y {y:g}, z {z:g} m, turned {lm['yawDeg']:g}°")
    m = report["model"]
    verb = {"copied": "copied in", "reused": "already there, reused", "replaced": "replaced"}[m["action"]]
    lines.append(
        f"Model {m['file']}: {verb}; {_size(m['bytes'])}, {m['triangles']:,} triangles, "
        f"{m['primitives']} draw call{'' if m['primitives'] == 1 else 's'}, {m['height']:.2f} m tall as modeled"
    )
    lines += [f"  warning: {w}" for w in m["warnings"]]
    city = report.get("city")
    if city:
        shared = ", ".join(city["airports"])
        lines.append(f"Shelf: {city['name']} ({shared}){', a new city' if city['new'] else ''}")
        lines.append(f"  fact: {report['fact']}" if report.get("fact") else "  no fact line yet: pass --fact to give it one")
    if report.get("untranslated"):
        lines.append(
            "  no Chinese yet (D59): pass " + ", ".join(report["untranslated"])
            + ", or translate with tools/l10n/build_l10n.py --export --stale; the app's tests fail until then"
        )
    elif report.get("chinese"):
        lines.append(f"  Chinese: {report['chinese']} text{'' if report['chinese'] == 1 else 's'} in shelf.zh-Hans.json")
    if report["dryRun"]:
        lines.append("Nothing written (dry run).")
    else:
        lines.append(f"Saved {report['manifest']}. The app shows it after its next build; the editor fine-tunes it.")
    return "\n".join(lines)


def command_line(command, argv):
    """The add, find and thumbs commands."""
    parser = argparse.ArgumentParser(prog=f"landmark_editor.py {command}")
    parser.add_argument("--assets", type=Path, default=DEFAULT_ASSETS, help="the app's assets folder")
    parser.add_argument("--json", action="store_true", help="print JSON")
    if command == "thumbs":
        parser.description = (
            f"Draws the shelf's pictures (D43): each model a landmark uses, {THUMB_W} x {THUMB_H}, in landmarks/thumbs, "
            "with headless Chrome. Only the missing and stale ones, unless --force."
        )
        parser.add_argument("--model", action="append", default=[], help="a model's file name, like SpaceNeedle.glb (repeatable; default: all)")
        parser.add_argument("--force", action="store_true", help="draw them again even when they're current")
        parser.add_argument("--chrome", default=CHROME, help="Google Chrome's executable")
        args = parser.parse_args(argv)
        ws = Workspace(args.assets)
        unknown = [m for m in args.model if not (ws.models / m).is_file()]
        if unknown:
            parser.error("no such model in landmarks/models: " + ", ".join(unknown))
        try:
            result = render_thumbs(ws, args.model, force=args.force, chrome=args.chrome)
        except ThumbError as e:
            print(e, file=sys.stderr)
            return 1
        orphans = ws.orphan_thumbs()
        if args.json:
            print(json.dumps(dict(result, orphans=orphans), indent=2))
        else:
            for key, verb in (("rendered", "Drew"), ("current", "Already current"), ("failed", "Couldn't draw")):
                if result[key]:
                    print(f"{verb} ({len(result[key])}): {', '.join(result[key])}")
            if orphans:
                print(f"Pictures no landmark uses (delete them): {', '.join(orphans)}")
        return 1 if result["failed"] else 0
    if command == "find":
        parser.description = "Lists GlobeHop's airports whose code, city or name matches the query."
        parser.add_argument("query", nargs="+")
        args = parser.parse_args(argv)
        ws = Workspace(args.assets)
        rows = ws.airports(" ".join(args.query))
        try:
            destinations = ws.manifest().get("destinations", {})
        except (OSError, ValueError, AttributeError):
            destinations = {}
        try:
            cities = shelf_cities_by_airport(ws.shelf())
        except (OSError, ValueError):
            cities = {}
        for row in rows:
            row["landmarks"] = len(destinations.get(row["iata"], []) or [])
            row["shelfCity"] = _text(cities[row["iata"]].get("name")) if row["iata"] in cities else None
        if args.json:
            print(json.dumps(rows, indent=2, ensure_ascii=False))
        else:
            for row in rows:
                count = f" · {row['landmarks']} landmark{'s' if row['landmarks'] != 1 else ''}" if row["landmarks"] else ""
                city = f" · in {row['shelfCity']}" if row["shelfCity"] else ""
                print(f"{row['iata']}  {row['city']} · {row['name']}, {row['country_name']}{count}{city}")
            if not rows:
                print("No airport matches.", file=sys.stderr)
        return 0 if rows else 1

    parser.description = (
        "Adds a GLB as a landmark of one or more destinations, as the editor's Add landmark does: "
        f"{DEFAULT_HEIGHT_M:g} m tall with its scale from the model's own height, at the first free floor spot, unturned."
    )
    parser.add_argument("glb", type=Path, help="the .glb file")
    parser.add_argument("--iata", required=True, help="the destination airport's IATA code; comma-separated codes add it to each")
    parser.add_argument("--name", help="the landmark's name (default: from the file name)")
    parser.add_argument("--id", dest="lid", help="its id (default: from the name)")
    parser.add_argument("--height", type=float, default=DEFAULT_HEIGHT_M, help=f"meters (default {DEFAULT_HEIGHT_M:g})")
    parser.add_argument(
        "--position",
        help="x,y,z in meters on the floor, -z ahead (default: the first free spot); write --position=-1,0,-3 when it starts with a minus",
    )
    parser.add_argument("--yaw", type=float, default=0.0, help="degrees, counterclockwise seen from above (default 0)")
    parser.add_argument("--model-name", help="the model's file name in landmarks/models (default: from the file's)")
    parser.add_argument("--replace", action="store_true", help="replace a different model that has the same file name")
    parser.add_argument("--any-airport", action="store_true", help="allow a code that isn't one of GlobeHop's airports")
    parser.add_argument("--dry-run", action="store_true", help="check and report without writing anything")
    parser.add_argument("--fact", help=f"its line on the preview's card, at most {MAX_FACT} characters (D43)")
    parser.add_argument("--city", help="for airports in no city of shelf.json: the new city's name, as the shelf shows it")
    parser.add_argument("--place", help='the new city\'s place line, like "Seattle, Washington, USA"')
    parser.add_argument("--region", choices=REGIONS, help="the new city's region in the shelf's filter")
    parser.add_argument(
        "--label", action="append", default=[], metavar="CODE=NAME",
        help='a new city\'s airport\'s short name for "Fly into", like SNA="Orange County" (repeatable; blank: the airport\'s own name)',
    )
    parser.add_argument("--name-zh", help="the landmark's name in Simplified Chinese (D59), as the shelf shows it in Chinese")
    parser.add_argument("--fact-zh", help="its fact line in Simplified Chinese (D59)")
    parser.add_argument("--city-zh", help="a new city's name in Simplified Chinese (D59)")
    parser.add_argument("--place-zh", help="a new city's place line in Simplified Chinese (D59)")
    parser.add_argument("--label-zh", action="append", default=[], metavar="CODE=NAME", help="a new city's airport label in Simplified Chinese (D59)")
    args = parser.parse_args(argv)
    labels = {}
    for item in args.label:
        code, sep, label = item.partition("=")
        if not sep or not code.strip():
            parser.error("--label takes CODE=NAME")
        labels[code.strip().upper()] = label.strip()
    labels_zh = {}
    for item in args.label_zh:
        code, sep, label = item.partition("=")
        if not sep or not code.strip():
            parser.error("--label-zh takes CODE=NAME")
        labels_zh[code.strip().upper()] = label.strip()
    position = None
    if args.position is not None:
        try:
            position = [float(v) for v in args.position.split(",")]
        except ValueError:
            parser.error("--position takes x,y,z in meters")
        if len(position) != 3:
            parser.error("--position takes x,y,z in meters")
    try:
        report = add_landmark(
            Workspace(args.assets), args.glb, args.iata.split(","), name=args.name, lid=args.lid, height=args.height,
            position=position, yaw=args.yaw, model_name=args.model_name, replace=args.replace,
            any_airport=args.any_airport, dry_run=args.dry_run, city=args.city, place=args.place, region=args.region,
            labels=labels, fact=args.fact, name_zh=args.name_zh, fact_zh=args.fact_zh, city_zh=args.city_zh,
            place_zh=args.place_zh, labels_zh=labels_zh,
        )
    except AddError as e:
        if args.json:
            print(json.dumps({"ok": False, "problems": e.problems}, indent=2, ensure_ascii=False))
        else:
            print("Not added:\n" + "\n".join(f"  {p}" for p in e.problems), file=sys.stderr)
        return 1
    print(json.dumps(dict(report, ok=True), indent=2, ensure_ascii=False) if args.json else describe_add(report))
    return 0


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
        if url.path == "/api/shelf":
            try:
                return self._json(200, ws.shelf())
            except (OSError, ValueError) as e:
                return self._json(500, {"errors": [f"{ws.shelf_path.name} doesn't parse: {e}"]})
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
        if url.path == "/api/thumbs-finished":
            # thumbs.html is done (D43); the thumbs command waits for this.
            try:
                payload = json.loads(self._body(MAX_MANIFEST_BYTES).decode("utf-8") or "{}")
            except (ValueError, UnicodeDecodeError):
                payload = {}
            done = getattr(self.server, "thumbs_done", None)
            if done is not None:
                self.server.thumbs_failed = payload.get("failed", []) if isinstance(payload, dict) else []
                done.set()
            return self._json(200, {})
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
        if url.path.startswith("/api/thumbs/"):
            name = urllib.parse.unquote(url.path[len("/api/thumbs/"):])
            try:
                data = self._body(MAX_THUMB_BYTES)
            except ValueError as e:
                return self._json(400, {"errors": [f"{name}: {e}"]})
            errors = ws.save_thumb(name, data)
            if errors:
                return self._json(400, {"errors": errors})
            return self._json(200, {"name": name, "bytes": (ws.thumbs / name).stat().st_size})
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
    server.thumbs_done = None  # the thumbs command's (D43)
    server.thumbs_failed = []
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

# A few of GlobeHop's airports, in airports.tsv's columns.
AIRPORTS_TSV = (
    "iata\ticao\ttier\tkind\tlat\tlon\tname\tcity\tcountry_code\tcountry_name\tregion\n"
    "SEA\tKSEA\t1\tL\t47.4\t-122.3\tSeattle-Tacoma International Airport\tSeattle\tUS\tUnited States\tUS-WA\n"
    "BFI\tKBFI\t2\tM\t47.5\t-122.3\tBoeing Field\tSeattle\tUS\tUnited States\tUS-WA\n"
    "TIJ\tMMTJ\t1\tL\t32.5\t-116.9\tTijuana International Airport\tTijuana\tMX\tMexico\tMX-BCN\n"
    "CDG\tLFPG\t1\tL\t49.0\t2.5\tCharles de Gaulle International Airport\tParis\tFR\tFrance\tFR-IDF\n"
    "ORY\tLFPO\t1\tL\t48.7\t2.4\tParis-Orly Airport\tParis\tFR\tFrance\tFR-IDF\n"
    "LHR\tEGLL\t1\tL\t51.5\t-0.5\tLondon Heathrow Airport\tLondon\tGB\tUnited Kingdom\tGB-ENG\n"
)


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
        (assets / "data" / "airports.tsv").write_text(AIRPORTS_TSV, encoding="utf-8")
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
        info = json.loads(body)
        self.assertEqual((MAX_PER_DESTINATION, 2.0, [0.9, -3.0]), (info["maxPerDestination"], info["defaultHeightM"], info["slots"][0]))
        self.assertEqual(200, self.call("GET", "/")[0])
        self.assertEqual(404, self.call("GET", "/../landmark_editor.py")[0])

    def test_other_hosts_are_refused(self):
        for method, path in (("GET", "/api/manifest"), ("PUT", "/api/manifest"), ("DELETE", "/api/models/a.glb")):
            status, _ = self.call(method, path, b"{}" if method == "PUT" else None, {"Host": "rebound.example:8770"})
            self.assertEqual(403, status, f"{method} {path}")
        self.assertTrue((self.assets / "landmarks" / "models" / "a.glb").exists())


class NamingTest(unittest.TestCase):
    """The editor's naming and numbers, which the add command shares."""

    def test_model_file_names(self):
        self.assertEqual("Arch_Copy.glb", safe_model_name("Arch Copy.glb"))
        self.assertEqual("Cafe_Tacuba.glb", safe_model_name("Café Tacuba.GLB"))
        self.assertEqual("SpaceNeedle.glb", safe_model_name("SpaceNeedle.glb"))
        self.assertIsNone(safe_model_name("tower.gltf"))
        self.assertIsNone(safe_model_name("_.glb"))

    def test_names_and_ids(self):
        self.assertEqual("Space Needle", title_from_file("SpaceNeedle.glb"))
        self.assertEqual("Tijuana Arch", title_from_file("tijuana_arch.glb"))
        self.assertEqual("Arch Copy", title_from_file("Arch Copy.glb"))
        self.assertEqual("tijuana-arch-copy", slugify("Tijuana Arch (copy)"))
        self.assertEqual("cafe-tacuba", slugify("Café Tacuba"))
        self.assertEqual("landmark", slugify("!!!"))
        self.assertEqual("tower-3", unique_id("tower", [{"id": "tower"}, {"id": "tower-2"}]))

    def test_numbers(self):
        self.assertEqual(0.010846, scale_for(2.0, 184.39999389648438))
        self.assertEqual(0.666667, scale_for(2.0, 3.0))
        self.assertEqual((180.0, 0.0, -90.0, 45.0), tuple(normalize_yaw(d) for d in (-180.0, -0.0, 270.0, 405.0)))


class AddTest(unittest.TestCase):
    """The add command: the editor's Add landmark, from the command line."""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        root = Path(self.tmp.name)
        self.assets = root / "assets"
        (self.assets / "landmarks" / "models").mkdir(parents=True)
        (self.assets / "data").mkdir()
        (self.assets / "data" / "airports.tsv").write_text(AIRPORTS_TSV, encoding="utf-8")
        self.ws = Workspace(self.assets)
        self.inbox = root / "inbox"
        self.inbox.mkdir()

    def tearDown(self):
        self.tmp.cleanup()

    def glb(self, name, height=2.0):
        path = self.inbox / name
        path.write_bytes(build_glb([(-0.5, 0.0, 0.0), (0.5, 0.0, 0.0), (0.0, height, 0.0)]))
        return path

    def destination(self, iata):
        return self.ws.manifest()["destinations"][iata]

    def test_the_editors_defaults(self):
        report = add_landmark(self.ws, self.glb("Eiffel Tower.glb", height=330.0), ["cdg"])
        expected = {
            "id": "eiffel-tower", "name": "Eiffel Tower", "model": "models/Eiffel_Tower.glb", "heightM": 2.0,
            "scale": 0.00606061, "position": [0.9, 0.0, -3.0], "yawDeg": 0.0,
        }
        self.assertEqual([expected], self.destination("CDG"))
        self.assertEqual(("copied", "Paris"), (report["model"]["action"], report["added"][0]["airport"]["city"]))
        model = self.assets / "landmarks" / "models" / "Eiffel_Tower.glb"
        self.assertEqual(FILE_MODE, model.stat().st_mode & 0o777)
        self.assertEqual(manifest_text(self.ws.manifest()), self.ws.manifest_path.read_text())

    def test_the_next_spot_and_one_model_for_several_airports(self):
        glb = self.glb("Eiffel Tower.glb", height=330.0)
        add_landmark(self.ws, glb, ["CDG"])
        report = add_landmark(self.ws, glb, ["CDG", "ORY"])
        self.assertEqual("reused", report["model"]["action"])
        cdg, ory = self.destination("CDG"), self.destination("ORY")
        self.assertEqual(("eiffel-tower-2", [-0.9, 0.0, -3.0]), (cdg[1]["id"], cdg[1]["position"]))
        self.assertEqual(("eiffel-tower", [0.9, 0.0, -3.0]), (ory[0]["id"], ory[0]["position"]))
        self.assertEqual(["Eiffel_Tower.glb"], self.ws.model_names())

    def test_options(self):
        add_landmark(self.ws, self.glb("big_ben.glb", height=96.0), ["LHR"], name="Big Ben", height=3.0,
                     position=[-1.5, 0, -2.5], yaw=405.0)
        lm = self.destination("LHR")[0]
        self.assertEqual(("big-ben", 3.0, 0.03125, [-1.5, 0.0, -2.5], 45.0),
                         (lm["id"], lm["heightM"], lm["scale"], lm["position"], lm["yawDeg"]))

    def test_refusals_write_nothing(self):
        glb = self.glb("Eiffel Tower.glb")
        cases = [
            (dict(iatas=["XXX"]), "XXX: not one of GlobeHop's airports"),
            (dict(iatas=["PARIS"]), "PARIS: not an IATA code"),
            (dict(iatas=[]), "no destination: pass --iata"),
            (dict(iatas=["CDG"], height=0.01), "destinations.CDG[0].heightM: not within 0.05..500.0"),
        ]
        for kwargs, problem in cases:
            with self.assertRaises(AddError) as caught:
                add_landmark(self.ws, glb, **kwargs)
            self.assertTrue(any(problem in p for p in caught.exception.problems), caught.exception.problems)
        self.assertEqual([], self.ws.model_names())
        self.assertFalse(self.ws.manifest_path.exists())
        add_landmark(self.ws, glb, ["XXX"], any_airport=True)
        self.assertEqual(1, len(self.destination("XXX")))

    def test_a_full_destination_and_a_flat_model(self):
        glb = self.glb("Statue.glb")
        for _ in range(MAX_PER_DESTINATION):
            add_landmark(self.ws, glb, ["SEA"])
        self.assertEqual(MAX_PER_DESTINATION, len({tuple(lm["position"]) for lm in self.destination("SEA")}))
        with self.assertRaises(AddError) as caught:
            add_landmark(self.ws, glb, ["SEA"])
        self.assertIn("SEA: already has 6 landmarks, the most a destination can have", caught.exception.problems)
        flat = self.inbox / "Flat.glb"
        flat.write_bytes(build_glb([(0.0, 0.0, 0.0), (1.0, 0.0, 0.0), (0.0, 0.0, 1.0)]))
        with self.assertRaises(AddError) as caught:
            add_landmark(self.ws, flat, ["TIJ"])
        self.assertEqual(["Flat.glb: it has no height, so it can't be sized"], caught.exception.problems)

    def test_a_different_model_with_the_same_name(self):
        add_landmark(self.ws, self.glb("Tower.glb", height=2.0), ["SEA"])
        taller = self.glb("Tower.glb", height=4.0)
        with self.assertRaises(AddError) as caught:
            add_landmark(self.ws, taller, ["TIJ"])
        self.assertIn("--replace", caught.exception.problems[0])
        report = add_landmark(self.ws, taller, ["TIJ"], replace=True)
        self.assertEqual("replaced", report["model"]["action"])
        self.assertEqual([0.5, 0.5], [self.destination(code)[0]["scale"] for code in ("SEA", "TIJ")])
        model = self.assets / "landmarks" / "models" / "Tower.glb"
        self.assertEqual(taller.read_bytes(), model.read_bytes())

    def test_a_dry_run_writes_nothing(self):
        report = add_landmark(self.ws, self.glb("Tower.glb"), ["SEA"], dry_run=True)
        self.assertEqual(("copied", True), (report["model"]["action"], report["dryRun"]))
        self.assertEqual([], self.ws.model_names())
        self.assertFalse(self.ws.manifest_path.exists())

    def test_the_command_line(self):
        glb = self.glb("Space Needle Copy.glb", height=184.4)
        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            code = main(["add", str(glb), "--iata", "SEA", "--position=-1.2,0,-2.8", "--assets", str(self.assets), "--json"])
        self.assertEqual(0, code)
        report = json.loads(out.getvalue())
        self.assertEqual((True, [-1.2, 0.0, -2.8]), (report["ok"], report["added"][0]["landmark"]["position"]))
        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            self.assertEqual(0, main(["find", "seattle", "--assets", str(self.assets)]))
        self.assertIn("SEA  Seattle · Seattle-Tacoma International Airport, United States · 1 landmark", out.getvalue())
        err = io.StringIO()
        with contextlib.redirect_stderr(err):
            self.assertEqual(1, main(["add", str(glb), "--iata", "ZZZ", "--assets", str(self.assets)]))
        self.assertIn("ZZZ: not one of GlobeHop's airports", err.getvalue())


def shelf_fixture():
    """Paris's two airports share the Eiffel Tower and the Arc; Seattle has the Space Needle (in AIRPORTS_TSV's codes)."""
    manifest = {
        "version": 1,
        "destinations": {
            "CDG": [landmark(id="eiffel-tower", name="Eiffel Tower"), landmark(id="arc", name="Arc", position=[-0.9, 0.0, -3.0])],
            "ORY": [landmark(id="eiffel-tower", name="Eiffel Tower"), landmark(id="arc", name="Arc", position=[-0.9, 0.0, -3.0])],
            "SEA": [landmark()],
        },
    }
    shelf = {
        "version": 1,
        "cities": [
            {"id": "paris", "name": "Paris", "place": "Paris, France", "region": "europe",
             "airports": [{"iata": "CDG", "label": "Charles de Gaulle"}, {"iata": "ORY", "label": "Orly"}],
             "landmarks": ["eiffel-tower", "arc"]},
            {"id": "seattle", "name": "Seattle", "place": "Seattle, Washington, USA", "region": "americas",
             "airports": [{"iata": "SEA", "label": ""}], "landmarks": ["space-needle"]},
        ],
        "facts": {"eiffel-tower": "Built for the 1889 World's Fair · 330 m tall"},
    }
    return manifest, shelf


class ShelfRulesTest(unittest.TestCase):
    """The shelf's rules, with :core's ShelfCodec's messages (ShelfCodecTest checks the same ones)."""

    def test_a_valid_shelf(self):
        manifest, shelf = shelf_fixture()
        self.assertEqual([], validate_shelf(shelf, manifest))
        self.assertEqual([], validate_shelf({"version": 1, "cities": [], "facts": {}}, {"version": 1, "destinations": {}}))

    def test_each_rule(self):
        manifest, base = shelf_fixture()

        def broken(change):
            shelf = copy.deepcopy(base)
            change(shelf)
            return validate_shelf(shelf, manifest)

        self.assertEqual(["version: must be 1"], broken(lambda s: s.update(version=2)))
        self.assertEqual(["cities[0].id: not a lowercase slug"], broken(lambda s: s["cities"][0].update(id="Paris")))
        self.assertEqual(["cities[1].id: used twice"], broken(lambda s: s["cities"][1].update(id="paris")))
        self.assertEqual(["cities[0].name: blank"], broken(lambda s: s["cities"][0].update(name=" ")))
        self.assertEqual(["cities[0].name: longer than 32"], broken(lambda s: s["cities"][0].update(name="P" * 33)))
        self.assertEqual(["cities[0].place: longer than 48"], broken(lambda s: s["cities"][0].update(place="P" * 49)))
        self.assertEqual(
            ["cities[0].region: not one of americas, europe, asia, middle_east, africa, oceania"],
            broken(lambda s: s["cities"][0].update(region="eu")),
        )
        self.assertEqual(["cities[0].airports[1].label: longer than 24"], broken(lambda s: s["cities"][0]["airports"][1].update(label="O" * 25)))
        self.assertEqual(["facts.eiffel-tower: longer than 60"], broken(lambda s: s["facts"].update({"eiffel-tower": "x" * 61})))
        self.assertEqual([], broken(lambda s: s["facts"].update({"eiffel-tower": "\U0001F5FC" * 60})))
        self.assertEqual(["facts.big-ben: not a landmark of any city"], broken(lambda s: s["facts"].update({"big-ben": "1859"})))
        self.assertEqual(["facts.arc: blank"], broken(lambda s: s["facts"].update({"arc": " "})))

    def test_the_shelf_must_match_the_manifest(self):
        manifest, base = shelf_fixture()

        def broken(change):
            shelf = copy.deepcopy(base)
            change(shelf)
            return validate_shelf(shelf, manifest)

        self.assertEqual(
            ["cities[0].airports[0]: CDG's landmarks in landmarks.json aren't the city's",
             "cities[0].airports[1]: ORY's landmarks in landmarks.json aren't the city's"],
            broken(lambda s: s["cities"][0].update(landmarks=["eiffel-tower"])),
        )
        self.assertEqual(["cities: SEA (landmarks.json) is in no city"], broken(lambda s: s["cities"].pop()))
        self.assertIn(
            "cities[1].airports[0]: CDG is in paris too",
            broken(lambda s: s["cities"][1]["airports"].insert(0, {"iata": "CDG", "label": ""})),
        )


class ShelfFormatTest(unittest.TestCase):
    def test_the_repo_format(self):
        _, shelf = shelf_fixture()
        shelf["cities"][0]["name"] = " Paris "
        text = shelf_text(shelf)
        self.assertIn('        {"iata": "CDG", "label": "Charles de Gaulle"},\n', text)
        self.assertIn('      "landmarks": ["eiffel-tower", "arc"]\n', text)
        self.assertIn('"name": "Paris",', text)
        self.assertIn("1889 World's Fair · 330 m", text)
        self.assertEqual(canonical_shelf(shelf), json.loads(text))
        self.assertEqual('{\n  "version": 1,\n  "cities": [],\n  "facts": {}\n}\n', shelf_text({"version": 1, "cities": [], "facts": {}}))


class SyncShelfTest(unittest.TestCase):
    def test_a_city_follows_its_airports(self):
        manifest, shelf = shelf_fixture()
        for code in ("CDG", "ORY"):
            manifest["destinations"][code].insert(0, landmark(id="notre-dame", name="Notre Dame"))
            manifest["destinations"][code] = [lm for lm in manifest["destinations"][code] if lm["id"] != "eiffel-tower"]
        synced = sync_shelf(shelf, manifest)
        self.assertEqual(["arc", "notre-dame"], synced["cities"][0]["landmarks"])
        self.assertEqual({}, synced["facts"])
        self.assertEqual(["eiffel-tower", "arc"], shelf["cities"][0]["landmarks"], "the shelf passed in doesn't change")
        self.assertEqual([], validate_shelf(synced, manifest))

    def test_airports_and_cities_that_left(self):
        manifest, shelf = shelf_fixture()
        del manifest["destinations"]["ORY"]
        del manifest["destinations"]["SEA"]
        synced = sync_shelf(shelf, manifest)
        self.assertEqual(["paris"], [c["id"] for c in synced["cities"]])
        self.assertEqual(["CDG"], [a["iata"] for a in synced["cities"][0]["airports"]])

    def test_airports_that_disagree_are_left_for_the_rules(self):
        manifest, shelf = shelf_fixture()
        manifest["destinations"]["CDG"].append(landmark(id="louvre", name="Louvre"))
        synced = sync_shelf(shelf, manifest)
        self.assertEqual(["eiffel-tower", "arc"], synced["cities"][0]["landmarks"])
        self.assertIn("cities[0].airports[0]: CDG's landmarks in landmarks.json aren't the city's", validate_shelf(synced, manifest))


class ShelfWorkspaceTest(unittest.TestCase):
    """Saving and adding in a folder with a shelf."""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        root = Path(self.tmp.name)
        self.assets = root / "assets"
        (self.assets / "landmarks" / "models").mkdir(parents=True)
        (self.assets / "landmarks" / "models" / "a.glb").write_bytes(build_glb(TRIANGLE, indices=[0, 1, 2]))
        (self.assets / "data").mkdir()
        (self.assets / "data" / "airports.tsv").write_text(AIRPORTS_TSV, encoding="utf-8")
        self.ws = Workspace(self.assets)
        manifest, shelf = shelf_fixture()
        self.ws.manifest_path.write_text(manifest_text(manifest), encoding="utf-8")
        self.ws.shelf_path.write_text(shelf_text(shelf), encoding="utf-8")
        self.inbox = root / "inbox"
        self.inbox.mkdir()

    def tearDown(self):
        self.tmp.cleanup()

    def glb(self, name, height=2.0):
        path = self.inbox / name
        path.write_bytes(build_glb([(-0.5, 0.0, 0.0), (0.5, 0.0, 0.0), (0.0, height, 0.0)]))
        return path

    def test_a_save_brings_the_shelf_along(self):
        manifest = self.ws.manifest()
        manifest["destinations"]["SEA"].append(landmark(id="pike-place", name="Pike Place", position=[-0.9, 0.0, -3.0]))
        self.assertEqual([], self.ws.save_manifest(manifest))
        self.assertEqual(["space-needle", "pike-place"], self.ws.shelf()["cities"][1]["landmarks"])
        self.assertEqual(shelf_text(self.ws.shelf()), self.ws.shelf_path.read_text(encoding="utf-8"))

    def test_a_save_that_splits_a_city_writes_nothing(self):
        before = (self.ws.manifest_path.read_text(), self.ws.shelf_path.read_text())
        manifest = self.ws.manifest()
        manifest["destinations"]["CDG"].append(landmark(id="louvre", name="Louvre", position=[2.1, 0.0, -2.4]))
        errors = self.ws.save_manifest(manifest)
        self.assertEqual(["shelf.json: cities[0].airports[0]: CDG's landmarks in landmarks.json aren't the city's"], errors)
        self.assertEqual(before, (self.ws.manifest_path.read_text(), self.ws.shelf_path.read_text()))

    def test_add_to_one_airport_of_a_city_adds_to_all(self):
        report = add_landmark(self.ws, self.glb("Louvre.glb"), ["ory"], fact="The world's most-visited museum")
        self.assertEqual(["CDG", "ORY"], [item["iata"] for item in report["added"]])
        self.assertEqual({"id": "paris", "name": "Paris", "new": False, "airports": ["CDG", "ORY"]}, report["city"])
        shelf = self.ws.shelf()
        self.assertEqual(["eiffel-tower", "arc", "louvre"], shelf["cities"][0]["landmarks"])
        self.assertEqual("The world's most-visited museum", shelf["facts"]["louvre"])
        self.assertEqual([], self.ws.problems(self.ws.manifest()))

    def test_ids_are_unique_among_all_landmarks(self):
        add_landmark(self.ws, self.glb("Space Needle Copy.glb"), ["CDG"], name="Space Needle")
        self.assertEqual("space-needle-2", self.ws.manifest()["destinations"]["ORY"][-1]["id"])

    def test_a_new_city(self):
        glb = self.glb("Tower Bridge.glb")
        with self.assertRaises(AddError) as caught:
            add_landmark(self.ws, glb, ["LHR"])
        self.assertEqual(["LHR: in no city of shelf.json yet; pass --city, --place, --region to start one"], caught.exception.problems)
        report = add_landmark(self.ws, glb, ["LHR"], city="London", place="London, United Kingdom", region="europe",
                              labels={"LHR": "Heathrow"}, fact="Victorian bascule bridge over the Thames, 1894")
        self.assertEqual({"id": "london", "name": "London", "new": True, "airports": ["LHR"]}, report["city"])
        london = self.ws.shelf()["cities"][-1]
        self.assertEqual(([{"iata": "LHR", "label": "Heathrow"}], ["tower-bridge"]), (london["airports"], london["landmarks"]))

    def test_refusals(self):
        glb = self.glb("Statue.glb")
        cases = [
            (["CDG", "SEA"], "CDG, SEA: these airports are in different cities (Paris, Seattle) in shelf.json; add the landmark to one city at a time"),
            (["CDG", "LHR"], "LHR: not one of Paris's airports in shelf.json; add the landmark to the city alone, or put the airport in the city in shelf.json first"),
        ]
        for codes, problem in cases:
            with self.assertRaises(AddError) as caught:
                add_landmark(self.ws, glb, codes)
            self.assertIn(problem, caught.exception.problems)
        with self.assertRaises(AddError) as caught:
            add_landmark(self.ws, glb, ["SEA"], fact="x" * 61)
        self.assertIn("shelf.json: facts.statue: longer than 60", caught.exception.problems)
        self.assertEqual(["a.glb"], self.ws.model_names())

    def test_find_names_the_city(self):
        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            self.assertEqual(0, main(["find", "orly", "--assets", str(self.assets)]))
        self.assertIn("ORY  Paris · Paris-Orly Airport, France · 2 landmarks · in Paris", out.getvalue())
        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            code = main(["add", str(self.glb("Big Ben.glb")), "--iata", "LHR", "--city", "London", "--place", "London, United Kingdom",
                         "--region", "europe", "--label", "LHR=Heathrow", "--fact", "Home of Big Ben since 1859", "--assets", str(self.assets)])
        self.assertEqual(0, code)
        self.assertIn("Shelf: London (LHR), a new city", out.getvalue())
        self.assertIn("  fact: Home of Big Ben since 1859", out.getvalue())
        # D59: without Chinese, the report names what's left to translate, and nothing Chinese is written.
        self.assertIn("no Chinese yet (D59): pass --name-zh, --fact-zh, --city-zh, --place-zh, --label-zh LHR=", out.getvalue())
        self.assertFalse((self.assets / "landmarks" / "shelf.zh-Hans.json").exists())

    def test_chinese_goes_into_the_shelfs_chinese_with_its_englishs_hash(self):
        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            code = main(["add", str(self.glb("Big Ben.glb")), "--iata", "LHR", "--city", "London", "--place", "London, United Kingdom",
                         "--region", "europe", "--label", "LHR=Heathrow", "--fact", "Home of Big Ben since 1859",
                         "--name-zh", "大本钟", "--fact-zh", "自 1859 年起就是大本钟的家", "--city-zh", "伦敦", "--place-zh", "英国伦敦",
                         "--label-zh", "LHR=希思罗机场", "--assets", str(self.assets)])
        self.assertEqual(0, code, out.getvalue())
        self.assertIn("Chinese: 5 texts in shelf.zh-Hans.json", out.getvalue())
        data = json.loads((self.assets / "landmarks" / "shelf.zh-Hans.json").read_text(encoding="utf-8"))
        lid = next(lm["id"] for lm in json.loads((self.assets / "landmarks" / "landmarks.json").read_text())["destinations"]["LHR"])
        self.assertEqual({"zh": "大本钟", "src": source_hash("Big Ben")}, data["landmarks"][lid])
        self.assertEqual({"zh": "自 1859 年起就是大本钟的家", "src": source_hash("Home of Big Ben since 1859")}, data["facts"][lid])
        city = next(iter(data["cities"].values()))
        self.assertEqual("伦敦", city["name"]["zh"])
        self.assertEqual(source_hash("London, United Kingdom"), city["place"]["src"])
        self.assertEqual({"zh": "希思罗机场", "src": source_hash("Heathrow")}, city["labels"]["LHR"])
        self.assertEqual(("zh-Hans", 1), (data["language"], data["version"]))


def make_png(width, height):
    """A transparent RGBA PNG, as thumbs.html sends."""
    raw = b"".join(b"\0" + b"\0\0\0\0" * width for _ in range(height))
    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    return PNG_SIGNATURE + _png_chunk(b"IHDR", ihdr) + _png_chunk(b"IDAT", zlib.compress(raw)) + _png_chunk(b"IEND", b"")


class ThumbTest(unittest.TestCase):
    """The shelf's pictures (D43): the stamp, the endpoint thumbs.html sends them to, and what counts as current."""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        assets = Path(self.tmp.name)
        (assets / "landmarks" / "models").mkdir(parents=True)
        (assets / "landmarks" / "models" / "a.glb").write_bytes(build_glb(TRIANGLE, indices=[0, 1, 2]))
        (assets / "data").mkdir()
        (assets / "data" / "airports.tsv").write_text(AIRPORTS_TSV, encoding="utf-8")
        self.ws = Workspace(assets)
        self.ws.manifest_path.write_text(manifest_text({"version": 1, "destinations": {"SEA": [landmark()]}}), encoding="utf-8")
        self.server = make_server(assets, 0, quiet=True)
        self.base = f"http://127.0.0.1:{self.server.server_address[1]}"
        threading.Thread(target=self.server.serve_forever, daemon=True).start()

    def tearDown(self):
        self.server.shutdown()
        self.server.server_close()
        self.tmp.cleanup()

    def put(self, name, body):
        request = urllib.request.Request(f"{self.base}/api/thumbs/{name}", data=body, method="PUT")
        try:
            with urllib.request.urlopen(request) as response:
                return response.status, json.loads(response.read())
        except urllib.error.HTTPError as e:
            return e.code, json.loads(e.read())

    def test_the_stamp(self):
        png = make_png(4, 2)
        self.assertEqual(((4, 2), None), (png_size(png), png_stamp(png)))
        stamped = with_stamp(with_stamp(png, "old"), "abc")
        self.assertEqual("abc", png_stamp(stamped))
        self.assertEqual(1, sum(1 for kind, _ in png_chunks(stamped) if kind == "tEXt"))
        self.assertEqual("IEND", png_chunks(stamped)[-1][0])
        for broken in (b"GIF89a", png[:-6]):
            with self.assertRaises(ValueError):
                png_chunks(broken)

    def test_the_endpoint_and_staleness(self):
        self.assertEqual("missing", self.ws.thumb_state("a.glb"))
        status, body = self.put("a.png", make_png(THUMB_W, THUMB_H))
        self.assertEqual((200, "a.png"), (status, body["name"]))
        self.assertEqual("current", self.ws.thumb_state("a.glb"))
        self.assertEqual(sha256_of(self.ws.models / "a.glb"), png_stamp((self.ws.thumbs / "a.png").read_bytes()))
        cases = [
            ("a.png", make_png(4, 2), "a.png: 4 x 2, not 264 x 176"),
            ("a.png", b"GIF89a", "a.png: not a PNG"),
            ("b.png", make_png(THUMB_W, THUMB_H), "b.png: no model b.glb in landmarks/models"),
            ("a%20b.png", make_png(THUMB_W, THUMB_H), "a picture's name is its model's, ending in .png"),
        ]
        for name, body, error in cases:
            self.assertEqual((400, {"errors": [error]}), self.put(name, body), error)
        self.assertEqual([], self.ws.orphan_thumbs())
        (self.ws.thumbs / "gone.png").write_bytes(make_png(THUMB_W, THUMB_H))
        self.assertEqual(["gone.png"], self.ws.orphan_thumbs())
        # Another model under the same name: its picture is stale until drawn again.
        (self.ws.models / "a.glb").write_bytes(build_glb([(0.0, 0.0, 0.0), (1.0, 0.0, 0.0), (0.0, 3.0, 0.0)]))
        self.assertEqual("stale", self.ws.thumb_state("a.glb"))

    def test_finished_wakes_the_command(self):
        self.server.thumbs_done = threading.Event()
        request = urllib.request.Request(f"{self.base}/api/thumbs-finished", data=b'{"failed": ["x.glb"]}', method="POST")
        with urllib.request.urlopen(request) as response:
            self.assertEqual(200, response.status)
        self.assertTrue(self.server.thumbs_done.is_set())
        self.assertEqual(["x.glb"], self.server.thumbs_failed)

    def test_names(self):
        self.assertEqual("SpaceNeedle.png", thumb_for("models/SpaceNeedle.glb"))
        self.assertEqual("Arch_Copy.png", thumb_for("Arch_Copy.glb"))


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

    def test_the_shelf(self):
        """The shelf (D43) fits the manifest as it is, and a save of it changes nothing."""
        if not self.ws.shelf_path.is_file():
            self.skipTest("no committed shelf yet")
        text = self.ws.shelf_path.read_text(encoding="utf-8")
        shelf = json.loads(text)
        self.assertEqual([], validate_shelf(shelf, self.ws.manifest()))
        self.assertEqual(shelf_text(shelf), text)
        self.assertEqual(shelf, sync_shelf(shelf, self.ws.manifest()))

    def test_pictures(self):
        """Every model a landmark uses has a current picture (D43), drawn from that very model; no picture is left over."""
        if not self.ws.thumbs.is_dir():
            self.skipTest("no pictures yet")
        states = {m: self.ws.thumb_state(m) for m in self.ws.used_model_files()}
        stale = {m: state for m, state in states.items() if state != "current"}
        self.assertEqual({}, stale, "run: python3 -I tools/landmark_editor/landmark_editor.py thumbs")
        self.assertEqual([], self.ws.orphan_thumbs())

    def test_unused_models(self):
        unused = [n for n in self.ws.model_names() if f"models/{n}" not in self.ws.used_models()]
        if unused:
            print("\nUnused models: " + ", ".join(unused), file=sys.stderr)


def self_test():
    suite = unittest.defaultTestLoader.loadTestsFromModule(sys.modules[__name__])
    result = unittest.TextTestRunner(verbosity=1).run(suite)
    return 0 if result.wasSuccessful() else 1


def main(argv=None):
    argv = sys.argv[1:] if argv is None else argv
    if argv and argv[0] in ("add", "find", "thumbs"):
        return command_line(argv[0], argv[1:])
    parser = argparse.ArgumentParser(
        description="GlobeHop's local landmark editor (D37). Also: add GLB --iata CODE, find QUERY and thumbs (each takes --help)."
    )
    parser.add_argument("--assets", type=Path, default=DEFAULT_ASSETS, help="the app's assets folder")
    parser.add_argument("--port", type=int, default=DEFAULT_PORT)
    parser.add_argument("--self-test", action="store_true", help="run the tests and check the committed manifest")
    args = parser.parse_args(argv)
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
