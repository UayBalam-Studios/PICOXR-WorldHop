"""Build Chupi's model, app/src/main/assets/models/chupi.glb, from the detailed hummingbird (D50, C2).

Build (Blender 5.2, headless):
  blender -b --factory-startup --python tools/companion_model/build_chupi.py -- \
      --src tools/input/chupi/hummingbird_detailed.glb --out app/src/main/assets/models/chupi.glb

Render a sheet of every clip's key poses from a built file (Blender):
  blender -b --factory-startup --python tools/companion_model/build_chupi.py -- \
      --render app/src/main/assets/models/chupi.glb --renders <dir>

Check a built file (plain Python, standard library only):
  python -I tools/companion_model/build_chupi.py --self-test [--glb app/src/main/assets/models/chupi.glb] [--src <source.glb>]

What the build does, in order:
  1. imports the source GLB and drops its stray Icosphere;
  2. moves the bird so its body's center (PIVOT) is the origin, so the app turns and banks it about its middle;
  3. shrinks the textures (TEXTURES: area averages in linear light; normals renormalized);
  4. authors the clips in CLIPS on the 11 bones, a key every frame at 60 fps;
  5. exports a GLB, turns the exporter's constant STEP channels into LINEAR (the SDK refuses STEP), records the
     build in asset.extras, and runs the self-test on it.

The bird: 1 unit wingspan (the app sizes it), +y up, faces +z, wings along x (the airliner's convention).
Clip rules (the self-test checks them):
  - every clip keys all 11 bones' rotations and the root's translation, LINEAR, on the 60 fps grid;
  - a loop ends where it starts; a one-shot starts and ends on its START/END clip's first frame, so cross-fades are
    seamless;
  - no bone turns more than MAX_TURN_DEG from rest: whole-body flips and spins are the entity's own transform (C3),
    because a blend between q and -q could fold through zero.
"""
import json
import math
import os
import struct
import sys

try:
    import bpy  # noqa: F401  (present only inside Blender)
except ImportError:
    bpy = None

# ---------------------------------------------------------------- the contract
FPS = 60
WING_HZ = 10          # hover beat; a 60 fps clip shows 6 keys a beat
DART_HZ = 12
MAX_TURN_DEG = 120.0
MAX_TRIANGLES = 30000
MAX_BYTES = 4_000_000
TEXTURES = {"basecolor": 1024, "normal": 1024, "_rm": 512, "sheen": 512}
# The glTF extensions the SDK reads (knowledge base 6.1, spatial-sdk_resource-management_model.md) that a material may
# carry; the build drops any other material extension the exporter writes.
SUPPORTED_EXTENSIONS = ("KHR_materials_sheen", "KHR_materials_clearcoat", "KHR_materials_ior",
                        "KHR_materials_emissive_strength", "KHR_texture_transform")

# The model's bones by role (Tripo's rig). Left is the bird's left (+x in Blender, facing -y).
ROOT, BODY, NECK, BEAK, CREST = "tripo::Root", "tripo::Spine_0", "bone_2", "bone_3", "tripo::Head_0"
WING_L, WING_L_OUT, WING_R, WING_R_OUT = "bone_5", "bone_6", "tripo::Spine_1", "bone_8"
TAIL, TAIL_TIP = "bone_9", "tripo::Tail_0"
BONES = [ROOT, BODY, NECK, BEAK, CREST, WING_L, WING_L_OUT, WING_R, WING_R_OUT, TAIL, TAIL_TIP]

# The body's center in Blender's frame (the Spine_0 joint), which becomes the origin.
PIVOT = (0.0098, 0.0332, 0.3293)

# name: (seconds, loop, start clip, end clip). A one-shot starts on START's first frame and ends on END's.
CLIPS = {
    "hover":      (1.0, True,  "hover", "hover"),
    "dart":       (0.5, True,  "dart", "dart"),
    "talk":       (1.0, True,  "hover", "hover"),
    "listen":     (2.0, True,  "listen", "listen"),
    "think":      (2.0, True,  "think", "think"),
    "point":      (1.0, True,  "point", "point"),
    "perch_idle": (4.0, True,  "perch_idle", "perch_idle"),
    "nap":        (4.0, True,  "nap", "nap"),
    "greet":      (1.0, False, "hover", "hover"),
    "happy":      (1.0, False, "hover", "hover"),
    "excited":    (1.2, False, "hover", "hover"),
    "surprise":   (0.6, False, "hover", "hover"),
    "nod":        (0.6, False, "hover", "hover"),
    "shake":      (0.7, False, "hover", "hover"),
    "droop":      (1.6, False, "hover", "hover"),
    "perch_land": (0.8, False, "hover", "perch_idle"),
    "take_off":   (0.6, False, "perch_idle", "hover"),
    "preen":      (2.4, False, "perch_idle", "perch_idle"),
}


# ---------------------------------------------------------------- poses (pure math, no Blender)
def sn(t, hz, ph=0.0):
    return math.sin(2 * math.pi * (hz * t + ph))


def cs(t, hz, ph=0.0):
    return math.cos(2 * math.pi * (hz * t + ph))


def smooth(x):
    x = min(1.0, max(0.0, x))
    return x * x * (3 - 2 * x)


def ramp(t, t0, t1):
    return smooth((t - t0) / (t1 - t0))


def bump(t, t0, t1, t2):
    """0 before t0, up to 1 at t1, back to 0 at t2."""
    return ramp(t, t0, t1) if t < t1 else 1.0 - ramp(t, t1, t2)


def window(t, a, b, c, d):
    """Up from a to b, held, down from c to d."""
    return ramp(t, a, b) * (1.0 - ramp(t, c, d))


def keyed(t, pts, period=None):
    """Smooth (smoothstep) curve through (time, value) points; with a period, t wraps."""
    if period:
        t = t % period
    if t <= pts[0][0]:
        return pts[0][1]
    for (t0, v0), (t1, v1) in zip(pts, pts[1:]):
        if t <= t1:
            return v0 + (v1 - v0) * smooth((t - t0) / (t1 - t0))
    return pts[-1][1]


def beat(t, hz=WING_HZ, amp=1.0, sweep=52.0, elev=10.0, twist=34.0):
    """Hummingbird hover: the wings sweep fore and aft in a figure eight, twisting at each turn; the outer half lags."""
    ph = 2 * math.pi * hz * t
    s = amp * sweep * math.sin(ph)
    e = amp * elev * math.sin(2 * ph)
    tw = -amp * twist * math.cos(ph)
    return {"w_sweep": s, "w_elev": e, "w_twist": tw, "w_out_sweep": 0.35 * amp * sweep * math.sin(ph - 0.7),
            "w_out_elev": 0.3 * e, "w_out_twist": 0.5 * tw}


FOLD = {"w_sweep": 76.0, "w_elev": -42.0, "w_twist": 12.0, "w_out_sweep": 20.0, "w_out_elev": -12.0, "w_out_twist": 6.0}
PERCH = {"body_pitch": -4.0, "tail": -6.0}


def mix(a, b, w):
    keys = set(a) | set(b)
    return {k: a.get(k, 0.0) * (1 - w) + b.get(k, 0.0) * w for k in keys}


def add(*poses):
    out = {}
    for p in poses:
        for k, v in p.items():
            out[k] = out.get(k, 0.0) + v
    return out


def scaled(p, s):
    return {k: v * s for k, v in p.items()}


def hover_life(t):
    """The slow life on top of a hover: zero at t = 0 and every whole second."""
    return {"body_pitch": 1.5 * sn(t, 1), "tail": 4.0 * sn(t, 1), "tail_tip": 3.0 * sn(t, 2),
            "neck_pitch": -1.5 * sn(t, 1), "neck_yaw": 1.0 * sn(t, 2)}


def perch_life(t):
    return {"body_pitch": 1.0 * sn(t, 0.5), "tail": 2.0 * sn(t, 0.5)}


def clip_pose(name, t):
    """The pose of clip `name` at t seconds: a dict of angles (degrees) and offsets (model units).

    Keys: body_pitch (+ nose down), body_yaw (+ left), body_roll (+ left side down), lift (+ up), fwd (+ ahead),
    neck_pitch/yaw/roll (the same senses), beak (+ dips), tail and tail_tip (+ up), the wings' w_sweep (+ tips back),
    w_elev (+ tips up), w_twist (+ leading edge up) and their outer halves' w_out_*, and wl_elev (left wing only).
    """
    T = CLIPS[name][0]
    if name == "hover":
        return add(beat(t), hover_life(t))
    if name == "dart":
        return add(beat(t, hz=DART_HZ, amp=1.15), {"body_pitch": 38.0 + 1.5 * sn(t, 2), "neck_pitch": -24.0,
                                                   "tail": 18.0 + 2.0 * sn(t, 2), "tail_tip": 6.0})
    if name == "talk":
        return add(beat(t), hover_life(t), {"neck_pitch": 4.0 * sn(t, 4), "beak": 7.0 * (0.5 - 0.5 * cs(t, 5)),
                                            "neck_yaw": 5.0 * sn(t, 1), "neck_roll": 4.0 * sn(t, 2)})
    if name == "listen":
        return add(beat(t), hover_life(t), {"neck_roll": 16.0 + 2.0 * sn(t, 0.5), "neck_pitch": -4.0 + 1.5 * sn(t, 1),
                                            "neck_yaw": 6.0 * sn(t, 0.5)})
    if name == "think":
        yaw = keyed(t, [(0.0, 18.0), (0.7, 18.0), (1.0, -18.0), (1.7, -18.0), (2.0, 18.0)], period=2.0)
        return add(beat(t), hover_life(t), {"neck_pitch": -12.0 + 1.0 * sn(t, 1), "neck_yaw": yaw,
                                            "beak": 2.0 * (0.5 - 0.5 * cs(t, 1))})
    if name == "point":
        return add(beat(t), {"body_pitch": 16.0 + 2.0 * sn(t, 2), "neck_pitch": 8.0 + 3.0 * sn(t, 2),
                             "tail": 10.0, "tail_tip": 4.0})
    if name == "perch_idle":
        yaw = keyed(t, [(0.0, 0.0), (0.6, 0.0), (0.9, 28.0), (1.8, 28.0), (2.1, -22.0), (3.0, -22.0), (3.3, 0.0),
                        (4.0, 0.0)])
        pitch = keyed(t, [(0.0, 0.0), (0.9, 0.0), (1.1, -6.0), (1.8, -6.0), (2.1, 4.0), (3.0, 4.0), (3.3, 0.0),
                          (4.0, 0.0)])
        return add(FOLD, PERCH, perch_life(t), {"neck_yaw": yaw, "neck_pitch": pitch})
    if name == "nap":
        return add(FOLD, PERCH, {"neck_pitch": 32.0 + 1.5 * sn(t, 0.25), "neck_yaw": 22.0, "neck_roll": 10.0,
                                 "body_pitch": 2.0 + 1.5 * sn(t, 0.25), "tail": -4.0})
    if name == "greet":
        return add(beat(t, amp=1.0 + 0.15 * bump(t, 0.0, 0.3, 0.8)),
                   {"body_pitch": 22.0 * bump(t, 0.05, 0.35, 0.75), "neck_pitch": 12.0 * bump(t, 0.1, 0.35, 0.7),
                    "neck_roll": 12.0 * bump(t, 0.55, 0.78, 1.0), "tail": 10.0 * bump(t, 0.05, 0.35, 0.75)})
    if name == "happy":
        up = bump(t, 0.0, 0.35, 0.85)
        return add(beat(t, amp=1.0 + 0.2 * up), {"lift": 0.12 * up, "body_pitch": -22.0 * up, "neck_pitch": -14.0 * up,
                                                  "neck_roll": 14.0 * bump(t, 0.3, 0.55, 0.95), "tail": 14.0 * up})
    if name == "excited":
        w = window(t, 0.0, 0.15, 0.9, 1.2)
        return add(beat(t, amp=1.0 + 0.3 * w), {"body_roll": 16.0 * sn(t, 5) * w, "lift": 0.08 * abs(sn(t, 2.5)) * w,
                                                "tail": 16.0 * (0.5 - 0.5 * cs(t, 5)) * w, "neck_pitch": -8.0 * w})
    if name == "surprise":
        up = bump(t, 0.0, 0.1, 0.6)
        return add(beat(t, amp=1.0 + 0.4 * window(t, 0.0, 0.05, 0.3, 0.6)),
                   {"body_pitch": -18.0 * up, "lift": 0.06 * up, "neck_pitch": -22.0 * bump(t, 0.0, 0.08, 0.55),
                    "tail": 18.0 * up})
    if name == "nod":
        return add(beat(t), {"neck_pitch": 16.0 * (bump(t, 0.0, 0.12, 0.27) + bump(t, 0.3, 0.42, 0.57))})
    if name == "shake":
        return add(beat(t), {"neck_yaw": 20.0 * sn(t, 3.5) * window(t, 0.0, 0.08, 0.55, 0.7)})
    if name == "droop":
        w = window(t, 0.0, 0.35, 1.15, 1.6)
        return add(beat(t, amp=1.0 - 0.35 * w), {"body_pitch": 12.0 * w, "lift": -0.05 * w, "neck_pitch": 30.0 * w,
                                                  "neck_yaw": 6.0 * w * sn(t, 0.6), "tail": -12.0 * w,
                                                  "w_elev": -8.0 * w})
    if name == "perch_land":
        w = ramp(t, 0.3, 0.75)
        return add(mix(beat(t, amp=1.0 + 0.2 * bump(t, 0.0, 0.2, 0.5)), FOLD, w), scaled(PERCH, w),
                   {"body_pitch": 6.0 * bump(t, 0.45, 0.62, 0.8), "lift": -0.03 * bump(t, 0.55, 0.68, 0.8)})
    if name == "take_off":
        w = 1.0 - ramp(t, 0.05, 0.4)
        return add(mix(beat(t), FOLD, w), scaled(PERCH, w),
                   {"lift": -0.03 * bump(t, 0.0, 0.08, 0.16) + 0.05 * bump(t, 0.16, 0.35, 0.6),
                    "body_pitch": 10.0 * bump(t, 0.1, 0.25, 0.5)})
    if name == "preen":
        w = window(t, 0.1, 0.5, 1.9, 2.3)
        pecks = 7.0 * sn(t, 3) * window(t, 0.6, 0.7, 1.7, 1.8)
        return add(FOLD, PERCH, {"neck_yaw": 62.0 * w, "neck_pitch": 24.0 * w + pecks, "neck_roll": 10.0 * w,
                                 "wl_elev": 12.0 * w})
    raise KeyError(name)


# ---------------------------------------------------------------- GLB reading and writing (standard library)
GLB_MAGIC, JSON_CHUNK, BIN_CHUNK = 0x46546C67, 0x4E4F534A, 0x004E4942
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}


def read_glb(path):
    data = open(path, "rb").read()
    magic, ver, total = struct.unpack_from("<III", data, 0)
    if magic != GLB_MAGIC or ver != 2:
        raise ValueError("not a glTF 2.0 GLB")
    off, js, binc = 12, None, b""
    while off < len(data):
        n, t = struct.unpack_from("<II", data, off)
        body = data[off + 8: off + 8 + n]
        if t == JSON_CHUNK:
            js = json.loads(body)
        elif t == BIN_CHUNK:
            binc = body
        off += 8 + n
    return js, binc


def write_glb(path, js, binc):
    jb = json.dumps(js, separators=(",", ":")).encode()
    jb += b" " * ((4 - len(jb) % 4) % 4)
    binc = binc + b"\0" * ((4 - len(binc) % 4) % 4)
    total = 12 + 8 + len(jb) + 8 + len(binc)
    with open(path, "wb") as f:
        f.write(struct.pack("<III", GLB_MAGIC, 2, total))
        f.write(struct.pack("<II", len(jb), JSON_CHUNK))
        f.write(jb)
        f.write(struct.pack("<II", len(binc), BIN_CHUNK))
        f.write(binc)


def accessor(js, binc, i):
    acc = js["accessors"][i]
    if acc["componentType"] != 5126:
        raise ValueError("accessor %d isn't float" % i)
    bv = js["bufferViews"][acc["bufferView"]]
    k = NCOMP[acc["type"]]
    stride = bv.get("byteStride", 4 * k)
    start = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    return [struct.unpack_from("<%df" % k, binc, start + j * stride) for j in range(acc["count"])]


def fix_step(js, binc):
    """Constant STEP samplers become LINEAR (same motion); a STEP sampler whose values change is an error."""
    fixed, bad = 0, 0
    for a in js.get("animations", []):
        for s in a["samplers"]:
            if s.get("interpolation") != "STEP":
                continue
            keys = accessor(js, binc, s["output"])
            if all(max(abs(x - y) for x, y in zip(k, keys[0])) < 1e-6 for k in keys):
                s["interpolation"] = "LINEAR"
                fixed += 1
            else:
                bad += 1
    if bad:
        raise SystemExit("REFUSED: %d STEP samplers change value; LINEAR would change the motion" % bad)
    return fixed


def sha256(path):
    import hashlib
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def jpeg_size(blob):
    """(width, height) from a JPEG's SOF marker."""
    i = 2
    while i < len(blob):
        if blob[i] != 0xFF:
            i += 1
            continue
        marker = blob[i + 1]
        if marker in (0xD8, 0x01) or 0xD0 <= marker <= 0xD7:
            i += 2
            continue
        seg = struct.unpack(">H", blob[i + 2:i + 4])[0]
        if marker in (0xC0, 0xC1, 0xC2):
            h, w = struct.unpack(">HH", blob[i + 5:i + 9])
            return w, h
        i += 2 + seg
    return None


def png_size(blob):
    return struct.unpack(">II", blob[16:24]) if blob[:8] == b"\x89PNG\r\n\x1a\n" else None


# ---------------------------------------------------------------- the self-test
# 4x4 matrices as lists of 4 columns (glTF's column-major order).
def node_matrix(n):
    if "matrix" in n:
        m = n["matrix"]
        return [list(m[c * 4:(c + 1) * 4]) for c in range(4)]
    x, y, z, w = n.get("rotation", (0, 0, 0, 1))
    sx, sy, sz = n.get("scale", (1, 1, 1))
    tx, ty, tz = n.get("translation", (0, 0, 0))
    return [[(1 - 2 * (y * y + z * z)) * sx, 2 * (x * y + z * w) * sx, 2 * (x * z - y * w) * sx, 0],
            [2 * (x * y - z * w) * sy, (1 - 2 * (x * x + z * z)) * sy, 2 * (y * z + x * w) * sy, 0],
            [2 * (x * z + y * w) * sz, 2 * (y * z - x * w) * sz, (1 - 2 * (x * x + y * y)) * sz, 0],
            [tx, ty, tz, 1]]


def mat_mul(a, b):
    return [[sum(a[k][r] * b[c][k] for k in range(4)) for r in range(4)] for c in range(4)]


def mat_point(m, p):
    return [m[0][r] * p[0] + m[1][r] * p[1] + m[2][r] * p[2] + m[3][r] for r in range(3)]


def quat_angle_deg(a, b):
    d = abs(sum(x * y for x, y in zip(a, b)))
    return math.degrees(2 * math.acos(min(1.0, d)))


def self_test(glb, src=None, quiet=False):
    problems = []

    def check(ok, msg):
        if not ok:
            problems.append(msg)

    size = os.path.getsize(glb)
    js, binc = read_glb(glb)
    check(size <= MAX_BYTES, "file is %d bytes, over %d" % (size, MAX_BYTES))
    nodes = js["nodes"]
    names = [n.get("name", "") for n in nodes]

    # one skinned mesh, the 11 bones, nothing else drawn
    check(len(js.get("meshes", [])) == 1, "expected 1 mesh, found %d" % len(js.get("meshes", [])))
    check(len(js.get("skins", [])) == 1, "expected 1 skin")
    joints = [names[j] for j in js["skins"][0]["joints"]] if js.get("skins") else []
    check(sorted(joints) == sorted(BONES), "joints %s aren't the 11 bones" % joints)
    tris = 0
    bounds = None
    for m in js.get("meshes", []):
        for p in m["primitives"]:
            if p.get("mode", 4) != 4:
                problems.append("a primitive isn't triangles")
            idx = p.get("indices")
            tris += (js["accessors"][idx]["count"] if idx is not None else js["accessors"][p["attributes"]["POSITION"]]["count"]) // 3
            pa = js["accessors"][p["attributes"]["POSITION"]]
            bounds = (pa["min"], pa["max"])
            for a in ("JOINTS_0", "WEIGHTS_0", "NORMAL", "TEXCOORD_0"):
                check(a in p["attributes"], "the mesh has no %s" % a)
    check(0 < tris <= MAX_TRIANGLES, "%d triangles (at most %d)" % (tris, MAX_TRIANGLES))

    # the origin is the body's center: the bind-pose box straddles it. A skinned mesh ignores its node's transform;
    # its rest pose is a joint's world matrix times that joint's inverse bind matrix (the same for every joint).
    parent = {c: i for i, n in enumerate(nodes) for c in n.get("children", [])}

    def world(i):
        m = node_matrix(nodes[i])
        while i in parent:
            i = parent[i]
            m = mat_mul(node_matrix(nodes[i]), m)
        return m

    if bounds and js.get("skins"):
        skin = js["skins"][0]
        ibm = accessor(js, binc, skin["inverseBindMatrices"])
        binds = [mat_mul(world(j), [list(ibm[k][c * 4:(c + 1) * 4]) for c in range(4)])
                 for k, j in enumerate(skin["joints"])]
        spread = max(abs(a - b) for m in binds for ca, cb in zip(m, binds[0]) for a, b in zip(ca, cb))
        check(spread < 1e-3, "the joints' bind poses disagree by %.4f" % spread)
        pts = [mat_point(binds[0], [(bounds[0], bounds[1])[(k >> a) & 1][a] for a in range(3)]) for k in range(8)]
        lo = [min(p[a] for p in pts) for a in range(3)]
        hi = [max(p[a] for p in pts) for a in range(3)]
        check(abs(lo[0] + hi[0]) < 0.04, "not centered across the wings: x %.3f..%.3f" % (lo[0], hi[0]))
        check(lo[1] < -0.1 and hi[1] > 0.1, "the origin isn't inside the body's height: y %.3f..%.3f" % (lo[1], hi[1]))
        check(lo[2] < -0.1 and hi[2] > 0.1, "the origin isn't inside the body's length: z %.3f..%.3f" % (lo[2], hi[2]))
        check(0.9 < hi[0] - lo[0] < 1.1, "wingspan %.3f units, expected 1" % (hi[0] - lo[0]))

    # the material keeps its sheen, and the textures are their sizes
    used = js.get("extensionsUsed", [])
    check("KHR_materials_sheen" in used, "KHR_materials_sheen is gone")
    mats = js.get("materials", [])
    check(len(mats) == 1, "expected 1 material")
    if mats:
        m = mats[0]
        sheen = m.get("extensions", {}).get("KHR_materials_sheen", {})
        check("sheenColorTexture" in sheen, "the sheen has no texture")
        pbr = m.get("pbrMetallicRoughness", {})
        roles = {"basecolor": pbr.get("baseColorTexture"), "_rm": pbr.get("metallicRoughnessTexture"),
                 "normal": m.get("normalTexture"), "sheen": sheen.get("sheenColorTexture")}
        for role, ref in roles.items():
            if ref is None:
                problems.append("no %s texture" % role)
                continue
            img = js["images"][js["textures"][ref["index"]]["source"]]
            bv = js["bufferViews"][img["bufferView"]]
            blob = binc[bv.get("byteOffset", 0): bv.get("byteOffset", 0) + bv["byteLength"]]
            wh = jpeg_size(blob) if img.get("mimeType") == "image/jpeg" else png_size(blob)
            check(wh == (TEXTURES[role], TEXTURES[role]), "%s texture is %s, expected %d px" % (role, wh, TEXTURES[role]))
    for ext in used:
        check(ext in SUPPORTED_EXTENSIONS, "extension %s isn't in the SDK's list" % ext)
    check(not js.get("extensionsRequired"), "extensionsRequired: %s" % js.get("extensionsRequired"))

    # the clips
    anims = {a.get("name"): a for a in js.get("animations", [])}
    check(sorted(anims) == sorted(CLIPS), "clips %s, expected %s" % (sorted(anims), sorted(CLIPS)))
    first, last = {}, {}
    for name, a in anims.items():
        if name not in CLIPS:
            continue
        seconds = CLIPS[name][0]
        targets = {}
        for ch in a["channels"]:
            s = a["samplers"][ch["sampler"]]
            node, path = names[ch["target"]["node"]], ch["target"]["path"]
            targets[(node, path)] = s
            check(s.get("interpolation", "LINEAR") == "LINEAR", "%s %s %s isn't LINEAR" % (name, node, path))
            times = [t[0] for t in accessor(js, binc, s["input"])]
            check(abs(times[0]) < 1e-4, "%s %s %s starts at %.4f s" % (name, node, path, times[0]))
            check(abs(times[-1] - seconds) < 0.5 / FPS, "%s lasts %.3f s, expected %.3f" % (name, times[-1], seconds))
            off_grid = [t for t in times if abs(t * FPS - round(t * FPS)) > 1e-2]
            check(not off_grid, "%s %s %s has keys off the 60 fps grid" % (name, node, path))
            vals = accessor(js, binc, s["output"])
            check(all(all(math.isfinite(x) for x in v) for v in vals), "%s %s %s has NaN" % (name, node, path))
            if path == "rotation":
                check(all(abs(math.sqrt(sum(x * x for x in v)) - 1) < 1e-3 for v in vals),
                      "%s %s has non-unit quaternions" % (name, node))
            first[(name, node, path)] = vals[0]
            last[(name, node, path)] = vals[-1]
        for bone in BONES:
            check((bone, "rotation") in targets, "%s doesn't key %s's rotation" % (name, bone))
        check((ROOT, "translation") in targets, "%s doesn't key the root's translation" % name)

    def same_pose(c1, end1, c2, label):
        for bone in BONES:
            a = (last if end1 else first).get((c1, bone, "rotation"))
            b = first.get((c2, bone, "rotation"))
            if a is None or b is None:
                continue
            d = quat_angle_deg(a, b)
            check(d < 2.0, "%s: %s differs by %.1f deg" % (label, bone, d))
        a = (last if end1 else first).get((c1, ROOT, "translation"))
        b = first.get((c2, ROOT, "translation"))
        if a and b:
            d = math.sqrt(sum((x - y) ** 2 for x, y in zip(a, b)))
            check(d < 0.004, "%s: the root moves %.4f units" % (label, d))

    for name, (seconds, loop, start, end) in CLIPS.items():
        if name not in anims:
            continue
        if loop:
            same_pose(name, True, name, "%s doesn't loop" % name)
        else:
            same_pose(start, False, name, "%s doesn't start on %s" % (name, start))
            same_pose(name, True, end, "%s doesn't end on %s" % (name, end))

    # how far any bone turns from rest, in any clip
    rest_rot = {names[i]: tuple(nodes[i].get("rotation", (0, 0, 0, 1))) for i in range(len(nodes))}
    worst = (0.0, "")
    for name, a in anims.items():
        for ch in a["channels"]:
            if ch["target"]["path"] != "rotation":
                continue
            node = names[ch["target"]["node"]]
            for v in accessor(js, binc, a["samplers"][ch["sampler"]]["output"]):
                d = quat_angle_deg(v, rest_rot[node])
                if d > worst[0]:
                    worst = (d, "%s %s" % (name, node))
    check(worst[0] <= MAX_TURN_DEG, "%s turns %.0f deg from rest (at most %.0f)" % (worst[1], worst[0], MAX_TURN_DEG))

    extras = js.get("asset", {}).get("extras", {}).get("globehop", {})
    check(extras.get("builder") == "tools/companion_model/build_chupi.py", "asset.extras.globehop.builder missing")
    if src:
        check(extras.get("source_sha256") == sha256(src), "built from another source than %s" % src)

    if not quiet:
        print("chupi.glb: %d bytes, %d triangles, %d joints, %d clips, %s" % (
            size, tris, len(joints), len(anims), ", ".join(
                "%s %.1fs%s" % (n, CLIPS[n][0], " loop" if CLIPS[n][1] else "") for n in CLIPS if n in anims)))
        print("largest turn from rest: %.0f deg (%s)" % worst)
        print("self-test:", "ok" if not problems else "%d problem(s)" % len(problems))
        for p in problems:
            print("  -", p)
    return problems


# ---------------------------------------------------------------- the build (Blender)
def build(src, out):
    import numpy as np
    from mathutils import Quaternion, Vector

    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=src)
    scene = bpy.context.scene
    scene.render.fps = FPS
    for o in list(bpy.data.objects):
        if o.type == 'MESH' and o.name.startswith("Icosphere"):
            bpy.data.objects.remove(o, do_unlink=True)
    arm = next(o for o in bpy.data.objects if o.type == 'ARMATURE')
    missing = [b for b in BONES if b not in arm.data.bones]
    if missing or len(arm.data.bones) != len(BONES):
        raise SystemExit("the source's bones differ: missing %s, found %s" % (missing, [b.name for b in arm.data.bones]))

    # Poses are written in the world's axes (the bird faces -y, +x is its left, +z up), but the importer may turn the
    # armature (it turned node_0 -90 deg about z), so rotations and points go through the armature's world matrix.
    bpy.context.view_layer.update()
    to_world = arm.matrix_world.copy()
    arm_rot = to_world.to_3x3().to_quaternion()
    pivot_arm = to_world.inverted() @ Vector(PIVOT)

    # 1. the body's center becomes the origin
    top = arm
    while top.parent:
        top = top.parent
    top.location = Vector(top.location) - Vector(PIVOT)

    # 2. textures
    def srgb_to_lin(c):
        return np.where(c <= 0.04045, c / 12.92, ((c + 0.055) / 1.055) ** 2.4)

    def lin_to_srgb(c):
        return np.where(c <= 0.0031308, c * 12.92, 1.055 * np.power(np.maximum(c, 0), 1 / 2.4) - 0.055)

    done = set()
    for img in list(bpy.data.images):
        role = next((r for r in TEXTURES if r in img.name), None)
        if role is None or img.size[0] == 0:
            continue
        w, h = img.size
        size = TEXTURES[role]
        if w != h or w % size:
            raise SystemExit("%s is %dx%d; expected a square multiple of %d" % (img.name, w, h, size))
        a = np.empty(w * h * 4, np.float32)
        img.pixels.foreach_get(a)
        a = a.reshape(h, w, 4)
        if role in ("basecolor", "sheen"):
            a[..., :3] = srgb_to_lin(a[..., :3])
        f = w // size
        a = a.reshape(size, f, size, f, 4).mean(axis=(1, 3))
        if role == "normal":
            n = a[..., :3] * 2 - 1
            n /= np.maximum(np.linalg.norm(n, axis=2, keepdims=True), 1e-6)
            a[..., :3] = n * 0.5 + 0.5
        if role in ("basecolor", "sheen"):
            a[..., :3] = lin_to_srgb(a[..., :3])
        img.scale(size, size)
        img.pixels.foreach_set(np.clip(a, 0, 1).astype(np.float32).ravel())
        done.add(role)
        print("texture", img.name, w, "->", size)
    if done != set(TEXTURES):
        raise SystemExit("textures not found: %s" % sorted(set(TEXTURES) - done))

    # 3. clips
    rest = {b.name: b.matrix_local.copy() for b in arm.data.bones}
    X, Y, Z = Vector((1, 0, 0)), Vector((0, 1, 0)), Vector((0, 0, 1))

    def q(axis, deg):
        return Quaternion(axis, math.radians(deg))

    def euler(pitch, yaw, roll):
        return q(Z, yaw) @ q(X, pitch) @ q(Y, roll)

    def in_arm(r):
        """A rotation about world axes, in the armature's axes."""
        return arm_rot.inverted() @ r @ arm_rot

    def local(bone, r):
        """A rotation about world axes through the bone's head, as the bone's pose quaternion."""
        rr = rest[bone].to_3x3().to_quaternion()
        out = rr.inverted() @ in_arm(r) @ rr
        return out if out.w >= 0 else -out

    def wing(side, sweep, elev, twist):
        return q(Z, side * sweep) @ q(Y, -side * elev) @ q(X, -twist)

    def apply(p):
        g = lambda k: p.get(k, 0.0)  # noqa: E731
        pb = arm.pose.bones
        r = euler(g("body_pitch"), g("body_yaw"), g("body_roll"))
        ra = in_arm(r)
        lever = pivot_arm - rest[ROOT].to_translation()
        move = lever - ra @ lever + arm_rot.inverted() @ Vector((0.0, -g("fwd"), g("lift")))
        pb[ROOT].rotation_quaternion = local(ROOT, r)
        pb[ROOT].location = rest[ROOT].to_3x3().inverted() @ move
        pb[BODY].rotation_quaternion = Quaternion()
        pb[CREST].rotation_quaternion = Quaternion()
        pb[NECK].rotation_quaternion = local(NECK, euler(g("neck_pitch"), g("neck_yaw"), g("neck_roll")))
        pb[BEAK].rotation_quaternion = local(BEAK, q(X, g("beak")))
        pb[TAIL].rotation_quaternion = local(TAIL, q(X, g("tail")))
        pb[TAIL_TIP].rotation_quaternion = local(TAIL_TIP, q(X, g("tail_tip")))
        pb[WING_L].rotation_quaternion = local(WING_L, wing(1, g("w_sweep"), g("w_elev") + g("wl_elev"), g("w_twist")))
        pb[WING_R].rotation_quaternion = local(WING_R, wing(-1, g("w_sweep"), g("w_elev"), g("w_twist")))
        pb[WING_L_OUT].rotation_quaternion = local(WING_L_OUT, wing(1, g("w_out_sweep"), g("w_out_elev"), g("w_out_twist")))
        pb[WING_R_OUT].rotation_quaternion = local(WING_R_OUT, wing(-1, g("w_out_sweep"), g("w_out_elev"), g("w_out_twist")))

    for pb in arm.pose.bones:
        pb.rotation_mode = 'QUATERNION'
    arm.animation_data_create()
    for name, (seconds, loop, start, end) in CLIPS.items():
        act = bpy.data.actions.new(name)
        arm.animation_data.action = act
        frames = round(seconds * FPS)
        prev = {}
        for f in range(frames + 1):
            apply(clip_pose(name, f / FPS))
            for pb in arm.pose.bones:
                # keep each bone's quaternions in one hemisphere from key to key
                qv = pb.rotation_quaternion.copy()
                if pb.name in prev and prev[pb.name].dot(qv) < 0:
                    pb.rotation_quaternion = -qv
                prev[pb.name] = pb.rotation_quaternion.copy()
                pb.keyframe_insert("rotation_quaternion", frame=f)
            arm.pose.bones[ROOT].keyframe_insert("location", frame=f)
        curves = list(getattr(act, "fcurves", []) or [])
        for layer in getattr(act, "layers", []):
            for strip in layer.strips:
                for bag in strip.channelbags:
                    curves.extend(bag.fcurves)
        for fc in curves:
            for kp in fc.keyframe_points:
                kp.interpolation = 'LINEAR'
        track = arm.animation_data.nla_tracks.new()
        track.name = name
        track.strips.new(name, 0, act)
        arm.animation_data.action = None
        print("clip", name, frames + 1, "frames")
    for pb in arm.pose.bones:
        pb.rotation_quaternion = Quaternion()
        pb.location = Vector()

    # 4. export
    props = bpy.ops.export_scene.gltf.get_rna_type().properties.keys()
    kw = dict(filepath=out, export_format='GLB', export_animations=True, export_skins=True, export_yup=True)
    for k, v in (("export_animation_mode", 'ACTIONS'), ("export_image_format", 'AUTO'), ("export_jpeg_quality", 90),
                 ("export_image_quality", 90), ("export_force_sampling", True), ("export_frame_range", False),
                 ("export_nla_strips", True), ("export_def_bones", False), ("export_extras", False),
                 ("export_optimize_animation_size", True), ("export_optimize_animation_keep_anim_armature", True),
                 ("export_anim_single_armature", True), ("export_reset_pose_bones", True), ("export_cameras", False),
                 ("export_lights", False)):
        if k in props:
            kw[k] = v
    bpy.ops.export_scene.gltf(**kw)

    js, binc = read_glb(out)
    fixed = fix_step(js, binc)
    dropped = set()
    for m in js.get("materials", []):
        for ext in list(m.get("extensions", {})):
            if ext not in SUPPORTED_EXTENSIONS:
                del m["extensions"][ext]
                dropped.add(ext)
        if "extensions" in m and not m["extensions"]:
            del m["extensions"]
    js["extensionsUsed"] = [e for e in js.get("extensionsUsed", []) if e not in dropped]
    if not js["extensionsUsed"]:
        del js["extensionsUsed"]
    if dropped:
        print("dropped material extensions the SDK doesn't read:", sorted(dropped))
    js.setdefault("asset", {}).setdefault("extras", {})["globehop"] = {
        "builder": "tools/companion_model/build_chupi.py",
        "source_sha256": sha256(src),
        "fps": FPS,
        "clips": {n: {"seconds": c[0], "loop": c[1], "start": c[2], "end": c[3]} for n, c in CLIPS.items()},
    }
    write_glb(out, js, binc)
    print("exported %s, %d bytes; %d constant STEP channels made LINEAR" % (out, os.path.getsize(out), fixed))
    problems = self_test(out, src)
    if problems:
        raise SystemExit(1)


# ---------------------------------------------------------------- the sheet of poses (Blender)
SHEET = {  # clip: times shown (s)
    "hover": (0.0, 2 / 60, 4 / 60), "dart": (2 / 60,), "talk": (0.1,), "listen": (0.5,), "think": (0.4, 1.4),
    "point": (0.25,), "perch_idle": (0.0, 1.4), "nap": (1.0,), "greet": (0.35,), "happy": (0.35,),
    "excited": (0.35,), "surprise": (0.1,), "nod": (0.12,), "shake": (0.22,), "droop": (0.8,),
    "perch_land": (0.55,), "take_off": (0.25,), "preen": (1.2,),
}


VIEWS = {  # camera spots in Blender's frame: the bird faces -y, its left is +x
    "q34": (1.15, -1.75, 0.55), "side": (2.3, 0.0, 0.25), "front": (0.0, -2.3, 0.25), "top": (0.0, 0.25, 2.3),
}


def render(glb, out_dir, view="q34", only=None):
    import numpy as np
    from mathutils import Vector

    os.makedirs(out_dir, exist_ok=True)
    bpy.ops.wm.read_factory_settings(use_empty=True)
    scene = bpy.context.scene
    scene.render.fps = FPS  # before the import, which turns key times into frames at the scene's rate
    bpy.ops.import_scene.gltf(filepath=glb)
    arm = next(o for o in bpy.data.objects if o.type == 'ARMATURE')
    ad = arm.animation_data or arm.animation_data_create()
    for t in ad.nla_tracks:
        t.mute = True
    scene.render.engine = 'BLENDER_EEVEE'
    S = 420
    scene.render.resolution_x = scene.render.resolution_y = S
    scene.view_settings.view_transform = 'AgX'
    world = bpy.data.worlds.new("W")
    scene.world = world
    world.use_nodes = True
    world.node_tree.nodes["Background"].inputs[0].default_value = (0.20, 0.22, 0.26, 1)
    center = Vector((0, 0, 0))
    for nm, loc, e in (("K", (1.2, -1.5, 1.6), 400), ("F", (-1.6, -0.8, 0.4), 150), ("R", (-0.2, 1.8, 1.0), 200)):
        ld = bpy.data.lights.new(nm, 'AREA')
        ld.energy = e
        ld.size = 1
        lo = bpy.data.objects.new(nm, ld)
        scene.collection.objects.link(lo)
        lo.location = center + Vector(loc)
        lo.rotation_euler = (center - lo.location).to_track_quat('-Z', 'Y').to_euler()
    cam = bpy.data.objects.new("C", bpy.data.cameras.new("C"))
    scene.collection.objects.link(cam)
    scene.camera = cam
    cam.data.lens = 50
    cam.location = Vector(VIEWS[view])
    cam.rotation_euler = (center - cam.location).to_track_quat('-Z', 'Y').to_euler()
    label = bpy.data.objects.new("L", bpy.data.curves.new("L", 'FONT'))
    scene.collection.objects.link(label)
    label.data.size = 0.09
    label.data.align_x = 'CENTER'
    label.location = cam.rotation_euler.to_matrix() @ Vector((0.0, -0.62, 0.0))
    label.rotation_euler = cam.rotation_euler
    lm = bpy.data.materials.new("LM")
    lm.use_nodes = True
    lm.node_tree.nodes["Principled BSDF"].inputs["Emission Color"].default_value = (1, 1, 1, 1)
    lm.node_tree.nodes["Principled BSDF"].inputs["Emission Strength"].default_value = 2.0
    label.data.materials.append(lm)

    tiles = []
    for name, times in SHEET.items():
        if only and name not in only:
            continue
        act = next(a for a in bpy.data.actions if a.name == name or a.name.startswith(name + "_") or a.name.startswith(name + "|"))
        ad.action = act
        if hasattr(ad, "action_slot") and ad.action_slot is None and len(getattr(act, "slots", [])):
            ad.action_slot = act.slots[0]
        for t in times:
            scene.frame_set(round(t * FPS))
            label.data.body = "%s  %.2fs" % (name, t)
            path = os.path.join(out_dir, "chupi_%s_%s_%03d.png" % (view, name, round(t * 1000)))
            scene.render.filepath = path
            bpy.ops.render.render(write_still=True)
            tiles.append(path)
    cols = 6
    rows = (len(tiles) + cols - 1) // cols
    gap = 6
    W, H = cols * S + (cols - 1) * gap, rows * S + (rows - 1) * gap
    sheet = np.ones((H, W, 4), np.float32)
    sheet[..., :3] = 0.1
    for k, path in enumerate(tiles):
        im = bpy.data.images.load(path)
        a = np.empty(S * S * 4, np.float32)
        im.pixels.foreach_get(a)
        bpy.data.images.remove(im)
        r, c = divmod(k, cols)
        y = H - (r + 1) * S - r * gap
        x = c * (S + gap)
        sheet[y:y + S, x:x + S] = a.reshape(S, S, 4)
    im = bpy.data.images.new("sheet", W, H)
    im.pixels.foreach_set(sheet.ravel())
    im.filepath_raw = os.path.join(out_dir, "chupi_clips.png" if view == "q34" else "chupi_clips_%s.png" % view)
    im.file_format = 'PNG'
    im.save()
    print("sheet", im.filepath_raw, len(tiles), "poses")


# ---------------------------------------------------------------- entry
def main():
    argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else sys.argv[1:]

    def opt(name, default=None):
        return argv[argv.index(name) + 1] if name in argv else default

    if "--self-test" in argv:
        glb = opt("--glb", os.path.join("app", "src", "main", "assets", "models", "chupi.glb"))
        sys.exit(1 if self_test(glb, opt("--src")) else 0)
    if bpy is None:
        sys.exit("run the build and the renders inside Blender; plain Python runs only --self-test")
    if "--render" in argv:
        only = opt("--clips")
        render(opt("--render"), opt("--renders"), opt("--view", "q34"), only.split(",") if only else None)
        return
    src, out = opt("--src"), opt("--out")
    if not src or not out:
        sys.exit(__doc__)
    build(os.path.abspath(src), os.path.abspath(out))


if __name__ == "__main__":
    main()
