# Chupi's perch from Tripo (D50, C3)

Chupi came out of Tripo (its bones are named `tripo::…`), so a perch made there will share its look: semi-realistic shapes with fine, painted detail. The procedural perch (`tools/companion_model/build_perch.py`, 2026-11-23) has baked bark, rings, moss and leaf veins, but its shapes are smooth tubes. A Tripo model can replace it.

## Option 1: image to 3D (best match for the layout)
Give Tripo `docs/evidence/companion/58_perch_textured_front.png` (today's perch from the front) as the image, with this prompt:

> A small decorative hummingbird perch, semi-realistic with finely painted, hand-crafted textures, like a collectible figurine. A single gnarled branch curves up from a round log-slice base and ends in a thin, nearly horizontal twig where a small bird can sit. Warm brown bark with fine grain, small cracks and a few pale green lichen patches. The base shows tree rings on top and bark around its edge, with a cushion of green moss around the trunk's foot. A short side twig carries three or four small pointed green leaves with visible veins and one hanging fuchsia flower: red-pink sepals over a purple bell, three thin stamens. One object, upright, centered, no bird, no pot, no ground plane, no text.

## Option 2: text to 3D
Use the same prompt alone. Tripo may change the layout, so check that the top twig is long, thin and level enough for a bird to stand on.

## Settings
- Texture on, PBR on, HD texture if available.
- A face limit around 10,000 if Tripo offers one (the app's limit is 8,000 triangles; I can decimate the rest).
- Export GLB.

## What I do with the file
Put it in the git-ignored `tools/input/chupi/` (for example `perch_tripo.glb`) and tell me. Then I will:
1. Import it in Blender, stand its base on the origin, face its open side toward you, and scale it to today's footprint (about 0.33 × 0.28 × 0.14 m, inside the window's 0.44 × 0.50 × 0.38 m).
2. Mirror it so the flower and leaves face away from the globe, as today.
3. Set `perch_point` on the top twig, where Chupi's feet go, and check Chupi sitting there in a render.
4. Decimate to at most 8,000 triangles, cut its textures to 1024 px JPEGs, and strip glTF extensions the SDK doesn't support.
5. Export it as `PH_chupi_perch.glb` through the same self-test, then try it on the headset.

The perch's file name keeps the `PH_` prefix until you accept a final model.
