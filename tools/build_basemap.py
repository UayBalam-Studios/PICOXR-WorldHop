#!/usr/bin/env python3
"""Builds GlobeHop's Earth imagery and terrain (DATA-02, D-15, D45, D48) from equirectangular images (docs/PRD.md §6.4).

Imagery: NASA Earth Observatory's Blue Marble: Next Generation, December 2004, without painted relief
(world.200412.3x21600x10800.jpg, D45; the app lights the relief itself). Any 2:1 equirectangular JPEG or PNG at least
5,400 px wide works. Writes t0 (two 2048 px hemispheres, the fallback) and manifest.json (version 3).

Terrain (D45, with --elevation and --depth): the GEBCO elevation (0-6400 m) and depth (0-8000 m) images NASA made for the
same series (gebco_08_rev_elev_21600x10800.tif, gebco_08_rev_bath_21600x10800.tif), pixel-aligned with the imagery.
Writes terrain/t0.png (2048 x 1024), 8-bit gray, one signed square-root code per pixel: water
127 - round(127 * sqrt(depth / 8000)), land 128 + round(127 * sqrt(height / 6400)), so any code below 128 is water and
the steps are finest near sea level. Lakes above sea level are land at their surface. With --ocean-from (today's
topography-and-bathymetry imagery, world.topo.bathy.200412), the manifest also gets an ocean ramp: per depth code, that
image's mean ocean colour less the imagery's, in linear light, which the app adds to the water so the plain map's black
oceans show their depths. Needs Pillow 10 or later (tools/.venv).

The sharp globe (D48), in three steps: --sharp writes its sources (the imagery at 16384 x 8192 and the codes at
8192 x 4096) into a git-ignored folder; `./gradlew :core:sharpRelief` turns the codes into relief.png with the app's own
TerrainSlopes; --sharp-ktx compresses both with Xcode's TextureConverter into <out>/sharp/ (ASTC with full mip chains),
checks them (coasts, slopes, colours, the ±180 degree seam) and records them in the manifest.

    tools/.venv/bin/python -I tools/build_basemap.py --src tools/input/basemap/<imagery> \
        --elevation tools/input/basemap/<elevation> --depth tools/input/basemap/<depth> \
        --ocean-from tools/input/basemap/<topo-bathy imagery> --out app/src/main/assets/basemap
    tools/.venv/bin/python -I tools/build_basemap.py --sharp tools/input/sharp --src tools/input/basemap/<imagery> \
        --elevation tools/input/basemap/<elevation> --depth tools/input/basemap/<depth>
    ./gradlew :core:sharpRelief
    tools/.venv/bin/python -I tools/build_basemap.py --sharp-ktx tools/input/sharp --out app/src/main/assets/basemap
    tools/.venv/bin/python -I tools/build_basemap.py --self-test --out app/src/main/assets/basemap
"""

import argparse
import hashlib
import json
import math
import os
import shutil
import struct
import subprocess
import sys

from PIL import Image, ImageChops, ImageMath, ImageStat

# The sources and the sharp textures are large on purpose (21600 x 10800, 16384 x 8192).
Image.MAX_IMAGE_PIXELS = None

CREDIT = "NASA Earth Observatory — Blue Marble: Next Generation"
TERRAIN_CREDIT = "NASA Earth Observatory, from GEBCO (British Oceanographic Data Centre)"
MANIFEST_NAME = "manifest.json"
MIN_WIDTH = 5400
DEFAULT_QUALITY = 82
MANIFEST_VERSION = 3  # D48: t0, terrain/t0 and the sharp globe; t1, t2 and terrain/t1 are gone.
# PERF-09 as D48 amends it (the human's choice, 2026-11-20): the sharp textures are about 124 MB of assets/basemap/.
MAX_TOTAL_BYTES = 130_000_000

# Columns copied from the opposite edge on each side, so tiles at ±180 degrees resample across the seam.
WRAP_PX = 64

T0 = {"id": "t0", "tiles": 2, "px": 2048}
HEMISPHERES = (("west", -180), ("east", 0))

# The terrain (D45).
TERRAIN_DIR = "terrain"
LAND_MAX_M = 6400.0
SEA_MAX_M = 8000.0
TERRAIN_T0 = {"width": 2048, "height": 1024}
T0_BANDS = 16  # t0 is built in 16 bands of rows, to keep the float images small.
ENCODING = "sqrt"
# The shore's pixels that are neither land nor depth are water when the imagery is water's colour there.
WATER_BLUE_MARGIN = 5  # blue at least green - 5 …
WATER_MAX_LUMA = 60  # … and darker than this (luma 0.30 R + 0.59 G + 0.11 B).
# The ocean ramp's stops: depth codes, finer near the shore.
RAMP_CODES = (0, 16, 32, 48, 64, 80, 96, 108, 116, 122, 126, 127)
RAMP_WINDOW = 2  # each stop averages the codes within this distance
RAMP_BANDS = 32  # latitude bands for the area weighting

# Self-test places: (name, lat, lon, lowest code, highest code), read from terrain/t0.png.
TERRAIN_CHECKS = (
    ("Everest", 27.988, 86.925, 240, 255),
    ("Titicaca", -15.80, -69.40, 220, 232),
    ("Kansas", 38.50, -98.00, 150, 175),
    ("Mid-Pacific", 0.0, -150.0, 15, 50),
    ("Challenger Deep", 11.373, 142.592, 0, 12),
    ("Grand Banks", 45.0, -51.0, 105, 127),
)
WATER_SHARE = (0.69, 0.73)  # the area-weighted share of water at t0

# One sharp globe (D48): the whole globe at one detail, which TextureConverter compresses for the GPU (ASTC, a full mip
# chain each, box-filtered and wrapped round the ±180 degree seam). The app reads the same names and sizes from the
# manifest's "sharp" section.
SHARP_IMAGERY = {"width": 16384, "height": 8192}
SHARP_TERRAIN = {"width": 8192, "height": 4096}
SHARP_DIR = "sharp"
SHARP_SLOPE_MAX = 0.3  # :core's ReliefConfig.SLOPE_MAX_SHARP, which `:core:sharpRelief` writes the slopes with.
CONVERTER = ["xcrun", "TextureConverter", "--compressor=ARM", "--mipmap_filter=Box", "--wrap_mode=Repeat", "--compression_quality=Production"]
# The imagery goes to Display P3, the SDK's working colour space (D48): a Bitmap texture is turned from sRGB into it
# when sampled, but a KTX texture isn't in the Shader Graph, where sRGB values would show as P3's, a little too saturated.
# So the KTX holds P3 values and the app tags it DISPLAY_P3. The relief is data: no gamut, raw.
SHARP_IMAGERY_GAMUT = "DisplayP3"
SHARP_TEXTURES = (
    # (name in the manifest, source in the --sharp folder, file under --out, size, converter options, GL internal format)
    ("imagery", "earth.png", SHARP_DIR + "/earth.ktx", SHARP_IMAGERY,
     ["--compression_format=ASTC6x6", "--srgb_format", "--gamut_in=sRGB", "--gamut_out=" + SHARP_IMAGERY_GAMUT], 0x93D4),
    ("relief", "relief.png", SHARP_DIR + "/relief.ktx", SHARP_TERRAIN, ["--compression_format=ASTC4x4", "--channel_weighting=Linear"], 0x93B0),
)
SHARP_FORMATS = {0x93D4: "ASTC6x6_SRGB", 0x93B0: "ASTC4x4"}
# The gates --sharp-ktx checks on the decoded textures (D48's spike measured 45 dB, 1.5 levels, 0.15% and 2.3 codes).
SHARP_MIN_PSNR_DB = 40.0  # the imagery's base level against its source, luma
SHARP_MAX_T0_DIFF = 3.0  # the imagery's mip 2 against t0, mean absolute difference per channel
SHARP_MAX_FLIPS = 0.005  # the relief's pixels whose code crossed sea level
SHARP_MAX_SLOPE_RMS = 2.5  # the relief's slope error on land, in codes
SHARP_MAX_SEAM_RATIO = 1.5  # column 0 against the last column, decoded, over the source's own step there


def load(src):
    """The source as RGB, padded with WRAP_PX wrapped columns on each side."""
    image = Image.open(src)
    width, height = image.size
    if width != 2 * height:
        sys.exit("the source must be 2:1 equirectangular, got %d x %d" % (width, height))
    if width < MIN_WIDTH:
        sys.exit("the source must be at least %d px wide, got %d" % (MIN_WIDTH, width))
    return pad(image.convert("RGB")), width, height


def pad(image):
    width, height = image.size
    padded = Image.new(image.mode, (width + 2 * WRAP_PX, height))
    padded.paste(image, (WRAP_PX, 0))
    padded.paste(image.crop((width - WRAP_PX, 0, width, height)), (0, 0))
    padded.paste(image.crop((0, 0, WRAP_PX, height)), (width + WRAP_PX, 0))
    return padded


def load_gray(path, width, height, what):
    """An 8-bit gray image the imagery's size, padded like it."""
    image = Image.open(path)
    if image.size != (width, height):
        sys.exit("the %s image must be %d x %d like the imagery, got %d x %d" % (what, width, height, *image.size))
    if image.mode != "L":
        sys.exit("the %s image must be 8-bit gray, got mode %s" % (what, image.mode))
    return pad(image)


def cut(padded, width, height, lon_west, lat_north, deg_w, deg_h, px):
    """The px x px tile covering deg_w x deg_h degrees from (lat_north, lon_west), resampled with LANCZOS."""
    ppd_x = width / 360.0
    ppd_y = height / 180.0
    x0 = WRAP_PX + (lon_west + 180.0) * ppd_x
    y0 = (90.0 - lat_north) * ppd_y
    box = (x0, y0, x0 + deg_w * ppd_x, y0 + deg_h * ppd_y)
    return padded.resize((px, px), Image.Resampling.LANCZOS, box=box)


def save(tile, path, quality):
    tile.save(path, "JPEG", quality=quality, optimize=True, subsampling=2)  # subsampling 2 is 4:2:0.


def terrain_fields(elev, bath, color, box):
    """Land (1/0), land height (m) and water depth (m) as float images over an integer pixel box of the padded sources.

    Land is any elevation; with none, any depth is water; with neither (the shore within half a step of sea level),
    the imagery's colour decides."""
    e, d = elev.crop(box), bath.crop(box)
    r, g, b = color.crop(box).split()
    land = ImageMath.lambda_eval(
        lambda a: (a["e"] > 0)
        | ((a["d"] == 255) & ((a["b"] < a["g"] - WATER_BLUE_MARGIN) | ((a["r"] * 30 + a["g"] * 59 + a["b"] * 11) >= WATER_MAX_LUMA * 100))),
        e=e, d=d, r=r, g=g, b=b,
    ).convert("F")
    height = ImageMath.lambda_eval(lambda a: a["float"](a["e"]) * (LAND_MAX_M / 255.0) * a["l"], e=e, l=land)
    depth = ImageMath.lambda_eval(lambda a: (255.0 - a["float"](a["d"])) * (SEA_MAX_M / 255.0) * (1.0 - a["l"]), d=d, l=land)
    return land, height, depth


def terrain_code(land, height, depth):
    """The signed square-root code from pixel means: land where at least half the pixel is land, at its land's mean
    height; else water at its water's mean depth."""
    return ImageMath.lambda_eval(
        lambda a: (a["lf"] >= 0.5)
        * (128 + a["int"]((a["min"](a["h"] / a["max"](a["lf"], 1e-6), LAND_MAX_M) * (1.0 / LAND_MAX_M)) ** 0.5 * 127.0 + 0.5))
        + (a["lf"] < 0.5)
        * (127 - a["int"]((a["min"](a["d"] / a["max"](1.0 - a["lf"], 1e-6), SEA_MAX_M) * (1.0 / SEA_MAX_M)) ** 0.5 * 127.0 + 0.5)),
        lf=land, h=height, d=depth,
    ).convert("L")


def terrain_cut(sources, box, size):
    """The code image of the padded sources' pixel box (fractional), averaged with BOX to size."""
    elev, bath, color = sources
    x0, y0 = math.floor(box[0]) - 1, max(0, math.floor(box[1]) - 1)
    x1, y1 = math.ceil(box[2]) + 1, min(elev.height, math.ceil(box[3]) + 1)
    land, height, depth = terrain_fields(elev, bath, color, (x0, y0, x1, y1))
    sub = (box[0] - x0, box[1] - y0, box[2] - x0, box[3] - y0)
    return terrain_code(*(im.resize(size, Image.Resampling.BOX, box=sub) for im in (land, height, depth)))


def code_meters(code):
    """A code's height above sea level in meters: negative for water's depth."""
    if code >= 128:
        return ((code - 128) / 127.0) ** 2 * LAND_MAX_M
    return -(((127 - code) / 127.0) ** 2) * SEA_MAX_M


def srgb_to_linear(v):
    c = v / 255.0
    return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def ocean_ramp(code, imagery, reference):
    """Per stop in RAMP_CODES: the reference's mean ocean colour less the imagery's, in linear light, weighted by area.

    code is the t0 code (2048 x 1024); imagery and reference are the colour images at the same size."""
    lin = [srgb_to_linear(v) for v in range(256)]
    width, height = code.size
    band_h = height // RAMP_BANDS
    sums = {c: [0.0, [0.0] * 3, [0.0] * 3] for c in range(128)}  # weight, reference rgb, imagery rgb
    for band in range(RAMP_BANDS):
        y0 = band * band_h
        weight = math.cos(math.radians(90.0 - (y0 + band_h / 2.0) * 180.0 / height))
        box = (0, y0, width, y0 + band_h)
        codes, ref, img = code.crop(box), reference.crop(box), imagery.crop(box)
        counts = codes.histogram()
        for c in range(128):
            if not counts[c]:
                continue
            mask = codes.point(lambda v, c=c: 255 if v == c else 0)
            for image, slot in ((ref, 1), (img, 2)):
                hist = image.histogram(mask)
                for ch in range(3):
                    sums[c][slot][ch] += weight * sum(n * lin[v] for v, n in enumerate(hist[ch * 256:(ch + 1) * 256]) if n)
            sums[c][0] += weight * counts[c]
    stops = []
    for stop in RAMP_CODES:
        near = [c for c in range(max(0, stop - RAMP_WINDOW), min(127, stop + RAMP_WINDOW) + 1) if sums[c][0] > 0]
        weight = sum(sums[c][0] for c in near)
        rgb = [max(0.0, sum(sums[c][1][ch] - sums[c][2][ch] for c in near) / weight) if weight else 0.0 for ch in range(3)]
        stops.append([stop] + [round(v, 4) for v in rgb])
    return stops


def build_terrain(out_dir, sources, width, height):
    """terrain/t0.png; returns its code image."""
    shutil.rmtree(os.path.join(out_dir, TERRAIN_DIR), ignore_errors=True)
    os.makedirs(os.path.join(out_dir, TERRAIN_DIR))
    t0 = Image.new("L", (TERRAIN_T0["width"], TERRAIN_T0["height"]))
    rows = height // T0_BANDS
    out_rows = TERRAIN_T0["height"] // T0_BANDS
    for band in range(T0_BANDS):
        y0 = band * rows
        box = (WRAP_PX, y0, WRAP_PX + width, y0 + rows)
        t0.paste(terrain_cut(sources, box, (TERRAIN_T0["width"], out_rows)), (0, band * out_rows))
    t0.save(os.path.join(out_dir, TERRAIN_DIR, "t0.png"), optimize=True)
    print("terrain t0: %d x %d" % (TERRAIN_T0["width"], TERRAIN_T0["height"]))
    return t0


def read_manifest(out_dir):
    path = os.path.join(out_dir, MANIFEST_NAME)
    if not os.path.exists(path):
        return None
    with open(path, encoding="utf-8") as f:
        return json.load(f)


def write_manifest(out_dir, manifest):
    with open(os.path.join(out_dir, MANIFEST_NAME), "w", encoding="utf-8", newline="\n") as f:
        f.write(json.dumps(manifest, ensure_ascii=False, separators=(",", ":")) + "\n")


def build(src, out_dir, quality, elevation=None, depth=None, ocean_from=None):
    padded, width, height = load(src)
    for level in ("t0", "t1", "t2"):
        shutil.rmtree(os.path.join(out_dir, level), ignore_errors=True)
    os.makedirs(os.path.join(out_dir, "t0"), exist_ok=True)

    for name, lon_west in HEMISPHERES:
        save(cut(padded, width, height, lon_west, 90, 180, 180, T0["px"]), os.path.join(out_dir, "t0", name + ".jpg"), quality)
    print("t0: 2 hemispheres at %d px" % T0["px"])

    manifest = {
        "version": MANIFEST_VERSION,
        "source": os.path.basename(src),
        "sourceWidth": width,
        "sourceHeight": height,
        "credit": CREDIT,
        "levels": [T0],
    }
    if elevation:
        sources = (load_gray(elevation, width, height, "elevation"), load_gray(depth, width, height, "depth"), padded)
        t0 = build_terrain(out_dir, sources, width, height)
        terrain = {
            "encoding": ENCODING,
            "landMaxM": int(LAND_MAX_M),
            "seaMaxM": int(SEA_MAX_M),
            "t0": TERRAIN_T0,
            "sources": [os.path.basename(elevation), os.path.basename(depth)],
            "credit": TERRAIN_CREDIT,
        }
        if ocean_from:
            size = (TERRAIN_T0["width"], TERRAIN_T0["height"])
            imagery = Image.open(src).convert("RGB").resize(size, Image.Resampling.BOX)
            reference = Image.open(ocean_from)
            if reference.size != (width, height):
                sys.exit("the --ocean-from image must be %d x %d like the imagery, got %d x %d" % (width, height, *reference.size))
            terrain["oceanRamp"] = ocean_ramp(t0, imagery, reference.convert("RGB").resize(size, Image.Resampling.BOX))
            terrain["oceanFrom"] = os.path.basename(ocean_from)
            print("ocean ramp: %s" % terrain["oceanRamp"])
        manifest["terrain"] = terrain
    else:
        shutil.rmtree(os.path.join(out_dir, TERRAIN_DIR), ignore_errors=True)
    # The sharp globe's section stays: --sharp-ktx writes it, and this build doesn't touch the textures.
    previous = read_manifest(out_dir)
    if previous and "sharp" in previous:
        manifest["sharp"] = previous["sharp"]
    write_manifest(out_dir, manifest)
    print("wrote %s (quality %d)" % (os.path.join(out_dir, MANIFEST_NAME), quality))


def build_sharp_inputs(src, sharp_dir, elevation=None, depth=None):
    """The sharp globe's sources (D48), in sharp_dir: earth.png, the imagery at SHARP_IMAGERY resampled with LANCZOS
    across the ±180° seam, and codes.png, the terrain codes at SHARP_TERRAIN averaged like terrain/t0."""
    padded, width, height = load(src)
    os.makedirs(sharp_dir, exist_ok=True)
    size = (SHARP_IMAGERY["width"], SHARP_IMAGERY["height"])
    earth = padded.resize(size, Image.Resampling.LANCZOS, box=(WRAP_PX, 0, WRAP_PX + width, height))
    earth.save(os.path.join(sharp_dir, "earth.png"), compress_level=1)
    print("sharp imagery: %d x %d" % size)
    if not elevation:
        return
    sources = (load_gray(elevation, width, height, "elevation"), load_gray(depth, width, height, "depth"), padded)
    codes = Image.new("L", (SHARP_TERRAIN["width"], SHARP_TERRAIN["height"]))
    rows = height // T0_BANDS
    out_rows = SHARP_TERRAIN["height"] // T0_BANDS
    for band in range(T0_BANDS):
        y0 = band * rows
        box = (WRAP_PX, y0, WRAP_PX + width, y0 + rows)
        codes.paste(terrain_cut(sources, box, (SHARP_TERRAIN["width"], out_rows)), (0, band * out_rows))
    codes.save(os.path.join(sharp_dir, "codes.png"), compress_level=1)
    print("sharp terrain codes: %d x %d" % (SHARP_TERRAIN["width"], SHARP_TERRAIN["height"]))


KTX_IDENTIFIER = b"\xabKTX 11\xbb\r\n\x1a\n"


def read_ktx(path, levels=()):
    """A KTX 1.1 file's header and the bytes of the mip levels in levels: (header, {level: (width, height, data)})."""
    with open(path, "rb") as f:
        head = f.read(64)
        if head[:12] != KTX_IDENTIFIER:
            raise ValueError("%s is not KTX 1.1" % path)
        fields = struct.unpack_from("<13I", head, 12)
        if fields[0] != 0x04030201:
            raise ValueError("%s is big-endian" % path)
        internal, width, height, mips, kv_bytes = fields[4], fields[6], fields[7], fields[11], fields[12]
        kv = f.read(kv_bytes)
        out = {}
        for level in range(max(1, mips)):
            size = struct.unpack("<I", f.read(4))[0]
            if level in levels:
                out[level] = (max(1, width >> level), max(1, height >> level), f.read(size))
            else:
                f.seek(size, 1)
            f.seek(3 - (size + 3) % 4, 1)
    version = kv.split(b"TC_Version\x00", 1)[1].split(b"\x00", 1)[0].decode("ascii", "replace") if b"TC_Version\x00" in kv else ""
    return {"glInternalFormat": internal, "width": width, "height": height, "mips": mips, "converter": version}, out


def sha256(path):
    digest = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            digest.update(chunk)
    return digest.hexdigest()


def full_chain(width, height):
    return max(width, height).bit_length()


def decoded(ktx_path, work_path, levels):
    """The RGBA8 images of the given mip levels of a compressed KTX, through TextureConverter's decoder."""
    if os.path.exists(work_path):
        os.remove(work_path)
    subprocess.run(["xcrun", "TextureConverter", "--mode=Decompress", "--decompression_format=RGBA8", "--max_mipmaps=0", "--decompressed=" + work_path, ktx_path],
                   check=True, stdout=subprocess.DEVNULL)
    try:
        _, data = read_ktx(work_path, levels)
        return {level: Image.frombytes("RGBA", (w, h), raw) for level, (w, h, raw) in data.items()}
    finally:
        os.remove(work_path)


def histogram_rms(diff, mask=None):
    hist = diff.histogram(mask=mask) if mask else diff.histogram()
    n = sum(hist)
    return math.sqrt(sum(i * i * c for i, c in enumerate(hist)) / n) if n else 0.0


# Linear Display P3 to linear sRGB (the inverse of the sRGB -> P3 matrix).
P3_TO_SRGB = ((1.2249401, -0.2249404, 0.0), (-0.0420569, 1.0420571, 0.0), (-0.0196376, -0.0786361, 1.0982735))


def p3_to_srgb(image):
    """An sRGB-encoded RGB image of a Display P3-encoded one (both with the sRGB transfer curve, its linear toe
    ignored: about a level for the darkest pixels), for the gates."""
    linear = [ImageMath.lambda_eval(lambda a: ((a["v"] / 255.0 + 0.055) / 1.055) ** 2.4, v=band.convert("F")) for band in image.convert("RGB").split()]
    out = []
    for row in P3_TO_SRGB:
        mixed = ImageMath.lambda_eval(
            lambda a, row=row: a["max"](a["min"](a["r"] * row[0] + a["g"] * row[1] + a["b"] * row[2], 1.0), 0.0),
            r=linear[0], g=linear[1], b=linear[2],
        )
        out.append(ImageMath.lambda_eval(lambda a: a["l"] ** (1 / 2.4) * (1.055 * 255.0) - 0.055 * 255.0 + 0.5, l=mixed).convert("L"))
    return Image.merge("RGB", out)


def seam_step(image):
    """The mean step between column 0 and the last column: across the ±180 degree seam."""
    w, h = image.size
    left, right = image.crop((0, 0, 1, h)).convert("RGB"), image.crop((w - 1, 0, w, h)).convert("RGB")
    return sum(ImageStat.Stat(ImageChops.difference(left, right)).mean) / 3.0


def sharp_gates(sharp_dir, out_dir):
    """Decodes the sharp textures and checks them against their sources (D48). Returns the list of failures."""
    failures = []
    # The imagery: the base level against earth.png, mip 2 against t0, and the seam.
    levels = decoded(os.path.join(out_dir, SHARP_DIR, "earth.ktx"), os.path.join(sharp_dir, "earth_decoded.ktx"), {0, 2})
    source = Image.open(os.path.join(sharp_dir, "earth.png")).convert("RGB")
    base = levels[0].convert("RGB")
    squared = count = 0
    for band in range(8):
        box = (0, band * source.height // 8, source.width, band * source.height // 8 + 64)
        hist = ImageChops.difference(source.crop(box), p3_to_srgb(base.crop(box))).convert("L").histogram()
        squared += sum(i * i * c for i, c in enumerate(hist))
        count += sum(hist)
    psnr = 10 * math.log10(255.0 * 255.0 / max(squared / count, 1e-9))
    t0 = Image.new("RGB", (2 * T0["px"], T0["px"]))
    for i, (name, _) in enumerate(HEMISPHERES):
        with Image.open(os.path.join(out_dir, "t0", name + ".jpg")) as half:
            t0.paste(half.convert("RGB"), (i * T0["px"], 0))
    mip2 = p3_to_srgb(levels[2])
    t0_diff = max(ImageStat.Stat(ImageChops.difference(mip2.resize(t0.size, Image.Resampling.BOX), t0)).mean)
    seam, seam_source = seam_step(base), seam_step(source)
    print("sharp imagery: base PSNR %.1f dB, mip 2 against t0 %.2f, seam step %.2f (source %.2f)" % (psnr, t0_diff, seam, seam_source))
    if psnr < SHARP_MIN_PSNR_DB:
        failures.append("sharp imagery PSNR %.1f dB, under %.1f" % (psnr, SHARP_MIN_PSNR_DB))
    if t0_diff > SHARP_MAX_T0_DIFF:
        failures.append("sharp imagery differs from t0 by %.2f, over %.1f" % (t0_diff, SHARP_MAX_T0_DIFF))
    if seam > SHARP_MAX_SEAM_RATIO * seam_source + 1.0:
        failures.append("sharp imagery seam step %.2f against the source's %.2f" % (seam, seam_source))
    del levels, source, base, mip2

    # The relief: the codes that crossed sea level, the slopes' error on land, and the seam.
    relief = Image.open(os.path.join(sharp_dir, "relief.png")).convert("RGBA")
    dec = decoded(os.path.join(out_dir, SHARP_DIR, "relief.ktx"), os.path.join(sharp_dir, "relief_decoded.ktx"), {0})[0]
    sr, sg, sb, _ = relief.split()
    dr, dg, db, _ = dec.split()
    land = sb.point(lambda v: 255 if v >= 128 else 0)
    flips = ImageChops.difference(sb.point(lambda v: 255 if v < 128 else 0), db.point(lambda v: 255 if v < 128 else 0)).histogram()[255]
    share = flips / float(relief.width * relief.height)
    east, north = histogram_rms(ImageChops.difference(sr, dr), land), histogram_rms(ImageChops.difference(sg, dg), land)
    seam, seam_source = seam_step(dec), seam_step(relief)
    print("sharp relief: %.3f%% of pixels crossed sea level, slope RMS on land %.2f east %.2f north, seam step %.2f (source %.2f)"
          % (100 * share, east, north, seam, seam_source))
    if share > SHARP_MAX_FLIPS:
        failures.append("sharp relief: %.3f%% of pixels crossed sea level, over %.1f%%" % (100 * share, 100 * SHARP_MAX_FLIPS))
    if max(east, north) > SHARP_MAX_SLOPE_RMS:
        failures.append("sharp relief slope RMS %.2f, over %.1f codes" % (max(east, north), SHARP_MAX_SLOPE_RMS))
    if seam > SHARP_MAX_SEAM_RATIO * seam_source + 1.0:
        failures.append("sharp relief seam step %.2f against the source's %.2f" % (seam, seam_source))
    return failures


def build_sharp_ktx(sharp_dir, out_dir):
    """Compresses the sharp globe's sources into <out>/sharp/, checks them and records them in the manifest (D48)."""
    manifest = read_manifest(out_dir)
    if manifest is None:
        sys.exit("%s has no manifest: run the main build first" % out_dir)
    os.makedirs(os.path.join(out_dir, SHARP_DIR), exist_ok=True)
    section = {}
    for name, source, file, size, options, internal in SHARP_TEXTURES:
        src_path = os.path.join(sharp_dir, source)
        if not os.path.exists(src_path):
            sys.exit("%s missing: run --sharp%s first" % (src_path, " and :core:sharpRelief" if name == "relief" else ""))
        with Image.open(src_path) as image:
            if image.size != (size["width"], size["height"]):
                sys.exit("%s is %d x %d, expected %d x %d" % (src_path, *image.size, size["width"], size["height"]))
        out_path = os.path.join(out_dir, file)
        subprocess.run(CONVERTER + options + ["--output=" + out_path, src_path], check=True, stdout=subprocess.DEVNULL)
        header, _ = read_ktx(out_path)
        expected = (internal, size["width"], size["height"], full_chain(size["width"], size["height"]))
        if (header["glInternalFormat"], header["width"], header["height"], header["mips"]) != expected:
            sys.exit("%s: format 0x%X, %d x %d, %d mips; expected 0x%X, %d x %d, %d mips" % (out_path, header["glInternalFormat"], header["width"], header["height"], header["mips"], *expected))
        section[name] = {
            "file": file,
            "width": size["width"],
            "height": size["height"],
            "format": SHARP_FORMATS[internal],
            "gamut": SHARP_IMAGERY_GAMUT if name == "imagery" else "none",
            "glInternalFormat": internal,
            "mips": header["mips"],
            "bytes": os.path.getsize(out_path),
            "sha256": sha256(out_path),
        }
        print("%s: %s %d x %d, %d mips, %d bytes" % (file, SHARP_FORMATS[internal], size["width"], size["height"], header["mips"], section[name]["bytes"]))
        converter = header["converter"]
    section["relief"]["slopeMax"] = SHARP_SLOPE_MAX
    section["encoder"] = "TextureConverter %s: ARM ASTC, Box mips, Repeat, Production; the imagery sRGB to %s" % (converter, SHARP_IMAGERY_GAMUT)
    failures = sharp_gates(sharp_dir, out_dir)
    for failure in failures:
        print("FAIL " + failure)
    if failures:
        sys.exit(1)
    manifest["version"] = MANIFEST_VERSION
    manifest["sharp"] = section
    write_manifest(out_dir, manifest)
    print("wrote the sharp section of %s" % os.path.join(out_dir, MANIFEST_NAME))


def check_terrain(out_dir, terrain):
    """The terrain block, terrain/t0.png and its codes at known places. Returns the list of failures."""
    failures = []
    expected = {"encoding": ENCODING, "landMaxM": int(LAND_MAX_M), "seaMaxM": int(SEA_MAX_M), "t0": TERRAIN_T0, "credit": TERRAIN_CREDIT}
    for key, value in expected.items():
        if terrain.get(key) != value:
            failures.append("terrain %s: %r, expected %r" % (key, terrain.get(key), value))
    if "t1" in terrain:
        failures.append("terrain t1 in the manifest: D48 dropped terrain/t1")
    if len(terrain.get("sources", [])) != 2:
        failures.append("terrain sources: %r" % terrain.get("sources"))
    ramp = terrain.get("oceanRamp")
    if ramp is not None:
        if [stop[0] for stop in ramp] != list(RAMP_CODES):
            failures.append("ocean ramp codes %s, expected %s" % ([stop[0] for stop in ramp], list(RAMP_CODES)))
        elif any(len(stop) != 4 or not all(0.0 <= v <= 1.0 for v in stop[1:]) for stop in ramp):
            failures.append("ocean ramp values out of 0..1: %s" % ramp)
        elif not ramp[-1][3] >= ramp[-1][2] >= ramp[-1][1]:
            failures.append("the shore's ramp colour isn't blue: %s" % ramp[-1])

    terrain_dir = os.path.join(out_dir, TERRAIN_DIR)
    t0_path = os.path.join(terrain_dir, "t0.png")
    if not os.path.exists(t0_path):
        return failures + ["terrain/t0.png missing"]
    if extra := sorted(set(os.listdir(terrain_dir)) - {"t0.png"}):
        failures.append("terrain: unexpected files %s" % extra[:5])
    with Image.open(t0_path) as t0:
        if t0.format != "PNG" or t0.mode != "L" or t0.size != (TERRAIN_T0["width"], TERRAIN_T0["height"]):
            return failures + ["terrain/t0.png: %s %s %s" % (t0.format, t0.mode, t0.size)]
        # The area-weighted share of water.
        water = total = 0.0
        for y in range(0, t0.height, 4):
            weight = math.cos(math.radians(90.0 - (y + 0.5) * 180.0 / t0.height))
            row = t0.crop((0, y, t0.width, y + 1)).histogram()
            water += weight * sum(row[:128])
            total += weight * t0.width
        share = water / total
        if not WATER_SHARE[0] <= share <= WATER_SHARE[1]:
            failures.append("terrain t0 water share %.3f, expected %.2f..%.2f" % (share, *WATER_SHARE))
        print("self-test: terrain water share %.3f" % share)
        for name, lat, lon, low, high in TERRAIN_CHECKS:
            x = min(t0.width - 1, int((lon + 180.0) / 360.0 * t0.width))
            y = min(t0.height - 1, int((90.0 - lat) / 180.0 * t0.height))
            code = t0.getpixel((x, y))
            if not low <= code <= high:
                failures.append("terrain at %s: code %d (%+.0f m), expected %d..%d" % (name, code, code_meters(code), low, high))
            print("self-test: terrain at %-15s code %3d (%+6.0f m)" % (name, code, code_meters(code)))
    return failures


def check_sharp(out_dir, sharp):
    """The sharp section and the KTX files it names (D48). The files may be absent: they're git-ignored until the
    human accepts them, and the app falls back to t0 without them. Returns the list of failures."""
    failures = []
    names = [t[0] for t in SHARP_TEXTURES]
    for name, _, file, size, _, internal in SHARP_TEXTURES:
        entry = sharp.get(name)
        if not entry:
            failures.append("sharp %s missing from the manifest" % name)
            continue
        expected = {"file": file, "width": size["width"], "height": size["height"], "format": SHARP_FORMATS[internal],
                    "gamut": SHARP_IMAGERY_GAMUT if name == "imagery" else "none",
                    "glInternalFormat": internal, "mips": full_chain(size["width"], size["height"])}
        for key, value in expected.items():
            if entry.get(key) != value:
                failures.append("sharp %s %s: %r, expected %r" % (name, key, entry.get(key), value))
        path = os.path.join(out_dir, file)
        if not os.path.exists(path):
            print("self-test: %s absent (git-ignored until accepted; the app falls back to t0)" % file)
            continue
        header, _ = read_ktx(path)
        if (header["glInternalFormat"], header["width"], header["height"], header["mips"]) != (internal, size["width"], size["height"], expected["mips"]):
            failures.append("%s: format 0x%X, %d x %d, %d mips" % (file, header["glInternalFormat"], header["width"], header["height"], header["mips"]))
        if os.path.getsize(path) != entry.get("bytes") or sha256(path) != entry.get("sha256"):
            failures.append("%s doesn't match the manifest's bytes and sha256 (rerun --sharp-ktx)" % file)
        print("self-test: %s %s, %d bytes" % (file, entry.get("format"), os.path.getsize(path)))
    if sharp.get("relief", {}).get("slopeMax") != SHARP_SLOPE_MAX:
        failures.append("sharp relief slopeMax %r, expected %r" % (sharp.get("relief", {}).get("slopeMax"), SHARP_SLOPE_MAX))
    if extra := sorted(set(os.listdir(os.path.join(out_dir, SHARP_DIR))) - {os.path.basename(t[2]) for t in SHARP_TEXTURES}) if os.path.isdir(os.path.join(out_dir, SHARP_DIR)) else []:
        failures.append("sharp: unexpected files %s" % extra[:5])
    del names
    return failures


def self_test(out_dir):
    """Reads the outputs back and checks them (§6.4, D45, D48). Returns the list of failures."""
    failures = []
    manifest = read_manifest(out_dir) or {}
    if manifest.get("version") != MANIFEST_VERSION or manifest.get("credit") != CREDIT:
        failures.append("manifest version or credit: %s, %r" % (manifest.get("version"), manifest.get("credit")))
    if manifest.get("levels") != [T0]:
        failures.append("manifest levels %s, expected %s" % (manifest.get("levels"), [T0]))
    for gone in ("t1", "t2"):
        if os.path.isdir(os.path.join(out_dir, gone)):
            failures.append("%s/ present: D48 dropped it" % gone)

    t0_dir = os.path.join(out_dir, "t0")
    names = [name + ".jpg" for name, _ in HEMISPHERES]
    present = sorted(os.listdir(t0_dir)) if os.path.isdir(t0_dir) else []
    if extra := sorted(set(present) - set(names)):
        failures.append("t0: unexpected files %s" % extra[:5])
    for name in names:
        path = os.path.join(t0_dir, name)
        if not os.path.exists(path):
            failures.append("t0/%s missing" % name)
            continue
        with Image.open(path) as tile:
            if tile.format != "JPEG" or tile.size != (T0["px"], T0["px"]):
                failures.append("t0/%s: %s %s" % (name, tile.format, tile.size))
    terrain = manifest.get("terrain")
    if terrain:
        failures += check_terrain(out_dir, terrain)
    elif os.path.isdir(os.path.join(out_dir, TERRAIN_DIR)):
        failures.append("terrain present, but the manifest has no terrain")
    sharp = manifest.get("sharp")
    if sharp:
        failures += check_sharp(out_dir, sharp)
    else:
        print("self-test: no sharp section (the app draws t0)")

    total = 0
    for root, _, files in os.walk(out_dir):
        total += sum(os.path.getsize(os.path.join(root, name)) for name in files)
    if total > MAX_TOTAL_BYTES:
        failures.append("total %d bytes, over %d" % (total, MAX_TOTAL_BYTES))
    print("self-test: t0, terrain %s, sharp %s, total %d bytes (%.1f MB)" % ("yes" if terrain else "no", "yes" if sharp else "no", total, total / 1e6))
    return failures


def main():
    parser = argparse.ArgumentParser(description="Build GlobeHop's Earth imagery and terrain tiles from equirectangular images.")
    parser.add_argument("--src", help="the imagery: a 2:1 equirectangular JPEG or PNG, at least 5,400 px wide")
    parser.add_argument("--elevation", help="GEBCO elevation, 8-bit gray, 0-6400 m, the imagery's size (D45)")
    parser.add_argument("--depth", help="GEBCO depth, 8-bit gray, 255 = 0 m to 0 = 8000 m, the imagery's size (D45)")
    parser.add_argument("--ocean-from", help="topography-and-bathymetry imagery for the ocean ramp (D45)")
    parser.add_argument("--out", default=os.path.join("app", "src", "main", "assets", "basemap"))
    parser.add_argument("--quality", type=int, default=DEFAULT_QUALITY, help="JPEG quality (default 82)")
    parser.add_argument("--self-test", action="store_true", help="check the outputs in --out")
    parser.add_argument("--sharp", metavar="DIR", help="write the sharp globe's sources (D48) into DIR")
    parser.add_argument("--sharp-ktx", metavar="DIR", help="compress DIR's sharp sources into --out/sharp/ and record them (D48)")
    args = parser.parse_args()

    if bool(args.elevation) != bool(args.depth):
        parser.error("give --elevation and --depth together")
    if args.ocean_from and not args.elevation:
        parser.error("--ocean-from needs --elevation and --depth")
    if args.sharp:
        if not args.src:
            parser.error("--sharp needs --src")
        build_sharp_inputs(args.src, args.sharp, args.elevation, args.depth)
    elif args.sharp_ktx:
        build_sharp_ktx(args.sharp_ktx, args.out)
    elif args.src:
        build(args.src, args.out, args.quality, args.elevation, args.depth, args.ocean_from)
    elif not args.self_test:
        parser.error("give --src, --sharp, --sharp-ktx or --self-test")

    if args.self_test:
        failures = self_test(args.out)
        for failure in failures:
            print("FAIL " + failure)
        if failures:
            sys.exit(1)
        print("self-test OK")


if __name__ == "__main__":
    main()
