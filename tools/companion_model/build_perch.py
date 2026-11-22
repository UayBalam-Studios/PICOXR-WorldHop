"""Build Chupi's perch, app/src/main/assets/models/PH_chupi_perch.glb (D50, C3): a placeholder the human can replace.

Build (Blender 5.2, headless):
  blender -b --factory-startup --python tools/companion_model/build_perch.py -- \
      --out app/src/main/assets/models/PH_chupi_perch.glb

Render it, with Chupi sitting on it (Blender):
  blender -b --factory-startup --python tools/companion_model/build_perch.py -- \
      --render app/src/main/assets/models/PH_chupi_perch.glb --renders <dir> [--chupi app/src/main/assets/models/chupi.glb]

Check a built file (plain Python, standard library only):
  python -I tools/companion_model/build_perch.py --self-test [--glb app/src/main/assets/models/PH_chupi_perch.glb]

The perch is a small branch on a wooden base with a patch of moss: a trunk curving up to a thin horizontal twig, a
side twig with leaves and a hanging fuchsia-like flower (a hummingbird's flower), on the left, away from the globe. It stands in the perch window, a
fixed-scale volume left of the globe (CompanionSession): Chupi sits on the twig while it rests, its feet on the node
`perch_point`, and the window moves it with the twig when you drag it.

In meters, +y up, the front (+z) toward the user, the origin on the floor under the base's middle. Plain colors, no
textures; no animation.
"""
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import build_chupi as chupi  # noqa: E402  (read_glb, write_glb and friends; no Blender needed)

try:
    import bpy  # noqa: F401  (present only inside Blender)
except ImportError:
    bpy = None

# ---------------------------------------------------------------- the contract
MAX_TRIANGLES = 8000
MAX_BYTES = 600_000
# Everything fits the perch window (CompanionConfig.PERCH_VOLUME_*: 0.44 × 0.50 × 0.38 m, the base 0.02 m above its
# floor) with room for Chupi's spread wings over the twig.
BOUNDS_MIN = (-0.20, 0.0, -0.12)
BOUNDS_MAX = (0.20, 0.30, 0.12)
POINT_NAME = "perch_point"
# Where Chupi's feet go: the top of the twig, over the base, a little right of the trunk (CompanionConfig mirrors it).
PERCH_POINT = (0.0, 0.1935, 0.0)  # glTF frame
CHUPI_SPAN_M = 0.25               # CompanionConfig.SPAN_M
CHUPI_LIFT_M = 0.042              # CompanionConfig.PERCH_LIFT_M: the body's center above the twig's top
FLOWER_SCALE = 1.6

# Colors (linear) and roughness of the materials.
MATERIALS = {
    "bark": ((0.155, 0.085, 0.045), 0.85),
    "base_wood": ((0.105, 0.058, 0.030), 0.7),
    "moss": ((0.085, 0.20, 0.045), 1.0),
    "leaf": ((0.06, 0.26, 0.05), 0.55),
    "flower_tube": ((0.70, 0.035, 0.16), 0.45),
    "flower_bell": ((0.30, 0.05, 0.45), 0.5),
    "stamen": ((0.85, 0.60, 0.65), 0.5),
}


# ---------------------------------------------------------------- the build (Blender)
def b(p):
    """A glTF point (x, y up, z front) in Blender's frame (x, y back, z up)."""
    return (p[0], -p[2], p[1])


def material(name):
    if name in bpy.data.materials:
        return bpy.data.materials[name]
    color, rough = MATERIALS[name]
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    bsdf = m.node_tree.nodes["Principled BSDF"]
    bsdf.inputs["Base Color"].default_value = (*color, 1.0)
    bsdf.inputs["Roughness"].default_value = rough
    bsdf.inputs["Metallic"].default_value = 0.0
    # Closed shapes draw one side; leaves and petals both.
    m.use_backface_culling = name not in ("leaf", "flower_bell")
    return m


def link(obj):
    bpy.context.scene.collection.objects.link(obj)
    return obj


def branch(name, points, radii, mat, resolution=6):
    """A tapered tube through glTF [points], [radii] meters thick at each, closed at both ends, as a mesh."""
    from mathutils import Vector

    cu = bpy.data.curves.new(name, 'CURVE')
    cu.dimensions = '3D'
    cu.resolution_u = resolution
    cu.bevel_depth = 1.0
    cu.bevel_resolution = 3
    cu.use_fill_caps = True
    sp = cu.splines.new('BEZIER')
    sp.bezier_points.add(len(points) - 1)
    for bp, p, r in zip(sp.bezier_points, points, radii):
        bp.co = Vector(b(p))
        bp.handle_left_type = bp.handle_right_type = 'AUTO'
        bp.radius = r
    tmp = link(bpy.data.objects.new(name + "_curve", cu))
    bpy.context.view_layer.update()
    deps = bpy.context.evaluated_depsgraph_get()
    mesh = bpy.data.meshes.new_from_object(tmp.evaluated_get(deps))
    bpy.data.objects.remove(tmp)
    bpy.data.curves.remove(cu)
    mesh.name = name
    for poly in mesh.polygons:
        poly.use_smooth = True
    mesh.materials.append(material(mat))
    return link(bpy.data.objects.new(name, mesh))


def solid(name, build, mat, smooth=True):
    """A mesh made by [build](bm) with bmesh."""
    import bmesh

    bm = bmesh.new()
    build(bm)
    mesh = bpy.data.meshes.new(name)
    bm.to_mesh(mesh)
    bm.free()
    for poly in mesh.polygons:
        poly.use_smooth = smooth
    mesh.materials.append(material(mat))
    return link(bpy.data.objects.new(name, mesh))


def leaf(name, at, yaw_deg, pitch_deg, roll_deg, length, width):
    """A leaf from its stalk at glTF [at]: pointed, folded along its midrib, drooping toward the tip."""
    import bmesh
    from mathutils import Euler, Matrix, Vector

    steps, across = 9, 2

    def build(bm):
        droop = 0.22 * length
        stalk = bm.verts.new((0.0, 0.0, 0.0))
        tip = bm.verts.new((length, 0.0, -droop))
        rows = []
        for i in range(1, steps):
            t = i / steps
            half = 0.5 * width * math.sin(math.pi * t ** 0.75)
            rows.append([bm.verts.new((t * length, (j / across) * half, abs(j / across) * half * 0.35 - droop * t * t))
                         for j in range(-across, across + 1)])
        n = 2 * across
        for j in range(n):
            bm.faces.new([stalk, rows[0][j + 1], rows[0][j]])
            bm.faces.new([rows[-1][j], rows[-1][j + 1], tip])
        for i in range(len(rows) - 1):
            for j in range(n):
                bm.faces.new([rows[i][j], rows[i][j + 1], rows[i + 1][j + 1], rows[i + 1][j]])

    obj = solid(name, build, "leaf")
    # The leaf points along +x in its frame; turn it in Blender's frame (yaw about up, pitch down, roll about its length).
    rot = Euler((math.radians(roll_deg), math.radians(pitch_deg), math.radians(yaw_deg)), 'XYZ')
    obj.matrix_world = Matrix.Translation(Vector(b(at))) @ rot.to_matrix().to_4x4()
    return obj


def cone(bm, r1, r2, depth, segments=12, at=(0, 0, 0)):
    import bmesh
    from mathutils import Matrix

    bmesh.ops.create_cone(bm, cap_ends=True, cap_tris=False, segments=segments, radius1=r1, radius2=r2, depth=depth,
                          matrix=Matrix.Translation(at))


def flower(stem_top):
    """A fuchsia hanging from the side twig: its stalk, the red tube with four flared sepals, the purple bell and three
    stamens, its mouth down."""
    from mathutils import Matrix, Vector

    top = stem_top
    hang = (top[0] + 0.006, top[1] - 0.030, top[2] + 0.004)
    parts = [branch("flower_stalk", [top, ((top[0] + hang[0]) / 2 + 0.004, (top[1] + hang[1]) / 2, top[2] + 0.003), hang],
                    [0.0016, 0.0013, 0.0012], "bark", resolution=4)]
    # The tube and sepals hang straight down from the stalk's end (Blender z up; the cone's axis is z).
    tube_len = 0.022
    base = Vector(b(hang))

    def tube(bm):
        cone(bm, 0.0055, 0.0026, tube_len, at=(0, 0, -tube_len / 2))

    t = solid("flower_tube", tube, "flower_tube")
    t.location = base
    parts.append(t)
    for k in range(4):
        def sepal(bm):
            import bmesh
            bmesh.ops.create_uvsphere(bm, u_segments=8, v_segments=6, radius=1.0)
            bmesh.ops.scale(bm, vec=(0.0035, 0.0018, 0.0115), verts=bm.verts)
        s = solid("flower_sepal_%d" % k, sepal, "flower_tube")
        a = math.radians(45 + 90 * k)
        # Each sepal flares out and up from the tube's mouth.
        s.matrix_world = (Matrix.Translation(base + Vector((0.0105 * math.cos(a), 0.0105 * math.sin(a), -tube_len + 0.005)))
                          @ Matrix.Rotation(a, 4, 'Z') @ Matrix.Rotation(math.radians(50), 4, 'Y'))
        parts.append(s)

    def bell(bm):
        cone(bm, 0.0058, 0.0042, 0.013, segments=14, at=(0, 0, 0))

    bl = solid("flower_bell", bell, "flower_bell")
    bl.location = base + Vector((0, 0, -tube_len - 0.008))
    parts.append(bl)
    for k in range(3):
        a = math.radians(120 * k + 20)
        tip = (hang[0] + 0.0028 * math.cos(a), hang[1] - tube_len - 0.032, hang[2] + 0.0028 * math.sin(a))
        st = branch("flower_stamen_%d" % k, [(hang[0], hang[1] - tube_len - 0.010, hang[2]), tip], [0.0005, 0.0004],
                    "stamen", resolution=2)
        parts.append(st)

        def anther(bm):
            import bmesh
            bmesh.ops.create_uvsphere(bm, u_segments=6, v_segments=4, radius=0.0011)

        an = solid("flower_anther_%d" % k, anther, "stamen")
        an.location = Vector(b(tip))
        parts.append(an)
    # Built at a real fuchsia's size, then grown to Chupi's scale (it's about twice a real hummingbird) about the stalk.
    pivot = Vector(b(top))
    grow = Matrix.Translation(pivot) @ Matrix.Scale(FLOWER_SCALE, 4) @ Matrix.Translation(-pivot)
    bpy.context.view_layer.update()  # the parts placed by location get their matrix_world
    for o in parts:
        o.matrix_world = grow @ o.matrix_world
    return parts


def build(out):
    from mathutils import Matrix, Vector
    import bmesh

    bpy.ops.wm.read_factory_settings(use_empty=True)
    x0, y0, z0 = PERCH_POINT
    twig_r = 0.0055
    twig_y = y0 - twig_r          # the twig's axis under the point where the feet go
    junction = (-0.075, twig_y - 0.002, 0.0)

    # The base: an oval slab of dark wood, bevelled, with a patch of moss round the trunk's foot.
    def slab(bm):
        bmesh.ops.create_cone(bm, cap_ends=True, segments=40, radius1=0.072, radius2=0.068, depth=0.016,
                              matrix=Matrix.Translation((0, 0, 0.008)))
        bmesh.ops.scale(bm, vec=(1.18, 1.0, 1.0), verts=bm.verts)
        bmesh.ops.bevel(bm, geom=[e for e in bm.edges if abs(e.verts[0].co.z - e.verts[1].co.z) < 1e-6],
                        offset=0.0035, segments=2, affect='EDGES')

    base = solid("perch_base", slab, "base_wood")
    base.location = Vector(b((-0.025, 0.0, 0.0)))

    def mound(bm):
        bmesh.ops.create_uvsphere(bm, u_segments=16, v_segments=8, radius=1.0)
        for v in bm.verts:
            v.co.z = max(v.co.z, 0.0)
            v.co.x += 0.08 * math.sin(5 * v.co.y)
        bmesh.ops.scale(bm, vec=(0.034, 0.026, 0.009), verts=bm.verts)

    moss = solid("perch_moss", mound, "moss")
    moss.location = Vector(b((-0.047, 0.0155, 0.004)))

    # The trunk curves up from the base to the twig's left part; the twig runs left to right, rising a little.
    trunk = branch("perch_trunk",
                   [(-0.045, 0.010, 0.003), (-0.052, 0.065, -0.004), (-0.036, 0.115, 0.004), (-0.058, 0.155, 0.0), junction],
                   [0.0095, 0.0085, 0.0078, 0.0070, 0.0062], "bark")
    twig = branch("perch_twig",
                  [(-0.135, twig_y - 0.006, 0.002), junction, (x0, twig_y, z0), (0.070, twig_y + 0.004, -0.002), (0.128, twig_y + 0.016, 0.0)],
                  [0.0034, twig_r + 0.0004, twig_r, 0.0046, 0.0028], "bark")
    side_start = (0.070, twig_y + 0.004, -0.002)
    side = branch("perch_side_twig",
                  [side_start, (0.098, twig_y + 0.036, 0.004), (0.122, twig_y + 0.068, 0.010)],
                  [0.0030, 0.0024, 0.0016], "bark", resolution=5)
    stub = branch("perch_stub", [junction, (-0.105, twig_y - 0.028, -0.006), (-0.122, twig_y - 0.040, -0.004)],
                  [0.0034, 0.0026, 0.0018], "bark", resolution=4)

    leaves = [
        leaf("leaf_0", (0.122, twig_y + 0.068, 0.010), yaw_deg=70, pitch_deg=-35, roll_deg=20, length=0.050, width=0.022),
        leaf("leaf_1", (0.106, twig_y + 0.048, 0.006), yaw_deg=-10, pitch_deg=-5, roll_deg=-25, length=0.044, width=0.020),
        leaf("leaf_2", (-0.135, twig_y - 0.006, 0.002), yaw_deg=170, pitch_deg=10, roll_deg=15, length=0.046, width=0.021),
        leaf("leaf_3", (-0.122, twig_y - 0.040, -0.004), yaw_deg=200, pitch_deg=30, roll_deg=-20, length=0.038, width=0.018),
    ]
    blossom = flower((0.090, twig_y + 0.026, 0.002))

    # Where Chupi's feet go: an empty the app finds by name (it falls back to CompanionConfig's copy of PERCH_POINT).
    point = link(bpy.data.objects.new(POINT_NAME, None))
    point.location = Vector(b(PERCH_POINT))

    # One object for the drawn parts, so the file is one mesh with a primitive per material.
    parts = [base, moss, trunk, twig, side, stub] + leaves + blossom
    for o in bpy.context.scene.objects:
        o.select_set(o in parts)
    bpy.context.view_layer.objects.active = twig
    bpy.ops.object.join()
    twig.name = "perch"
    twig.data.name = "perch"
    # Mirrored, so the flower and the leafy twig face away from the globe: the perch window opens on its left, and the
    # globe's controls column (a window too, nearer you) would draw over whatever reaches toward it.
    twig.scale = (-1.0, 1.0, 1.0)
    bpy.ops.object.transform_apply(location=True, rotation=True, scale=True)

    props = bpy.ops.export_scene.gltf.get_rna_type().properties.keys()
    kw = dict(filepath=out, export_format='GLB', export_yup=True)
    for k, v in (("export_animations", False), ("export_extras", False), ("export_cameras", False),
                 ("export_lights", False), ("export_apply", True), ("use_selection", False)):
        if k in props:
            kw[k] = v
    bpy.ops.export_scene.gltf(**kw)

    js, binc = chupi.read_glb(out)
    for m in js.get("materials", []):
        for ext in [e for e in m.get("extensions", {}) if e not in chupi.SUPPORTED_EXTENSIONS]:
            del m["extensions"][ext]
        if "extensions" in m and not m["extensions"]:
            del m["extensions"]
    used = [e for e in js.get("extensionsUsed", []) if any(e in m.get("extensions", {}) for m in js.get("materials", []))]
    if used:
        js["extensionsUsed"] = used
    else:
        js.pop("extensionsUsed", None)
    js.setdefault("asset", {}).setdefault("extras", {})["globehop"] = {
        "builder": "tools/companion_model/build_perch.py",
        "perch_point": list(PERCH_POINT),
    }
    chupi.write_glb(out, js, binc)
    print("exported %s, %d bytes" % (out, os.path.getsize(out)))
    if self_test(out):
        raise SystemExit(1)


# ---------------------------------------------------------------- the check (standard library)
def self_test(glb, quiet=False):
    problems = []

    def check(ok, msg):
        if not ok:
            problems.append(msg)

    size = os.path.getsize(glb)
    js, binc = chupi.read_glb(glb)
    check(size <= MAX_BYTES, "file is %d bytes, over %d" % (size, MAX_BYTES))
    nodes = js.get("nodes", [])
    named = {n.get("name"): n for n in nodes}
    point = named.get(POINT_NAME)
    check(point is not None, "no node named %s" % POINT_NAME)
    if point is not None:
        t = point.get("translation", [0, 0, 0])
        check(all(abs(a - e) < 1e-4 for a, e in zip(t, PERCH_POINT)), "%s at %s, expected %s" % (POINT_NAME, t, PERCH_POINT))
        check("mesh" not in point and not point.get("children"), "%s should be an empty" % POINT_NAME)
    check(not js.get("animations"), "the perch has animations")
    check(not js.get("skins"), "the perch has a skin")
    check(not js.get("images") and not js.get("textures"), "the perch has textures")
    check(not js.get("extensionsUsed"), "extensions used: %s" % js.get("extensionsUsed"))
    meshes = js.get("meshes", [])
    check(len(meshes) == 1, "expected 1 mesh, found %d" % len(meshes))
    tris = 0
    lo, hi = [1e9] * 3, [-1e9] * 3
    for m in meshes:
        for p in m["primitives"]:
            check(p.get("mode", 4) == 4, "a primitive isn't triangles")
            idx = p.get("indices")
            pa = js["accessors"][p["attributes"]["POSITION"]]
            tris += (js["accessors"][idx]["count"] if idx is not None else pa["count"]) // 3
            check("NORMAL" in p["attributes"], "a primitive has no normals")
            lo = [min(a, c) for a, c in zip(lo, pa["min"])]
            hi = [max(a, c) for a, c in zip(hi, pa["max"])]
    mesh_nodes = [n for n in nodes if "mesh" in n]
    for n in mesh_nodes:
        check(all(abs(v) < 1e-6 for v in n.get("translation", [0, 0, 0])) and "rotation" not in n and "scale" not in n,
              "the mesh node has a transform: its points should be in the file's frame")
    check(0 < tris <= MAX_TRIANGLES, "%d triangles (at most %d)" % (tris, MAX_TRIANGLES))
    check(all(a >= m - 1e-6 for a, m in zip(lo, BOUNDS_MIN)) and all(a <= m + 1e-6 for a, m in zip(hi, BOUNDS_MAX)),
          "bounds %s..%s outside %s..%s" % (lo, hi, BOUNDS_MIN, BOUNDS_MAX))
    check(abs(lo[1]) < 0.002, "the base doesn't stand on the origin: lowest y %.4f" % lo[1])
    mats = {m.get("name") for m in js.get("materials", [])}
    check(mats == set(MATERIALS), "materials %s, expected %s" % (sorted(mats), sorted(MATERIALS)))
    if not quiet:
        if problems:
            print("SELF-TEST FAILED")
            for p in problems:
                print(" -", p)
        else:
            print("self-test ok: %d triangles, %d bytes, bounds %s..%s, %s at %s" % (
                tris, size, [round(v, 3) for v in lo], [round(v, 3) for v in hi], POINT_NAME, list(PERCH_POINT)))
    return problems


# ---------------------------------------------------------------- the renders (Blender)
def render(glb, out_dir, chupi_glb=None):
    from mathutils import Vector

    os.makedirs(out_dir, exist_ok=True)
    bpy.ops.wm.read_factory_settings(use_empty=True)
    scene = bpy.context.scene
    scene.render.fps = chupi.FPS
    bpy.ops.import_scene.gltf(filepath=glb)
    if chupi_glb:
        before = set(bpy.data.objects)
        bpy.ops.import_scene.gltf(filepath=chupi_glb)
        bird = [o for o in bpy.data.objects if o not in before]
        arm = next(o for o in bird if o.type == 'ARMATURE')
        ad = arm.animation_data or arm.animation_data_create()
        for t in ad.nla_tracks:
            t.mute = True
        act = next(a for a in bpy.data.actions if a.name == "perch_idle" or a.name.startswith("perch_idle_") or a.name.startswith("perch_idle|"))
        ad.action = act
        if hasattr(ad, "action_slot") and ad.action_slot is None and len(getattr(act, "slots", [])):
            ad.action_slot = act.slots[0]
        scene.frame_set(0)
        feet = (PERCH_POINT[0], PERCH_POINT[1] + CHUPI_LIFT_M, PERCH_POINT[2])
        for o in bird:
            if o.parent is None:
                # The file's root node carries the move that puts the body's center on the origin: keep it, scaled.
                o.location = Vector(b(feet)) + o.location * CHUPI_SPAN_M
                o.scale = (CHUPI_SPAN_M, CHUPI_SPAN_M, CHUPI_SPAN_M)
    scene.render.engine = 'BLENDER_EEVEE'
    scene.render.resolution_x = scene.render.resolution_y = 900
    scene.view_settings.view_transform = 'AgX'
    world = bpy.data.worlds.new("W")
    scene.world = world
    world.use_nodes = True
    world.node_tree.nodes["Background"].inputs[0].default_value = (0.20, 0.22, 0.26, 1)
    center = Vector(b((0.0, 0.16, 0.0)))
    for nm, loc, e in (("K", (0.9, -1.1, 1.2), 120), ("F", (-1.2, -0.6, 0.4), 45), ("R", (-0.2, 1.4, 0.8), 70)):
        ld = bpy.data.lights.new(nm, 'AREA')
        ld.energy = e
        ld.size = 0.8
        lo = bpy.data.objects.new(nm, ld)
        scene.collection.objects.link(lo)
        lo.location = center + Vector(loc)
        lo.rotation_euler = (center - lo.location).to_track_quat('-Z', 'Y').to_euler()
    cam = bpy.data.objects.new("C", bpy.data.cameras.new("C"))
    scene.collection.objects.link(cam)
    scene.camera = cam
    cam.data.lens = 75
    suffix = "_chupi" if chupi_glb else ""
    for view, loc in (("front", (0.0, -1.05, 0.28)), ("q34", (0.55, -0.9, 0.36)), ("side", (1.05, 0.0, 0.22))):
        cam.location = center + Vector(loc)
        cam.rotation_euler = (center - cam.location).to_track_quat('-Z', 'Y').to_euler()
        scene.render.filepath = os.path.join(out_dir, "perch_%s%s.png" % (view, suffix))
        bpy.ops.render.render(write_still=True)
        print("render", scene.render.filepath)


# ---------------------------------------------------------------- entry
def main():
    argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else sys.argv[1:]

    def opt(name, default=None):
        return argv[argv.index(name) + 1] if name in argv else default

    if "--self-test" in argv:
        glb = opt("--glb", os.path.join("app", "src", "main", "assets", "models", "PH_chupi_perch.glb"))
        sys.exit(1 if self_test(glb) else 0)
    if bpy is None:
        sys.exit("run the build and the renders inside Blender; plain Python runs only --self-test")
    if "--render" in argv:
        render(opt("--render"), opt("--renders"), opt("--chupi"))
        return
    out = opt("--out")
    if not out:
        sys.exit(__doc__)
    build(os.path.abspath(out))


if __name__ == "__main__":
    main()
