#!/usr/bin/env python3
"""Builds World Hop's app icon (D40) from the SVGs beside this file: PICO OS 6's layered icon and the flat icon.

The art is the GlobeHop Mockups canvas's "V2 · App icon" board. Writes, under --res (app/src/main/res):
- drawable/icon_3d_layer_0.png and icon_3d_layer_1.png: the back and front layers (1024 x 1024), which the manifest's
  icon.3d.list names (res/values/drawables_3d.xml);
- drawable/icon_3d_sdf_0.png and icon_3d_sdf_1.png: their distance-field masks (icon.sdf.list), in the template's
  form: 0 outside and at the shape's edge, rising 8 a pixel to 255 at 32 px inside, the same value in RGB and alpha;
- mipmap-xxxhdpi/ic_spatial_launcher.png: the flat icon (1424 x 1424) that android:icon and roundIcon name.

PICO's rules (knowledge base 6.1, spatial-design_foundation_icon_app-icon-and-layered-design.md): each layer's content
inside the canvas's inscribed circle; no transparent pixel inside that circle on the back layer; sharp edges, with no
semi-transparent transitions, highlights or shadows, on the front. --self-test checks them on the files in --res.

Headless Chrome draws each SVG twice, on black and on white, and the alpha comes from the difference, so no
transparent-screenshot support is needed. Needs Pillow (tools/.venv) and Google Chrome.

    tools/.venv/bin/python -I tools/app_icon/build_app_icon.py
    tools/.venv/bin/python -I tools/app_icon/build_app_icon.py --self-test
"""

import argparse
import math
import os
import subprocess
import sys
import tempfile

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(HERE))
CHROME = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"

LAYER_PX = 1024
FLAT_PX = 1424
SDF_PX_PER_STEP = 8  # the template's ramp: 8 levels a pixel, so 255 at 32 px inside
SDF_RAMP_PX = 32
BACK_CIRCLE_R = LAYER_PX / 2

LAYERS = (
    ("back.svg", "drawable/icon_3d_layer_0.png", LAYER_PX),
    ("front.svg", "drawable/icon_3d_layer_1.png", LAYER_PX),
    ("flat.svg", "mipmap-xxxhdpi/ic_spatial_launcher.png", FLAT_PX),
)
SDF_BACK = "drawable/icon_3d_sdf_0.png"
SDF_FRONT = "drawable/icon_3d_sdf_1.png"


def render(svg_path, px, background, work):
    """The SVG drawn by headless Chrome at px x px on a solid background, as RGB."""
    with open(svg_path, encoding="utf-8") as f:
        svg = f.read()
    page = os.path.join(work, "page.html")
    with open(page, "w", encoding="utf-8") as f:
        f.write(
            "<!doctype html><html><head><meta charset='utf-8'><style>html,body{margin:0;background:%s}"
            "svg{display:block;width:%dpx;height:%dpx}</style></head><body>%s</body></html>" % (background, px, px, svg)
        )
    shot = os.path.join(work, "shot.png")
    if os.path.exists(shot):
        os.remove(shot)
    subprocess.run(
        [
            CHROME, "--headless=new", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1",
            "--user-data-dir=" + os.path.join(work, "chrome"), "--window-size=%d,%d" % (px, px),
            "--virtual-time-budget=2000", "--screenshot=" + shot, "file://" + page,
        ],
        check=True, capture_output=True, timeout=120,
    )
    image = Image.open(shot).convert("RGB")
    if image.size != (px, px):
        sys.exit("Chrome drew %s at %s, not %d x %d" % (svg_path, image.size, px, px))
    return image


def unblend(on_black, on_white):
    """RGBA from the same art on black and on white: alpha = 1 - (white - black), color = black / alpha."""
    out = Image.new("RGBA", on_black.size)
    black, white = on_black.load(), on_white.load()
    pixels = out.load()
    for y in range(on_black.size[1]):
        for x in range(on_black.size[0]):
            b, w = black[x, y], white[x, y]
            a = 255 - round(sum(w[i] - b[i] for i in range(3)) / 3)
            a = max(0, min(255, a))
            if a == 0:
                pixels[x, y] = (0, 0, 0, 0)
            else:
                pixels[x, y] = tuple(min(255, round(b[i] * 255 / a)) for i in range(3)) + (a,)
    return out


def ramp(distance):
    """The template's SDF value for a pixel center this far inside the shape's edge."""
    return max(0, min(255, round(SDF_PX_PER_STEP * distance)))


def sdf_back():
    """The back layer's mask: its shape is the inscribed circle, so the distance is exact."""
    image = Image.new("RGBA", (LAYER_PX, LAYER_PX))
    pixels = image.load()
    c = LAYER_PX / 2
    for y in range(LAYER_PX):
        for x in range(LAYER_PX):
            v = ramp(BACK_CIRCLE_R - math.hypot(x + 0.5 - c, y + 0.5 - c))
            pixels[x, y] = (v, v, v, v)
    return image


def _dt1d(f, n):
    """Felzenszwalb-Huttenlocher squared distance transform of one row or column."""
    d = [0.0] * n
    v = [0] * n
    z = [0.0] * (n + 1)
    k = 0
    z[0], z[1] = -1e30, 1e30
    for q in range(1, n):
        s = ((f[q] + q * q) - (f[v[k]] + v[k] * v[k])) / (2 * q - 2 * v[k])
        while s <= z[k]:
            k -= 1
            s = ((f[q] + q * q) - (f[v[k]] + v[k] * v[k])) / (2 * q - 2 * v[k])
        k += 1
        v[k] = q
        z[k] = s
        z[k + 1] = 1e30
    k = 0
    for q in range(n):
        while z[k + 1] < q:
            k += 1
        d[q] = (q - v[k]) ** 2 + f[v[k]]
    return d


def sdf_from_alpha(layer):
    """A layer's mask from its alpha: the Euclidean distance from each inside pixel (alpha >= 128) to the nearest
    outside one, less half a pixel for the edge, through the template's ramp. The canvas's border counts as outside."""
    size = layer.size[0]
    n = size + 2
    big = 1e12
    alpha = layer.getchannel("A").load()
    grid = [[0.0] * n for _ in range(n)]
    for y in range(size):
        row = grid[y + 1]
        for x in range(size):
            if alpha[x, y] >= 128:
                row[x + 1] = big
    for y in range(n):
        grid[y] = _dt1d(grid[y], n)
    for x in range(n):
        column = _dt1d([grid[y][x] for y in range(n)], n)
        for y in range(n):
            grid[y][x] = column[y]
    image = Image.new("RGBA", (size, size))
    pixels = image.load()
    for y in range(size):
        for x in range(size):
            d2 = grid[y + 1][x + 1]
            v = 0 if d2 == 0 else ramp(math.sqrt(d2) - 0.5)
            pixels[x, y] = (v, v, v, v)
    return image


def build(res):
    with tempfile.TemporaryDirectory(prefix="worldhop-icon-") as work:
        layers = {}
        for svg, out, px in LAYERS:
            path = os.path.join(HERE, svg)
            black = render(path, px, "#000", work)
            white = render(path, px, "#fff", work)
            image = unblend(black, white)
            if out.startswith("mipmap"):
                image = image.convert("RGB")
            target = os.path.join(res, out)
            os.makedirs(os.path.dirname(target), exist_ok=True)
            image.save(target, optimize=True)
            layers[out] = image
            print("wrote", out, image.size)
    sdf_back().save(os.path.join(res, SDF_BACK), optimize=True)
    print("wrote", SDF_BACK)
    sdf_from_alpha(layers["drawable/icon_3d_layer_1.png"]).save(os.path.join(res, SDF_FRONT), optimize=True)
    print("wrote", SDF_FRONT)


def self_test(res):
    """PICO's layered-icon rules and the template's forms, on the files in res. Returns the failures."""
    failures = []

    def load(rel, px):
        path = os.path.join(res, rel)
        if not os.path.exists(path):
            failures.append("%s is missing" % rel)
            return None
        image = Image.open(path)
        if image.size != (px, px):
            failures.append("%s is %s, not %d x %d" % (rel, image.size, px, px))
        if os.path.getsize(path) > 4 * 1024 * 1024:
            failures.append("%s is over 4 MB" % rel)
        return image.convert("RGBA")

    c = LAYER_PX / 2
    back = load("drawable/icon_3d_layer_0.png", LAYER_PX)
    if back is not None:
        a = back.getchannel("A").load()
        holes = sum(
            1 for y in range(LAYER_PX) for x in range(LAYER_PX)
            if math.hypot(x + 0.5 - c, y + 0.5 - c) <= BACK_CIRCLE_R and a[x, y] < 255
        )
        if holes:
            failures.append("the back layer has %d see-through pixels inside the inscribed circle" % holes)
    front = load("drawable/icon_3d_layer_1.png", LAYER_PX)
    if front is not None:
        a = front.getchannel("A").load()
        drawn = outside = soft_inside = 0
        for y in range(1, LAYER_PX - 1):
            for x in range(1, LAYER_PX - 1):
                if a[x, y] == 0:
                    continue
                drawn += 1
                if math.hypot(x + 0.5 - c, y + 0.5 - c) > BACK_CIRCLE_R:
                    outside += 1
                if a[x, y] < 250 and min(a[x - 1, y], a[x + 1, y], a[x, y - 1], a[x, y + 1]) >= 250:
                    soft_inside += 1
        if drawn == 0:
            failures.append("the front layer is empty")
        if outside:
            failures.append("the front layer draws %d pixels outside the inscribed circle" % outside)
        if soft_inside:
            failures.append("the front layer has %d semi-transparent pixels inside its shapes" % soft_inside)
    for rel, layer in ((SDF_BACK, None), (SDF_FRONT, front)):
        sdf = load(rel, LAYER_PX)
        if sdf is None:
            continue
        values = sdf.load()
        top = max(values[x, y][3] for y in range(0, LAYER_PX, 4) for x in range(0, LAYER_PX, 4))
        mismatched = sum(
            1 for y in range(0, LAYER_PX, 4) for x in range(0, LAYER_PX, 4)
            if len(set(values[x, y])) != 1
        )
        if mismatched:
            failures.append("%s: RGB and alpha differ at %d sampled pixels" % (rel, mismatched))
        if rel == SDF_BACK and top != 255:
            failures.append("%s doesn't reach 255 inside the circle" % rel)
        if layer is not None:
            la = layer.getchannel("A").load()
            leaks = sum(
                1 for y in range(LAYER_PX) for x in range(LAYER_PX) if la[x, y] < 128 and values[x, y][3] > 0
            )
            if leaks:
                failures.append("%s is non-zero at %d pixels outside its layer" % (rel, leaks))
    flat = load("mipmap-xxxhdpi/ic_spatial_launcher.png", FLAT_PX)
    if flat is not None and flat.getchannel("A").getextrema()[0] < 255:
        failures.append("the flat icon isn't fully opaque")
    return failures


def main():
    parser = argparse.ArgumentParser(description="Build World Hop's layered and flat app icons from the SVGs here.")
    parser.add_argument("--res", default=os.path.join(REPO, "app", "src", "main", "res"))
    parser.add_argument("--self-test", action="store_true", help="only check the files in --res")
    args = parser.parse_args()
    if not args.self_test:
        if not os.path.exists(CHROME):
            sys.exit("Google Chrome isn't at " + CHROME)
        build(args.res)
    failures = self_test(args.res)
    for failure in failures:
        print("FAIL", failure)
    if failures:
        sys.exit(1)
    print("self-test ok")


if __name__ == "__main__":
    main()
