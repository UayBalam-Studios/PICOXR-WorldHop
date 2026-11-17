# Globe materials (D42)

`globe_markers.bundle` (in `app/src/main/assets/`) carries **MarkerFade**, the Shader Graph material that fades every airport dot and IATA label on the globe by its angle from the focus. PICO SDK 6.1.9 loads custom shaders only from a bundle Spatial Editor builds (knowledge base `spatial-sdk_rendering_shadergraphmaterial.md`), so the bundle is prebuilt and committed (the human's choice, 2026-11-17): the app's build doesn't need Spatial Editor.

## Files
- `MarkerFade.usda`: the graph as authored. The source of truth.
- `GlobeMaterials/`: the Spatial Editor project. `Sources/Scenes/GlobeMaterials.usda` holds one carrier plate, `/Root/MarkerFadeCarrier`, whose material `DefaultMaterial` is the graph (the editor names a primitive's material itself). `Sources/Assets/Materials/MarkerFade.usda` is the editor's committed copy.
- `globe_markers.scenes.json` and `globe_markers.provenance.json`: the sidecars `pico-cli editor pack` writes (the bundle's scenes, entities and digest).

The app loads it with `ShaderGraphMaterial.loadFromAssetBundle(AssetBundle.load("asset://globe_markers.bundle"), "GlobeMaterials/Root/MarkerFadeCarrier/DefaultMaterial")` (`ecs/FadeMaterial`).

## The graph
- **Inputs, set from Kotlin:**
  - `atlas`: the marker atlas texture;
  - `focus_dir`: the focus in the globe frame (Vector3);
  - `cos_inner` and `cos_outer`: the band's edges as dot products.
- **Computation:**
  - `c` = dot(normalize(Normal in object space), `focus_dir`). The meshes carry each airport's direction as every vertex's normal.
  - `fade` = smoothstep(low `cos_outer`, high `cos_inner`, `c`).
  - The color is the atlas rgb at UV0; the opacity is the atlas alpha × `fade`. `:core`'s `MarkerFade.alpha` is the same formula.
- **Render state** (customData on the material prim; `FadeMaterial` sets the same in code): TRANSPARENT, depth write off, depth test on, back faces culled. Tone mapping stays on, as for the code-built unlit materials.

## Changing it
1. Edit `MarkerFade.usda`. Its node ids and ports come from the editor's catalog (`get_shader_node_catalog`): `ND_texcoord_vector2`, `ND_image_color4`, `ND_convert_color4_color3`, `ND_separate4_color4`, `ND_normal_vector3`, `ND_normalize_vector3`, `ND_dotproduct_vector3`, `ND_smoothstep_float`, `ND_multiply_float` and PICO's `ND__unlit_surfaceshader`.
2. Apply it with the Spatial Editor MCP tools: `ensure_editor_ready` on `GlobeMaterials/GlobeMaterials.spatialproject`, then `show_editor_window` (previews need the GUI), then `validate_material_usda` and `preview_material_usda` on `/Root/MarkerFadeCarrier`, `commit_material_preview` to `Sources/Assets/Materials/MarkerFade.usda`, and `stop_editor` (it saves the scene).
3. Pack it from the repo root:
   ```bash
   pico-cli editor pack --project tools/globe_materials/GlobeMaterials/GlobeMaterials.spatialproject --output-path app/src/main/assets/globe_markers.bundle --bundle-name globe_markers --sidecar-dir tools/globe_materials --format json
   ```
4. Rebuild the app. If you renamed an input, change `FadeMaterial`'s `PARAM_*` too; `fade_material_loaded params=…` lists what the bundle has.

## Why not the managed workflow
The `spatial-editor` workflow (`start_editor_workflow`) can't finish on Spatial Editor 6.1.7. Its headless material capture uses `camera_mode=set_transform`, which 6.1.7 refuses for offscreen captures. Its final scene check needs orthographic screenshots, which 6.1.7 doesn't offer. The bundle is therefore packed outside a managed run, and its provenance says so (`UNMANAGED_EDITOR_PACKAGE`). With a newer editor that supports both, the workflow can author and pack it instead.
