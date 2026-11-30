---
name: globehop-add-landmark
description: Adds a GLB 3D model to the GlobeHop app (the PICOXR-WorldHop repo) as a landmark of a destination city, shown on the app's Landmarks shelf and in 3D, and standing in the user's room while a saved trip there is open. It copies the model into the app's landmark assets and adds it to landmarks.json with the same setup as the existing landmarks (2 m tall, scaled from the model's own height, on the floor at the first free spot ahead of the user, unturned), adds it to its city on the shelf with a one-line fact, renders its shelf picture, and checks it all with the repo's own landmark tool. Use this whenever the user wants to add, import, register or drop in a .glb, 3D model, monument, statue or building for a city, airport or destination in GlobeHop or WorldHop (for example 'add EiffelTower.glb to Paris' or 'put this Big Ben model in my London trips'), even if they don't say landmark, manifest or GLB.
---

# Add a landmark to GlobeHop

GlobeHop is a PICO OS 6 flight-search app. Its Landmarks shelf lists each destination city's landmarks with a picture; pinching one shows it in 3D with a one-line fact and Set as destination. While the Trips window shows a saved trip, the landmarks of the trip's destination airport stand in the user's room as miniatures.

They come from three places under `app/src/main/assets/landmarks/`:
- `landmarks.json` lists each airport's landmarks;
- `shelf.json` groups the airports into cities (a name, a place line, a region, short airport names) and holds each landmark's fact;
- `models/` has the GLB files, and `thumbs/` the shelf's pictures.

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

## 3. Pick the destination airport and its city

A landmark belongs to the airports a trip lands at, which `shelf.json` groups into cities.

- **A code the user gave** (CDG) is used as is.
- **A city or airport name:** choose the IATA code yourself, then check it with `python3 -I tools/landmark_editor/landmark_editor.py find <code, city or airport>`.
  - It lists GlobeHop's airports, which are only those with scheduled service, how many landmarks each already has, and its city on the shelf ("· in Los Angeles").
  - `add` refuses a code GlobeHop doesn't have.
- **An airport already in a city** (`find` shows "· in …"): `add` gives the landmark to every airport of that city, since they share their landmarks. Paris is CDG and ORY; Los Angeles is LAX, BUR, LGB, SNA and ONT. Tell the user which airports it lands at.
- **An airport in no city yet:** the landmark starts a new city. Draft its details and confirm them with the user:
  - `--city`: the name the shelf shows ("Seoul", "Dallas–Fort Worth"), at most 32 characters;
  - `--place`: the preview's place line, "City, State, USA" in the US and "City, Country" elsewhere ("Seattle, Washington, USA", "Madrid, Spain"), at most 48;
  - `--region`: one of americas, europe, asia, middle_east, africa or oceania;
  - for a city with several big airports (London LHR and LGW, New York JFK and EWR), ask which ones the user flies into, pass them all (`--iata LHR,LGW`), and give each a short name for the preview's "Fly into": `--label LHR=Heathrow --label LGW=Gatwick` (at most 24 characters).
- **One city at a time:** `add` refuses airports of different cities, and an airport in no city mixed with one in a city.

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

**The fact.** Draft one line for the preview's card in the shelf's style, at most 60 characters, and confirm it with the user: what it is or when it was built, and its height for a tower ("Built for the 1962 World's Fair · 184 m tall", "Opened in 1935 on Mount Hollywood"). Pass it as `--fact "…"`. Say if you're not sure of a date or a height.

**In Chinese too.** World Hop also runs in Simplified Chinese, and the app's tests fail while a shelf text has no Chinese. Draft the landmark's established Chinese name and the fact in mainland Simplified Chinese (the fact in about 28 characters) and pass them as `--name-zh "大本钟"` and `--fact-zh "…"`; for a new city also `--city-zh`, `--place-zh` and `--label-zh LHR=希思罗机场`. Confirm them with the user, and say if a name has no established Chinese form. Without them, the command lists what's missing; `python3 -I tools/l10n/build_l10n.py --export --stale` then exports it to translate.

Change these only when the user asks:
- `--name "Eiffel Tower"` and `--id eiffel-tower`.
- `--height 3`: meters, from 0.05 to 500.
- `--position=X,Y,Z`: meters on the floor, with −z ahead. Keep the `=`, since the value often starts with a minus.
- `--yaw 30`: degrees, counterclockwise seen from above.
- `--model-name Name.glb`: the file name in `landmarks/models/`.

`--dry-run` checks everything and reports without writing.

**When it stops**, it says why and changes nothing:
- **The airport is in no city yet** and `--city`, `--place` or `--region` is missing. Pass them (step 3).
- **The file name is taken by a different model.** Ask the user. `--replace` swaps the model in, and the landmarks already using it keep their heights. `--model-name` adds this one under another name.
- **The destination is full.** It already has 6 landmarks, the most allowed. Say so; the user can remove one in the editor.
- **The airport is unknown.** Recheck the code with `find`.
- **The model has no height.** The GLB is flat or empty, so ask the user to look at the export.

## 5. Render its shelf picture

```bash
python3 -I tools/landmark_editor/landmark_editor.py thumbs --model <the model's file name>
```

It draws the model in headless Chrome (three.js, the editor's own loaders, fetched from cdn.jsdelivr.net) and saves `landmarks/thumbs/<model>.png`. If Chrome or the network isn't there, tell the user to run it on their Mac; the self-test fails until the picture exists.

## 6. Check

```bash
python3 -I tools/landmark_editor/landmark_editor.py --self-test
```

Besides its own tests, it checks the repo's files:
- `landmarks.json`: every rule, every model present, every scale matching its height, and the file's format;
- `shelf.json`: every airport of `landmarks.json` in one city, each city's airports sharing its landmarks, and the facts;
- every model has a current picture in `thumbs/`.

If it fails, show the failure rather than editing around it.

## 7. Report

Tell the user, in plain words:

- **What was added:** the airports (codes and names) and their city on the shelf, new or not, the fact line, the landmark's height and spot, and the model's size and triangle count.
- **The Chinese:** what went into `shelf.zh-Hans.json`, or what the command says is still missing.
- **The warnings the command printed.** They don't block anything, but they show on the headset:
  - an unsupported glTF extension is ignored (for example `KHR_materials_specular` on glass);
  - more than 100,000 triangles is heavy for the headset;
  - a lowest point away from the model's origin makes it float or sink;
  - an origin away from its middle makes a turn swing it around.
- **The next steps:**
  - The app shows the landmark after its next build, on the shelf and in trips there: rebuild and reinstall it on their Mac, or ask Claude Code in the repo to.
  - On their Mac, `python3 -I tools/landmark_editor/landmark_editor.py` opens the editor at http://127.0.0.1:8770. There they can fine-tune the spot, height or turn, with the landmark drawn next to them and their windows.
  - The default spot is 3 m ahead, behind where GlobeHop's windows open, so they may want to move it to the side.

Leave committing to the user.
