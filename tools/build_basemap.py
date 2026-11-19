#!/usr/bin/env python3
"""Builds GlobeHop's Earth imagery and terrain tiles (DATA-02, D-15, D45) from equirectangular images (docs/PRD.md §6.4).

Imagery: NASA Earth Observatory's Blue Marble: Next Generation, December 2004, without painted relief
(world.200412.3x21600x10800.jpg, D45; the app lights the relief itself). Any 2:1 equirectangular JPEG or PNG at least
5,400 px wide works; below 21,600 px the t2 level is skipped. Writes t0 (two 2048 px hemispheres), t1 (4 x 8 tiles of
45 degrees) and t2 (12 x 24 tiles of 15 degrees) at 1024 px, plus manifest.json.

Terrain (D45, with --elevation and --depth): the GEBCO elevation (0-6400 m) and depth (0-8000 m) images NASA made for the
same series (gebco_08_rev_elev_21600x10800.tif, gebco_08_rev_bath_21600x10800.tif), pixel-aligned with the imagery.
Writes terrain/t0.png (2048 x 1024) and terrain/t1/ (4 x 8 tiles of 45 degrees at 1024 px), 8-bit gray, one signed
square-root code per pixel: water 127 - round(127 * sqrt(depth / 8000)), land 128 + round(127 * sqrt(height / 6400)), so
any code below 128 is water and the steps are finest near sea level. Lakes above sea level are land at their surface.
With --ocean-from (today's topography-and-bathymetry imagery, world.topo.bathy.200412), the manifest also gets an ocean
ramp: per depth code, that image's mean ocean colour less the imagery's, in linear light, which the app adds to the
water so the plain map's black oceans show their depths. Needs Pillow 10 or later (tools/.venv).

    tools/.venv/bin/python -I tools/build_basemap.py --src tools/input/basemap/<imagery> \
        --elevation tools/input/basemap/<elevation> --depth tools/input/basemap/<depth> \
        --ocean-from tools/input/basemap/<topo-bathy imagery> --out app/src/main/assets/basemap
    tools/.venv/bin/python -I tools/build_basemap.py --self-test --out app/src/main/assets/basemap
"""

import argparse
import json
import math
import os
import shutil
import sys

from PIL import Image, ImageMath

CREDIT = "NASA Earth Observatory — Blue Marble: Next Generation"
TERRAIN_CREDIT = "NASA Earth Observatory, from GEBCO (British Oceanographic Data Centre)"
MANIFEST_NAME = "manifest.json"
MIN_WIDTH = 5400
T2_MIN_WIDTH = 21600
DEFAULT_QUALITY = 82
MAX_TOTAL_BYTES = 60_000_000  # PERF-09: assets/basemap/ at most 60 MB.

# Columns copied from the opposite edge on each side, so tiles at ±180 degrees resample across the seam.
WRAP_PX = 64

T0 = {"id": "t0", "tiles": 2, "px": 2048}
T1 = {"id": "t1", "rows": 4, "cols": 8, "deg": 45, "px": 1024}
T2 = {"id": "t2", "rows": 12, "cols": 24, "deg": 15, "px": 1024}
HEMISPHERES = (("west", -180), ("east", 0))

# The terrain (D45).
TERRAIN_DIR = "terrain"
LAND_MAX_M = 6400.0
SEA_MAX_M = 8000.0
TERRAIN_T0 = {"width": 2048, "height": 1024}
TERRAIN_T1 = {"rows": 4, "cols": 8, "deg": 45, "px": 1024}
T0_BANDS = 16  # t0 is built in 16 bands of rows, to keep the float images small.
ENCODING = "sqrt"
# The shore's pixels that are neither land nor depth are water when the imagery is water's colour there.
WATER_BLUE_MARGIN = 5  # blue at least green - 5 …
WATER_MAX_LUMA = 60  # … and darker than this (luma 0.30 R + 0.59 G + 0.11 B).
# The ocean ramp's stops: depth codes, finer near the shore.
RAMP_CODES = (0, 16, 32, 48, 64, 80, 96, 108, 116, 122, 126, 127)
RAMP_WINDOW = 2  # each stop averages the codes within this distance
RAMP_BANDS = 32  # latitude bands for the area weighting

# Self-test places: (name, lat, lon, lowest code, highest code), read from the t1 tiles.
TERRAIN_CHECKS = (
    ("Everest", 27.988, 86.925, 240, 255),
    ("Titicaca", -15.80, -69.40, 220, 232),
    ("Kansas", 38.50, -98.00, 150, 175),
    ("Mid-Pacific", 0.0, -150.0, 15, 50),
    ("Challenger Deep", 11.373, 142.592, 0, 12),
    ("Grand Banks", 45.0, -51.0, 105, 127),
)
WATER_SHARE = (0.69, 0.73)  # the area-weighted share of water at t0


def load(src):
    """The source as RGB, padded with WRAP_PX wrapped columns on each side."""
    Image.MAX_IMAGE_PIXELS = None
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
    """terrain/t0.png and terrain/t1/; returns the t0 code image."""
    shutil.rmtree(os.path.join(out_dir, TERRAIN_DIR), ignore_errors=True)
    t1_dir = os.path.join(out_dir, TERRAIN_DIR, "t1")
    os.makedirs(t1_dir)
    ppd = width / 360.0
    t0 = Image.new("L", (TERRAIN_T0["width"], TERRAIN_T0["height"]))
    rows = height // T0_BANDS
    out_rows = TERRAIN_T0["height"] // T0_BANDS
    for band in range(T0_BANDS):
        y0 = band * rows
        box = (WRAP_PX, y0, WRAP_PX + width, y0 + rows)
        t0.paste(terrain_cut(sources, box, (TERRAIN_T0["width"], out_rows)), (0, band * out_rows))
    t0.save(os.path.join(out_dir, TERRAIN_DIR, "t0.png"), optimize=True)
    print("terrain t0: %d x %d" % (TERRAIN_T0["width"], TERRAIN_T0["height"]))
    deg = TERRAIN_T1["deg"]
    for row in range(TERRAIN_T1["rows"]):
        for col in range(TERRAIN_T1["cols"]):
            x0 = WRAP_PX + col * deg * ppd
            y0 = row * deg * ppd
            tile = terrain_cut(sources, (x0, y0, x0 + deg * ppd, y0 + deg * ppd), (TERRAIN_T1["px"], TERRAIN_T1["px"]))
            tile.save(os.path.join(t1_dir, "r%d_c%d.png" % (row, col)), optimize=True)
    print("terrain t1: %d x %d tiles of %d degrees at %d px" % (TERRAIN_T1["rows"], TERRAIN_T1["cols"], deg, TERRAIN_T1["px"]))
    return t0


def build(src, out_dir, quality, elevation=None, depth=None, ocean_from=None):
    padded, width, height = load(src)
    for level in ("t0", "t1", "t2"):
        shutil.rmtree(os.path.join(out_dir, level), ignore_errors=True)
    os.makedirs(os.path.join(out_dir, "t0"), exist_ok=True)

    for name, lon_west in HEMISPHERES:
        save(cut(padded, width, height, lon_west, 90, 180, 180, T0["px"]), os.path.join(out_dir, "t0", name + ".jpg"), quality)
    print("t0: 2 hemispheres at %d px" % T0["px"])

    levels = [T0, T1]
    if width >= T2_MIN_WIDTH:
        levels.append(T2)
    else:
        print("t2 skipped: the source is %d px wide (t2 needs %d)" % (width, T2_MIN_WIDTH))
    for level in levels[1:]:
        level_dir = os.path.join(out_dir, level["id"])
        os.makedirs(level_dir, exist_ok=True)
        deg = level["deg"]
        for row in range(level["rows"]):
            for col in range(level["cols"]):
                tile = cut(padded, width, height, -180 + col * deg, 90 - row * deg, deg, deg, level["px"])
                save(tile, os.path.join(level_dir, "r%d_c%d.jpg" % (row, col)), quality)
        print("%s: %d x %d tiles of %d degrees at %d px" % (level["id"], level["rows"], level["cols"], deg, level["px"]))

    manifest = {
        "version": 2 if elevation else 1,
        "source": os.path.basename(src),
        "sourceWidth": width,
        "sourceHeight": height,
        "credit": CREDIT,
        "levels": levels,
    }
    if elevation:
        sources = (load_gray(elevation, width, height, "elevation"), load_gray(depth, width, height, "depth"), padded)
        t0 = build_terrain(out_dir, sources, width, height)
        terrain = {
            "encoding": ENCODING,
            "landMaxM": int(LAND_MAX_M),
            "seaMaxM": int(SEA_MAX_M),
            "t0": TERRAIN_T0,
            "t1": TERRAIN_T1,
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
    with open(os.path.join(out_dir, MANIFEST_NAME), "w", encoding="utf-8", newline="\n") as f:
        f.write(json.dumps(manifest, ensure_ascii=False, separators=(",", ":")) + "\n")
    print("wrote %s (quality %d)" % (os.path.join(out_dir, MANIFEST_NAME), quality))


def tile_names(level):
    if level["id"] == "t0":
        return [name + ".jpg" for name, _ in HEMISPHERES]
    return ["r%d_c%d.jpg" % (row, col) for row in range(level["rows"]) for col in range(level["cols"])]


def check_terrain(out_dir, terrain):
    """The terrain block, its files and its codes at known places. Returns the list of failures."""
    failures = []
    expected = {"encoding": ENCODING, "landMaxM": int(LAND_MAX_M), "seaMaxM": int(SEA_MAX_M), "t0": TERRAIN_T0, "t1": TERRAIN_T1, "credit": TERRAIN_CREDIT}
    for key, value in expected.items():
        if terrain.get(key) != value:
            failures.append("terrain %s: %r, expected %r" % (key, terrain.get(key), value))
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
    with Image.open(t0_path) as t0:
        if t0.format != "PNG" or t0.mode != "L" or t0.size != (TERRAIN_T0["width"], TERRAIN_T0["height"]):
            failures.append("terrain/t0.png: %s %s %s" % (t0.format, t0.mode, t0.size))
        else:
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

    names = ["r%d_c%d.png" % (row, col) for row in range(TERRAIN_T1["rows"]) for col in range(TERRAIN_T1["cols"])]
    t1_dir = os.path.join(terrain_dir, "t1")
    present = sorted(os.listdir(t1_dir)) if os.path.isdir(t1_dir) else []
    if sorted(set(present) - set(names)):
        failures.append("terrain/t1: unexpected files %s" % sorted(set(present) - set(names))[:5])
    for name in names:
        path = os.path.join(t1_dir, name)
        if not os.path.exists(path):
            failures.append("terrain/t1/%s missing" % name)
            continue
        with Image.open(path) as tile:
            if tile.format != "PNG" or tile.mode != "L" or tile.size != (TERRAIN_T1["px"], TERRAIN_T1["px"]):
                failures.append("terrain/t1/%s: %s %s %s" % (name, tile.format, tile.mode, tile.size))
    if extra := sorted(set(os.listdir(terrain_dir)) - {"t0.png", "t1"}):
        failures.append("terrain: unexpected files %s" % extra[:5])

    deg, px = TERRAIN_T1["deg"], TERRAIN_T1["px"]
    for name, lat, lon, low, high in TERRAIN_CHECKS:
        row, col = int((90.0 - lat) // deg), int((lon + 180.0) // deg)
        path = os.path.join(t1_dir, "r%d_c%d.png" % (row, col))
        if not os.path.exists(path):
            continue
        with Image.open(path) as tile:
            x = min(px - 1, int(((lon + 180.0) - col * deg) / deg * px))
            y = min(px - 1, int(((90.0 - lat) - row * deg) / deg * px))
            code = tile.getpixel((x, y))
        if not low <= code <= high:
            failures.append("terrain at %s: code %d (%+.0f m), expected %d..%d" % (name, code, code_meters(code), low, high))
        print("self-test: terrain at %-15s code %3d (%+6.0f m)" % (name, code, code_meters(code)))
    return failures


def self_test(out_dir):
    """Reads the outputs back and checks them (§6.4, D45). Returns the list of failures."""
    failures = []
    with open(os.path.join(out_dir, MANIFEST_NAME), encoding="utf-8") as f:
        manifest = json.load(f)
    terrain = manifest.get("terrain")
    if manifest.get("version") != (2 if terrain else 1) or manifest.get("credit") != CREDIT:
        failures.append("manifest version or credit: %s, %r" % (manifest.get("version"), manifest.get("credit")))
    levels = manifest.get("levels", [])
    expected = [T0, T1] + ([T2] if manifest.get("sourceWidth", 0) >= T2_MIN_WIDTH else [])
    if levels != expected:
        failures.append("manifest levels %s, expected %s" % (levels, expected))

    counts = {}
    for level in expected:
        level_dir = os.path.join(out_dir, level["id"])
        names = tile_names(level)
        present = sorted(os.listdir(level_dir)) if os.path.isdir(level_dir) else []
        extra = sorted(set(present) - set(names))
        if extra:
            failures.append("%s: unexpected files %s" % (level["id"], extra[:5]))
        counts[level["id"]] = 0
        for name in names:
            path = os.path.join(level_dir, name)
            if not os.path.exists(path):
                failures.append("%s/%s missing" % (level["id"], name))
                continue
            with Image.open(path) as tile:
                if tile.format != "JPEG" or tile.size != (level["px"], level["px"]):
                    failures.append("%s/%s: %s %s" % (level["id"], name, tile.format, tile.size))
            counts[level["id"]] += 1
    if not any(level["id"] == "t2" for level in expected) and os.path.isdir(os.path.join(out_dir, "t2")):
        failures.append("t2 tiles present, but the manifest has no t2 level")
    if terrain:
        failures += check_terrain(out_dir, terrain)
    elif os.path.isdir(os.path.join(out_dir, TERRAIN_DIR)):
        failures.append("terrain tiles present, but the manifest has no terrain")

    total = 0
    for root, _, files in os.walk(out_dir):
        total += sum(os.path.getsize(os.path.join(root, name)) for name in files)
    if total > MAX_TOTAL_BYTES:
        failures.append("total %d bytes, over %d (rerun with --quality 75)" % (total, MAX_TOTAL_BYTES))
    print("self-test: tiles %s, terrain %s, total %d bytes (%.1f MB)" % (counts, "yes" if terrain else "no", total, total / 1e6))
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
    args = parser.parse_args()

    if bool(args.elevation) != bool(args.depth):
        parser.error("give --elevation and --depth together")
    if args.ocean_from and not args.elevation:
        parser.error("--ocean-from needs --elevation and --depth")
    if args.src:
        build(args.src, args.out, args.quality, args.elevation, args.depth, args.ocean_from)
    elif not args.self_test:
        parser.error("give --src or --self-test")

    if args.self_test:
        failures = self_test(args.out)
        for failure in failures:
            print("FAIL " + failure)
        if failures:
            sys.exit(1)
        print("self-test OK")


if __name__ == "__main__":
    main()
