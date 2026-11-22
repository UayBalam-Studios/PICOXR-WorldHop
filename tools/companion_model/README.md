# Chupi's model (D50, C2) and its perch (C3)

`build_chupi.py` makes `app/src/main/assets/models/chupi.glb`, Chupi the hummingbird with its clips, from the detailed hummingbird. `build_perch.py` makes `app/src/main/assets/models/PH_chupi_perch.glb`, the branch Chupi rests on (see "The perch" at the end). Blender 5.2 runs the builds and the renders; plain Python checks a built file.

## Where it comes from
1. **`hummingbird 3d model.glb`**: the human's model, an 11-bone Tripo rig. SHA-256 `7f58a1c5…b2a`.
2. **`detail_textures.py`** (Blender, Cycles bakes plus numpy) added the feather detail and wrote `hummingbird_detailed.glb`. SHA-256 `7208ddf3…e129`, 4096 px textures, 13.9 MB:
   `blender -b --factory-startup --python tools/companion_model/detail_textures.py -- "<hummingbird 3d model.glb>" <out_dir> 4096 hummingbird_detailed.glb`
3. **`build_chupi.py`** turns that into `chupi.glb`.

Both source models live outside the repo, in the human's model folder. Copy `hummingbird_detailed.glb` into the git-ignored `tools/input/chupi/` before a build. `chupi.glb` records its source's SHA-256 in `asset.extras.globehop`.

## Commands
Run from the repo root. On Windows Blender is `"C:\Program Files\Blender Foundation\Blender 5.2\blender.exe"` and Python is `python`.
- **Build:** `blender -b --factory-startup --python tools/companion_model/build_chupi.py -- --src tools/input/chupi/hummingbird_detailed.glb --out app/src/main/assets/models/chupi.glb`. It takes about a minute and ends with the self-test.
- **Check a built file:** `python -I tools/companion_model/build_chupi.py --self-test [--glb <file>] [--src <source.glb>]`. It uses the standard library only.
- **Render the clips' key poses:** `blender -b --factory-startup --python tools/companion_model/build_chupi.py -- --render app/src/main/assets/models/chupi.glb --renders <dir> [--view q34|side|front|top] [--clips hover,nap]`. It writes `chupi_clips.png` (or `chupi_clips_<view>.png`) and one PNG per pose.

## What the build does
- **Drops** the source's stray Icosphere.
- **Moves the origin** to the body's center (`PIVOT`, the Spine_0 joint), so the app turns and banks Chupi about its middle.
- **Shrinks the textures** (`TEXTURES`): base color and normal map 1024 px, roughness-metal and sheen 512 px. They're area averages: colors in linear light, normals renormalized. JPEG at quality 90.
- **Authors the clips** (`CLIPS`, `clip_pose`), a key every frame at 60 fps on the 11 bones.
- **Exports a GLB**, then turns the exporter's constant STEP channels into LINEAR, because the SDK refuses STEP. It refuses a STEP channel whose values change.
- **Keeps only the material extensions the SDK reads** (`SUPPORTED_EXTENSIONS`, knowledge base `spatial-sdk_resource-management_model.md`). The sheen stays.

## The model
- **Size and axes:** 1 unit wingspan; the app sizes it (C0 drew it 0.25 m across). +y is up, it faces +z, and the wings lie along x, as the airliner's do.
- **Weight:** 29,342 triangles, 1 material with `KHR_materials_sheen`, about 2.1 MB.
- **The bones by role:**

| Role | Bone |
| --- | --- |
| Root (the body's pivot, keyed with a translation) | `tripo::Root` |
| Chest | `tripo::Spine_0` |
| Neck and head | `bone_2` |
| Beak | `bone_3` |
| Crest (4 vertices, never keyed off rest) | `tripo::Head_0` |
| Left wing, inner and outer | `bone_5`, `bone_6` |
| Right wing, inner and outer | `tripo::Spine_1`, `bone_8` |
| Tail and its tip | `bone_9`, `tripo::Tail_0` |

## The clips
| Clip | Seconds | Plays | Starts on → ends on | For |
| --- | --- | --- | --- | --- |
| `hover` | 1.0 | loop | — | Hovering: the wings sweep fore and aft at 10 Hz in a figure eight |
| `dart` | 0.5 | loop | — | Flying somewhere: the body leans 38° into it, 12 Hz |
| `talk` | 1.0 | loop | hover | The bubble's words: head bobs, the beak chatters |
| `listen` | 2.0 | loop | — | While you type: head tilted |
| `think` | 2.0 | loop | — | Waiting for Claude or the fares: looks up, left and right |
| `point` | 1.0 | loop | — | Pointing (the app turns Chupi toward the target): leans in, beak forward |
| `perch_idle` | 4.0 | loop | — | Perched, wings folded, looking around |
| `nap` | 4.0 | loop | — | Long idle on a perch: head tucked, slow breaths |
| `greet` | 1.0 | once | hover → hover | Appearing, or called: a bow |
| `happy` | 1.0 | once | hover → hover | To chosen, Set as destination: chest up, a lift |
| `excited` | 1.2 | once | hover → hover | Fares arrive, a trip saved: rolls and hops |
| `surprise` | 0.6 | once | hover → hover | A low price: rears back |
| `nod` | 0.6 | once | hover → hover | Yes |
| `shake` | 0.7 | once | hover → hover | No |
| `droop` | 1.6 | once | hover → hover | Something failed |
| `perch_land` | 0.8 | once | hover → perch_idle | Landing on a perch |
| `take_off` | 0.6 | once | perch_idle → hover | Leaving a perch |
| `preen` | 2.4 | once | perch_idle → perch_idle | Idle on a perch: grooms its wing |

**Rules** (the self-test checks each):
- Every clip keys all 11 bones' rotations and the root's translation, LINEAR, on the 60 fps grid.
- A loop ends where it starts, and a one-shot starts and ends on its start and end clips' first frames, within 2°. So `playAnimation`'s cross-fades never jump.
- No bone turns more than 120° from rest. Whole-body flips and spins are the entity's own transform in C3: a blend between a quaternion and its negative could fold through zero.
- Hover-based one-shots last a whole number of wingbeats, so they hand back to `hover` mid-beat without a seam.

Other checks:
- one skinned mesh and the 11 joints;
- the joints' bind poses agree, and the origin sits inside the body;
- triangles at most 30,000, the file at most 4 MB;
- each texture's size, and the sheen's texture;
- no extension outside the SDK's list, and nothing in `extensionsRequired`.

## Things learned building it
- **The importer turns the armature.** Blender's glTF importer turned `node_0` −90° about the vertical, so the armature's axes aren't the world's. Poses are written in world axes (the bird faces −y, +x is its left, +z up) and go through the armature's world matrix.
- **Skinned positions are in world space.** The skinned mesh's positions are stored in world space; glTF ignores a skinned mesh node's transform. The self-test finds the rest pose from a joint's world matrix times its inverse bind matrix.
- **Set the frame rate before importing.** The importer turns key times into frames at the scene's frame rate when it imports, so the renderer sets 60 fps first. At Blender's default 24 fps, the sheet showed the wrong moments.

## The perch (C3)
`build_perch.py` builds the branch in Chupi's perch window from Blender primitives, no source file: a wooden base with a patch of moss, a curved trunk, a thin twig, a side twig with leaves and a hanging fuchsia (a hummingbird's flower). It's mirrored so the flower faces away from the globe, since the window opens on the globe's left. It's a placeholder (PH_), so a modelled perch can replace it.
- **Build:** `blender -b --factory-startup --python tools/companion_model/build_perch.py -- --out app/src/main/assets/models/PH_chupi_perch.glb` (a few seconds, ends with the self-test).
- **Check:** `python -I tools/companion_model/build_perch.py --self-test [--glb <file>]`: one mesh, at most 8,000 triangles and 600 KB, plain colors (no textures, animation or extensions), inside the window's room, standing on the origin, and the `perch_point` empty.
- **Render:** `blender -b --factory-startup --python tools/companion_model/build_perch.py -- --render app/src/main/assets/models/PH_chupi_perch.glb --renders <absolute dir> [--chupi app/src/main/assets/models/chupi.glb]` draws it from the front, three-quarters on and the side, with Chupi sitting on it in perch_idle. Give an absolute folder: a relative one landed under `C:\`.
- **The frame:** meters, +y up, its front (+z) toward the user, the origin on the floor under the base's middle. 3,208 triangles, 88 KB.
- **`perch_point`** is an empty at (0, 0.1935, 0), the top of the twig, where Chupi's feet go. The app reads it (`PerchProp`), and falls back to CompanionConfig's copy when it's missing or more than 5 cm off.
- **Chupi's height on it:** in perch_idle the belly's lowest point is 0.165 model units under the body's center (0.041 m at 0.25 m across), so the app puts the center PERCH_LIFT_M (0.042 m) over the twig. Its tail hangs behind the twig.
- **The render's Chupi:** the file's root node carries the move that puts the body's center on the origin, so place a scaled Chupi by adding to its location, never by replacing it.
