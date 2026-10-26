#!/usr/bin/env python3
"""Builds GlobeHop's Earth imagery tiles (DATA-02, D-15) from one equirectangular image (docs/PRD.md §6.4).

The source is NASA Earth Observatory's Blue Marble: Next Generation with Topography and Bathymetry, December 2004
(world.topo.bathy.200412.3x21600x10800.jpg). Any 2:1 equirectangular JPEG or PNG at least 5,400 px wide works; below
21,600 px the t2 level is skipped. Writes t0 (two 2048 px hemispheres), t1 (4 x 8 tiles of 45 degrees) and t2
(12 x 24 tiles of 15 degrees) at 1024 px, plus manifest.json. Needs Pillow 10 or later (tools/.venv).

    tools/.venv/bin/python -I tools/build_basemap.py --src tools/input/basemap/<file> --out app/src/main/assets/basemap
    tools/.venv/bin/python -I tools/build_basemap.py --self-test --out app/src/main/assets/basemap
"""

import argparse
import json
import os
import shutil
import sys

from PIL import Image

CREDIT = "NASA Earth Observatory — Blue Marble: Next Generation"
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


def load(src):
    """The source as RGB, padded with WRAP_PX wrapped columns on each side."""
    Image.MAX_IMAGE_PIXELS = None
    image = Image.open(src)
    width, height = image.size
    if width != 2 * height:
        sys.exit("the source must be 2:1 equirectangular, got %d x %d" % (width, height))
    if width < MIN_WIDTH:
        sys.exit("the source must be at least %d px wide, got %d" % (MIN_WIDTH, width))
    image = image.convert("RGB")
    padded = Image.new("RGB", (width + 2 * WRAP_PX, height))
    padded.paste(image, (WRAP_PX, 0))
    padded.paste(image.crop((width - WRAP_PX, 0, width, height)), (0, 0))
    padded.paste(image.crop((0, 0, WRAP_PX, height)), (width + WRAP_PX, 0))
    return padded, width, height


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


def build(src, out_dir, quality):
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
        "version": 1,
        "source": os.path.basename(src),
        "sourceWidth": width,
        "sourceHeight": height,
        "credit": CREDIT,
        "levels": levels,
    }
    with open(os.path.join(out_dir, MANIFEST_NAME), "w", encoding="utf-8", newline="\n") as f:
        f.write(json.dumps(manifest, ensure_ascii=False, separators=(",", ":")) + "\n")
    print("wrote %s (quality %d)" % (os.path.join(out_dir, MANIFEST_NAME), quality))


def tile_names(level):
    if level["id"] == "t0":
        return [name + ".jpg" for name, _ in HEMISPHERES]
    return ["r%d_c%d.jpg" % (row, col) for row in range(level["rows"]) for col in range(level["cols"])]


def self_test(out_dir):
    """Reads the outputs back and checks them (§6.4). Returns the list of failures."""
    failures = []
    with open(os.path.join(out_dir, MANIFEST_NAME), encoding="utf-8") as f:
        manifest = json.load(f)
    if manifest.get("version") != 1 or manifest.get("credit") != CREDIT:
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

    total = 0
    for root, _, files in os.walk(out_dir):
        total += sum(os.path.getsize(os.path.join(root, name)) for name in files)
    if total > MAX_TOTAL_BYTES:
        failures.append("total %d bytes, over %d (rerun with --quality 75)" % (total, MAX_TOTAL_BYTES))
    print("self-test: tiles %s, total %d bytes (%.1f MB)" % (counts, total, total / 1e6))
    return failures


def main():
    parser = argparse.ArgumentParser(description="Build GlobeHop's Earth imagery tiles from one equirectangular image.")
    parser.add_argument("--src", help="a 2:1 equirectangular JPEG or PNG, at least 5,400 px wide")
    parser.add_argument("--out", default=os.path.join("app", "src", "main", "assets", "basemap"))
    parser.add_argument("--quality", type=int, default=DEFAULT_QUALITY, help="JPEG quality (default 82)")
    parser.add_argument("--self-test", action="store_true", help="check the outputs in --out")
    args = parser.parse_args()

    if args.src:
        build(args.src, args.out, args.quality)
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
