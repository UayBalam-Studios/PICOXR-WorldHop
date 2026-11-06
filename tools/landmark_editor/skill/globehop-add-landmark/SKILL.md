---
name: globehop-add-landmark
description: Adds a GLB 3D model to the GlobeHop app (the PICOXR-WorldHop repo) as a trip landmark, the prop that stands in the user's room while a saved trip to that destination is open. It copies the model into the app's landmark assets and adds it to landmarks.json with the same setup as the existing Space Needle and Tijuana Arch (2 m tall, scaled from the model's own height, on the floor at the first free spot ahead of the user, unturned), checked by the repo's own landmark tool. Use this whenever the user wants to add, import, register or drop in a .glb, 3D model, monument, statue or building for a city, airport or destination in GlobeHop or WorldHop (for example 'add EiffelTower.glb to Paris' or 'put this Big Ben model in my London trips'), even if they don't say landmark, manifest or GLB.
---

# Add a landmark to GlobeHop

GlobeHop is a PICO OS 6 flight-search app. While its Trips window shows a saved trip, the landmarks listed for the trip's destination airport stand in the user's room as miniatures. They come from `app/src/main/assets/landmarks/landmarks.json` and the GLB files beside it in `landmarks/models/`.

The repo's landmark tool has an `add` command that does the whole job exactly as the existing landmarks were set up. Use it instead of editing the JSON yourself:
- it copies the model, or reuses an identical one;
- it fills in the standard values;
- it checks every rule the app checks;
- it writes the file in the repo's format.

That way the app, the editor and the tests all agree with the result.

## 1. Find the repo

It's the folder that holds `tools/landmark_editor/landmark_editor.py` and `app/src/main/assets/landmarks/landmarks.json`, normally named PICOXR-WorldHop. Look through the folders you can access. If none has it, ask the user to give you access to their PICOXR-WorldHop folder. The app only reads the repo's own copy, so a landmark set up anywhere else does nothing.

Run every command below from the repo's root. If `python3 -I tools/landmark_editor/landmark_editor.py add --help` doesn't show the add command's options, the checkout predates it (it arrived with the `sergio/3dLandmarks` branch). Tell the user and stop.

## 2. Find the model

Use the `.glb` the user attached or pointed to. If you can't reach it, ask them to attach it or to give you access to its folder.

The app loads binary glTF only. A `.gltf` with separate files, or an `.fbx`, `.obj`, `.usdz` or `.blend`, has to be exported as GLB first: in Blender, File → Export → glTF 2.0, with the glTF Binary format.

## 3. Pick the destination airport

A landmark belongs to an airport, the one a trip lands at, not to a city.

- **A code the user gave** (CDG) is used as is.
- **A city or airport name:** choose the IATA code yourself, then check it with `python3 -I tools/landmark_editor/landmark_editor.py find <code, city or airport>`.
  - It lists GlobeHop's airports, which are only those with scheduled service, and how many landmarks each already has.
  - `add` refuses a code GlobeHop doesn't have.
- **A city with several big airports** (Paris CDG and ORY, London LHR and LGW, Tokyo HND and NRT, New York JFK and EWR) only shows the landmark on trips into the airports that have it.
  - Ask which ones the user flies into, or offer the main ones.
  - `--iata CDG,ORY` adds it to each, sharing one copy of the model.

## 4. Add it

```bash
python3 -I tools/landmark_editor/landmark_editor.py add "<path to the .glb>" --iata <IATA>
```

That gives the standard setup, the same as the Space Needle (SEA) and the Tijuana Arch (TIJ):

- **Model:** copied into `landmarks/models/` under a safe file name (`Eiffel Tower.glb` becomes `Eiffel_Tower.glb`). An identical file already there is reused, so one model can serve several airports.
- **Name and id:** from the file name ("Eiffel Tower", `eiffel-tower`). `-2` is added when the destination already uses the id.
- **Size:** 2 m tall. The scale is 2 m divided by the model's own height, read from the GLB.
- **Spot:** on the floor 3 m ahead and 0.9 m right of where the user stands when the landmarks open, at (0.9, 0, −3). When that spot is taken, it uses the next free spot around it.
- **Turn:** none, so the model's front (its +z side) faces the user's way.

Change these only when the user asks:
- `--name "Eiffel Tower"` and `--id eiffel-tower`.
- `--height 3`: meters, from 0.05 to 500.
- `--position=X,Y,Z`: meters on the floor, with −z ahead. Keep the `=`, since the value often starts with a minus.
- `--yaw 30`: degrees, counterclockwise seen from above.
- `--model-name Name.glb`: the file name in `landmarks/models/`.

`--dry-run` checks everything and reports without writing.

**When it stops**, it says why and changes nothing:
- **The file name is taken by a different model.** Ask the user. `--replace` swaps the model in, and the landmarks already using it keep their heights. `--model-name` adds this one under another name.
- **The destination is full.** It already has 6 landmarks, the most allowed. Say so; the user can remove one in the editor.
- **The airport is unknown.** Recheck the code with `find`.
- **The model has no height.** The GLB is flat or empty, so ask the user to look at the export.

## 5. Check

```bash
python3 -I tools/landmark_editor/landmark_editor.py --self-test
```

Besides its own tests, it checks the repo's manifest: every rule, every model present, every scale matching its height, and the file's format. If it fails, show the failure rather than editing around it.

## 6. Report

Tell the user, in plain words:

- **What was added:** the airport (its code and name), the landmark's height and spot, and the model's size and triangle count.
- **The warnings the command printed.** They don't block anything, but they show on the headset:
  - an unsupported glTF extension is ignored (for example `KHR_materials_specular` on glass);
  - more than 100,000 triangles is heavy for the headset;
  - a lowest point away from the model's origin makes it float or sink;
  - an origin away from its middle makes a turn swing it around.
- **The next steps:**
  - The app shows the landmark after its next build: rebuild and reinstall it on their Mac, or ask Claude Code in the repo to.
  - On their Mac, `python3 -I tools/landmark_editor/landmark_editor.py` opens the editor at http://127.0.0.1:8770. There they can fine-tune the spot, height or turn, with the landmark drawn next to them and their windows.
  - The default spot is 3 m ahead, behind where GlobeHop's windows open, so they may want to move it to the side.

Leave committing to the user.
