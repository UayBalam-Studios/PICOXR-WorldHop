"""Add feather detail to the hummingbird's textures.

blender -b --factory-startup --python detail_textures.py -- <src.glb> <out_dir> <res> <dst.glb> [--viz]

Bakes procedural detail (gorget scales, fibers, down, barbs) and region masks
in UV space with Cycles, composites them over the original maps in numpy
(the original pixels are the base), and writes a GLB that is the source GLB
with only its three image buffers replaced.
"""
import bpy, sys, os, math, time, json, struct
import numpy as np

argv = sys.argv[sys.argv.index("--") + 1:]
SRC, OUT, RES, DST = argv[0], argv[1], int(argv[2]), argv[3]
VIZ = "--viz" in argv
os.makedirs(OUT, exist_ok=True)
T0 = time.time()


def log(*a):
    print(f"[{time.time() - T0:6.1f}s]", *a, flush=True)


# ---------------------------------------------------------------- scene
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=SRC)
scene = bpy.context.scene
for o in list(bpy.data.objects):
    if o.type == 'MESH' and o.name.startswith("Icosphere"):
        bpy.data.objects.remove(o, do_unlink=True)
bird = next(o for o in bpy.data.objects if o.type == 'MESH' and o.vertex_groups)
mat0 = bird.material_slots[0].material
imgs = {n.image.name: n.image for n in mat0.node_tree.nodes if n.type == 'TEX_IMAGE'}


def find_img(key):
    return next(im for name, im in imgs.items() if key in name)


IM_BASE, IM_RM, IM_NRM = find_img("basecolor"), find_img("_rm"), find_img("normal")


def read_img(im):
    w, h = im.size
    a = np.empty(w * h * 4, np.float32)
    im.pixels.foreach_get(a)
    a = a.reshape(h, w, 4)
    step = w // RES
    if step > 1:
        a = a[::step, ::step]
    return np.ascontiguousarray(a[:, :, :3])


# ---------------------------------------------------------------- region attributes from bone weights
me = bird.data
gi = {g.name: g.index for g in bird.vertex_groups}
SETS = {
    "wing": ["bone_5", "bone_6", "tripo::Spine_1", "bone_8"],
    "outer": ["bone_6", "bone_8"],
    "tail": ["bone_9", "tripo::Tail_0"],
    "head": ["bone_2", "tripo::Head_0"],
    "beak": ["bone_3"],
}
idx = {k: {gi[n] for n in v if n in gi} for k, v in SETS.items()}
nv = len(me.vertices)
A = np.zeros((nv, 4), np.float32)
B = np.zeros((nv, 4), np.float32)
A[:, 3] = 1
B[:, 3] = 1
for v in me.vertices:
    acc = dict.fromkeys(SETS, 0.0)
    for gr in v.groups:
        for k, s in idx.items():
            if gr.group in s:
                acc[k] += gr.weight
    A[v.index, :3] = (acc["wing"], acc["outer"], acc["tail"])
    B[v.index, :3] = (acc["head"], acc["beak"], 0.0)
for name, arr in (("rgnA", A), ("rgnB", B)):
    at = me.color_attributes.new(name, 'FLOAT_COLOR', 'POINT')
    at.data.foreach_set("color", np.clip(arr, 0, 1).ravel())
log("region attributes", nv)

# ---------------------------------------------------------------- cycles bake setup
scene.render.engine = 'CYCLES'
prefs = bpy.context.preferences.addons['cycles'].preferences
for t in ('OPTIX', 'CUDA'):
    try:
        prefs.compute_device_type = t
        prefs.get_devices()
        if any(d.type == t for d in prefs.devices):
            for d in prefs.devices:
                d.use = (d.type == t)
            scene.cycles.device = 'GPU'
            log("device", t)
            break
    except Exception as e:  # noqa
        log("device failed", t, e)
scene.cycles.samples = 1
for m in bird.modifiers:
    m.show_viewport = False
    m.show_render = False
bpy.ops.object.select_all(action='DESELECT')
bird.select_set(True)
bpy.context.view_layer.objects.active = bird

bm = bpy.data.materials.new("Bake")
bm.use_nodes = True
nt = bm.node_tree
nt.nodes.clear()
bird.material_slots[0].material = bm


class G:
    def __init__(s, tree):
        s.N, s.L = tree.nodes, tree.links

    def new(s, t, **kw):
        n = s.N.new(t)
        for k, v in kw.items():
            setattr(n, k, v)
        return n

    def put(s, sock, x):
        if isinstance(x, bpy.types.NodeSocket):
            s.L.new(x, sock)
        else:
            sock.default_value = x

    def math(s, op, a, b=0.0, c=None, clamp=False):
        n = s.new("ShaderNodeMath", operation=op, use_clamp=clamp)
        s.put(n.inputs[0], a)
        s.put(n.inputs[1], b)
        if c is not None:
            s.put(n.inputs[2], c)
        return n.outputs[0]

    def add(s, *xs):
        acc = xs[0]
        for x in xs[1:]:
            acc = s.math('ADD', acc, x)
        return acc

    def mul(s, *xs):
        acc = xs[0]
        for x in xs[1:]:
            acc = s.math('MULTIPLY', acc, x)
        return acc

    def vmath(s, op, a, b=None, scale=None):
        n = s.new("ShaderNodeVectorMath", operation=op)
        s.put(n.inputs[0], a)
        if b is not None:
            s.put(n.inputs[1], b)
        if scale is not None:
            s.put(n.inputs[3], scale)
        return n.outputs["Value"] if op in ("DOT_PRODUCT", "LENGTH", "DISTANCE") else n.outputs["Vector"]

    def smooth(s, x, lo, hi):
        n = s.new("ShaderNodeMapRange", interpolation_type='SMOOTHSTEP', clamp=True)
        s.put(n.inputs["Value"], x)
        n.inputs["From Min"].default_value = lo
        n.inputs["From Max"].default_value = hi
        return n.outputs["Result"]

    def sep(s, v):
        n = s.new("ShaderNodeSeparateXYZ")
        s.put(n.inputs[0], v)
        return n.outputs

    def xyz(s, x, y, z):
        n = s.new("ShaderNodeCombineXYZ")
        for i, c in enumerate((x, y, z)):
            s.put(n.inputs[i], c)
        return n.outputs[0]

    def rgb(s, r, g, b):
        n = s.new("ShaderNodeCombineColor")
        for i, c in enumerate((r, g, b)):
            s.put(n.inputs[i], c)
        return n.outputs[0]

    def sepc(s, c):
        n = s.new("ShaderNodeSeparateColor")
        s.put(n.inputs[0], c)
        return n.outputs

    def voronoi(s, vec, scale, feature='F1', rand=1.0):
        n = s.new("ShaderNodeTexVoronoi", voronoi_dimensions='3D', feature=feature, distance='EUCLIDEAN')
        s.put(n.inputs["Vector"], vec)
        n.inputs["Scale"].default_value = scale
        n.inputs["Randomness"].default_value = rand
        if "Detail" in n.inputs:
            n.inputs["Detail"].default_value = 0.0
        return n

    def noise(s, vec, scale, detail=2.0, rough=0.5, distortion=0.0):
        n = s.new("ShaderNodeTexNoise", noise_dimensions='3D')
        s.put(n.inputs["Vector"], vec)
        n.inputs["Scale"].default_value = scale
        n.inputs["Detail"].default_value = detail
        n.inputs["Roughness"].default_value = rough
        n.inputs["Distortion"].default_value = distortion
        return n.outputs["Fac"]

    def attr(s, name):
        return s.new("ShaderNodeAttribute", attribute_type='GEOMETRY', attribute_name=name).outputs["Color"]

    def image(s, img, interp='Linear'):
        n = s.new("ShaderNodeTexImage", interpolation=interp)
        n.image = img
        return n.outputs["Color"]


def nrm(v):
    v = np.array(v, float)
    return tuple(float(x) for x in v / np.linalg.norm(v))


g = G(nt)
out = g.new("ShaderNodeOutputMaterial")
emis = g.new("ShaderNodeEmission")
g.L.new(emis.outputs[0], out.inputs["Surface"])
target = g.new("ShaderNodeTexImage")
geo = g.new("ShaderNodeNewGeometry")
P, N = geo.outputs["Position"], geo.outputs["Normal"]


def aniso(p, F, k):
    """Compress space along F by k, so cells come out 1/k times longer along F."""
    d = g.vmath('DOT_PRODUCT', p, F)
    off = g.vmath('SCALE', F, scale=g.math('MULTIPLY', d, k - 1.0))
    return g.vmath('ADD', p, off)


# --- gorget scales: overlapping shingles pointing down the throat
FG, KG, SG = nrm((0, 0.3, -1)), 0.8, 175.0
pg = aniso(P, FG, KG)
vo = g.voronoi(pg, SG, 'F1', 0.9)
ve = g.voronoi(pg, SG, 'DISTANCE_TO_EDGE', 0.9)
dvec = g.vmath('SCALE', g.vmath('SUBTRACT', pg, vo.outputs["Position"]), scale=SG)
gf = g.vmath('DOT_PRODUCT', dvec, FG)
side = g.vmath('NORMALIZE', g.vmath('CROSS_PRODUCT', N, FG))
gs = g.vmath('DOT_PRODUCT', dvec, side)
f1 = vo.outputs["Distance"]
round_ = g.math('SUBTRACT', 1.0, g.math('POWER', g.math('MULTIPLY', f1, 1.0 / 0.75), 2.0), clamp=True)
tilt = g.math('ADD', 0.55, g.math('MULTIPLY', gf, 0.35), clamp=True)
gh = g.mul(round_, tilt, g.smooth(ve.outputs["Distance"], 0.0, 0.28))
gf_enc = g.math('MULTIPLY_ADD', gf, 0.5, 0.5, clamp=True)
grnd = g.sepc(vo.outputs["Color"])[0]

# --- body fibers, glint cells and belly down
FB = nrm((0, 1, -0.35))
fib = g.noise(aniso(P, FB, 0.15), 400.0, 2.0, 0.5)
glint = g.sepc(g.voronoi(P, 220.0).outputs["Color"])[0]
FF = nrm((0, 0.3, -1))
fluff = g.noise(aniso(P, FF, 0.25), 170.0, 4.0, 0.62, 0.3)

# --- barbs on the flight feathers (mirrored across x) and the tail
px = g.sep(P)
pm = g.xyz(g.math('ABSOLUTE', px[0]), px[1], px[2])
a35 = math.radians(35)
Rw = np.array(nrm((1, 0.45, 0.25)))
Yp = np.array((0, 1, 0)) - np.dot((0, 1, 0), Rw) * Rw
Yp /= np.linalg.norm(Yp)
wn = np.cross(Rw, Yp)
bw = math.cos(a35) * Rw + math.sin(a35) * Yp
Qw = nrm(np.cross(bw, wn))
Tt = np.array(nrm((0, 0.7, -0.72)))
Xt = np.array((1.0, 0, 0))
ntl = np.cross(Tt, Xt)
bt = math.cos(a35) * Tt + math.sin(a35) * Xt
Qt = nrm(np.cross(bt, ntl))
wob = g.math('MULTIPLY', g.noise(P, 60.0, 2.0, 0.5), 3.0)


def barbs(Q, spacing):
    ph = g.math('ADD', g.math('MULTIPLY', g.vmath('DOT_PRODUCT', pm, Q), 2 * math.pi / spacing), wob)
    return g.math('MULTIPLY_ADD', g.math('SINE', ph), 0.5, 0.5)


wbarb = barbs(Qw, 0.0022)
tbarb = barbs(Qt, 0.0024)
streak = g.noise(aniso(P, (0.0, 1.0, 0.0), 0.08), 300.0, 3.0, 0.5)

rgnA, rgnB = g.attr("rgnA"), g.attr("rgnB")
posenc = g.vmath('DIVIDE', g.vmath('ADD', P, (0.5, 0.4, 0.0)), (1.0, 0.8, 0.6))
one = g.new("ShaderNodeValue")
one.outputs[0].default_value = 1.0

scene.render.bake.margin_type = 'EXTEND'


def bake(socket, kind='EMIT', margin=16, name="bake"):
    img = bpy.data.images.new(name, RES, RES, alpha=True, float_buffer=True)
    img.colorspace_settings.name = 'Non-Color'
    target.image = img
    nt.nodes.active = target
    if kind == 'EMIT':
        g.L.new(socket, emis.inputs["Color"])
        g.L.new(emis.outputs[0], out.inputs["Surface"])
        bpy.ops.object.bake(type='EMIT', margin=margin, use_clear=True, target='IMAGE_TEXTURES')
    else:
        g.L.new(socket, out.inputs["Surface"])
        bpy.ops.object.bake(type='NORMAL', normal_space='TANGENT', margin=margin, use_clear=True,
                            target='IMAGE_TEXTURES')
    a = np.empty(RES * RES * 4, np.float32)
    img.pixels.foreach_get(a)
    bpy.data.images.remove(img)
    log("baked", name)
    return a.reshape(RES, RES, 4)[:, :, :3].copy()


cov = bake(one.outputs[0], margin=0, name="coverage")[:, :, 0]
R1 = bake(rgnA, name="regions_a")
R2 = bake(rgnB, name="regions_b")
POS = bake(posenc, name="position")
D1 = bake(g.rgb(gh, gf_enc, grnd), name="gorget")
D2 = bake(g.rgb(fib, glint, fluff), name="fibers")
D3 = bake(g.rgb(wbarb, tbarb, streak), name="barbs")


# ---------------------------------------------------------------- numpy helpers
def ss(x, a, b):
    t = np.clip((x - a) / (b - a), 0.0, 1.0)
    return t * t * (3.0 - 2.0 * t)


def box1d(a, r, axis):
    pad = [(0, 0)] * a.ndim
    pad[axis] = (r + 1, r)
    c = np.cumsum(np.pad(a, pad, mode='edge'), axis=axis, dtype=np.float32)
    n = a.shape[axis]
    hi = np.take(c, np.arange(2 * r + 1, 2 * r + 1 + n), axis=axis)
    lo = np.take(c, np.arange(0, n), axis=axis)
    return (hi - lo) / np.float32(2 * r + 1)


def blur(a, r, passes=3):
    for _ in range(passes):
        a = box1d(box1d(a, r, 0), r, 1)
    return a


def rgb2hsv(c):
    r, g_, b = c[..., 0], c[..., 1], c[..., 2]
    mx = c.max(-1)
    mn = c.min(-1)
    d = mx - mn
    ds = np.where(d > 1e-6, d, 1.0)
    h = np.select([mx == r, mx == g_], [((g_ - b) / ds) % 6.0, (b - r) / ds + 2.0], (r - g_) / ds + 4.0) * 60.0
    h = np.where(d > 1e-6, h, 0.0)
    s = np.where(mx > 1e-6, d / np.where(mx > 1e-6, mx, 1.0), 0.0)
    return h.astype(np.float32), s.astype(np.float32), mx.astype(np.float32)


def hsv2rgb(h, s, v):
    h = (h % 360.0) / 60.0
    i = np.floor(h).astype(np.int32) % 6
    f = h - np.floor(h)
    p, q, t = v * (1 - s), v * (1 - s * f), v * (1 - s * (1 - f))
    r = np.choose(i, [v, q, p, p, t, v])
    g_ = np.choose(i, [t, v, v, q, p, p])
    b = np.choose(i, [p, p, t, v, v, q])
    return np.stack([r, g_, b], -1).astype(np.float32)


def to_lin(c):
    return np.where(c <= 0.04045, c / 12.92, ((c + 0.055) / 1.055) ** 2.4).astype(np.float32)


def to_srgb(c):
    c = np.clip(c, 0.0, 1.0)
    return np.where(c <= 0.0031308, c * 12.92, 1.055 * np.power(c, 1 / 2.4) - 0.055).astype(np.float32)


# ---------------------------------------------------------------- masks
base = read_img(IM_BASE)
hue, sat, val = rgb2hsv(base)
hd_red = np.minimum(np.abs(hue - 355.0), 360.0 - np.abs(hue - 355.0))
red = blur(ss(hd_red, 32, 18) * ss(sat, 0.30, 0.45) * ss(val, 0.25, 0.40), 1, 2)
green = blur(ss(hue, 60, 80) * ss(hue, 200, 180) * ss(sat, 0.12, 0.25), 1, 2)
white = blur(ss(sat, 0.25, 0.14) * ss(val, 0.55, 0.70), 1, 2)
wing, outer, tail = R1[..., 0], R1[..., 1], R1[..., 2]
head, beakR = R2[..., 0], R2[..., 1]
ax = POS[..., 0] * 1.0 - 0.5
ay = POS[..., 1] * 0.8 - 0.4
absx = np.abs(ax)
beak = ss(beakR, 0.25, 0.6) * (1 - green) * (1 - red)
eye_blue = ss(hue, 190, 205) * ss(hue, 265, 250) * ss(sat, 0.30, 0.45)
eye_dark = ss(val, 0.22, 0.12)
eye = blur(np.clip(eye_blue + eye_dark, 0, 1) * ss(head, 0.3, 0.6) * (1 - beak), 1, 2)
gorget = red * (1 - beak) * (1 - eye)
greenF = green * (1 - beak) * (1 - eye) * (1 - gorget)
wingPale = wing * (1 - greenF) * (1 - gorget) * (1 - beak) * (1 - eye)
tailPale = tail * (1 - greenF) * (1 - gorget)
belly = white * (1 - wing) * (1 - tail) * (1 - beak) * (1 - eye) * (1 - gorget)
del red, green, white, eye_blue, eye_dark, R1, R2
log("masks")

# painted high-pass: relief from the feathers already painted in the color map
lum = blur(base[..., 0] * 0.2126 + base[..., 1] * 0.7152 + base[..., 2] * 0.0722, 1, 1)
r_hp = max(2, round(7 * RES / 4096))
lb = blur(lum * cov, r_hp) / np.maximum(blur(cov, r_hp), 1e-3)
HPn = np.clip((lum - lb) / 0.07, -1.0, 1.0).astype(np.float32)
# band-pass for the green feathers: keeps feather-sized domes, drops the fine crinkle
r_lo, r_hi = max(1, round(3 * RES / 4096)), max(3, round(12 * RES / 4096))
lo = blur(lum * cov, r_lo) / np.maximum(blur(cov, r_lo), 1e-3)
hi = blur(lum * cov, r_hi) / np.maximum(blur(cov, r_hi), 1e-3)
HPg = np.clip((lo - hi) / 0.06, -1.0, 1.0).astype(np.float32)
del lum, lb, lo, hi
log("high-pass")

if VIZ:
    viz = np.full(base.shape, 0.25, np.float32)
    for m, col in ((belly, (0.2, 0.35, 1)), (wingPale, (0, 0.9, 0.9)), (tailPale, (0.95, 0.6, 0)),
                   (greenF, (0.1, 0.85, 0.1)), (gorget, (1, 0.1, 0.1)), (beak, (0.9, 0, 0.9)), (eye, (1, 1, 0))):
        viz = viz * (1 - m[..., None]) + np.array(col, np.float32) * m[..., None]
    vimg = np.concatenate([viz, np.ones(viz.shape[:2] + (1,), np.float32)], -1)
    vi = bpy.data.images.new("maskviz", RES, RES)
    vi.pixels.foreach_set(vimg.ravel())
    vi.filepath_raw = os.path.join(OUT, "maskviz.png")
    vi.file_format = 'PNG'
    vi.save()
    bpy.data.images.remove(vi)
    del viz, vimg
    log("mask viz")


# ---------------------------------------------------------------- detail normal bake
def mask_image(name, chans, is_float=False):
    im = bpy.data.images.new(name, RES, RES, alpha=True, float_buffer=is_float)
    im.colorspace_settings.name = 'Non-Color'
    rgba = np.ones((RES, RES, 4), np.float32)
    for i, ch in enumerate(chans):
        rgba[..., i] = ch
    im.pixels.foreach_set(rgba.ravel())
    return im


zero = np.zeros((RES, RES), np.float32)
mA = mask_image("mA", (gorget, greenF, belly))
mB = mask_image("mB", (wingPale, tailPale, beak))
mC = mask_image("mC", (eye, HPn * 0.5 + 0.5, HPg * 0.5 + 0.5), is_float=True)
cA, cB, cC = g.sepc(g.image(mA)), g.sepc(g.image(mB)), g.sepc(g.image(mC))
m_gor, m_grn, m_bel = cA[0], cA[1], cA[2]
m_wp, m_tp, m_bk = cB[0], cB[1], cB[2]
hp = g.math('MULTIPLY_ADD', cC[1], 2.0, -1.0)
tail_attr = g.sepc(rgnA)[2]
hpg = g.math('MULTIPLY_ADD', cC[2], 2.0, -1.0)
hp_w = g.add(g.mul(m_wp, 0.9), g.mul(m_tp, 0.9), g.mul(m_bel, 0.4))
H = g.add(
    g.mul(m_gor, gh, 0.0005),
    g.mul(hp_w, hp, 0.0006),
    g.mul(m_grn, hpg, 0.0005),
    g.mul(m_grn, fib, 0.00007),
    g.mul(m_bel, fluff, 0.0007),
    g.mul(m_wp, wbarb, 0.00012),
    g.mul(m_tp, tbarb, 0.00012),
    g.mul(g.mul(tail_attr, m_grn), tbarb, 0.00008),
    g.mul(m_bk, streak, 0.00005),
)
bump = g.new("ShaderNodeBump")
bump.inputs["Strength"].default_value = 1.0
bump.inputs["Distance"].default_value = 1.0
g.L.new(H, bump.inputs["Height"])
bsdf = g.new("ShaderNodeBsdfPrincipled")
g.L.new(bump.outputs["Normal"], bsdf.inputs["Normal"])
NDET = bake(bsdf.outputs[0], kind='NORMAL', name="detail_normal")
for im in (mA, mB, mC):
    bpy.data.images.remove(im)
del zero

# ---------------------------------------------------------------- composite: base color
g_h, g_f, g_r = D1[..., 0], D1[..., 1] * 2.0 - 1.0, D1[..., 2]
fibv, glintv, fluffv = D2[..., 0], D2[..., 1], D2[..., 2]
wbv, tbv, stv = D3[..., 0], D3[..., 1], D3[..., 2]
del D1, D2, D3
ramp = ss(g_f, -0.45, 0.5)
crease = ss(g_h, 0.0, 0.35)

col = base.copy()
sel = gorget > 0.003
h0, s0, v0 = hue[sel], sat[sel], val[sel]
rr = g_r[sel]
shift = np.where(rr < 0.07, 16.0 + rr * 40.0, np.where(rr > 0.95, -10.0, (rr - 0.5) * 8.0))
hh = (h0 + (((352.0 - h0 + 180.0) % 360.0) - 180.0) * 0.5) + shift + (ramp[sel] - 0.5) * 14.0
s1 = np.clip(s0 * 1.25 + 0.10, 0.0, 0.92)
v1 = np.clip(v0 * (0.38 + 0.72 * ramp[sel]) * (0.6 + 0.4 * crease[sel]), 0.0, 1.0)
col[sel] = col[sel] * (1 - gorget[sel][:, None]) + hsv2rgb(hh, s1, v1) * gorget[sel][:, None]
del h0, s0, v0, rr, shift, hh, s1, v1, sel

sel = greenF > 0.003
h0, s0, v0 = hue[sel], sat[sel], val[sel]
gl = glintv[sel]
hg = HPg[sel]
# baked iridescence: raised feathers lean gold-green, creases lean teal
c2 = hsv2rgb(h0 + (gl - 0.5) * 20.0 - 12.0 * hg, np.clip(s0 * 1.12 + 0.03, 0, 1), v0 * (0.94 + 0.12 * gl))
col[sel] = col[sel] * (1 - greenF[sel][:, None]) + c2 * greenF[sel][:, None]
del h0, s0, v0, gl, hg, c2, sel, hue, sat, val

# sheen color (KHR_materials_sheen, sRGB): a view-dependent rim, teal-blue on the green, gold on the gorget
sheen = np.zeros(base.shape, np.float32)
sel = greenF > 0.003
gl = glintv[sel]
sheen[sel] = hsv2rgb(180.0 + (gl - 0.5) * 36.0, np.full_like(gl, 0.75), 0.42 + 0.16 * gl) * greenF[sel][:, None]
sel = gorget > 0.003
rr = g_r[sel]
cg = hsv2rgb(30.0 + (rr - 0.5) * 16.0, np.full_like(rr, 0.85), 0.75 * (0.4 + 0.6 * ramp[sel]) * crease[sel])
sheen[sel] = sheen[sel] * (1 - gorget[sel][:, None]) + cg * gorget[sel][:, None]
del sel, gl, rr, cg
SH_RES = min(RES, 2048)
if RES > SH_RES:
    fct = RES // SH_RES
    sheen = sheen.reshape(SH_RES, fct, SH_RES, fct, 3).mean((1, 3))
log("hue passes")

lin = to_lin(col)
del col
feather = np.clip(0.8 * wingPale + 0.8 * tailPale + 0.4 * belly, 0, 1)
M = 1.0 + 0.3 * HPn * feather + 0.32 * HPg * greenF
M *= 1.0 + greenF * (0.1 * fibv - 0.05)
M *= 1.0 + belly * (0.16 * fluffv - 0.10)
M *= 1.0 + wingPale * (0.07 * wbv - 0.05)
M *= 1.0 + tailPale * (0.09 * tbv - 0.07)
tipT = ss(ay, -0.20, -0.33)
M *= 1.0 + beak * ((1 - 0.45 * tipT) * (0.96 + 0.06 * stv) * 0.85 - 1.0)
del feather

# ---------------------------------------------------------------- composite: roughness / metallic
rm = read_img(IM_RM)
rough, metal = rm[..., 1].copy(), rm[..., 2].copy()


def mix_into(dst, tgt, m):
    dst += (tgt - dst) * m


mix_into(rough, np.clip(0.36 + 0.10 * glintv + 0.18 * np.clip(-HPg, 0, 1), 0, 1), greenF)
mix_into(metal, (0.42 + 0.12 * glintv) * (1 - 0.5 * np.clip(-HPg, 0, 1)), greenF)
mix_into(rough, 0.24 + 0.35 * (1 - crease), gorget)
mix_into(metal, 0.62 * ramp * crease, gorget)
mix_into(rough, 0.80 - 0.08 * fluffv, belly)
mix_into(metal, np.zeros_like(metal), belly)
mix_into(rough, 0.55 + 0.10 * wbv, wingPale)
mix_into(rough, 0.55 + 0.10 * tbv, tailPale)
mix_into(rough, 0.28 + 0.10 * stv, beak)
mix_into(metal, np.zeros_like(metal), beak)
mix_into(rough, np.full_like(rough, 0.03), eye)
mix_into(metal, np.zeros_like(metal), eye)
rm[..., 1] = np.clip(rough, 0, 1)
rm[..., 2] = np.clip(metal, 0, 1)
M *= 1.0 + 0.2 * rm[..., 2]
lin *= M[..., None]
del M, rough, metal
# glossy near-black eye, keeping a faint trace of the painted iris
eye_t = lin * 0.04 + np.array((0.009, 0.008, 0.010), np.float32)
lin += (eye_t - lin) * eye[..., None]
del eye_t

tipW = wingPale * outer * ss(absx, 0.32, 0.50)
dusk = np.array((0.16, 0.15, 0.145), np.float32)
lin += (dusk - lin) * (0.28 * tipW)[..., None]
col_out = to_srgb(lin)
del lin, tipW
log("composite color + rm")

# ---------------------------------------------------------------- composite: normal (RNM blend)
n0 = read_img(IM_NRM) * 2.0 - 1.0
nd = NDET * 2.0 - 1.0
del NDET
t = n0.copy()
t[..., 2] += 1.0
u = nd * np.array((-1.0, -1.0, 1.0), np.float32)
r = t * (np.sum(t * u, -1, keepdims=True) / np.maximum(t[..., 2:3], 1e-4)) - u
r /= np.maximum(np.linalg.norm(r, axis=-1, keepdims=True), 1e-6)
nrm_out = (r * 0.5 + 0.5).astype(np.float32)
del n0, nd, t, u, r
log("normal blend")


# ---------------------------------------------------------------- save
def save(arr, name, fmt, quality=95):
    h, w, _ = arr.shape
    im = bpy.data.images.new(name, w, h, alpha=False, float_buffer=False)
    rgba = np.ones((h, w, 4), np.float32)
    rgba[..., :3] = np.clip(arr, 0, 1)
    im.pixels.foreach_set(rgba.ravel())
    path = os.path.join(OUT, name)
    im.filepath_raw = path
    im.file_format = fmt
    try:
        im.save(filepath=path, quality=quality)
    except TypeError:
        im.save()
    bpy.data.images.remove(im)
    log("saved", path, os.path.getsize(path))
    return path


p_base = save(col_out, "hummingbird_detailed_basecolor.jpg", 'JPEG')
p_rm = save(rm, "hummingbird_detailed_rm.jpg", 'JPEG')
p_nrm = save(nrm_out, "hummingbird_detailed_normal.png", 'PNG')
nrm_mime = 'image/png'
if os.path.getsize(p_nrm) > 16 * 1024 * 1024:
    p_nrm = save(nrm_out, "hummingbird_detailed_normal.jpg", 'JPEG', quality=96)
    nrm_mime = 'image/jpeg'
p_sheen = save(sheen, "hummingbird_detailed_sheen.jpg", 'JPEG', quality=92)
del col_out, rm, nrm_out, sheen


# ---------------------------------------------------------------- GLB: swap only the image buffers
SHEEN_ROUGHNESS = 0.4


def rewrite_glb(src, dst, repl, sheen_path=None):
    data = open(src, 'rb').read()
    _, ver, _ = struct.unpack_from('<III', data, 0)
    off, chunks = 12, []
    while off < len(data):
        clen, ctype = struct.unpack_from('<II', data, off)
        chunks.append((ctype, data[off + 8: off + 8 + clen]))
        off += 8 + clen
    js = json.loads(chunks[0][1])
    binc = chunks[1][1]
    views = js['bufferViews']
    blobs = [binc[v.get('byteOffset', 0): v.get('byteOffset', 0) + v['byteLength']] for v in views]
    for i, (path, mime) in repl.items():
        im = js['images'][i]
        blobs[im['bufferView']] = open(path, 'rb').read()
        im['mimeType'] = mime
        im['name'] = os.path.basename(path)
    if sheen_path:
        views.append({'buffer': 0, 'byteLength': 0})
        blobs.append(open(sheen_path, 'rb').read())
        js['images'].append({'bufferView': len(views) - 1, 'mimeType': 'image/jpeg',
                             'name': os.path.basename(sheen_path)})
        tex = {'source': len(js['images']) - 1}
        if 'sampler' in js['textures'][0]:
            tex['sampler'] = js['textures'][0]['sampler']
        js['textures'].append(tex)
        mat = js['materials'][0]
        mat.setdefault('extensions', {})['KHR_materials_sheen'] = {
            'sheenColorFactor': [1.0, 1.0, 1.0],
            'sheenColorTexture': {'index': len(js['textures']) - 1},
            'sheenRoughnessFactor': SHEEN_ROUGHNESS,
        }
        used = js.setdefault('extensionsUsed', [])
        if 'KHR_materials_sheen' not in used:
            used.append('KHR_materials_sheen')
    outb = bytearray()
    for v, b in zip(views, blobs):
        while len(outb) % 4:
            outb.append(0)
        v['byteOffset'] = len(outb)
        v['byteLength'] = len(b)
        outb += b
    while len(outb) % 4:
        outb.append(0)
    js['buffers'][0]['byteLength'] = len(outb)
    jb = json.dumps(js, separators=(',', ':')).encode()
    jb += b' ' * ((4 - len(jb) % 4) % 4)
    total = 12 + 8 + len(jb) + 8 + len(outb)
    with open(dst, 'wb') as f:
        f.write(struct.pack('<III', 0x46546C67, ver, total))
        f.write(struct.pack('<II', len(jb), 0x4E4F534A))
        f.write(jb)
        f.write(struct.pack('<II', len(outb), 0x004E4942))
        f.write(outb)
    log("wrote", dst, total)


with open(SRC, 'rb') as f:
    f.read(12)
    clen, _ = struct.unpack('<II', f.read(8))
    src_images = json.loads(f.read(clen))['images']
order = {}
for i, im in enumerate(src_images):
    n = im.get('name', '')
    if 'basecolor' in n:
        order[i] = (p_base, 'image/jpeg')
    elif '_rm' in n:
        order[i] = (p_rm, 'image/jpeg')
    elif 'normal' in n:
        order[i] = (p_nrm, nrm_mime)
rewrite_glb(SRC, DST, order, sheen_path=p_sheen)
if VIZ:
    rewrite_glb(SRC, os.path.join(OUT, "maskviz.glb"),
                {i: ((os.path.join(OUT, "maskviz.png"), 'image/png') if 'basecolor' in src_images[i].get('name', '')
                     else v) for i, v in order.items()})
log("done")
