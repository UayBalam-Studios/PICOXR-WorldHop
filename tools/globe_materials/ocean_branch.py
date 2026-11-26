#!/usr/bin/env python3
"""Writes GlobeSurface.usda's ocean branch (D47): the wind-driven wave trains of the Water Lab's "Today" look.

GlobeSurface.usda's land and water colour (D45, up to and including the `Color` node) is hand-authored; this script keeps
it, drops any earlier ocean branch, and appends the generated one: eight wave trains on the sphere's own east and north,
westward in the tropics (the trade winds) and eastward at mid-latitudes (the westerlies), bent by a slow noise warp, that
shade the water's own colour and break up a soft Blinn-Phong glint. Each train fits a whole number of waves round the
equator, so the phase is seamless where atan2 jumps. Kotlin (`:core`'s OceanLook) sets every input; the defaults here are
the "today" preset's, for the editor and OceanBundleTest.

Run from the repo root: python3 -I tools/globe_materials/ocean_branch.py   (standard library only)
Then apply and pack the graph as tools/globe_materials/README.md says.
"""
import math
import re
import sys
from pathlib import Path

GRAPH = Path(__file__).resolve().parent / "GlobeSurface.usda"
MAT = "/Root/GlobeSurface"
WAVES = 8

# The "today" preset (OceanConfig.TODAY mirrors it): the Water Lab's Today look on the Globe level's sphere.
RADIUS_M = 0.5683
WAVE_SIZE_M = 0.035
SPEED = 0.25
HEIGHT = 0.12
SPREAD = [-0.55, -0.18, 0.2, 0.62]


def waves():
    """The trains as OceanLook computes them: (2π nU, 2π mV, (gE, gN), phase at t = 0, set)."""
    c = 2 * math.pi * RADIUS_M
    out = []
    for s in range(2):
        a0 = math.pi if s == 0 else 0.0
        for i in range(4):
            fi = i + 4 * s
            th = a0 + SPREAD[i]
            lam = WAVE_SIZE_M * (1 - 0.16 * i) * (1 + 0.07 * math.sin(fi * 3.7))
            nu = math.floor(c * math.cos(th) / lam + 0.5)
            mv = 0.5 * c * math.sin(th) / lam
            amp = 1 / (1 + 0.35 * i)
            out.append((2 * math.pi * nu, 2 * math.pi * mv, (amp * lam * nu / c, -amp * math.sin(th)), fi * 1.913 % (2 * math.pi), s))
    return out


def fmt(v):
    if isinstance(v, tuple):
        return "(" + ", ".join(fmt(x) for x in v) + ")"
    r = f"{v:.6f}".rstrip("0").rstrip(".")
    return r if r not in ("-0", "") else "0"


class Graph:
    def __init__(self):
        self.lines = []

    def node(self, name, node_id, inputs, out_type, outputs=("out",)):
        b = [f'        def Shader "{name}"', "        {", f'            uniform token info:id = "{node_id}"']
        for typ, port, val in inputs:
            if isinstance(val, str) and (val.startswith("/") or val.startswith(MAT)):
                b.append(f"            {typ} inputs:{port}.connect = <{val}>")
            elif isinstance(val, str):
                b.append(f'            {typ} inputs:{port} = "{val}"')
            else:
                b.append(f"            {typ} inputs:{port} = {fmt(val)}")
        for o in outputs:
            b.append(f"            {out_type} outputs:{o}")
        b += ["        }", ""]
        self.lines += b
        return f"{MAT}/{name}.outputs:{outputs[0]}"


def out(name, port="out"):
    return f"{MAT}/{name}.outputs:{port}"


def inp(name):
    return f"{MAT}.inputs:{name}"


def main():
    text = GRAPH.read_text()
    head, sep, _ = text.partition('        def Shader "NdotV"')
    if not sep:
        # A graph with no ocean branch yet ends after "Color"; cut before the switch or the surface.
        head = text.split('        def Shader "Mode"')[0].split('        def Shader "UnlitSurface"')[0]
    # Drop any ocean inputs from the material's own declarations (before its first node), keep D45's.
    decls, nodes_sep, nodes = head.partition('        def Shader "')
    keep = []
    for line in decls.splitlines(keepends=True):
        m = re.match(r"\s*(?:float3?|float) inputs:(\w+)", line)
        if m and m.group(1) not in ("light_dir", "north_axis", "relief", "relief_gain", "slope_max", "ramp", "data_srgb",
                                    "polar_bias_offset", "polar_bias_min"):
            continue
        keep.append(line)
    head = "".join(keep) + nodes_sep + nodes

    w = waves()
    inputs = [
        ("float", "ocean_mode", 0.0),
        ("float3", "view_dir", (0.0, 0.0, 1.0)),
        ("float", "limb_cos_inner", 0.45),
        ("float", "limb_cos_outer", 0.12),
        ("float", "wave_gain", 1.0),
        ("float3", "warp_offset", (0.0, 0.0, 0.0)),
        ("float", "warp_freq", 3.0),
        ("float", "warp_amount", 1.3 * WAVE_SIZE_M / (2 * math.pi * RADIUS_M)),
        ("float", "wave_slope", 3 * HEIGHT / sum(1 / (1 + 0.35 * i) for i in range(4))),
        ("float", "aa_k", 2 * math.pi * RADIUS_M / (WAVE_SIZE_M * 0.84 * 0.52)),
        ("float", "shade_gain", 2.5),
        ("float", "glint_power", 89.0),
        ("float", "glint_strength", 0.05),
        ("float3", "glint_color", (1.0, 0.96, 0.88)),
    ]
    for i, (u, v, g, ph, _) in enumerate(w):
        inputs += [("float", f"wave_u{i}", u), ("float", f"wave_v{i}", v), ("float3", f"wave_g{i}", (g[0], g[1], 0.0)), ("float", f"wave_phase{i}", ph)]
    decl = "".join(f"        {t} inputs:{n} = {fmt(v)}\n" for t, n, v in inputs)
    head = head.replace("        token outputs:mtlx:surface.connect", decl + "        token outputs:mtlx:surface.connect", 1)

    g = Graph()
    f = "float"
    v3 = "float3"
    c3 = "color3f"
    # The view, the limb and the poles.
    g.node("NdotV", "ND_dotproduct_vector3", [(v3, "in1", out("N")), (v3, "in2", inp("view_dir"))], f)
    g.node("Limb", "ND_smoothstep_float", [(f, "in", out("NdotV")), (f, "low", inp("limb_cos_outer")), (f, "high", inp("limb_cos_inner"))], f)
    g.node("NParts", "ND_separate3_vector3", [(v3, "in", out("N"))], f, ("outx", "outy", "outz"))
    g.node("AbsNY", "ND_absval_float", [(f, "in", out("NParts", "outy"))], f)
    g.node("PolarStep", "ND_smoothstep_float", [(f, "in", out("AbsNY")), (f, "low", 0.932), (f, "high", 0.9854)], f)
    g.node("Polar", "ND_oneminus_float", [(f, "in", out("PolarStep"))], f)
    g.node("LimbPolar", "ND_multiply_float", [(f, "in1", out("Limb")), (f, "in2", out("Polar"))], f)
    # cos(lat) = √(1 − y²), at least 0.2, and its inverse for the east slopes.
    g.node("NY2", "ND_multiply_float", [(f, "in1", out("NParts", "outy")), (f, "in2", out("NParts", "outy"))], f)
    g.node("OneMinusNY2", "ND_oneminus_float", [(f, "in", out("NY2"))], f)
    g.node("CosLatRaw", "ND_sqrt_float", [(f, "in", out("OneMinusNY2"))], f)
    g.node("CosLat", "ND_max_float", [(f, "in1", out("CosLatRaw")), (f, "in2", 0.2)], f)
    g.node("InvCos", "ND_divide_float", [(f, "in1", 1.0), (f, "in2", out("CosLat"))], f)
    # u = lon / 2π + 0.5 and v = acos(y) / π, from the sphere's direction, so the globe and the patches share them.
    g.node("Lon", "ND_atan2_float", [(f, "iny", out("NParts", "outx")), (f, "inx", out("NParts", "outz"))], f)
    g.node("U0", "ND_multiply_float", [(f, "in1", out("Lon")), (f, "in2", 1 / (2 * math.pi))], f)
    g.node("U", "ND_add_float", [(f, "in1", out("U0")), (f, "in2", 0.5)], f)
    g.node("Colat", "ND_acos_float", [(f, "in", out("NParts", "outy"))], f)
    g.node("V", "ND_multiply_float", [(f, "in1", out("Colat")), (f, "in2", 1 / math.pi)], f)
    # The warp: slow noise on the sphere bends the crests.
    g.node("WarpScaled", "ND_multiply_vector3FA", [(v3, "in1", out("N")), (f, "in2", inp("warp_freq"))], v3)
    g.node("WarpPos", "ND_add_vector3", [(v3, "in1", out("WarpScaled")), (v3, "in2", inp("warp_offset"))], v3)
    g.node("WarpNoise", "ND_noise3d_vector3", [(v3, "amplitude", (1.0, 1.0, 1.0)), (f, "pivot", 0.0), (v3, "position", out("WarpPos"))], v3)
    g.node("WarpParts", "ND_separate3_vector3", [(v3, "in", out("WarpNoise"))], f, ("outx", "outy", "outz"))
    g.node("WarpU", "ND_multiply_float", [(f, "in1", out("WarpParts", "outx")), (f, "in2", inp("warp_amount"))], f)
    g.node("WarpV", "ND_multiply_float", [(f, "in1", out("WarpParts", "outy")), (f, "in2", inp("warp_amount"))], f)
    g.node("Uw", "ND_add_float", [(f, "in1", out("U")), (f, "in2", out("WarpU"))], f)
    g.node("Vw", "ND_add_float", [(f, "in1", out("V")), (f, "in2", out("WarpV"))], f)
    # The westerlies' weight: 0 in the tropics, 1 past about 35°.
    g.node("Westerly", "ND_smoothstep_float", [(f, "in", out("AbsNY")), (f, "low", 0.3894), (f, "high", 0.581)], f)
    g.node("Easterly", "ND_oneminus_float", [(f, "in", out("Westerly"))], f)
    # The trains: e = exp(sin φ − 1) (flat troughs, peaky crests), slope ∝ e cos φ along the train's direction.
    sums = {0: None, 1: None}
    for i, (_, _, _, _, s) in enumerate(w):
        g.node(f"PhU{i}", "ND_multiply_float", [(f, "in1", out("Uw")), (f, "in2", inp(f"wave_u{i}"))], f)
        g.node(f"PhV{i}", "ND_multiply_float", [(f, "in1", out("Vw")), (f, "in2", inp(f"wave_v{i}"))], f)
        g.node(f"PhUV{i}", "ND_add_float", [(f, "in1", out(f"PhU{i}")), (f, "in2", out(f"PhV{i}"))], f)
        g.node(f"Ph{i}", "ND_add_float", [(f, "in1", out(f"PhUV{i}")), (f, "in2", inp(f"wave_phase{i}"))], f)
        g.node(f"Sin{i}", "ND_sin_float", [(f, "in", out(f"Ph{i}"))], f)
        g.node(f"Cos{i}", "ND_cos_float", [(f, "in", out(f"Ph{i}"))], f)
        g.node(f"SinM1_{i}", "ND_subtract_float", [(f, "in1", out(f"Sin{i}")), (f, "in2", 1.0)], f)
        g.node(f"Crest{i}", "ND_exp_float", [(f, "in", out(f"SinM1_{i}"))], f)
        g.node(f"Slope{i}", "ND_multiply_float", [(f, "in1", out(f"Crest{i}")), (f, "in2", out(f"Cos{i}"))], f)
        g.node(f"Dir{i}", "ND_multiply_vector3FA", [(v3, "in1", inp(f"wave_g{i}")), (f, "in2", out(f"Slope{i}"))], v3)
        prev = sums[s]
        if prev is None:
            sums[s] = f"Dir{i}"
        else:
            name = f"Sum{s}_{i}"
            g.node(name, "ND_add_vector3", [(v3, "in1", out(prev)), (v3, "in2", out(f"Dir{i}"))], v3)
            sums[s] = name
    g.node("WestSlope", "ND_multiply_vector3FA", [(v3, "in1", out(sums[0])), (f, "in2", out("Easterly"))], v3)
    g.node("EastSlope", "ND_multiply_vector3FA", [(v3, "in1", out(sums[1])), (f, "in2", out("Westerly"))], v3)
    g.node("TrainSlope", "ND_add_vector3", [(v3, "in1", out("WestSlope")), (v3, "in2", out("EastSlope"))], v3)
    g.node("TrainParts", "ND_separate3_vector3", [(v3, "in", out("TrainSlope"))], f, ("outx", "outy", "outz"))
    # On the sphere: east slopes grow by 1 / cos(lat) (a whole number of waves round each latitude), north as they are.
    g.node("SlopeE", "ND_multiply_float", [(f, "in1", out("TrainParts", "outx")), (f, "in2", out("InvCos"))], f)
    g.node("WaveE", "ND_multiply_vector3FA", [(v3, "in1", out("East")), (f, "in2", out("SlopeE"))], v3)
    g.node("WaveN", "ND_multiply_vector3FA", [(v3, "in1", out("North")), (f, "in2", out("TrainParts", "outy"))], v3)
    g.node("WaveGrad", "ND_add_vector3", [(v3, "in1", out("WaveE")), (v3, "in2", out("WaveN"))], v3)
    # Antialiasing: the trains fade where a pixel spans too much of the shortest one (|ddx N| + |ddy N|, radians).
    g.node("NdX", "ND_ddx_vector3", [(v3, "x", out("N"))], v3)
    g.node("NdY", "ND_ddy_vector3", [(v3, "y", out("N"))], v3)
    g.node("FootX", "ND_magnitude_vector3", [(v3, "in", out("NdX"))], f)
    g.node("FootY", "ND_magnitude_vector3", [(v3, "in", out("NdY"))], f)
    g.node("Foot", "ND_add_float", [(f, "in1", out("FootX")), (f, "in2", out("FootY"))], f)
    g.node("FootCos", "ND_multiply_float", [(f, "in1", out("Foot")), (f, "in2", out("InvCos"))], f)
    g.node("PhasePerPixel", "ND_multiply_float", [(f, "in1", out("FootCos")), (f, "in2", inp("aa_k"))], f)
    g.node("Aliased", "ND_smoothstep_float", [(f, "in", out("PhasePerPixel")), (f, "low", 0.7), (f, "high", 1.7)], f)
    g.node("Aa", "ND_oneminus_float", [(f, "in", out("Aliased"))], f)
    # The bent normal: N − slope × wave_slope × gain × limb × poles × antialiasing.
    g.node("Weight0", "ND_multiply_float", [(f, "in1", inp("wave_slope")), (f, "in2", inp("wave_gain"))], f)
    g.node("Weight1", "ND_multiply_float", [(f, "in1", out("Weight0")), (f, "in2", out("LimbPolar"))], f)
    g.node("Weight", "ND_multiply_float", [(f, "in1", out("Weight1")), (f, "in2", out("Aa"))], f)
    g.node("Bend", "ND_multiply_vector3FA", [(v3, "in1", out("WaveGrad")), (f, "in2", out("Weight"))], v3)
    g.node("WaterNRaw", "ND_subtract_vector3", [(v3, "in1", out("N")), (v3, "in2", out("Bend"))], v3)
    g.node("WaterN", "ND_normalize_vector3", [(v3, "in", out("WaterNRaw"))], v3)
    # The water's own shade, around zero, as land's relief.
    g.node("WaterLit", "ND_dotproduct_vector3", [(v3, "in1", out("WaterN")), (v3, "in2", inp("light_dir"))], f)
    g.node("WaterDiff", "ND_subtract_float", [(f, "in1", out("WaterLit")), (f, "in2", out("LitFlat"))], f)
    g.node("WaterShadeRaw", "ND_multiply_float", [(f, "in1", out("WaterDiff")), (f, "in2", inp("shade_gain"))], f)
    g.node("WaterShade", "ND_clamp_float", [(f, "in", out("WaterShadeRaw")), (f, "low", -1.0), (f, "high", 1.0)], f)
    g.node("ShadedWater", "ND_multiply_color3FA", [(c3, "in1", out("Color")), (f, "in2", out("WaterShade"))], c3)
    # The glint on the wave normal.
    g.node("HalfRaw", "ND_add_vector3", [(v3, "in1", inp("light_dir")), (v3, "in2", inp("view_dir"))], v3)
    g.node("Half", "ND_normalize_vector3", [(v3, "in", out("HalfRaw"))], v3)
    g.node("NdotH", "ND_dotproduct_vector3", [(v3, "in1", out("WaterN")), (v3, "in2", out("Half"))], f)
    g.node("NdotHPos", "ND_max_float", [(f, "in1", out("NdotH")), (f, "in2", 0.0)], f)
    g.node("GlintLobe", "ND_power_float", [(f, "in1", out("NdotHPos")), (f, "in2", inp("glint_power"))], f)
    g.node("GlintAmount", "ND_multiply_float", [(f, "in1", out("GlintLobe")), (f, "in2", inp("glint_strength"))], f)
    g.node("GlintRGB", "ND_convert_vector3_color3", [(v3, "in", inp("glint_color"))], c3)
    g.node("Glint", "ND_multiply_color3FA", [(c3, "in1", out("GlintRGB")), (f, "in2", out("GlintAmount"))], c3)
    g.node("OceanA", "ND_add_color3", [(c3, "in1", out("ShadedWater")), (c3, "in2", out("Glint"))], c3)
    g.node("OceanMasked", "ND_multiply_color3FA", [(c3, "in1", out("OceanA")), (f, "in2", out("WetDark"))], c3)
    g.node("OceanColor", "ND_add_color3", [(c3, "in1", out("Color")), (c3, "in2", out("OceanMasked"))], c3)
    # Probes: 2 the wave slopes, 3 their weight, 4 ten known greys by latitude, 5 (u, v, the westerlies' weight).
    g.node("ProbeSE", "ND_multiply_float", [(f, "in1", out("SlopeE")), (f, "in2", 0.5)], f)
    g.node("ProbeSE1", "ND_add_float", [(f, "in1", out("ProbeSE")), (f, "in2", 0.5)], f)
    g.node("ProbeSN", "ND_multiply_float", [(f, "in1", out("TrainParts", "outy")), (f, "in2", 0.5)], f)
    g.node("ProbeSN1", "ND_add_float", [(f, "in1", out("ProbeSN")), (f, "in2", 0.5)], f)
    g.node("ProbeSlopes", "ND_combine3_color3", [(f, "in1", out("ProbeSE1")), (f, "in2", out("ProbeSN1")), (f, "in3", out("Aa"))], c3)
    g.node("ProbeWeight", "ND_convert_float_color3", [(f, "in", out("Weight1"))], c3)
    g.node("UVParts", "ND_separate2_vector2", [("float2", "in", out("UV"))], f, ("outx", "outy"))
    g.node("Bands10", "ND_multiply_float", [(f, "in1", out("UVParts", "outy")), (f, "in2", 10.0)], f)
    g.node("BandsFloor", "ND_floor_float", [(f, "in", out("Bands10"))], f)
    g.node("Grey", "ND_multiply_float", [(f, "in1", out("BandsFloor")), (f, "in2", 0.1)], f)
    g.node("ProbeGrey", "ND_convert_float_color3", [(f, "in", out("Grey"))], c3)
    g.node("ProbeCoords", "ND_combine3_color3", [(f, "in1", out("U")), (f, "in2", out("V")), (f, "in3", out("Westerly"))], c3)
    g.node(
        "Mode",
        "ND_switch_color3",
        [
            (c3, "in1", out("Color")),
            (c3, "in2", out("OceanColor")),
            (c3, "in3", out("ProbeSlopes")),
            (c3, "in4", out("ProbeWeight")),
            (c3, "in5", out("ProbeGrey")),
            (c3, "in6", out("ProbeCoords")),
            (f, "which", inp("ocean_mode")),
        ],
        c3,
    )
    g.node("UnlitSurface", "ND__unlit_surfaceshader", [(c3, "color", out("Mode")), (f, "opacity", 1.0)], "token")
    body = "\n".join(g.lines).rstrip() + "\n    }\n}\n"
    GRAPH.write_text(head.rstrip() + "\n\n" + body)
    nodes = len(re.findall(r'def Shader "', head + body))
    print(f"wrote {GRAPH.name}: {nodes} nodes, {len(inputs)} ocean inputs")


if __name__ == "__main__":
    sys.exit(main())
