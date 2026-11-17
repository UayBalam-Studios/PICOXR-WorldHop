# GlobeHop landmark editor (D37)

A local web page for the landmarks GlobeHop stands in your room while a saved trip is open (CLAUDE.md, "Trip landmarks"). It edits `app/src/main/assets/landmarks/landmarks.json` and the GLB models in `app/src/main/assets/landmarks/models/`. The app picks up the changes with its next build.

## Run it

```bash
python3 -I tools/landmark_editor/landmark_editor.py
```

Then open http://127.0.0.1:8770. Ctrl-C stops the server.

- **Options:** `--port <n>`, `--assets <folder>` (another copy of the app's assets, for a dry run) and `--self-test`.
- **Dependencies:** it uses Python's standard library only. The 3D preview loads three.js r160 from cdn.jsdelivr.net, so it needs the network the first time. Without the network or WebGL, everything except the preview still works.

## Using it

- **Destinations.** Find one by city, airport or IATA code. The destinations that already have landmarks are listed under the search.
- **Add landmark.** Pick one of the app's models, or upload a GLB. You can also drop a `.glb` anywhere on the page to add it to the models. A new landmark starts 2 m tall on the floor ahead of you, at the first free spot.
- **The preview** shows your room as the landmarks Stage sees it.
  - The origin is on the floor where you stand when the landmarks open, facing −z. The grid is 1 m, and the blue box is roughly where the globe opens (D41): windows draw over the landmarks, so one behind it is hidden.
  - **Move** (W) drags the selected landmark across the floor, and **Turn** (E) turns it about the vertical. **Snap** rounds to 5 cm and 5°.
  - **Overview**, **Your eyes** and **Frame** (F) move the camera. Your eyes uses a headset-like 75° field of view, so it shows whether the windows hide a landmark.
- **The inspector** sets the name, id, model, height, position and turn.
  - The id follows the name until you change it.
  - The scale follows the height: `scale = height / the model's own height`.
  - It also shows the model's facts (footprint, triangles, draw calls, materials, size) and its warnings.
- **Save** (⌘S) writes the manifest.
  - It stays disabled while a rule is broken, and the Problems list says which one. A problem in the list takes you to its landmark.
  - **Revert** goes back to the saved file.
  - Rebuild and reinstall the app to see the change.

## From the command line

The editor's Add landmark is also a command, and the Cowork skill (below) runs it:

```bash
python3 -I tools/landmark_editor/landmark_editor.py add "path/to/Eiffel Tower.glb" --iata CDG
```

```bash
python3 -I tools/landmark_editor/landmark_editor.py find paris
```

- **`add`** copies the model into `landmarks/models/` under a safe name; an identical file already there is reused. It then adds a landmark to each `--iata` (comma-separated codes) the way the editor does:
  - named after the file;
  - 2 m tall, with its scale from the model's own height;
  - at the first free floor spot;
  - unturned.

  It checks every rule before writing anything, and writes the manifest in the repo's format. When it adds nothing, it exits 1 and lists the problems.

  **Options:**
  - `--name`, `--id` and `--height`;
  - `--position=x,y,z` (keep the `=` when the value starts with a minus) and `--yaw`;
  - `--model-name`;
  - `--replace`: for a different model with the same file name; its landmarks keep their heights;
  - `--any-airport`, `--dry-run` and `--json`.
- **`find`** lists GlobeHop's airports by code, city or airport name, with each one's landmark count.
- **The defaults** (`DEFAULT_HEIGHT_M`, `SLOTS` and `SLOT_GAP_M`) live in `landmark_editor.py`, and the page reads them from `/api/info`, so the editor and `add` place a new landmark the same way.

## The Cowork skill

`skill/globehop-add-landmark/SKILL.md` is a Claude skill that runs `add` for you. Give Claude, in Cowork or Claude Code, a GLB and a destination, and it:
1. finds the repo;
2. picks the airport, checking it with `find`;
3. adds the landmark;
4. runs the self-test;
5. reports the model's warnings and the next steps.

**Installing it.** Install it once in your Claude account:
1. Package it:

   ```bash
   mkdir -p build/skills && (cd tools/landmark_editor/skill && zip -r -X ../../../build/skills/globehop-add-landmark.zip globehop-add-landmark -x '*.DS_Store')
   ```

2. Upload the zip in the Claude app under **Settings → Capabilities → Skills → Upload skill**, and check that it's switched on there.
3. Start a new Cowork session, because skills load when a session starts.

Notes:
- **Only the upload installs it.** A file card in the Claude Code desktop app doesn't offer to install a skill.
- **The package** is a zip holding `globehop-add-landmark/SKILL.md`.
- **No shortcut through the local folder.** The Desktop app's local skill folder is a cache of your account's skills, so copying files there doesn't last.

**In Cowork,** give Claude access to the PICOXR-WorldHop folder, because the skill writes into the repo. After you change `SKILL.md`, package it and upload it again.

## What it checks

The manifest's rules are `:core`'s `LandmarkCodec`, mirrored in `landmark_editor.py`. A change goes in both.

- `version` is 1, and each destination key is an IATA code (3 uppercase letters).
- **Per destination:** at most 6 landmarks. Each has a unique lowercase-slug `id` and a non-blank `name`.
- **`model`:** `models/<name>.glb`, and the file must be in `landmarks/models/`.
- **Numbers:** every number is finite. `scale` is above 0, `heightM` is within 0.05–500, and each `position` coordinate is within ±300 m.

**Model warnings** (not errors):
- glTF extensions that the PICO Spatial SDK 6.1 doesn't support (the headset ignores them; the Space Needle's `KHR_materials_specular` is one);
- more than 100,000 triangles;
- cameras or lights, which are ignored;
- a model whose lowest point isn't at its origin (it would float or sink);
- an origin that isn't under the model's middle (turning it swings it around);
- a model with no height.

**Uploads.**
- **What's accepted:** `.glb` files of at most 20 MB that parse as glTF 2 binaries. The name is made safe: letters, digits, `.`, `_` and `-`.
- **Replacing a model:** the landmarks that use it keep their heights, and their scales follow the new model.
- **Deleting a model:** only allowed when no landmark uses it, saved or not.
- **Unused models:** every file in the folder ships in the APK, used or not, so the list flags unused ones.

## Files

- **`landmark_editor.py`:** the server, its rules, the GLB reader, the `add` and `find` commands, and the self-test.
  - It listens on 127.0.0.1 only, and answers only requests addressed to `127.0.0.1` or `localhost`, so a page elsewhere can't reach it by rebinding its name.
  - It writes atomically, in the repo's format (2-space JSON, each position on one line), and keeps each file's mode.
- **`web/`:**
  - `index.html` and `editor.css`;
  - `editor.js`: the panels and the API;
  - `preview.js`: the three.js scene.
- **`skill/globehop-add-landmark/`:** the Cowork skill.

| API | |
| --- | --- |
| `GET /api/info` | The paths, the limits and a new landmark's defaults |
| `GET /api/manifest`, `PUT /api/manifest` | Read or save `landmarks.json` (400 with `errors` when a rule is broken) |
| `POST /api/validate` | The `errors` for a manifest, writing nothing |
| `GET /api/models` | Each model's facts and warnings, and whether a saved landmark uses it |
| `PUT /api/models/<name>.glb[?replace=1]` | Upload a model (409 if it exists and `replace` isn't set) |
| `DELETE /api/models/<name>.glb` | Delete an unused model (409 if a saved landmark uses it) |
| `GET /api/airports?q=<text>` or `?iata=SEA,TIJ` | Airports from `assets/data/airports.tsv` |
| `GET /models/<name>.glb` | A model, for the preview |

## Self-test

```bash
python3 -I tools/landmark_editor/landmark_editor.py --self-test
```

**Unit tests:** the rules, the repo format, GLB facts (node transforms included), the API on a temporary copy, the Host check, and the `add` and `find` commands with the naming they share with the editor.

**Checks of the committed manifest:**
- it follows the rules, and its models are present;
- each scale is within 1% of heightM / the model's height;
- the file is already in the editor's format, so saving it unchanged changes nothing.

It also lists unused models.
