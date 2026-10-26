#!/usr/bin/env python3
"""Builds GlobeHop's placeholder 3D models (docs/PRD.md §6.2): models/PH_plane.glb. Python 3 standard library only.

The plane is 1.0 m long along +z with its pivot at the center, nose toward +z and fin toward +y: a fuselage
cylinder (r 0.06, length 0.9) with a nose cone (0.1), wings (0.9 x 0.02 x 0.16 at z +0.05), a stabilizer
(0.32 x 0.015 x 0.08 at z -0.38) and a fin (0.015 x 0.16 x 0.10 at z -0.38, y +0.08). Its three materials are unlit
(KHR_materials_unlit, D-14): fuselage #F5F7FA, wings #C9D3DD, fin #3D8BFD. The app scales it to PLANE_LEN_M.

    python3 tools/gen_placeholder_models.py --out app/src/main/assets/models
    python3 tools/gen_placeholder_models.py --self-test --out app/src/main/assets/models
"""

import argparse
import json
import math
import os
import struct
import sys

PLANE_NAME = "PH_plane.glb"
MAX_TRIANGLES = 600
SEGMENTS = 16

GLB_MAGIC = 0x46546C67
GLB_VERSION = 2
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942
FLOAT = 5126
UNSIGNED_SHORT = 5123
ARRAY_BUFFER = 34962
ELEMENT_ARRAY_BUFFER = 34963
UNLIT = "KHR_materials_unlit"

# (name, sRGB hex): the PRD's colors, converted to linear for baseColorFactor.
MATERIALS = (("fuselage", "F5F7FA"), ("wings", "C9D3DD"), ("fin", "3D8BFD"))

# The model's extent, which the self-test checks: x, y, z minimum and maximum.
BOUNDS = ((-0.45, -0.06, -0.5), (0.45, 0.16, 0.5))


def linear(hex_color):
    """An sRGB hex color as linear RGBA, as glTF's baseColorFactor expects."""
    def channel(value):
        c = value / 255.0
        return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4

    return [round(channel(int(hex_color[i:i + 2], 16)), 6) for i in (0, 2, 4)] + [1.0]


class Part:
    """One primitive's vertices (positions and normals) and triangles, each wound counter-clockwise from outside."""

    def __init__(self):
        self.positions = []
        self.normals = []
        self.triangles = []

    def vertex(self, p, n):
        self.positions.append(p)
        self.normals.append(n)
        return len(self.positions) - 1

    def triangle(self, a, b, c, outward):
        """Adds (a, b, c), flipped if its face normal points away from [outward]."""
        pa, pb, pc = self.positions[a], self.positions[b], self.positions[c]
        u = [pb[i] - pa[i] for i in range(3)]
        v = [pc[i] - pa[i] for i in range(3)]
        n = (u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0])
        self.triangles.append((a, b, c) if sum(n[i] * outward[i] for i in range(3)) >= 0 else (a, c, b))


def box(part, center, size):
    """A box with flat normals: 24 vertices, 12 triangles."""
    half = [s / 2 for s in size]
    for axis in range(3):
        for sign in (1, -1):
            n = [0.0, 0.0, 0.0]
            n[axis] = float(sign)
            u_axis, v_axis = (axis + 1) % 3, (axis + 2) % 3
            corners = []
            for a, b in ((-1, -1), (1, -1), (1, 1), (-1, 1)):
                p = list(center)
                p[axis] += sign * half[axis]
                p[u_axis] += a * half[u_axis]
                p[v_axis] += b * half[v_axis]
                corners.append(part.vertex(tuple(p), tuple(n)))
            part.triangle(corners[0], corners[1], corners[2], n)
            part.triangle(corners[0], corners[2], corners[3], n)


def fuselage(part, radius, z_tail, z_nose_base, z_tip):
    """A cylinder along z from z_tail to z_nose_base, a cone to z_tip, and a flat tail cap."""
    ring = [(radius * math.cos(2 * math.pi * j / SEGMENTS), radius * math.sin(2 * math.pi * j / SEGMENTS)) for j in range(SEGMENTS)]
    for j in range(SEGMENTS):
        k = (j + 1) % SEGMENTS
        (x0, y0), (x1, y1) = ring[j], ring[k]
        mid = ((x0 + x1) / 2, (y0 + y1) / 2, 0.0)
        a = part.vertex((x0, y0, z_tail), (x0 / radius, y0 / radius, 0.0))
        b = part.vertex((x1, y1, z_tail), (x1 / radius, y1 / radius, 0.0))
        c = part.vertex((x1, y1, z_nose_base), (x1 / radius, y1 / radius, 0.0))
        d = part.vertex((x0, y0, z_nose_base), (x0 / radius, y0 / radius, 0.0))
        part.triangle(a, b, c, mid)
        part.triangle(a, c, d, mid)
        # The cone, whose slope tilts its normals forward.
        slope = radius / (z_tip - z_nose_base)
        norm = math.sqrt(1 + slope * slope)
        e = part.vertex((x0, y0, z_nose_base), (x0 / radius / norm, y0 / radius / norm, slope / norm))
        f = part.vertex((x1, y1, z_nose_base), (x1 / radius / norm, y1 / radius / norm, slope / norm))
        tip = part.vertex((0.0, 0.0, z_tip), (0.0, 0.0, 1.0))
        part.triangle(e, f, tip, (mid[0], mid[1], slope * radius))
        # The tail cap, facing -z.
        g = part.vertex((x0, y0, z_tail), (0.0, 0.0, -1.0))
        h = part.vertex((x1, y1, z_tail), (0.0, 0.0, -1.0))
        center = part.vertex((0.0, 0.0, z_tail), (0.0, 0.0, -1.0))
        part.triangle(g, h, center, (0.0, 0.0, -1.0))


def plane_parts():
    body, wings, fin = Part(), Part(), Part()
    fuselage(body, 0.06, -0.5, 0.4, 0.5)
    box(wings, (0.0, 0.0, 0.05), (0.9, 0.02, 0.16))
    box(wings, (0.0, 0.0, -0.38), (0.32, 0.015, 0.08))
    box(fin, (0.0, 0.08, -0.38), (0.015, 0.16, 0.10))
    return [body, wings, fin]


def glb(parts):
    """A glTF 2.0 binary: one node and mesh with one primitive per part and material."""
    blob = bytearray()
    views, accessors, primitives = [], [], []

    def add_view(data, target):
        while len(blob) % 4:
            blob.append(0)
        views.append({"buffer": 0, "byteOffset": len(blob), "byteLength": len(data), "target": target})
        blob.extend(data)
        return len(views) - 1

    for material, part in enumerate(parts):
        positions = b"".join(struct.pack("<3f", *p) for p in part.positions)
        normals = b"".join(struct.pack("<3f", *n) for n in part.normals)
        indices = b"".join(struct.pack("<3H", *t) for t in part.triangles)
        lo = [min(p[i] for p in part.positions) for i in range(3)]
        hi = [max(p[i] for p in part.positions) for i in range(3)]
        count = len(part.positions)
        accessors.append({"bufferView": add_view(positions, ARRAY_BUFFER), "componentType": FLOAT, "count": count, "type": "VEC3", "min": lo, "max": hi})
        accessors.append({"bufferView": add_view(normals, ARRAY_BUFFER), "componentType": FLOAT, "count": count, "type": "VEC3"})
        accessors.append({"bufferView": add_view(indices, ELEMENT_ARRAY_BUFFER), "componentType": UNSIGNED_SHORT, "count": 3 * len(part.triangles), "type": "SCALAR"})
        base = len(accessors) - 3
        primitives.append({"attributes": {"POSITION": base, "NORMAL": base + 1}, "indices": base + 2, "material": material})
    while len(blob) % 4:
        blob.append(0)

    document = {
        "asset": {"version": "2.0", "generator": "GlobeHop tools/gen_placeholder_models.py"},
        "extensionsUsed": [UNLIT],
        "scene": 0,
        "scenes": [{"nodes": [0]}],
        "nodes": [{"name": "PH_plane", "mesh": 0}],
        "meshes": [{"name": "PH_plane", "primitives": primitives}],
        "materials": [
            {
                "name": name,
                "pbrMetallicRoughness": {"baseColorFactor": linear(color), "metallicFactor": 0.0, "roughnessFactor": 1.0},
                "extensions": {UNLIT: {}},
            }
            for name, color in MATERIALS
        ],
        "buffers": [{"byteLength": len(blob)}],
        "bufferViews": views,
        "accessors": accessors,
    }
    text = json.dumps(document, separators=(",", ":")).encode("utf-8")
    text += b" " * ((4 - len(text) % 4) % 4)
    total = 12 + 8 + len(text) + 8 + len(blob)
    return (
        struct.pack("<III", GLB_MAGIC, GLB_VERSION, total)
        + struct.pack("<II", len(text), CHUNK_JSON)
        + text
        + struct.pack("<II", len(blob), CHUNK_BIN)
        + bytes(blob)
    )


def write(out_dir):
    os.makedirs(out_dir, exist_ok=True)
    data = glb(plane_parts())
    path = os.path.join(out_dir, PLANE_NAME)
    with open(path, "wb") as f:
        f.write(data)
    print("wrote %s (%d bytes)" % (path, len(data)))


def self_test(out_dir):
    """Reads PH_plane.glb back and checks its container, materials, triangles and extent (§6.2)."""
    failures = []
    with open(os.path.join(out_dir, PLANE_NAME), "rb") as f:
        data = f.read()
    magic, version, total = struct.unpack_from("<III", data, 0)
    if magic != GLB_MAGIC or version != GLB_VERSION or total != len(data):
        return ["header: magic %#x, version %d, length %d of %d" % (magic, version, total, len(data))]
    json_length, json_type = struct.unpack_from("<II", data, 12)
    if json_type != CHUNK_JSON or json_length % 4:
        return ["JSON chunk: type %#x, length %d" % (json_type, json_length)]
    document = json.loads(data[20:20 + json_length])
    bin_offset = 20 + json_length
    bin_length, bin_type = struct.unpack_from("<II", data, bin_offset)
    if bin_type != CHUNK_BIN or bin_length % 4 or bin_offset + 8 + bin_length != len(data):
        failures.append("BIN chunk: type %#x, length %d" % (bin_type, bin_length))
    if document["buffers"][0]["byteLength"] > bin_length:
        failures.append("the buffer is longer than the BIN chunk")
    for view in document["bufferViews"]:
        if view["byteOffset"] + view["byteLength"] > bin_length or view["byteOffset"] % 4:
            failures.append("buffer view out of range or unaligned: %s" % view)
    if UNLIT not in document.get("extensionsUsed", []):
        failures.append("extensionsUsed lacks " + UNLIT)
    for material in document["materials"]:
        if UNLIT not in material.get("extensions", {}):
            failures.append("material %s isn't unlit" % material.get("name"))

    accessors = document["accessors"]
    triangles = 0
    lo, hi = [math.inf] * 3, [-math.inf] * 3
    for primitive in document["meshes"][0]["primitives"]:
        triangles += accessors[primitive["indices"]]["count"] // 3
        position = accessors[primitive["attributes"]["POSITION"]]
        lo = [min(lo[i], position["min"][i]) for i in range(3)]
        hi = [max(hi[i], position["max"][i]) for i in range(3)]
    if triangles > MAX_TRIANGLES:
        failures.append("%d triangles, over %d" % (triangles, MAX_TRIANGLES))
    expected_lo, expected_hi = BOUNDS
    if any(abs(lo[i] - expected_lo[i]) > 1e-6 or abs(hi[i] - expected_hi[i]) > 1e-6 for i in range(3)):
        failures.append("extent %s .. %s, expected %s .. %s" % (lo, hi, expected_lo, expected_hi))
    print("self-test: %d bytes, %d triangles, %d materials, extent %s .. %s" % (len(data), triangles, len(document["materials"]), lo, hi))
    return failures


def main():
    parser = argparse.ArgumentParser(description="Build GlobeHop's placeholder 3D models.")
    parser.add_argument("--out", default=os.path.join("app", "src", "main", "assets", "models"))
    parser.add_argument("--self-test", action="store_true", help="only check the models in --out")
    args = parser.parse_args()

    if not args.self_test:
        write(args.out)
    failures = self_test(args.out)
    for failure in failures:
        print("FAIL " + failure)
    if failures:
        sys.exit(1)
    print("self-test OK")


if __name__ == "__main__":
    main()
