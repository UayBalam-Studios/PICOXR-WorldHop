"""Renders Chupi on its perch with a transparent background, for the V2 round 4 boards.

Run: blender -b --factory-startup --python render_perch_transparent.py -- <repo> <out.png> [view]
It reuses tools/companion_model/build_perch.py's render setup and only adds film_transparent.
"""
import os
import sys

import bpy

argv = sys.argv[sys.argv.index("--") + 1:]
repo, out = argv[0], argv[1]
view = argv[2] if len(argv) > 2 else "q34"
sys.path.insert(0, os.path.join(repo, "tools", "companion_model"))
import build_perch  # noqa: E402

real_render = bpy.ops.render.render


class Patched:
    """Wraps render.render so every still has a transparent film and only the wanted view is written."""

    def __call__(self, *a, **k):
        scene = bpy.context.scene
        scene.render.film_transparent = True
        scene.render.image_settings.color_mode = 'RGBA'
        name = os.path.basename(scene.render.filepath)
        if name != "perch_%s_chupi.png" % view:
            return {'CANCELLED'}
        scene.render.resolution_x = scene.render.resolution_y = 1000
        return real_render(*a, **k)


class _Render:
    render = Patched()

    def __getattr__(self, name):
        return getattr(bpy.ops.render, name)


class _Ops:
    render = _Render()

    def __getattr__(self, name):
        return getattr(bpy.ops, name)


class _Bpy:
    """build_perch's view of bpy: everything real, but render.render patched."""

    ops = _Ops()

    def __getattr__(self, name):
        return getattr(bpy, name)


build_perch.bpy = _Bpy()
tmp = os.path.join(os.path.dirname(out), "perch_tmp")
build_perch.render(
    os.path.join(repo, "app", "src", "main", "assets", "models", "PH_chupi_perch.glb"),
    tmp,
    os.path.join(repo, "app", "src", "main", "assets", "models", "chupi.glb"),
)
os.replace(os.path.join(tmp, "perch_%s_chupi.png" % view), out)
print("wrote", out)
