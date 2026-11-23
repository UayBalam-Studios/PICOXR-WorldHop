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

In meters, +y up, the front (+z) toward the user, the origin on the floor under the base's middle; no animation.

Its look (2026-11-23, the human: the plain colors didn't sit with Chupi's detailed, painted textures) is baked from
procedural materials into one color map and one normal map shared by every part: bark with grain, cracks and a little
lichen, a log slice for the base (rings on top, bark round its side), clumpy moss, leaves with a midrib and veins, and
mottled petals. Ambient occlusion is multiplied into the color, as Chupi's textures carry their shading. The file has
two materials on those maps: `perch` and `perch_thin` (double-sided, for the leaves and the flower's bell).
"""
import math
import os
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import build_chupi as chupi  # noqa: E402  (read_glb, write_glb and friends; no Blender needed)

try:
    import bpy  # noqa: F401  (present only inside Blender)
except ImportError:
    bpy = None

# ---------------------------------------------------------------- the contract
MAX_TRIANGLES = 8000
MAX_BYTES = 1_200_000
TEXTURE_PX = 1024
# The file's materials: name → double-sided. Both use the baked maps.
FILE_MATERIALS = {"perch": False, "perch_thin": True}
THIN = ("leaf", "flower_bell")  # the procedural materials that go to perch_thin
ROUGHNESS = {"perch": 0.82, "perch_thin": 0.6}
AO_STRENGTH = 0.55   # how much the baked occlusion darkens the color
AO_DISTANCE_M = 0.03
BAKE_SAMPLES = 16
BAKE_MARGIN_PX = 16
UV_ANGLE_DEG = 66
TUBE_UV = "tube"  # the UV map Blender gives a curve's tube, kept as the start of its atlas island
UV_MARGIN = 0.012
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
# Each leaf's stalk: its length and its radius at the twig and at the blade.
PETIOLE_M = 0.009
PETIOLE_R = (0.0009, 0.0005)
STALK_U = 0.2  # the leaf material's stalk shading runs from u −STALK_U (about the twig) to 0 (the blade)

# The procedural materials the bake reads (their colors are linear). Where the base's rings center, in Blender's frame
# after the mirror (the slab sits at glTF x −0.025, mirrored to +0.025).
MATERIALS = ("bark", "base_wood", "moss", "leaf", "flower_tube", "flower_bell", "stamen")
RING_CENTER = (0.025, 0.0)


# ---------------------------------------------------------------- the build (Blender)
def b(p):
    """A glTF point (x, y up, z front) in Blender's frame (x, y back, z up)."""
    return (p[0], -p[2], p[1])


def _socket(node, name, kind):
    """A node's input named [name] of socket type [kind] (the Mix node has A and B per data type)."""
    return next(s for s in node.inputs if s.name == name and s.type == kind)


def _out(node, name, kind):
    return next(s for s in node.outputs if s.name == name and s.type == kind)


class Graph:
    """Small helpers to wire a material's procedural nodes."""

    def __init__(self, m):
        self.nt = m.node_tree
        self.n = self.nt.nodes
        self.bsdf = self.n["Principled BSDF"]
        self.obj = self.n.new("ShaderNodeTexCoord").outputs["Object"]

    def link(self, a, b_):
        self.nt.links.new(a, b_)

    def noise(self, vec, scale, detail=4.0, rough=0.55, distortion=0.0):
        t = self.n.new("ShaderNodeTexNoise")
        t.inputs["Scale"].default_value = scale
        t.inputs["Detail"].default_value = detail
        t.inputs["Roughness"].default_value = rough
        t.inputs["Distortion"].default_value = distortion
        self.link(vec, t.inputs["Vector"])
        return t.outputs["Fac"]

    def edges(self, vec, scale):
        """Voronoi distance to the cells' edges: 0 on a crack or a gap."""
        t = self.n.new("ShaderNodeTexVoronoi")
        t.feature = 'DISTANCE_TO_EDGE'
        t.inputs["Scale"].default_value = scale
        self.link(vec, t.inputs["Vector"])
        return t.outputs["Distance"]

    def ramp(self, fac, stops):
        r = self.n.new("ShaderNodeValToRGB")
        els = r.color_ramp.elements
        els[0].position, els[0].color = stops[0][0], (*stops[0][1], 1.0)
        els[1].position, els[1].color = stops[-1][0], (*stops[-1][1], 1.0)
        for pos, col in stops[1:-1]:
            e = els.new(pos)
            e.color = (*col, 1.0)
        self.link(fac, r.inputs["Fac"])
        return r.outputs["Color"]

    def mask(self, fac, lo, hi):
        """0 below [lo], 1 above [hi] (a black-to-white ramp)."""
        return self.ramp(fac, [(lo, (0.0, 0.0, 0.0)), (hi, (1.0, 1.0, 1.0))])

    def mix(self, fac, a, b_, blend='MIX'):
        mx = self.n.new("ShaderNodeMix")
        mx.data_type = 'RGBA'
        mx.blend_type = blend
        if isinstance(fac, (int, float)):
            _socket(mx, "Factor", 'VALUE').default_value = fac
        else:
            self.link(fac, _socket(mx, "Factor", 'VALUE'))
        for sock, v in ((_socket(mx, "A", 'RGBA'), a), (_socket(mx, "B", 'RGBA'), b_)):
            if isinstance(v, tuple):
                sock.default_value = (*v, 1.0)
            else:
                self.link(v, sock)
        return _out(mx, "Result", 'RGBA')

    def math(self, op, a, b_=0.0, clamp=False):
        mt = self.n.new("ShaderNodeMath")
        mt.operation = op
        mt.use_clamp = clamp
        for sock, v in ((mt.inputs[0], a), (mt.inputs[1], b_)):
            if isinstance(v, (int, float)):
                sock.default_value = v
            else:
                self.link(v, sock)
        return mt.outputs[0]

    def finish(self, color, height, strength, distance, rough):
        self.link(color, self.bsdf.inputs["Base Color"])
        self.bsdf.inputs["Roughness"].default_value = rough
        self.bsdf.inputs["Metallic"].default_value = 0.0
        bump = self.n.new("ShaderNodeBump")
        bump.inputs["Strength"].default_value = strength
        bump.inputs["Distance"].default_value = distance
        self.link(height, bump.inputs["Height"])
        self.link(bump.outputs["Normal"], self.bsdf.inputs["Normal"])


def _bark(g):
    grain = g.noise(g.obj, 190.0, detail=8.0, rough=0.62, distortion=0.6)
    wood = g.ramp(grain, [(0.25, (0.032, 0.016, 0.007)), (0.5, (0.105, 0.052, 0.022)), (0.72, (0.19, 0.105, 0.05)),
                          (0.9, (0.27, 0.17, 0.10))])
    cracks = g.mask(g.edges(g.obj, 320.0), 0.0, 0.08)
    color = g.mix(cracks, (0.028, 0.016, 0.009), wood)
    lichen = g.mask(g.noise(g.obj, 70.0, detail=3.0), 0.66, 0.71)
    color = g.mix(g.math('MULTIPLY', lichen, 0.6), color, (0.15, 0.22, 0.09))
    g.finish(color, g.math('ADD', g.math('MULTIPLY', grain, 0.6), cracks), 0.55, 0.0015, 0.85)


def _base_wood(g):
    centered = g.n.new("ShaderNodeMapping")
    centered.inputs["Location"].default_value = (-RING_CENTER[0], -RING_CENTER[1], 0.0)
    g.link(g.obj, centered.inputs["Vector"])
    rings = g.n.new("ShaderNodeTexWave")
    rings.wave_type = 'RINGS'
    rings.rings_direction = 'Z'
    rings.inputs["Scale"].default_value = 32.0
    rings.inputs["Distortion"].default_value = 8.0
    rings.inputs["Detail"].default_value = 3.0
    g.link(centered.outputs["Vector"], rings.inputs["Vector"])
    fac = rings.outputs["Fac"]
    wood = g.ramp(fac, [(0.0, (0.15, 0.078, 0.032)), (0.5, (0.29, 0.16, 0.07)), (1.0, (0.21, 0.11, 0.045))])
    speck = g.noise(g.obj, 500.0, detail=6.0)
    color = g.mix(g.math('MULTIPLY', speck, 0.3), wood, (0.12, 0.065, 0.03))
    g.finish(color, fac, 0.25, 0.0008, 0.7)


def _moss(g):
    tufts = g.noise(g.obj, 420.0, detail=10.0, rough=0.7)
    green = g.ramp(tufts, [(0.3, (0.025, 0.06, 0.012)), (0.55, (0.09, 0.20, 0.03)), (0.8, (0.20, 0.32, 0.06))])
    gaps = g.edges(g.obj, 120.0)
    shade = g.ramp(gaps, [(0.0, (0.35, 0.35, 0.35)), (0.15, (1.0, 1.0, 1.0))])
    color = g.mix(1.0, green, shade, blend='MULTIPLY')
    g.finish(color, g.math('ADD', tufts, g.math('MULTIPLY', g.mask(gaps, 0.0, 0.15), 0.5)), 1.0, 0.002, 1.0)


def _leaf(g):
    uv = g.n.new("ShaderNodeUVMap")
    uv.uv_map = "leafuv"
    xyz = g.n.new("ShaderNodeSeparateXYZ")
    g.link(uv.outputs["UV"], xyz.inputs["Vector"])
    u, v = xyz.outputs["X"], xyz.outputs["Y"]
    across = g.math('ABSOLUTE', g.math('SUBTRACT', v, 0.5))
    midrib = g.ramp(across, [(0.0, (1.0, 1.0, 1.0)), (0.035, (0.0, 0.0, 0.0))])
    # Side veins sweep out and toward the tip: thin crests of a sine along u + |v|.
    sweep = g.math('ADD', g.math('MULTIPLY', u, 9.0), g.math('MULTIPLY', across, 7.0))
    veins = g.mask(g.math('SINE', g.math('MULTIPLY', sweep, 2 * math.pi)), 0.88, 0.98)
    base = g.ramp(u, [(0.0, (0.018, 0.085, 0.012)), (1.0, (0.045, 0.19, 0.022))])
    base = g.mix(g.math('MULTIPLY', g.noise(g.obj, 300.0, detail=5.0), 0.3), base, (0.07, 0.22, 0.03))
    lines = g.math('MAXIMUM', midrib, g.math('MULTIPLY', veins, 0.8))
    color = g.mix(lines, base, (0.16, 0.34, 0.05))
    # The stalk has u below 0 (−PETIOLE_M / length at the twig): olive-brown there, the blade's green at its base.
    blade = g.math('MULTIPLY', g.math('ADD', u, STALK_U), 1.0 / STALK_U, clamp=True)
    color = g.mix(blade, (0.075, 0.06, 0.022), color)
    g.finish(color, lines, 0.3, 0.0005, 0.55)


def _flower_tube(g):
    tone = g.noise(g.obj, 900.0, detail=4.0)
    color = g.ramp(tone, [(0.3, (0.55, 0.02, 0.10)), (0.7, (0.85, 0.10, 0.25))])
    g.finish(color, tone, 0.15, 0.0004, 0.45)


def _flower_bell(g):
    bands = g.n.new("ShaderNodeTexWave")
    bands.wave_type = 'BANDS'
    bands.bands_direction = 'Z'
    bands.inputs["Scale"].default_value = 700.0
    bands.inputs["Distortion"].default_value = 2.0
    g.link(g.obj, bands.inputs["Vector"])
    color = g.ramp(bands.outputs["Fac"], [(0.0, (0.20, 0.03, 0.33)), (1.0, (0.40, 0.08, 0.55))])
    g.finish(color, bands.outputs["Fac"], 0.2, 0.0004, 0.5)


def _stamen(g):
    tone = g.noise(g.obj, 1200.0, detail=2.0)
    color = g.ramp(tone, [(0.3, (0.75, 0.50, 0.55)), (0.7, (0.90, 0.68, 0.72))])
    g.finish(color, tone, 0.05, 0.0002, 0.5)


PROCEDURAL = {"bark": _bark, "base_wood": _base_wood, "moss": _moss, "leaf": _leaf, "flower_tube": _flower_tube,
              "flower_bell": _flower_bell, "stamen": _stamen}


def material(name):
    if name in bpy.data.materials:
        return bpy.data.materials[name]
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    PROCEDURAL[name](Graph(m))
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
    cu.bevel_resolution = 4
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
    # Blender unwraps a curve's tube as one rectangle, along it and round it: the bake's atlas starts from that
    # (`bake` scales it to the tube's real length and girth), so a thin twig isn't cut into hair-thin strips.
    if mesh.uv_layers:
        mesh.uv_layers[0].name = TUBE_UV
    for poly in mesh.polygons:
        poly.use_smooth = True
    mesh.materials.append(material(mat))
    return link(bpy.data.objects.new(name, mesh))


def solid(name, build, mat, smooth=True):
    """A mesh made by [build](bm) with bmesh; [mat] is a material, or a list of them for the faces' material indices."""
    import bmesh

    bm = bmesh.new()
    build(bm)
    mesh = bpy.data.meshes.new(name)
    bm.to_mesh(mesh)
    bm.free()
    for poly in mesh.polygons:
        poly.use_smooth = smooth
    for m in ([mat] if isinstance(mat, str) else mat):
        mesh.materials.append(material(m))
    return link(bpy.data.objects.new(name, mesh))


def leaf(name, at, yaw_deg, pitch_deg, roll_deg, length, width):
    """A leaf from glTF [at], on its twig's tip: a thin stalk (petiole) PETIOLE_M long, tapering into the blade, then
    the blade, pointed, folded along its midrib, narrow at its base and drooping toward the tip (the human, 2026-11-23:
    leaves stuck onto blunt branch ends didn't look natural)."""
    import bmesh
    from mathutils import Euler, Matrix, Vector

    steps, across = 9, 2
    pet = PETIOLE_M

    def build(bm):
        droop = 0.22 * length
        # The stalk: a thin tube along +x from the twig into the blade's base (the cone's axis is z, turned onto x).
        bmesh.ops.create_cone(bm, cap_ends=False, segments=6, radius1=PETIOLE_R[0], radius2=PETIOLE_R[1], depth=pet,
                              matrix=Matrix.Translation((pet / 2, 0.0, 0.0)) @ Matrix.Rotation(math.pi / 2, 4, 'Y'))
        stalk = bm.verts.new((pet, 0.0, 0.0))
        tip = bm.verts.new((pet + length, 0.0, -droop))
        rows = []
        for i in range(1, steps):
            t = i / steps
            half = 0.5 * width * math.sin(math.pi * t ** 0.9)
            rows.append([bm.verts.new((pet + t * length, (j / across) * half, abs(j / across) * half * 0.35 - droop * t * t))
                         for j in range(-across, across + 1)])
        n = 2 * across
        for j in range(n):
            bm.faces.new([stalk, rows[0][j + 1], rows[0][j]])
            bm.faces.new([rows[-1][j], rows[-1][j + 1], tip])
        for i in range(len(rows) - 1):
            for j in range(n):
                bm.faces.new([rows[i][j], rows[i][j + 1], rows[i + 1][j + 1], rows[i + 1][j]])
        # The leaf's own coordinates for its veins: u along the blade (base 0, tip 1), v across (the midrib at 0.5).
        # The stalk runs below u 0, which the material shades from the twig's olive-brown to the blade's green.
        uvl = bm.loops.layers.uv.new("leafuv")
        for f in bm.faces:
            for lp in f.loops:
                lp[uvl].uv = ((lp.vert.co.x - pet) / length, 0.5 + lp.vert.co.y / width)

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
                    [0.0009, 0.0007, 0.0006], "flower_tube", resolution=4)]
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


def tube_uv_in_meters(mesh, uv):
    """Scales a tube's 0–1 rectangle to its length and girth in meters, so its texels are square: each UV axis is
    multiplied by the 3D length its quads' edges cover per unit of it. The caps (n-gons) don't count."""
    along = [0.0, 0.0]   # 3D meters and UV units for edges mostly along u
    around = [0.0, 0.0]  # and along v
    for poly in mesh.polygons:
        if poly.loop_total != 4:
            continue
        idx = list(poly.loop_indices)
        for a, b_ in zip(idx, idx[1:] + idx[:1]):
            du = abs(uv.data[a].uv.x - uv.data[b_].uv.x)
            dv = abs(uv.data[a].uv.y - uv.data[b_].uv.y)
            d3 = (mesh.vertices[mesh.loops[a].vertex_index].co - mesh.vertices[mesh.loops[b_].vertex_index].co).length
            if du > dv:
                along[0] += d3
                along[1] += du
            elif dv > 0:
                around[0] += d3
                around[1] += dv
    su = along[0] / along[1] if along[1] > 0 else 1.0
    sv = around[0] / around[1] if around[1] > 0 else 1.0
    for d in uv.data:
        d.uv = (d.uv.x * su, d.uv.y * sv)
    # Each cap gets its own small flat island past the tube's end (in meters too), so nothing overlaps the tube.
    from mathutils import Vector
    gap = 0.004
    u0 = su + gap
    for poly in mesh.polygons:
        if poly.loop_total == 4:
            continue
        n = poly.normal
        t1 = n.orthogonal().normalized()
        t2 = n.cross(t1).normalized()
        c = Vector(poly.center)
        pts = [mesh.vertices[mesh.loops[i].vertex_index].co - c for i in poly.loop_indices]
        r = max((p.length for p in pts), default=0.0)
        for i, p in zip(poly.loop_indices, pts):
            uv.data[i].uv = (u0 + r + p.dot(t1), r + p.dot(t2))
        u0 += 2 * r + gap


def bake(parts):
    """Lays every part out in one shared UV atlas, then bakes the procedural materials into a color map (with ambient
    occlusion multiplied in) and a tangent-space normal map, TEXTURE_PX square. [parts] are selected, one active."""
    import numpy as np

    tubes = [o for o in parts if TUBE_UV in o.data.uv_layers]
    others = [o for o in parts if o not in tubes]
    for o in parts:
        if o in tubes:
            uv = o.data.uv_layers[TUBE_UV]
            uv.name = "atlas"
            tube_uv_in_meters(o.data, uv)
        else:
            uv = o.data.uv_layers.new(name="atlas")
        o.data.uv_layers.active = uv
        uv.active_render = True
    tool = bpy.context.scene.tool_settings
    tool.use_uv_select_sync = True  # the mesh's selection is the UVs'

    def edit(objs):
        bpy.ops.object.mode_set(mode='OBJECT')
        for o in bpy.context.scene.objects:
            o.select_set(o in objs)
        bpy.context.view_layer.objects.active = objs[0]
        bpy.ops.object.mode_set(mode='EDIT')
        bpy.ops.mesh.select_all(action='SELECT')

    # The parts that aren't tubes (the base, the moss, the leaves, the flower's cones and sepals): Smart UV Project.
    # A wider angle (80°) squeezed the faces at each projection's edge into slivers whose normals read unbaked texels.
    edit(others)
    bpy.ops.uv.smart_project(angle_limit=math.radians(UV_ANGLE_DEG), island_margin=UV_MARGIN, area_weight=0.0,
                             correct_aspect=True, scale_to_bounds=False)
    # Then every part together: islands scaled to one texel density for their area in the room, and packed with a
    # wide margin, so no neighbor's color reaches an island when the texture is sampled small (the twigs, cut into thin
    # strips, took the flower's pink, 2026-11-23).
    edit(parts)
    bpy.ops.uv.average_islands_scale()
    bpy.ops.uv.pack_islands(rotate=True, margin=UV_MARGIN)
    bpy.ops.mesh.select_all(action='DESELECT')
    bpy.ops.uv.select_overlap()
    bpy.ops.object.mode_set(mode='OBJECT')
    overlap = sum(1 for o in parts for p in o.data.polygons if p.select)
    print("uv overlap faces:", overlap)
    if overlap:
        raise SystemExit("the atlas has %d overlapping faces" % overlap)

    scene = bpy.context.scene
    scene.render.engine = 'CYCLES'
    scene.cycles.device = 'CPU'
    scene.cycles.samples = BAKE_SAMPLES
    world = bpy.data.worlds.new("bake")
    world.use_nodes = True
    world.node_tree.nodes["Background"].inputs[0].default_value = (1.0, 1.0, 1.0, 1.0)
    world.light_settings.distance = AO_DISTANCE_M
    scene.world = world
    bake_settings = scene.render.bake
    bake_settings.margin = BAKE_MARGIN_PX
    bake_settings.margin_type = 'EXTEND'

    def image(name, data, fill):
        """A bake target filled with [fill] first, so a texel no island covers is harmless when sampled: a flat
        normal rather than black (which shades as a bright streak), bark brown, no occlusion."""
        im = bpy.data.images.new(name, TEXTURE_PX, TEXTURE_PX, alpha=False)
        if data:
            im.colorspace_settings.name = 'Non-Color'
        im.pixels.foreach_set(np.tile(np.array((*fill, 1.0), np.float32), TEXTURE_PX * TEXTURE_PX))
        return im

    color = image("perch_color", False, (0.30, 0.20, 0.12))
    ao = image("perch_ao", True, (1.0, 1.0, 1.0))
    normal = image("perch_normal", True, (0.5, 0.5, 1.0))
    targets = []
    for m in {s.material for o in parts for s in o.material_slots}:
        node = m.node_tree.nodes.new("ShaderNodeTexImage")
        m.node_tree.nodes.active = node
        targets.append(node)

    def run(im, kind, **kw):
        for node in targets:
            node.image = im
        bpy.ops.object.bake(type=kind, use_clear=False, **kw)
        print("baked", kind, im.name)

    run(color, 'DIFFUSE', pass_filter={'COLOR'})
    run(ao, 'AO')
    run(normal, 'NORMAL', normal_space='TANGENT')

    # Occlusion into the color: crevices, the twig's underside and the moss's gaps darken, as in Chupi's textures.
    px = TEXTURE_PX * TEXTURE_PX * 4
    c = np.empty(px, np.float32)
    a = np.empty(px, np.float32)
    color.pixels.foreach_get(c)
    ao.pixels.foreach_get(a)
    shade = 1.0 - AO_STRENGTH * (1.0 - a[0::4])
    for ch in range(3):
        c[ch::4] *= shade
    color.pixels.foreach_set(c)
    color.update()

    folder = os.path.join(tempfile.gettempdir(), "globehop_perch_bake")
    os.makedirs(folder, exist_ok=True)
    for im in (color, normal):
        im.filepath_raw = os.path.join(folder, im.name + ".png")
        im.file_format = 'PNG'
        im.save()
    for node in targets:
        node.id_data.nodes.remove(node)
    for o in parts:
        for uv in [u for u in o.data.uv_layers if u.name != "atlas"]:
            o.data.uv_layers.remove(uv)
    bpy.data.images.remove(ao)


def finish_materials(obj):
    """Swaps the procedural materials for the file's two, both on the baked maps: `perch_thin` (double-sided) for the
    leaves and the bell, `perch` for the rest."""
    color = bpy.data.images["perch_color"]
    normal = bpy.data.images["perch_normal"]
    made = {}
    for name, double in FILE_MATERIALS.items():
        m = bpy.data.materials.new(name)
        m.use_nodes = True
        nt = m.node_tree
        bsdf = nt.nodes["Principled BSDF"]
        tc = nt.nodes.new("ShaderNodeTexImage")
        tc.image = color
        tn = nt.nodes.new("ShaderNodeTexImage")
        tn.image = normal
        nm = nt.nodes.new("ShaderNodeNormalMap")
        nt.links.new(tc.outputs["Color"], bsdf.inputs["Base Color"])
        nt.links.new(tn.outputs["Color"], nm.inputs["Color"])
        nt.links.new(nm.outputs["Normal"], bsdf.inputs["Normal"])
        bsdf.inputs["Roughness"].default_value = ROUGHNESS[name]
        bsdf.inputs["Metallic"].default_value = 0.0
        m.use_backface_culling = not double
        made[name] = m
    old = [s.material.name for s in obj.material_slots]
    mesh = obj.data
    # Each face's new slot, read before the slots are cleared (clearing them resets the faces' indices).
    target = [1 if old[p.material_index] in THIN else 0 for p in mesh.polygons]
    mesh.materials.clear()
    mesh.materials.append(made["perch"])
    mesh.materials.append(made["perch_thin"])
    for poly, t in zip(mesh.polygons, target):
        poly.material_index = t


def build(out):
    from mathutils import Matrix, Vector
    import bmesh

    bpy.ops.wm.read_factory_settings(use_empty=True)
    x0, y0, z0 = PERCH_POINT
    # Slim enough for the leaves (the human, 2026-11-23: the branch felt too big); the twig's top stays on the point.
    twig_r = 0.0042
    twig_y = y0 - twig_r          # the twig's axis under the point where the feet go
    junction = (-0.075, twig_y - 0.002, 0.0)

    # The base: an oval slab of dark wood, bevelled, with a patch of moss round the trunk's foot.
    def slab(bm):
        bmesh.ops.create_cone(bm, cap_ends=True, segments=40, radius1=0.072, radius2=0.068, depth=0.016,
                              matrix=Matrix.Translation((0, 0, 0.008)))
        bmesh.ops.scale(bm, vec=(1.18, 1.0, 1.0), verts=bm.verts)
        bmesh.ops.bevel(bm, geom=[e for e in bm.edges if abs(e.verts[0].co.z - e.verts[1].co.z) < 1e-6],
                        offset=0.0035, segments=2, affect='EDGES')
        # A log slice: rings on its top, bark round its side and under it.
        bm.normal_update()
        for f in bm.faces:
            f.material_index = 0 if f.normal.z > 0.7 else 1

    base = solid("perch_base", slab, ["base_wood", "bark"])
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
                   [0.0078, 0.0068, 0.0060, 0.0054, 0.0050], "bark")
    twig = branch("perch_twig",
                  [(-0.135, twig_y - 0.006, 0.002), junction, (x0, twig_y, z0), (0.070, twig_y + 0.004, -0.002), (0.128, twig_y + 0.016, 0.0)],
                  [0.0010, twig_r + 0.0004, twig_r, 0.0034, 0.0009], "bark")
    side_start = (0.070, twig_y + 0.004, -0.002)
    side_mid = (0.098, twig_y + 0.036, 0.004)
    side = branch("perch_side_twig",
                  [side_start, side_mid, (0.122, twig_y + 0.068, 0.010)],
                  [0.0024, 0.0015, 0.0008], "bark", resolution=5)
    stub = branch("perch_stub", [junction, (-0.105, twig_y - 0.028, -0.006), (-0.122, twig_y - 0.040, -0.004)],
                  [0.0028, 0.0017, 0.0008], "bark", resolution=4)

    leaves = [
        leaf("leaf_0", (0.122, twig_y + 0.068, 0.010), yaw_deg=70, pitch_deg=-35, roll_deg=20, length=0.050, width=0.022),
        leaf("leaf_1", (0.106, twig_y + 0.048, 0.006), yaw_deg=-10, pitch_deg=-5, roll_deg=-25, length=0.044, width=0.020),
        leaf("leaf_2", (-0.135, twig_y - 0.006, 0.002), yaw_deg=170, pitch_deg=10, roll_deg=15, length=0.046, width=0.021),
        leaf("leaf_3", (-0.122, twig_y - 0.040, -0.004), yaw_deg=200, pitch_deg=30, roll_deg=-20, length=0.038, width=0.018),
    ]
    # The flower hangs from one of the side twig's own points, which the curve passes through, so its stalk starts
    # inside the twig.
    blossom = flower(side_mid)

    # Where Chupi's feet go: an empty the app finds by name (it falls back to CompanionConfig's copy of PERCH_POINT).
    point = link(bpy.data.objects.new(POINT_NAME, None))
    point.location = Vector(b(PERCH_POINT))

    parts = [base, moss, trunk, twig, side, stub] + leaves + blossom
    for o in bpy.context.scene.objects:
        o.select_set(o in parts)
    bpy.context.view_layer.objects.active = twig
    # Mirrored, so the flower and the leafy twig face away from the globe: the perch window opens on its left, and the
    # globe's controls column (a window too, nearer you) would draw over whatever reaches toward it. Applied to each
    # part before the bake, so the maps are baked on the shape the file keeps.
    bpy.context.view_layer.update()
    for o in parts:
        o.matrix_world = Matrix.Scale(-1.0, 4, (1.0, 0.0, 0.0)) @ o.matrix_world
    bpy.ops.object.transform_apply(location=True, rotation=True, scale=True)
    bake(parts)
    # One object for the drawn parts, so the file is one mesh with a primitive per material (the twig, active, keeps).
    for o in bpy.context.scene.objects:
        o.select_set(o in parts)
    bpy.context.view_layer.objects.active = twig
    bpy.ops.object.join()
    twig.name = "perch"
    twig.data.name = "perch"
    finish_materials(twig)

    props = bpy.ops.export_scene.gltf.get_rna_type().properties.keys()
    kw = dict(filepath=out, export_format='GLB', export_yup=True)
    for k, v in (("export_animations", False), ("export_extras", False), ("export_cameras", False),
                 ("export_lights", False), ("export_apply", True), ("use_selection", False),
                 ("export_image_format", 'JPEG'), ("export_jpeg_quality", 88)):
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
def jpeg_size(data):
    """A JPEG's (width, height) from its start-of-frame marker, or None."""
    if data[:2] != b"\xff\xd8":
        return None
    i = 2
    while i + 9 < len(data):
        if data[i] != 0xFF:
            return None
        marker = data[i + 1]
        length = int.from_bytes(data[i + 2:i + 4], "big")
        if 0xC0 <= marker <= 0xCF and marker not in (0xC4, 0xC8, 0xCC):
            return int.from_bytes(data[i + 7:i + 9], "big"), int.from_bytes(data[i + 5:i + 7], "big")
        i += 2 + length
    return None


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
    check(not js.get("extensionsUsed"), "extensions used: %s" % js.get("extensionsUsed"))
    # The baked maps: two JPEGs (Chupi's own textures are JPEGs the SDK loads), TEXTURE_PX square.
    images = js.get("images", [])
    check(len(images) == 2, "expected 2 images (color, normal), found %d" % len(images))
    for im in images:
        check(im.get("mimeType") == "image/jpeg", "image %s is %s, not a JPEG" % (im.get("name"), im.get("mimeType")))
        bv = js["bufferViews"][im["bufferView"]] if "bufferView" in im else None
        size_px = jpeg_size(binc[bv.get("byteOffset", 0):bv.get("byteOffset", 0) + bv["byteLength"]]) if bv else None
        check(size_px == (TEXTURE_PX, TEXTURE_PX), "image %s is %s, expected %d square" % (im.get("name"), size_px, TEXTURE_PX))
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
    mats = {m.get("name"): m for m in js.get("materials", [])}
    check(set(mats) == set(FILE_MATERIALS), "materials %s, expected %s" % (sorted(mats), sorted(FILE_MATERIALS)))
    for name, double in FILE_MATERIALS.items():
        m = mats.get(name)
        if m is None:
            continue
        check("baseColorTexture" in m.get("pbrMetallicRoughness", {}), "%s has no color map" % name)
        check("normalTexture" in m, "%s has no normal map" % name)
        check(bool(m.get("doubleSided")) == double, "%s should%s be double-sided" % (name, "" if double else "n't"))
    check(all(set(p["attributes"]) <= {"POSITION", "NORMAL", "TEXCOORD_0", "TANGENT"} and "TEXCOORD_0" in p["attributes"]
              for m in meshes for p in m["primitives"]), "each primitive needs one UV map (the atlas) and nothing else")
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
    # The three whole views, then close-ups of where the leaves join the twigs (glTF centers; the file is mirrored, so
    # the leafy side twig is on the left, −x, and the twig's leafy tip on the right).
    views = [("front", center, (0.0, -1.05, 0.28)), ("q34", center, (0.55, -0.9, 0.36)), ("side", center, (1.05, 0.0, 0.22)),
             ("close_side_twig", Vector(b((-0.10, 0.225, 0.0))), (0.12, -0.30, 0.06)),
             ("close_twig_tip", Vector(b((0.12, 0.175, 0.0))), (-0.08, -0.30, 0.08))]
    for view, look, loc in views:
        cam.location = look + Vector(loc)
        cam.rotation_euler = (look - cam.location).to_track_quat('-Z', 'Y').to_euler()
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
