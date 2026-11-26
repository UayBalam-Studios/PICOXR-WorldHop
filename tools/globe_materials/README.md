# Globe materials (D42, D45, D47)

`globe_materials.bundle` (in `app/src/main/assets/`) carries the globe's two Shader Graph materials:
- **MarkerFade** (D42) fades every airport dot and IATA label on the globe by its angle from the focus.
- **GlobeSurface** (D45) draws the globe: land shaded by its slopes, the ocean coloured by depth, and since D47 the living oceans (wind-driven wave trains and a soft glint). Until D48 it also drew the close levels' detail patches; since D48 the one globe is sharp everywhere.

PICO SDK 6.1.9 loads custom shaders only from a bundle Spatial Editor builds (knowledge base
`spatial-sdk_rendering_shadergraphmaterial.md`), so the bundle is prebuilt and committed (the human's choice, 2026-11-17):
the app's build doesn't need Spatial Editor. Until D45 it was `globe_markers.bundle`, with MarkerFade alone.

## Files
- `MarkerFade.usda` and `GlobeSurface.usda`: the graphs as authored. They're the source of truth.
- `GlobeMaterials/`: the Spatial Editor project.
  - `Sources/Scenes/GlobeMaterials.usda` holds two carrier plates, `/Root/MarkerFadeCarrier` and `/Root/GlobeSurfaceCarrier`, each with its material `DefaultMaterial` (the editor names a primitive's material itself).
  - `Sources/Assets/Materials/` holds the editor's committed copies.
- `globe_materials.scenes.json` and `globe_materials.provenance.json`: the sidecars `pico-cli editor pack` writes (the bundle's scenes, entities and digest).

The app opens the bundle once (`ecs/MaterialBundle`, `asset://globe_materials.bundle`, with a retry while the SDK's native loader registers) and loads:
- `GlobeMaterials/Root/MarkerFadeCarrier/DefaultMaterial` (`ecs/FadeMaterial`);
- `GlobeMaterials/Root/GlobeSurfaceCarrier/DefaultMaterial`, one instance per surface (`ecs/SurfaceMaterial`): ShaderGraphMaterial has no deep copy, and each load is an independent instance. Since D48 the globe is the only surface.

## MarkerFade
- **Inputs, set from Kotlin:**
  - `atlas`: the marker atlas texture;
  - `focus_dir`: the focus in the globe frame (Vector3);
  - `cos_inner` and `cos_outer`: the band's edges as dot products.
- **Computation:**
  - `c` = dot(normalize(Normal in object space), `focus_dir`). The meshes carry each airport's direction as every vertex's normal.
  - `fade` = smoothstep(low `cos_outer`, high `cos_inner`, `c`).
  - The color is the atlas rgb at UV0; the opacity is the atlas alpha × `fade`. `:core`'s `MarkerFade.alpha` is the same formula.
- **Render state** (customData on the material prim; `FadeMaterial` sets the same in code): TRANSPARENT, depth write off, depth test on, back faces culled. Tone mapping stays on, as for the code-built unlit materials.

## GlobeSurface
- **The two samplers** (`Albedo`, `Terrain`) are PICO's `ND_Texture2D_color4` since D52 (2026-11-26; `ND_image_color4` until then), repeating in u, clamped in v, trilinear, `no_flip_v` true (the same V flip `ND_image` had), with a mip `bias` from `PolarBias`: clamp(log2 √max(1 − N.y², 1e-8) + `polar_bias_offset`, `polar_bias_min`, 0). That's 0 below 85° and up to 2.5 mips finer toward the poles, where u's 1 / cos φ stretch made the sampler average Greenland's ice into the polar ocean (a grey star at the North Pole). The ocean ramp's lookup stays `ND_image_color4`.
- **Inputs, set from Kotlin:**
  - `polar_bias_offset` (−log2 cos 85° ≈ 3.52026; the graph's default reads 3.520271) and `polar_bias_min` (−2.5): ReliefConfig.POLAR_BIAS_FROM_DEG and POLAR_BIAS_MAX through `:core`'s PolarBias (DBG `polar_bias`);
  - `albedo`: the imagery: the sharp globe's 16384 × 8192 KTX (D48, Display P3 colours, tagged DISPLAY_P3), or t0's 4096 × 2048 Bitmap;
  - `terrain`: `:core`'s TerrainSlopes texture over the same 360° × 180°: R the east slope and G the north slope, each 128 ± round(127 √(|s| / `slope_max`)), B the terrain code. The sharp relief's 8192 × 4096 KTX (D48, raw, `slope_max` 0.3), or t0's 2048 × 1024 Bitmap (`slope_max` 0.1);
  - `ocean_ramp`: OceanRamp's 256 × 1 lookup, the colour each water code adds. For the sharp relief it's remapped through `OceanRamp.legacyCode` (D48: the SDK turned t0's Bitmap into Display P3, which read deep codes shallower, and the human approved that ocean);
  - `light_dir`: the light in the globe frame, fixed to the viewer and turned with the globe (`:core`'s ReliefLight);
  - `relief` (the slope strength, ReliefConfig.SHADE_SHARP per level or SHADE_WORLD), `relief_gain` (1), `slope_max` (the texture's scale), `ramp` (0 or 1) and `data_srgb` (1 for t0's Bitmap, 0 for the sharp relief's raw KTX);
  - `north_axis`: (0, 1, 0), the globe frame's north.
- **Bitmap textures are sRGB:** `TextureResource.create(Bitmap)` takes no TextureCreateOption, so with `data_srgb` 1 the graph re-encodes the terrain's channels (1.055 x^(1/2.4) − 0.055) before reading them as data. The ramp is stored sRGB-encoded for the same reason (ReliefConfig.DATA_SRGB). The SDK also turns a Bitmap from sRGB into Display P3, which the re-encode can't undo for data (D48); the sharp relief's KTX is read raw (`data_srgb` 0).
- **Land:**
  - n is the normalized object-space normal: the sphere's direction (the patches keep it, risen or not);
  - east = normalize(north_axis × n + (1e-6, 0, 0)), so it stays defined at the poles; north = n × east;
  - n' = normalize(n − relief · (sx · east + sy · north));
  - shade = clamp(1 + relief_gain · (n'·L − n·L), 0, 2): flat land keeps its colour, relief only (the human's choice).
- **Water:** wet = 1 − smoothstep(126.5, 128.5, code), so coasts blend over a texel. Dark water (the albedo's brightest channel under 0.012, fading out by 0.03) gets `ocean_ramp` at its code, × `ramp`. Sea ice, bright in the imagery, gets none.
- **The colour** is albedo × mix(shade, 1, wet) + ramp × wet × dark, on PICO's unlit surface, opacity 1.
- **The oceans (D47)**, the Water Lab's "Today" look, added to dark water only (× `WetDark`), so land and sea ice keep that colour. `ocean_branch.py` writes this part of the graph (run it from the repo root; it keeps everything up to `Color` and replaces the rest):
  - **inputs, set from Kotlin** (`:core`'s OceanLook names and computes them; the graph's defaults are the "today" preset's, `aa_k`'s excepted):
    - `ocean_mode`: the `Mode` switch (`ND_switch_color3`, float `which`): 0 the colour above (the default, so a failed parameter leaves D46's surface), 1 the oceans, 2–5 the probes;
    - `view_dir`: the focus in the globe frame (conj(O) · ẑ), one view direction for the whole globe;
    - every frame: `wave_phase0`–`7` (each train's phase), `warp_offset` (the warp's drift) and `wave_gain` (1 since D48: the waves no longer fade while the globe turns);
    - the look: `wave_u0`–`7` and `wave_v0`–`7` (2π × each train's whole waves round the equator and along a meridian), `wave_g0`–`7` (its east and north slope weights), `wave_slope`, `warp_freq`, `warp_amount`, `aa_k`, `limb_cos_inner`, `limb_cos_outer`, `shade_gain`, `glint_power`, `glint_strength` and `glint_color` (a float3, turned to color3 in the graph).
  - **coordinates from N:** `U` = atan2(N.x, N.z) / 2π + 0.5 and `V` = acos(N.y) / π, so the globe and (until D48) the patches, whose texcoords were their region's, share them; `Uw`, `Vw` add the warp, `noise3d_vector3`(N · `warp_freq` + `warp_offset`).xy × `warp_amount`.
  - **the trains:** `Ph<i>` = `Uw` · `wave_u<i>` + `Vw` · `wave_v<i>` + `wave_phase<i>`; `Slope<i>` = exp(sin − 1) · cos; `Dir<i>` = `wave_g<i>` × `Slope<i>`. Trains 0–3 (westward) sum to `Sum0_3` and 4–7 (eastward) to `Sum1_7`, weighed by `Easterly` and `Westerly` (smoothstep(0.389, 0.581, |N.y|)). `SlopeE` multiplies the east part by `InvCos` (1 / max(√(1 − N.y²), 0.2)); `WaveGrad` = `East` × `SlopeE` + `North` × the north part.
  - **the normal:** `WaterN` = normalize(N − `WaveGrad` × `wave_slope` × `wave_gain` × `Limb` × `Polar` × `Aa`): `Limb` = smoothstep(`limb_cos_outer`, `limb_cos_inner`, N · `view_dir`), `Polar` fades past |N.y| 0.932 → 0.985, and `Aa` = 1 − smoothstep(0.7, 1.7, (|ddx N| + |ddy N|) · `InvCos` · `aa_k`).
  - **the shade:** colour × clamp(`shade_gain` · (`WaterN`·L − N·L), −1, 1), added, so the waves shade the water's own colour around zero; **the glint:** pow(max(`WaterN` · normalize(L + V), 0), `glint_power`) · `glint_strength` · `glint_color`.
  - **the probes** (DBG `ocean_probe`): 2 (0.5 + 0.5 east slope, 0.5 + 0.5 north slope, `Aa`); 3 the waves' weight (`wave_slope` · `wave_gain` · `Limb` · `Polar`); 4 floor(10 v) / 10, ten known linear greys by latitude, which measure the runtime's tone curve; 5 (`U`, `V`, `Westerly`).
- **Render state** (customData; `SurfaceMaterial` sets the same in code): OPAQUE, depth write and test on, back faces culled, tone mapping on.
- **Texture addressing:** u wraps (periodic) and v clamps, so the globe's texture meets itself at ±180° with no seam (D26). Patches never sample near their box's edges.

## Changing them
1. Edit the `.usda`. Its node ids and ports come from the editor's catalog (`search_shader_nodes`, `get_shader_node_catalog`).
   - MarkerFade uses: `ND_texcoord_vector2`, `ND_image_color4`, `ND_convert_color4_color3`, `ND_separate4_color4`, `ND_normal_vector3`, `ND_normalize_vector3`, `ND_dotproduct_vector3`, `ND_smoothstep_float`, `ND_multiply_float` and PICO's `ND__unlit_surfaceshader`.
   - GlobeSurface adds: `ND_power_color3FA`, `ND_multiply_color3FA`, `ND_subtract_color3FA`, `ND_mix_color3`, `ND_separate3_color3`, `ND_safepower_float`, `ND_subtract_float`, `ND_add_float`, `ND_clamp_float`, `ND_mix_float`, `ND_max_float`, `ND_crossproduct_vector3`, `ND_add_vector3`, `ND_subtract_vector3`, `ND_multiply_vector3FA`, `ND_combine2_vector2` and `ND_add_color3`.
   - Its polar bias (D52) adds `ND_Texture2D_color4` (the two samplers) and `ND_ln_float`.
   - Its oceans (D47) add: `ND_noise3d_vector3`, `ND_atan2_float`, `ND_acos_float`, `ND_sqrt_float`, `ND_absval_float`, `ND_divide_float`, `ND_sin_float`, `ND_cos_float`, `ND_exp_float`, `ND_ddx_vector3`, `ND_ddy_vector3`, `ND_magnitude_vector3`, `ND_oneminus_float`, `ND_power_float`, `ND_convert_vector3_color3`, `ND_convert_float_color3`, `ND_separate3_vector3`, `ND_separate2_vector2`, `ND_combine3_color3`, `ND_floor_float` and `ND_switch_color3`.
   - **Traps** (the editor's MaterialX nodedefs): `ND_ddy_vector3`'s input is `y`, not `x`; ddx/ddy of a phase built from atan2 jumps at ±180°, so the antialiasing measures N instead; `ND_saturate` is colour saturation, not a clamp; `ND_switch_color4`'s nodedef is malformed; a noise node's `position` defaults to object-space position, which differs between the globe and the patches, so always connect it; `ND_time_float` is one float of the renderer's uptime (coarse at mediump), which is why the oceans' drift comes from Kotlin.
   - The editor's preview can't show the oceans (the carrier plate has one normal and the default terrain colour decodes as land): validate there, judge on the emulator with the probes.
2. Apply it with the Spatial Editor MCP tools:
   - `ensure_editor_ready` on `GlobeMaterials/GlobeMaterials.spatialproject` with `open_gui` (previews need the GUI; a headless session closes itself when idle);
   - `validate_material_usda`, then `preview_material_usda` on the material's carrier (`/Root/MarkerFadeCarrier` or `/Root/GlobeSurfaceCarrier`);
   - `commit_material_preview` to `Sources/Assets/Materials/<Name>.usda`;
   - `stop_editor`, which saves the scene.
3. Pack it from the repo root:
   ```bash
   pico-cli editor pack --project tools/globe_materials/GlobeMaterials/GlobeMaterials.spatialproject --output-path app/src/main/assets/globe_materials.bundle --bundle-name globe_materials --sidecar-dir tools/globe_materials --format json
   ```
4. Rebuild the app. If you renamed an input, change `FadeMaterial`'s or `SurfaceMaterial`'s `PARAM_*` (or OceanLook's names) too; `fade_material_loaded params=…` and `surface_material_loaded params=…` list what the bundle has, and `:core`'s OceanBundleTest fails when the graph and the packed bundle disagree.
   - The validate and preview tools take the whole graph as text; with the indentation stripped it's about 46 KB. `preview_material_usda` validates too, so one call applies it.

## Why not the managed workflow
The `spatial-editor` workflow (`start_editor_workflow`) can't finish on Spatial Editor 6.1.7. Its headless material capture uses `camera_mode=set_transform`, which 6.1.7 refuses for offscreen captures. Its final scene check needs orthographic screenshots, which 6.1.7 doesn't offer. The bundle is therefore packed outside a managed run, and its provenance says so (`UNMANAGED_EDITOR_PACKAGE`). With a newer editor that supports both, the workflow can author and pack it instead.
