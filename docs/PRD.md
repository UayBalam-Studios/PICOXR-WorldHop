# GlobeHop — PRD v1.0
> Human: open Claude Code in an empty repo folder and paste this whole document once. If this PRD has UI references, copy docs/ui/ into the folder first. In later sessions, say: "Continue with the next phase in docs/PRD.md."

## 0. How to execute this PRD (for Claude Code)
1. First session:
   - If docs/PRD.md doesn't exist, save this document there unchanged.
   - Create docs/PROGRESS.md with every phase marked "not started".
   - Run `pico-cli doctor --agent-tool claude-code --project "$(pwd)" --platform spatial --format json`.
   - If the CLI is missing, or the setup-owned checks (plugin installation, project context linkage, MCP resolution) don't pass, do Phase 0 Part A and stop. Otherwise, start Phase 0 Part B.
2. Later sessions: read CLAUDE.md (once it exists), docs/PROGRESS.md, and the next incomplete phase in docs/PRD.md. Work on that phase only.
3. Before coding: restate the phase goal, list the files you'll create or modify, and flag anything ambiguous. Proceed unless something blocks you.
4. Don't add dependencies, change the SDK, Kotlin, AGP, or Gradle versions, add manifest permissions, or break public APIs from earlier phases unless the phase says to. If it's unavoidable, explain why in docs/PROGRESS.md.
5. The PICO Spatial SDK is pre-1.0. Before using any SDK API, confirm it in the installed PICO knowledge base (PICO Skills, MCP docs, API reference, samples) for the version pinned in CLAUDE.md. If it isn't there, stop and report. Never substitute APIs from Meta's Spatial SDK, Android XR (Jetpack XR), or visionOS, even when the names look alike.
6. Use the PICO CLI for the emulator, install, launch, logs, screenshots, recording, and profiling, through its Skills and MCP or the commands recorded in CLAUDE.md. Don't guess subcommands; check `pico-cli <command> --help`.
7. To finish a phase:
   - Build, and get the unit tests passing.
   - Install and launch on the emulator, and run the phase's Emulator verification.
   - Save the screenshots and log excerpts to docs/evidence/phase-N/, and confirm the logs show no crash or ANR.
   - Update docs/PROGRESS.md (what's done, deviations, known issues).
   - Print the Human device checklist, and stop.
8. If a newer PRD version is pasted: replace docs/PRD.md, log the new version in docs/PROGRESS.md, and list which completed phases the changes affect before continuing.

## 1. Product summary
**Pitch:** GlobeHop is a flight-search launcher for PICO OS 6. A 3D globe floats next to a slim search bar; spin it, zoom in, and every airport with scheduled passenger service appears as a dot, with more airports showing up as you zoom closer. Pick a departure and a destination on the globe or by typing, choose dates and passengers, and Search opens the flight results in the PICO browser. The app has no network code, no account and no Google data: the globe is drawn from public-domain imagery and airport data.

**Design pillars:**
1. The globe is the picker. Every airport is a pinch away, and zooming reveals smaller airports.
2. Two ways to every answer. Anything you can do on the globe you can also do by typing, with buttons, or with a controller.
3. Hand off, don't rebuild. GlobeHop builds the search; the flight site shows the results, prices and booking.

**Target user:** PICO owners planning a trip; people demoing PICO OS 6 spatial apps.
**Use context:** seated at a desk or on a couch; sometimes standing.
**Session pattern:** 1–3 searches per session, 1–5 minutes each; recent searches bring people back.
**Spatial form:** Shared Space only. Launches into a Planar SearchWindow (the search bar). A Volumetric GlobeVolume (0.70 m cube) opens beside it at launch. A Planar SettingsWindow opens from the gear (Phase 3). Search hands off to the system browser, which opens its own window. No Full Space.
**Reality:** virtual content over passthrough; no MR features (no planes, anchors or scene mesh).
**Input:** gaze + pinch (default); controller ray + trigger; the system keyboard (virtual or paired) for text fields. On the globe: tap, drag and two-hand scale, each with a button or text alternative.

## 2. Assumptions & decisions
- D-01 Title "GlobeHop", tagline "Spin the globe. Pick your flight." applicationId and namespace `com.uaybalam.globehop`, log tag `GlobeHop`. The applicationId is permanent after the first Developer Console upload. The human runs a store-name and trademark check before submission (OQ-06).
- D-02 Stack: the native Spatial SDK fits (two windows plus one bounded volume, generated meshes, no engine features). A photorealistic, Google-Earth-style globe would favor Unity with Cesium for Unity; that is a later option (OQ-05), not v1.
- D-03 No Google Maps Platform, Google Earth or other map-tile service. Their terms forbid caching or bundling tiles and showing their place data on a non-Google map, and Google's Android map SDKs need Google Play services, which PICO headsets don't ship. The globe uses bundled public-domain imagery (D-15) and data (D-04). Google appears only as a link-out destination (D-06).
- D-04 "Available airports" = OurAirports airports with `scheduled_service = yes` and a 3-letter IATA code. Snapshot: GitHub `davidmegginson/ourairports-data`, commit `b529623d2a0b09a9be78d37fc7a7a5e1e16e3451` (2026-10-22), public domain. It yields 4,133 airports with no duplicate IATA codes. Route availability ("which airports have flights from here") isn't in the data (OQ-03).
- D-05 Tiers from the OurAirports `type`: T1 = `large_airport` (1,151), T2 = `medium_airport` (2,093), T3 = `small_airport` (764) + `seaplane_base` (71) + `heliport` (54) = 889. Zooming in adds tiers (FR-13).
- D-06 Results: Search builds a results URL and opens it with an Android VIEW intent; the system browser shows it in its own window (the "Google Flights" panel in the concept sketch). GlobeHop never fetches or shows fares. Providers: Google Flights (default, Phase 2), Kayak and Skyscanner (Phase 3, Settings). Their URL formats are undocumented; each is verified on the headset and can be disabled in `LinkConfig` (OQ-01). No Google Flights API exists.
- D-07 Containers: SearchWindow (launch, Planar), GlobeVolume (Volumetric, opened automatically after launch and from "Show globe"), SettingsWindow (Planar, Phase 3). No Stage or Full Space.
- D-08 Reality: Shared Space with passthrough. No MR features, no tracking providers.
- D-09 Input: gaze + pinch default; controller ray + trigger; keyboard only for text fields. Every globe action has an alternative: zoom buttons, Reset, the From/To picker segment, typing in the fields.
- D-10 Zoom is four discrete levels (§4 FR-09 table). L0 is a full sphere; L1–L3 are spherical caps ("lenses") that magnify the area around the focus point and always fit inside the volume. Discrete levels keep every vertex inside the volume bounds and make meshes, picking and labels deterministic.
- D-11 Panning at L1–L3 applies when a drag ends (one recentre per drag, with a crossfade). L0 rotates live with the drag. Smooth live panning of caps is OQ-07.
- D-12 Picking: one pinch on the globe resolves to zero, one or several nearby airports (FR-10). One → it's selected; several → a list of the 5 nearest with "Zoom in here"; none → zoom in on that spot. The list is text only; candidates aren't tagged on the globe, because at the Globe level several candidates often sit within a few millimeters of each other.
- D-13 The globe always fills the *active* field. From is active first; selecting it moves the focus to To. The user switches with the toolbar's Pick From|To segment or by tapping a field.
- D-14 All globe content is unlit: the imagery has baked shading, and unlit avoids image-based-lighting setup in a volume. The plane model uses `KHR_materials_unlit`.
- D-15 Imagery: NASA "Blue Marble: Next Generation with Topography and Bathymetry", December 2004, equirectangular 21600×10800 (about 2 km per pixel), credited "NASA Earth Observatory". `tools/build_basemap.py` cuts it into a three-level tile pyramid (Phase 5). Until then, `PlaceholderBasemap` draws a procedural graticule (ocean color, lat/lon lines, coordinate labels) at runtime.
- D-16 Airport dots are generated meshes, one per tier per level (hexagon discs), never one entity per airport. Picking is math on lat/lon (FR-10), not per-entity hit tests. `MeshInstancesResource` (GPU instancing, in the 6.1.9 reference) is the fallback if mesh rebuilds miss PERF-03 (R-04).
- D-17 Labels (IATA codes, From/To tags, the route label) are drawn into one 1024² texture atlas and shown on quads in one mesh, not as per-label UI panels.
- D-18 No hover highlight on the globe surface unless the Phase 1 probe finds the system hover effect subtle (`GlobeConfig.GLOBE_HOVER`, default false). A highlight on the whole sphere carries no information; every 2D control keeps its hover state.
- D-19 Default focus: the mean position of the device-locale country's T1 airports (T2 if it has none); fallback (20.0°, 0.0°). No location permission.
- D-20 Trip rules: today = the device's local date; departure ≥ today; dates ≤ today + 330 days; return ≥ departure (same-day return allowed); 1–9 adult passengers; trip types Round trip and One way (multi-city out of scope).
- D-21 English UI only. Airport names come from OurAirports unchanged (diacritics kept).
- D-22 Distance units: mi when the locale country is US, GB, LR or MM, else km; Settings overrides (Phase 3). Distances use a spherical Earth, R = 6371.0088 km.
- D-23 Local data only: `trip.json`, `recents.json`, SharedPreferences (Phase 3). No accounts, no analytics, no network code, no permissions in release builds.
- D-24 Volume coordinates: origin at the volume center, +x right, +y up, +z toward the user, meters (confirmed in Phase 1). Globe frame: +y = north pole, (0°, 0°) on +z, east toward +x.
- D-25 All globe meter values are specified for `GlobeConfig.VOLUME_M = 0.70` and scale by `VOLUME_M / 0.70`, so the Phase 1 size check changes one number.
- D-26 The emulator may not render volumes, deliver spatial gestures, or have a browser. Debug commands drive every emulator check through the same code paths; EVT lines are the primary evidence and screenshots may be black. Gesture feel and placement are accepted on the headset.
- D-27 UI reference: docs/ui/01_concept_sketch.png (§6.6). Its "Google Flights" panel is the external browser window, not an app container. The numbers in this PRD win over the sketch.
- D-28 No app audio. UI clicks come from PicoTheme's built-in indication.
- D-29 The Phase 1 WebView probe (debug builds only) needs `android.permission.INTERNET`, declared only in `app/src/debug/AndroidManifest.xml`. Release builds declare no permissions.
- D-30 Store: a free app with no PICO platform services (no entitlement check, no achievements). Phase 7 prepares the listing; it doesn't publish.

## 3. User flows
**F1 First search**
1. The user opens GlobeHop. SearchWindow shows row 1 (Round trip ▾, 1 passenger ▾), row 2 (From and To fields, swap, Departure, Return, Search flights) and the status line "Pick your departure airport on the globe, or type a city or code." The From field shows the "on globe" icon (it's active).
2. GlobeVolume opens next to the bar (below it where the platform allows, SP-02): the globe faces the user's country (D-19) with large airports as amber dots. Below it, the toolbar: − · Globe · + | Pick: From | To | Reset.
3. The user drags to spin the globe and pinches on Tijuana. Ten large airports are within reach of the pinch, so the "Which airport?" list shows the 5 nearest: TIJ, SAN, PSP, SNA, SBD. The user picks TIJ: a blue pin with the label "FROM · TIJ" appears, the From field reads "Tijuana (TIJ)", the active field moves to To, and the status line reads "Now pick where you're going." (An isolated airport, such as Anchorage, is selected by a single pinch with no list.)
4. The user types "cancun" in To. One suggestion appears: "CUN · Cancún International Airport — Cancún, Mexico". Choosing it fills To and the globe turns to Cancún, where a red "TO · CUN" pin appears. Status: "Choose your dates."
5. Departure opens the date dialog with a range picker. The user picks Dec 10–17; the buttons read "Thu, Dec 10" and "Thu, Dec 17". Status: "Ready. Search opens Google Flights in your browser."
6. Search flights opens the browser window with Google Flights results for TIJ → CUN, Dec 10–17, 1 passenger.
7. From Phase 5, once both airports are set, the globe turns to the midpoint of the route instead of to Cancún, an arc grows between them, a small plane flies along it, and the label "TIJ → CUN · 3,235 km" (or "2,010 mi", D-22) floats at the top of the arc.

**F2 Busy area:** the user pinches Western Europe at the Globe level. Several airports are near the pinch, so the "Which airport?" list shows the 5 nearest by distance from the pinch, plus "Zoom in here" (Phase 4) and Cancel. Picking a row selects that airport; "Zoom in here" magnifies that area.

**F3 Zoom and explore (Phase 4):** + or a two-hand pinch-out goes Globe → Region → Area → Close-up; − or pinch-in goes back. Pinching an empty spot zooms in there. Each level shows more airports (Region adds medium airports, Area adds small ones) and IATA labels. At Region and below, a drag recentres the view when the hand lets go. Reset returns to the Globe level facing From (or the default focus).

**F4 One way, passengers:** Round trip ▾ → One way hides the Return date ("One way"). 1 passenger ▾ → a menu of 1–9.

**F5 Recent searches (Phase 3):** the clock icon lists the last 8 searches ("TIJ → CUN · Dec 10–17 · 1"). Choosing one restores airports, trip type and passengers, and the dates if they're still in the future; otherwise the dates are cleared and the status asks for new ones.

**F6 Problems:**
- Search is disabled until the trip is complete; the status line says what's missing (UI-05).
- No app handles the link: a dialog "Couldn't open your browser" with Copy link and Close.
- Airports still loading at launch (≤ 300 ms): fields and the globe show "Loading airports…".
- Airport data fails to load: the status line reads "Airport data couldn't be loaded. Reinstall GlobeHop." and the globe shows no dots.

**F7 Interruptions:**
- GlobeVolume closed with its system control: SearchWindow shows "Show globe"; reopening restores the level and focus (kept in the app-scoped `GlobeSession`).
- SearchWindow closed while the globe is open: Phase 1 records the platform behavior; the toolbar gets a "Search bar" button only if the knowledge base documents reopening the default container.
- Backgrounded: spin, fly-to and the plane pause; they resume on return.
- Process death: Phases 1–2 lose the trip. From Phase 3 the trip and recents return at the next launch (dates in the past are cleared); the globe starts at the Globe level facing From.
- Recenter: windows and volume are system-managed; the app does nothing.

**Empty, loading and error states:**
- Loading (≤ 300 ms after launch): fields disabled with placeholder "Loading airports…"; the globe shows the sphere without dots.
- No suggestions: the suggestion list shows "No airports match "{query}". Try a city, airport name or 3-letter code."
- Pinch on an empty spot at Close-up: snackbar "No airports here. Zoom out or type a city." (4 s).
- Browser failure and data failure: F6.

## 4. Requirements
### FR — Functional
- FR-01 Airport data (`AssetAirportRepository` in `:app`, `AirportCodec` and `AirportIndex` in `:core`): at app start, on `Dispatchers.IO`, read `assets/data/airports.tsv` and `assets/data/airports_meta.json` (DATA-01; the JSON is read with Android's built-in `org.json`, no new dependency). Validation per row: exactly 11 tab-separated columns; IATA matches `^[A-Z]{3}$` and is unique; tier in 1..3; kind in L/M/S/W/H; lat in [−90, 90]; lon in [−180, 180]. Invalid rows are skipped and counted. Fewer than `AirportConfig.MIN_VALID_AIRPORTS = 1000` valid rows, a wrong header or a missing file → `AirportsState.Failed(reason)` (F6). `AirportIndex` holds the airports sorted by IATA, a map by IATA, one list per tier, and a `FloatArray` of globe-frame unit vectors (x, y, z per airport, FR-09). `displayCity` = city, or the name when the city is blank. Exposes `StateFlow<AirportsState>` (Loading / Ready(index) / Failed) and emits `airports_loaded count t1 t2 t3 skipped ms`.
- FR-02 Airport search (`AirportSearch`, pure):
  - Normalization (`TextNorm.normalize`): Unicode NFD, drop combining marks, lowercase with `Locale.ROOT`, replace every run of characters outside `[a-z0-9]` with one space, trim. "São Paulo" → "sao paulo"; "Cancún" → "cancun"; "Zürich" → "zurich"; "Ba'a - Rote Island" → "ba a rote island". Normalized name, city and country strings are precomputed once per index.
  - Inputs: `raw` (as typed), `qn` = normalize(raw), `qu` = raw.trim().uppercase(Locale.ROOT).
  - Score per airport (the lowest that applies): 0 = `qu` is 3 letters A–Z and equals the IATA; 1 = `qu` is 1–2 letters A–Z and the IATA starts with it; 2 = `qn` has ≥ 2 characters and the normalized city starts with it; 3 = `qn` has ≥ 2 characters and the normalized name, or any word in it, starts with it; 4 = `qn` has ≥ 3 characters and the normalized country name starts with it; 5 = `qn` has ≥ 3 characters and is a substring of the normalized name or city.
  - Sort by (score, tier, normalized city, IATA); return the first `SearchConfig.MAX_SUGGESTIONS = 6`. A blank query returns nothing.
  - With the bundled data: "tij" and "TIJ" → TIJ first; "cancun" and "Cancún" → CUN first; "new york" → JFK and LGA first and second; "sao paulo" → CGH and GRU first and second; "heathrow" → LHR first; "ti" → 6 results whose IATA codes all start with TI.
- FR-03 Trip draft (`TripReducer`, pure). `TripDraft(from: String?, to: String?, tripType: ROUND_TRIP | ONE_WAY, passengers: Int, departure: LocalDate?, returnDate: LocalDate?, active: FROM | TO)`; defaults: nulls, ROUND_TRIP, 1, active FROM. Actions:
  - `SelectAirport(iata, field?, source)`: sets `field` (the active field when null). After setting FROM while `to` is null → active = TO. After setting TO while `from` is null → active = FROM. Otherwise the active field doesn't change. Emits `airport_selected field iata source` and, when it changes, `field_active field reason=auto`.
  - `SetActive(field)` → `field_active field reason=user`.
  - `Swap` exchanges from and to; the active field doesn't change. `Clear(field)` empties it and makes it active.
  - `SetTripType(t)`: ONE_WAY clears `returnDate`. `SetPassengers(n)`: clamped to 1..`TripConfig.MAX_PASSENGERS = 9`. `SetDates(dep, ret?)`: `ret` is ignored for ONE_WAY.
  - `Restore(draft)` replaces the draft (Phase 3, after FR-04 `sanitize`).
  - Selecting the airport that's already in the other field is allowed; FR-04 blocks the search.
- FR-04 Trip rules (`TripRules`, pure; `TripConfig.MAX_DAYS_AHEAD = 330`):
  - `check(draft, today)` → `Ready` or `Blocked(reason)`, testing in this order: NO_FROM, NO_TO, SAME_AIRPORT, NO_DEPARTURE, DEPARTURE_PAST (departure < today), TOO_FAR_AHEAD (departure or return > today + 330 days), NO_RETURN (ROUND_TRIP without a return), RETURN_BEFORE_DEPARTURE.
  - `sanitize(draft, today)` (restore, Phase 3): departure < today or > today + 330 → clear both dates; return < departure or > today + 330 → clear the return.
  - Search flights is enabled only for `Ready`. A tap while disabled can't happen; DBG `search` on a blocked draft emits `search_blocked reason`.
- FR-05 Dates: the Departure and Return buttons open `DatePickerDialog` hosting a `DateRangePicker` (ROUND_TRIP; initial selection = current dates) or a `DatePicker` (ONE_WAY). Selectable range [today, today + 330 days]. Confirm → `SetDates` → `dates_set dep ret`; Cancel → no change. Conversions between the picker's millisecond values and `LocalDate` follow the knowledge base for the pinned SDK (Phase 1 records whether they're UTC midnight values). Today comes from `Clock` (TECH-05; DBG `today` overrides it in debug builds).
- FR-06 Flight links (`FlightLinkBuilder`, pure; templates in `LinkConfig`). Input `LinkQuery(from, to, tripType, departure, returnDate?, passengers)`; dates as ISO `yyyy-MM-dd` unless stated:
  - GOOGLE_FLIGHTS (Phase 2): `https://www.google.com/travel/flights?q=` + `URLEncoder.encode(text, UTF_8)` (spaces become `+`), where text = `Flights from {FROM} to {TO} on {DEP}` + (ROUND_TRIP: ` returning {RET}`; ONE_WAY: ` one way`) + (passengers ≥ 2: ` {N} adults`).
    - Round trip, 1 passenger: `https://www.google.com/travel/flights?q=Flights+from+TIJ+to+CUN+on+2026-12-10+returning+2026-12-17`
    - One way, 2 passengers: `https://www.google.com/travel/flights?q=Flights+from+TIJ+to+CUN+on+2026-12-10+one+way+2+adults`
  - KAYAK (Phase 3): `https://www.kayak.com/flights/{FROM}-{TO}/{DEP}` + (ROUND_TRIP: `/{RET}`) + (passengers ≥ 2: `/{N}adults`). Example: `https://www.kayak.com/flights/TIJ-CUN/2026-12-10/2026-12-17/2adults`.
  - SKYSCANNER (Phase 3): `https://www.skyscanner.com/transport/flights/{from}/{to}/{yyMMdd}/` + (ROUND_TRIP: `{yyMMdd}/`) + `?adultsv2={N}`, codes lowercase. Example: `https://www.skyscanner.com/transport/flights/tij/cun/261210/261217/?adultsv2=1`.
  - `LinkConfig.ENABLED` (GOOGLE_FLIGHTS true, KAYAK true, SKYSCANNER true) is set from the human's Phase 2–3 device checks; a provider set to false disappears from Settings, and a stored choice of it falls back to GOOGLE_FLIGHTS.
- FR-07 Opening links (`ExternalLinkOpener` in `:app`): `Intent(ACTION_VIEW, Uri.parse(url))` with `CATEGORY_BROWSABLE`, started from the SearchWindow's context the way the knowledge base documents for launching another app's activity from a spatial app (Phase 1 records the flags). Success → `link_opened provider ok=true handler=<package>`. `ActivityNotFoundException` or `SecurityException` → `link_opened ok=false reason=no_handler|error` and the UI-06 dialog (Copy link puts the URL on the clipboard as plain text → snackbar "Link copied", `link_copied`). Debug builds can swap in `FakeLinkOpener` (DBG `link_opener fake`), which records the URL and emits `link_captured url=<url>`. Every search emits `search_started provider from to type pax dep ret` and `link_built provider host chars`. `SearchThrottle` (pure, `:core/trip`) ignores a Search flights that comes within `TripConfig.SEARCH_REPEAT_MS = 1500` of the previous *started* search (`search_ignored reason=repeat`); blocked attempts don't count.
- FR-08 Globe state (`GlobeReducer`, pure). `GlobeViewState(level 0..3, focus LatLon, candidates: CandidateList?, transitioning: Boolean, animating: Boolean, spinning, routeShown, lastInteractionMs)`. Actions: `TapAt(hitLatLon)`, `ChooseCandidate(i)`, `ZoomInHere`, `DismissCandidates`, `ZoomIn`, `ZoomOut`, `Reset`, `DragUpdate(dx, dy)` (L0), `DragEnd(dx, dy)`, `ScaleEnd(factor)`, `FlyTo(latLon, reason)`, `AnimationDone`, `TransitionDone(level, focus)`, `Tick(nowMs)`, `SetRoute(from?, to?)` (Phase 5). Effects: `SelectAirport(iata, source)` (sent to `TripRepository`), `Rebuild(level, focus)`, `Animate(fromFocus, toFocus, durationMs)`, `Evt`. `Rebuild` sets `transitioning = true`; the app sends `TransitionDone` after the new group is attached and the crossfade ends, which clears it. While `transitioning` is true, `TapAt`, `ZoomIn`, `ZoomOut`, `ZoomInHere`, `ScaleEnd` and `DragEnd` are ignored (FR-10 `busy`). The picking field lives in the TripDraft (FR-03); the reducer reads it, never stores it.
- FR-09 Globe geometry (`GlobeMath`, `LevelSpec`, `SphereMeshBuilder`, `CapMeshBuilder`; pure; meters at `VOLUME_M = 0.70`, D-25):
  - Globe-frame unit vector for latitude φ, longitude λ: n(φ, λ) = (cos φ sin λ, sin φ, cos φ cos λ).
  - Orientation for focus (φ0, λ0): O = Rx(φ0) · Ry(−λ0), with Rx(a) = [[1,0,0],[0,cos a,−sin a],[0,sin a,cos a]] and Ry(b) = [[cos b,0,sin b],[0,1,0],[−sin b,0,cos b]]. O maps n(focus) to (0, 0, 1) and keeps north up. A view-frame direction u maps back with n = Oᵀ u, lat = asin(n.y), lon = atan2(n.x, n.z).
  - Levels (`LevelSpec`; R_k = `DISPLAY_HALF_W_M` 0.30 / sin θ_k; caps have their apex at z = `CAP_APEX_Z_M` 0.20 and center c_k = (0, 0, 0.20 − R_k)):

    | Level | UI name | Shape | θ_k | Surface radius | Tiers shown | Dot radius | IATA labels | Focus lat limit | Pick radius ≈ |
    | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
    | 0 | Globe | sphere, center (0,0,0) | — | R0 = 0.28 m | T1 | 0.0025 m | none | ±70° | 455 km |
    | 1 | Region | cap | 30° | 0.6000 m | T1, T2 | 0.0030 m | T1 | ±59° | 212 km |
    | 2 | Area | cap | 10° | 1.7276 m | T1–T3 | 0.0035 m | T1, T2 | ±79° | 74 km |
    | 3 | Close-up | cap | 3.5° | 4.9141 m | T1–T3 | 0.0040 m | T1–T3 | ±85.5° | 26 km |

  - Content center: every position below is relative to `contentCenter` = (0, `CONTENT_CENTER_Y`, 0). CONTENT_CENTER_Y = 0 when `TOOLBAR_MODE` is TOOLBAR or AUGMENT. In PANEL mode (SP-04) it's +0.03 m, with R0 = 0.26 m and `DISPLAY_HALF_W_M` = 0.27 m. Every number in this PRD's tables, examples and tests is for TOOLBAR mode at VOLUME_M 0.70, and `:core` tests always construct that configuration, whatever the device values in CLAUDE.md.
  - L0 point for (φ, λ): p = R0 · O·n. The L0 group's entity rotation is O, so the sphere, dots and pins are built once in the globe frame and rotating costs one transform.
  - Cap point for (φ, λ): u = O·n, visible when u.z ≥ cos θ_k; p = c_k + R_k · u. Caps are built directly in view coordinates (their entity rotation is identity). Every cap vertex satisfies |x|, |y| ≤ 0.30 m and 0.20 − R_k(1 − cos θ_k) ≤ z ≤ 0.20 (edge z: L1 0.1196, L2 0.1738, L3 0.1908).
  - Sphere mesh: `SPHERE_LAT_SEGMENTS = 64` × `SPHERE_LON_SEGMENTS = 128`, split into a west (λ −180…0) and an east (0…180) hemisphere mesh of 65 × 65 vertices and 8,192 triangles each; per-hemisphere UV u = (λ − λmin)/180, v = (90 − φ)/180 (top-left origin, `GlobeConfig.FLIP_V = false`); counter-clockwise winding seen from outside (`GlobeConfig.WINDING_CCW = true`). Phase 1 sets FLIP_V and WINDING_CCW from the probe.
  - Cap mesh: apex vertex plus `CAP_RINGS = 24` rings × `CAP_SEGMENTS = 64`; ring i at angle αᵢ = i/24 · θ_k, segment j at βⱼ = j/64 · 2π, u = (sin α cos β, sin α sin β, cos α); 1,537 vertices, 3,008 triangles. Vertex UVs map into the region texture (FR-18).
  - Focus latitude is clamped to the level's limit (90° − θ_k − 1°; 70° at L0), so no cap contains a pole and the cap's Δλ offsets from the focus (FR-18) never wrap.
- FR-10 Picking (`GlobePicker`, `PickResolver`; pure):
  - `latLonAt(hit, state)`: `hit` is the tap position in volume coordinates (converted per Phase 1's `TAP_SPACE`); direction from the shape center (`contentCenter` at L0, `contentCenter` + c_k at L1–L3), normalized, → u → lat/lon via Oᵀ.
  - Candidates: airports shown at the level (FR-13), front-facing (L0: u.z > 0; caps: inside the cap), whose angular distance from the hit ≤ `PICK_RADIUS_M` (0.020) / R_k radians; sorted by distance, then tier.
  - Rules: 1 candidate → `SelectAirport(source=globe)`; ≥ 2 → a `CandidateList` of the first `LIST_MAX = 5` (UI-08), whose "Zoom in here" zooms one level centered on the hit (hidden at L3); 0 → zoom in one level centered on the hit (L0–L2), or at L3 the snackbar "No airports here. Zoom out or type a city."
  - Phase 2 subset (zoom arrives in Phase 4): 0 candidates → the snackbar at every level; the list has no "Zoom in here".
  - While a level change or recentre is in flight (FR-08 `transitioning`), taps are ignored (`result=busy`) and the zoom buttons are disabled. A selection or a level change dismisses an open list.
  - DBG `tap` on a lat/lon that isn't shown at the current view → `result=invisible`, nothing else happens.
  - Emits `globe_pick lat lon level candidates result=select|list|zoom|none|busy|invisible`; `candidate_chosen index iata`; `candidate_list_dismissed reason`.
  - Reference (bundled data, focus and pinch exactly on the airport): JFK at L0 → 14 candidates, list starts with JFK; L1 → 16; L2 → 9; L3 → 5 (JFK, LGA, NYS, TSS, JRA in distance order) → list. ANC, AKL or PPT at L0 → 1 → select. HNL at L0 → 4 (HNL, OGG, LIH, KOA) → list. TIJ at L0 → 10 → list (TIJ, SAN, PSP, SNA, SBD).
- FR-11 Rotation and panning:
  - L0 drag (live): from the cumulative drag translation (dx, dy) in volume meters since the drag started, focus = (clamp(φs − deg(dy / R0), −70°, 70°), wrap180(λs − deg(dx / R0))), so the surface follows the hand. `globe_focus lat lon reason=drag` at drag end.
  - L1–L3 drag (on release): |(dx, dy)| is clamped to `PAN_MAX_FRAC = 0.9` × 0.30 m; the new focus is the lat/lon shown at cap point (x = −dx, y = −dy) (the point that moves to the center when the content follows the hand), then clamped per FR-09 → `Rebuild` with a crossfade; `globe_focus reason=pan`.
  - Fly-to (choosing an airport by text, Reset, route): at L0, `OrientationAnimator` slerps from the current to the target orientation over clamp(angle / `FLY_DEG_PER_S` (150) s, 0.4 s, 1.2 s) with ease-in-out cubic; at L1–L3 it recentres (`Rebuild`). Reduce motion (Phase 3) makes both instant. `Animate` sets `animating`; FrameDriver sends `AnimationDone` when it lands, which emits `globe_focus lat lon reason=fly|reset|route|search`. From Phase 5, when a selection completes a From/To pair, only the route fly-to (FR-17) runs; the search fly-to for that selection is skipped.
  - Any tap, drag, zoom, list action or airport selection stops the spin and fly-to (`spin state=off reason=interaction`).
- FR-12 Zoom (Phase 4): ZoomIn and ZoomOut (toolbar buttons, DBG) keep the focus; a 0-candidate pinch and "Zoom in here" zoom in centered on the hit; `ScaleEnd(f)` from the two-hand scale gesture (targeted to the same collider entities as taps, SP-06) zooms in for f ≥ `SCALE_ZOOM_IN = 1.30` and out for f ≤ `SCALE_ZOOM_OUT = 0.77`, otherwise nothing. Reset → L0 facing From (or the D-19 default). Transition: build the new level off the main thread, attach it, then crossfade old → new over `LEVEL_FADE_MS = 200` (instant if the opacity component isn't confirmed or reduce motion is on). Emits `globe_level from to lat lon reason=tap|button|gesture|list|reset|route|debug` and `globe_level_ready level ms tris dots labels`.
- FR-13 Dots (`DotMeshBuilder`, pure): every airport shown at the level (FR-09 tiers; at caps only those with u.z ≥ cos(θ_k − 0.3°)) except the From and To airports (they get pins, FR-15) becomes a hexagon disc: center (R + `DOT_LIFT_M` 0.001) on the airport's normal, radius = level dot radius × tier factor (T1 1.0, T2 0.8, T3 0.65), lying in the tangent plane spanned by east e = (cos λ, 0, −sin λ) and north = (−sin φ sin λ, cos φ, −sin φ cos λ) (rotated by O at caps), 7 vertices and 6 triangles, normals = the radial direction. One mesh per tier with an unlit color (UI-11). L0 T1 = 1,151 dots = 6,906 triangles.
- FR-14 Labels (`LabelPlanner` and `LabelQuadBuilder`, pure; `LabelAtlas` and `LabelAssembler` in `:app`):
  - Sizes come from the atlas, so planning and rendering agree. `LabelAtlas` measures each string at 40 px bold sans-serif and passes `widthEm` (measured px ÷ 40) to the planner. A quad is 1.6 × `LABEL_TEXT_M` (0.011 m) tall and (widthEm + 0.6) × `LABEL_TEXT_M` wide, both × labelScale. Its atlas cell is 64 px tall and (measured px + 24 px) wide (12 px padding per side), so quad and cell share one aspect ratio.
  - From/To (placed first, never dropped): "FROM · {IATA}" for the From pin and "TO · {IATA}" for the To pin, when the airport is shown at the level. Each lies in the tangent plane at the pin head's radius (surface + `PIN_STEM_H_M` + 2 × `PIN_HEAD_R_M`), centered on the pin, shifted north by half its height + 0.004 m. If the To label comes within `LABEL_GAP_M = 0.002` of the From label, it moves up (local north) by one label height + LABEL_GAP_M, at most 3 times, and is then kept where it is.
  - Route label (Phase 5, L0 only): placed after From/To, never dropped.
  - IATA labels (from L1): the level's label tiers (FR-09 table), ordered by tier ascending, then angular distance to the focus ascending, each `LABEL_OFFSET_M = 0.005` right of its dot. A label is kept when its rectangle (in the view x/y plane) keeps at least `LABEL_GAP_M` clearance from every kept rectangle and every pin head, stays inside |x|, |y| ≤ `DISPLAY_HALF_W_M` + 0.02 (0.32 m), and fewer than `MAX_LABELS = 40` IATA labels are kept; otherwise it's dropped.
  - Quads lie in the tangent plane with right = local east and up = local north (at |φ| > 85°, the projections of +x and +y), lifted `LABEL_LIFT_M = 0.002` above the surface.
  - `LabelAtlas` shelf-packs the cells (row height 64 px) into one 1024×1024 ARGB bitmap: a rounded plate `#000000` at 55% alpha with white text. One mesh, one material with alpha blending (Phase 1 confirms the blending mode).
  - labelScale = the Settings label size (1.0 / 1.25 / 1.5; Phase 3). Emits `labels_planned level count dropped`.
- FR-15 Pins (`PinAssembler`): From and To each get a stem (cylinder, height `PIN_STEM_H_M = 0.014`, radius 0.0012) and a head (sphere, radius `PIN_HEAD_R_M = 0.0042`) from the SDK's primitive meshes, along the airport's normal; unlit colors per UI-11. Shown when the airport is shown at the level (at L0 the sphere hides back-side pins).
- FR-16 Auto-rotate (Phase 4): at L0 only, when the setting is on (default true), reduce motion is off, no route is shown and no list is open, `IDLE_BEFORE_SPIN_MS = 8000` after the last interaction λ0 increases by `SPIN_DEG_PER_S = 4` per second. Emits `spin state=on|off reason=idle|interaction|setting|route|level`.
- FR-17 Route (Phase 5, `RouteArcBuilder` and `PlaneTrack` pure, `RouteAssembler` in `:app`):
  - When From and To are both set and different: route mode. The view goes to L0 and flies to the great-circle midpoint (latitude clamped to ±60°).
  - Arc: `ARC_SEGMENTS = 96` slerp samples between n(From) and n(To); radius R0 + h · sin(πt) with h = min(`ARC_H_MAX_M` 0.030, `ARC_H_MIN_M` 0.015 + 0.030 · d / 20015.1 km) (routes longer than about 10,000 km all get 0.030 m); a 6-sided tube of radius `ARC_TUBE_R_M = 0.0012`; grows from From to To over `ARC_GROW_MS = 600`. If the angle between the endpoints exceeds 179.5°, slerp through the intermediate direction normalize(n_from × (0,1,0)) × sign so the path is defined.
  - Plane: `models/PH_plane.glb` scaled to `PLANE_LEN_M = 0.035`; moves along the arc in `PLANE_LOOP_MS = 5000`, waits `PLANE_DWELL_MS = 800` at To, restarts; forward = arc tangent, up = radial.
  - Label "{FROM} → {TO} · {distance}" (FR-22) at the arc apex.
  - The route shows at L0 only and hides at L1–L3. Clearing either field removes it. Reduce motion: no grow animation, plane parked at t = 0.5.
  - Emits `route_shown from to km` (2 decimals, e.g. `km=3234.80`), `route_hidden reason`.
  - Reference: TIJ–CUN 3,234.8 km, midpoint (27.601°, −101.139°), h = 0.0198 m; JFK–LHR 5,539.8 km, midpoint (52.215°, −41.307°), h = 0.0233 m.
- FR-18 Basemap (`BasemapSource` interface in `:app`; region math in `:core`):
  - `hemisphere(WEST|EAST)` → 2048×2048 bitmap covering 180° × 180°.
  - `region(box, maxPx)` → bitmap plus the box it covers. `RegionBox` (pure): latitudes [φ0 − θ − m, φ0 + θ + m] and longitude offsets Δλ = wrap180(λ − λ0) within ± (asin(min(1, sin(θ + m) / cos φ0)) + m), with m = `BBOX_MARGIN_DEG = 0.5`.
  - Region bitmap size: width = min(2048, ⌈Δλ span × pxPerDeg⌉) and height = min(2048, ⌈lat span × pxPerDeg⌉), with pxPerDeg = 22.76 (L1) or 60.0 (L2, L3).
  - Cap vertex UV = ((Δλ − Δλmin) / Δλ span, (φmax − φ) / φ span).
  - `PlaceholderBasemap` (Phase 1): procedural; ocean `#0E3B5A`; graticule every 15° on hemispheres and, on regions, every 10° (lat span > 40°), 5° (> 12°) or 1°; lines white at 22% alpha (3 px), the equator, the prime meridian and ±180° at 45% (5 px); a label like "30N 60W" at every labeled intersection (30° on hemispheres; the line spacing on regions), 36 px, white at 70%.
  - `TileBasemap` (Phase 5): t0 hemispheres from `basemap/t0/`; regions composited from `t1` (L1) or `t2` (L2–L3, falling back to t1 when the manifest lists no t2) with a filtered `Canvas` on `Dispatchers.Default`.
  - Emits `basemap_ready source=placeholder|tiles ms` and `region_texture_composed level tiles w h ms`.
- FR-19 Trip memory (Phase 3): the draft is saved to `trip.json` 500 ms after its last change; each search is added to `recents.json` (newest first, at most `TripConfig.MAX_RECENTS = 8`, de-duplicated by from, to, type, dates and passengers). At launch, `trip.json` is restored through `TripRules.sanitize` (`trip_restored from to dep ret cleared`). Choosing a recent restores it the same way (`recent_applied index`); when its dates were cleared the status line says "Those dates have passed. Choose new dates."
- FR-20 Settings (Phase 3, SettingsWindow UI-09): search provider (FR-06), auto-rotate (on), reduce motion (off), label size (100% / 125% / 150%), distance units (km / mi; default per D-22), Clear recent searches (two taps within `CONFIRM_ARM_MS = 3000`), About (UI-09). Changes apply live and emit `settings_changed key value`.
- FR-21 Default focus (`DefaultFocus`, pure): the normalized mean of the unit vectors of the locale country's T1 airports (T2 if it has none) → lat/lon; no airports → (20.0°, 0.0°). Bundled data: MX → (22.01°, −100.51°); US → (38.11°, −95.95°).
- FR-22 Distances (`Geo`, pure): haversine with R = 6371.0088 km; display rounded to an integer with locale grouping, "3,235 km" or "2,010 mi" (1 mi = 1.609344 km).
- FR-23 Probes (Phase 1, debug builds only): the tasks in Phase 1 emit `probe_*` lines and record their answers in CLAUDE.md.

### SP — Spatial
- SP-01 SearchWindow: the default WindowContainer from the `planar` template, Planar, 1280×272 dp (1280×672 dp when `SearchConfig.SUGGEST_MODE = INLINE`), `ContentSize` resize with min = max, default world scale, material background on. Placement: system default at launch.
- SP-02 GlobeVolume: WindowContainer id `globe`, `Form.Volumetric`, `WindowContainerSize` 0.70 × 0.70 × 0.70 m (`GlobeConfig.VOLUME_M`; with a `LengthUnit` for meters if the knowledge base documents one, otherwise the dp conversion Phase 1 records), `VolumeAlignment.Gravity`, fixed size. Placement: below SearchWindow if `Placement.Orientation` documents it, otherwise the system default. Opened automatically once per process start right after SearchWindow first composes (`globe_open_requested reason=launch`), and by "Show globe". One instance.
- SP-03 SettingsWindow (placeholder in Phase 1, real in Phase 3): WindowContainer id `settings`, Planar, 720×760 dp, fixed; placement: system default (beside SearchWindow if a `Placement` value documents it). One instance; Settings toggles it.
- SP-04 GlobeToolbar: the Spatial UI `Toolbar` on GlobeVolume (bottom center) if it works in a Volumetric container; otherwise an `Augment` below the volume (offset 0.04 m below its bottom face); otherwise an `AttachmentPanel` inside the volume centered at (0, −0.29, 0.24) m, 0.56 × 0.07 m, with the PANEL geometry from FR-09 (content center y = +0.03 m, R0 = 0.26 m, DISPLAY_HALF_W_M = 0.27 m). Phase 1 records `TOOLBAR_MODE = TOOLBAR | AUGMENT | PANEL`.
- SP-05 Bounds: every vertex the app generates stays inside |x|, |y|, |z| ≤ VOLUME_M / 2 − `BOUNDS_MARGIN_M` (0.02) = 0.33 m. Worst cases (TOOLBAR mode): the L0 route apex at 0.28 + 0.030 = 0.310 m, with the plane's nose at 0.3105 m and its fin tip at 0.316 m; pin tops at 0.298 m; IATA labels kept within 0.32 m (FR-14). PANEL mode: the globe top plus the route reaches 0.03 + 0.26 + 0.030 + 0.006 = 0.326 m and the panel's bottom edge sits at −0.325 m. `BoundsTest` checks the generated meshes in both modes.
- SP-06 Entity tree (`GlobeAssembler`):
  - `GlobeRoot`
    - `L0Group` (rotation O): west and east hemisphere meshes, the T1 dots mesh, From/To pins, the L0 labels mesh, and `RouteGroup` (arc, plane, route label; Phase 5).
    - `CapGroup` (identity rotation): the cap mesh, up to three dot meshes, pins, the labels mesh.
  - Only one group is visible at a time (both during a crossfade).
  - Interaction: `L0Group` has `InteractableComponent` and a `CollisionComponent` with `ShapeResource.createSphere(R0)`. The cap mesh entity has `InteractableComponent` and `ShapeResource.createStaticMesh(capMesh)` (`createConvexMesh` as the fallback).
  - The tap, drag and scale detectors target these entities. `HoverEffectComponent` only if `GLOBE_HOVER` is true (D-18).
- SP-07 Popups and dialogs:
  - Suggestions: a `SpatialPopup` anchored below the field being typed in (SUGGEST_MODE = POPUP), or an inline list in the taller window (INLINE).
  - Candidate list: a `SpatialPopup` anchored above the GlobeToolbar; fallback an `AttachmentPanel` at (0, −0.10, 0.31) m, 0.30 × 0.22 m.
  - Dates: `DatePickerDialog`. Trip type, passengers and recents: `Menu`. Browser failure: `AlertDialog`. One-line messages: `SnackbarHost` in SearchWindow.
- SP-08 Shared Space etiquette: no audio; all 3D content inside the volume (SP-05); no work while backgrounded except the Phase 3 saves; the browser window belongs to the browser and the app never moves or resizes it.
- SP-09 Lifecycle:

  | Event | Behavior |
  | --- | --- |
  | GlobeVolume closed (system control) | `globe_closed reason=user`; `GlobeSession` keeps level and focus; SearchWindow shows "Show globe" |
  | GlobeVolume reopened | Same level and focus; meshes rebuilt (`globe_ready`) |
  | SearchWindow closed while GlobeVolume is open | Recorded in Phase 1; the toolbar gets a "Search bar" button only if the knowledge base documents reopening the default container |
  | Any container backgrounded | FrameDriver pauses spin, fly-to, arc growth and the plane; `lifecycle container state=background` |
  | Foregrounded | They resume; `state=foreground` |
  | Process death | Phases 1–2: trip lost. Phase 3+: FR-19 restore; the globe starts at L0 facing From or the D-19 default |
  | Recenter | System-managed; no app action |
- SP-10 Comfort: fly-to ≤ 150°/s average with easing (FR-11); spin 4°/s; crossfades 200 ms; nothing head-locked; nothing flashes faster than 3 Hz; reduce motion removes fly-to, spin, arc growth and plane motion.
- SP-11 Targets: every 2D control is ≥ `MIN_TARGET_DP = 56` dp and shows the Spatial UI hover state; the globe is one large target (D-18).

### UI
Spatial UI components and PicoTheme tokens; no custom palette except the globe colors in UI-11 (3D only). Type roles: headline, title, body, label, caption, mapped to the nearest PicoTheme roles in Phase 1 and recorded in CLAUDE.md. Open docs/ui/01_concept_sketch.png before building SearchWindow, GlobeVolume or the toolbar.
- UI-01 SearchWindow layout (1280×272 dp, 24 dp padding, rows 16 dp apart):
  - Row 1 (56 dp): trip-type `Menu` anchor (ButtonChip "Round trip ▾" / "One way ▾", 200 dp); passengers `Menu` anchor (ButtonChip with a person icon, "1 ▾", 140 dp); spacer; Recent IconButton (clock icon, Phase 3); Settings IconButton (gear).
  - Row 2 (88 dp): From `SearchField` 288 dp; swap IconButton (⇄) 56 dp; To `SearchField` 288 dp; 24 dp gap; Departure Button 168 dp; Return Button 168 dp; 24 dp gap; primary Button "Search flights" 184 dp; 8 dp between the other neighbors.
  - Row 3 (48 dp): the status line (body role) on the left; "Show globe" tertiary Button on the right while GlobeVolume is closed.
  - SUGGEST_MODE = INLINE adds a 384 dp suggestion area under row 3 (window height 672 dp).
- UI-02 Airport fields:
  - Placeholders "From — city or airport" and "To — city or airport". A selected airport shows "{displayCity} ({IATA})".
  - Leading icon: a globe icon on the active field, a pin icon on the other. The active field also has the PicoTheme selected outline. Tapping a field makes it active (FR-03) and opens the keyboard.
  - Typing debounces `SearchConfig.DEBOUNCE_MS = 120`, then shows up to 6 suggestions as `ListItem`s: headline "{IATA} · {name}", supporting "{displayCity}, {countryName}".
  - Choosing a suggestion selects the airport (`source=search`), closes the list and flies the globe to it. The keyboard's search action selects the top suggestion when it scored 0 or is the only one.
  - The field's clear icon → `Clear(field)`. Emits `suggestions field query count first ms`.
- UI-03 Menus: trip type ("Round trip", "One way") → `trip_type value`; passengers ("1 passenger" … "9 passengers") → `passengers count`.
- UI-04 Date buttons: "Departure" / "Return" when empty, otherwise the date as `EEE, MMM d` in the device locale ("Thu, Dec 10"); in ONE_WAY the Return button is disabled and reads "One way". Both open the FR-05 dialog.
- UI-05 Status line, by priority:
  - Loading → "Loading airports…"
  - Data failure → "Airport data couldn't be loaded. Reinstall GlobeHop."
  - NO_FROM → "Pick your departure airport on the globe, or type a city or code."
  - NO_TO → "Now pick where you're going."
  - SAME_AIRPORT → "From and To are the same airport. Pick a different one."
  - NO_DEPARTURE → "Choose your dates."
  - DEPARTURE_PAST → "That departure date has passed. Choose new dates."
  - TOO_FAR_AHEAD → "Dates must be within 330 days."
  - NO_RETURN → "Choose a return date, or switch to One way."
  - RETURN_BEFORE_DEPARTURE → "Return must be on or after departure."
  - Ready → "Ready. Search opens {provider} in your browser."
- UI-06 Search flights: enabled only when Ready (FR-04). Failure dialog (`AlertDialog`): title "Couldn't open your browser"; body "Copy the link and open it in PICO Browser."; buttons "Copy link" (primary) and "Close".
- UI-07 GlobeToolbar (about 680×72 dp): zoom-out IconButton (−, disabled at L0); level name (label role, 140 dp: "Globe", "Region", "Area", "Close-up"); zoom-in IconButton (+, disabled at L3); divider; "Pick" label + `SegmentControl` From | To bound to the active field (FR-03); divider; Reset IconButton (⟲). Zoom buttons stay disabled until Phase 4. In Phase 1 the toolbar holds the probe buttons instead (debug builds).
- UI-08 Candidate list (≈ 560 dp wide): title "Which airport?" (title role); up to 5 `ListItem`s in distance order, headline "{IATA} · {name}", supporting "{displayCity}, {countryName}"; a footer with "Zoom in here" (tertiary; Phase 4, hidden at L3) and "Cancel". Choosing a row → `ChooseCandidate`.
- UI-09 SettingsWindow (Phase 3; 720×760 dp; a scrolling column of groups 24 dp apart):
  - "Search flights with": one `ListItem` + `Option` per enabled provider: "Google Flights", "Kayak", "Skyscanner".
  - "Globe": Auto-rotate (switch), Reduce motion (switch), Label size (`SegmentControl` 100% / 125% / 150%).
  - "Distance": `SegmentControl` km / mi.
  - "Recent searches": "Clear recent searches" (two taps; the armed label reads "Tap again to clear").
  - "About": app name and version; "Airport data: OurAirports (public domain), snapshot {date}"; "Earth imagery: NASA Earth Observatory — Blue Marble: Next Generation"; "Flight results open on third-party websites. GlobeHop doesn't see or store anything you do there."; "Google Flights, Kayak and Skyscanner are trademarks of their owners. GlobeHop isn't affiliated with them."
  - If the pinned SDK has no switch composable, use `ToggleButton` and record it.
- UI-10 Recent searches menu (Phase 3): up to 8 `MenuItem`s, title "{FROM} → {TO}" and subtitle "{dates} · {passengers}" (dates "Dec 10–17", or "Dec 10 · One way"); "No recent searches" when empty.
- UI-11 Globe visuals (unlit; `GlobeVisualConfig`):
  - Dots: T1 `#FFC94A`, T2 `#FFFFFF`, T3 `#9FB3C8`.
  - Pins: From `#3D8BFD`, To `#FF6B5A`; the label text carries the meaning (FROM / TO), never the color alone.
  - Labels: white text on a `#000000` plate at 55% alpha. Route arc `#FFFFFF` at 85%.
  - Placeholder ocean `#0E3B5A`.
- UI-12 Every user-facing string lives in `res/values/strings.xml` (§6.5).
- UI-13 Label size (Phase 3) scales the globe labels by 1.0 / 1.25 / 1.5. 2D text follows PicoTheme and the system text size.

### DATA
- DATA-01 `app/src/main/assets/data/airports.tsv` (UTF-8, LF, one header line, tab-separated, no quoting; tabs and newlines inside values become spaces). Columns: `iata icao tier kind lat lon name city country_code country_name region`. Kinds: L large, M medium, S small, W seaplane base, H heliport. lat/lon with 5 decimals. Plus `airports_meta.json` `{"version":1,"source":"OurAirports","commit":"b529623d2a0b09a9be78d37fc7a7a5e1e16e3451","date":"2026-10-22","license":"Public Domain","count":4133,"tiers":{"1":1151,"2":2093,"3":889}}`. Both are generated by `tools/build_airports.py` (§6.3) and committed.
- DATA-02 Basemap tiles (Phase 5): `app/src/main/assets/basemap/manifest.json`, `t0/west.jpg`, `t0/east.jpg`, `t1/r{0..3}_c{0..7}.jpg`, `t2/r{0..11}_c{0..23}.jpg` (§6.4), stored uncompressed in the APK (`noCompress` for `jpg` and `glb`).
- DATA-03 `filesDir/trip.json` (Phase 3): `{"version":1,"from":"TIJ","to":"CUN","tripType":"ROUND_TRIP","passengers":2,"departure":"2026-12-10","return":"2026-12-17","active":"TO"}` (nulls allowed).
- DATA-04 `filesDir/recents.json` (Phase 3): `{"version":1,"items":[{"from","to","tripType","passengers","departure","return","provider","searchedAtEpochMs"}]}`.
- DATA-05 SharedPreferences `globehop_prefs` (Phase 3): `provider` ("GOOGLE_FLIGHTS"), `auto_rotate` (true), `reduce_motion` (false), `label_scale` (1.0), `units` (absent → D-22). Debug-only `globehop_debug`: `link_opener` (real|fake), `today` (ISO or absent), the Phase 1 probe answers.
- DATA-06 File writes are atomic (`*.tmp`, fsync, rename) on `Dispatchers.IO`. Unknown JSON fields are ignored. A corrupt file is renamed `*.corrupt-<epochMs>` and treated as empty.
- DATA-07 No network code in the main source set. The only networking is the debug-only WebView probe (D-29).

### PRIV
- PRIV-01 Permissions: none in release builds. Debug builds add `android.permission.INTERNET` in `app/src/debug/AndroidManifest.xml` for the WebView probe only.
- PRIV-02 No accounts, analytics, ads or identifiers. Search data leaves the headset only when the user taps Search flights, as a URL handed to the browser; the provider's own privacy policy applies from there. Trip and recents stay on the headset.
- PRIV-03 The About text (UI-09) and the store privacy text (Phase 7) say exactly this.

### AUD
- AUD-01 No app audio. UI clicks come from PicoTheme's built-in indication.

### TECH
- TECH-01 Modules: `:app` (Android) and `:core` (pure Kotlin JVM: no Android or PICO imports; stdlib, `java.time`, `java.text.Normalizer`; from Phase 3, `kotlinx-serialization-json` with the Kotlin serialization plugin).
- TECH-02 Log wrapper `log/GhLog.kt` (tag `GlobeHop`, message `EVT <name> key=value ...`) over `EvtFormat` in `:core` (Locale.US; floats with 2 decimals, lat/lon with 3; strings containing spaces quoted; null → `-`).
- TECH-03 Debug hooks: `platform/DebugHooks.kt` in main, `DebugHooksImpl` in `app/src/debug` (receiver, fakes, probes) and a no-op in `app/src/release`. All probe code (Phase 1) lives in `app/src/debug` and is installed through DebugHooks, so release builds contain none of it. Debug commands (§5.7) flow through `AppContainer.debugCommands: SharedFlow<DebugCommand>`; ViewModels treat them exactly like UI intents.
- TECH-04 SDK and Android types stay in `:app`. `:core` has its own `Vec3`, `Quat`, `LatLon`, `MeshData` (positions, normals, uvs as `FloatArray`; indices as `IntArray`).
- TECH-05 Interfaces with fakes: `Clock` (System / Fixed), `AirportSource`, `BasemapSource` (Placeholder / Tile), `LinkOpener` (External / Fake), `TripStore`, `RecentsStore`, `SettingsStore` (Phase 3).
- TECH-06 Tools (dev machine; Python 3.9+): `tools/build_airports.py` (stdlib), `tools/gen_placeholder_models.py` (stdlib), `tools/build_basemap.py` (Pillow ≥ 10, Phase 5). Outputs are committed; `tools/input/` (downloaded sources) is git-ignored.
- TECH-07 Mesh pipeline: `:core` builders return `MeshData`; `ecs/MeshFactory.kt` converts it to the SDK's `MeshModel` and calls `MeshResource.createWithMeshModel`. Building `MeshData` runs on `Dispatchers.Default`; the SDK calls run on the thread the knowledge base requires (Phase 1 records it). A level rebuild never blocks the main thread longer than 16 ms (split SDK calls across frames if needed).
- TECH-08 `ecs/FrameDriver.kt`: one per-frame driver (an ECS `System` registered with `registerSystem` if confirmed, otherwise the documented SpatialView update path) for fly-to, spin, arc growth, plane motion and manual fades. Preallocated scratch objects; zero allocations per frame; paused while backgrounded.
- TECH-09 Debug builds enable StrictMode: thread policy `detectDiskReads().detectDiskWrites().penaltyLog()`, VM policy `detectLeakedClosableObjects().penaltyLog()`.
- TECH-10 Release configuration (Phase 7): signing from env vars `GLOBEHOP_KEYSTORE_PATH`, `GLOBEHOP_KEYSTORE_PASSWORD`, `GLOBEHOP_KEY_ALIAS`, `GLOBEHOP_KEY_PASSWORD`; never in source.

### PERF
- PERF-01 Cold start to an interactive SearchWindow ≤ 2.0 s (`launch_window_shown elapsed_ms`); `airports_loaded ms` ≤ 300.
- PERF-02 Globe open request → `globe_ready` ≤ 1.5 s.
- PERF-03 Level change or cap recentre → `globe_level_ready` ≤ 300 ms p95 with the placeholder basemap and ≤ 450 ms p95 with tiles.
- PERF-04 Suggestions computed ≤ 50 ms p95 on the headset (`suggestions ms`).
- PERF-05 Native refresh rate (recorded in Phase 0) with no dropped frames during L0 drag rotation, fly-to, spin, crossfades and the plane.
- PERF-06 No main-thread task over 16 ms; FrameDriver ≤ 0.5 ms p95 with zero allocations.
- PERF-07 GlobeVolume: ≤ 40,000 visible triangles (L0: hemispheres 16,384 + dots 6,906 + pins, labels, arc and plane < 3,000); ≤ 16 draw calls steady, ≤ 24 during a 200 ms crossfade (both groups visible); textures: two 2048² hemispheres, one region texture ≤ 2048², one 1024² label atlas.
- PERF-08 Memory: Phase 1 baseline (SearchWindow only); GlobeVolume open at any level ≤ baseline + 150 MB (two 2048² hemispheres with mipmaps ≈ 45 MB, a region texture ≈ 22 MB, the atlas ≈ 6 MB, plus mesh and bitmap staging).
- PERF-09 Size: `assets/basemap/` ≤ 60 MB; release APK ≤ 120 MB, or the PICO Store limit if lower (Phase 7).

## 5. Technical foundation
### 5.1 Stack & versions
> API note: SDK names in this PRD (`SpatialAppScope.WindowContainer`, `Form.Planar`, `Form.Volumetric`, `WindowContainerSize` (Dp, or Float with `LengthUnit`), `VolumeAlignment.Gravity`, `Placement` / `Placement.Orientation`, `WorldScale`, `launch(::mainApp)`, `registerSystem`, `SpatialView` (initial / update / attachments), `AttachmentPanel`, `Augment`, `Entity`, `MeshModel`, `MeshResource.createWithMeshModel` / `createSphere` / `createCylinder`, `MeshInstancesResource`, `UnlitMaterial`, `BlendingMode`, `TextureResource.create(Bitmap)`, `ShapeResource.createSphere` / `createStaticMesh` / `createConvexMesh`, `CollisionComponent`, `InteractableComponent`, `HoverEffectComponent`, `detectSpatialTapGesture` (`SpatialTapValue.position`, `targetEntity`), `detectSpatialDragGesture` (`SpatialDragValue.dragAmount`), `detectSpatialScaleGesture` (`SpatialScaleValue.scaleValue`), `TargetEntity`, `Toolbar`, `SpatialPopup` / `rememberSpatialPopupPositionProvider`, `DatePickerDialog`, `DatePicker`, `DateRangePicker`, `SearchField`, `Menu` / `MenuItem`, `SegmentControl`, `ListItem`, `Option`, `ButtonChip`, `IconButton`, `AlertDialog`, `SnackbarHost`, `PicoTheme`) were read from the public PICO Spatial SDK API reference 6.1.9 on 2026-10-22. `SpatialLaunchActivity`, `LocalSpatialNavigator` (`openWindowContainer` / `closeWindowContainer`), `WindowContainerScope.bundle` and the opacity component (`OpacityControllerComponent`) come from PICO's samples on BOM 6.1.9. They are concepts to look up, not signatures to copy. The version pinned in Phase 0 wins, and rule 5 applies to every one of them. The reference now numbers releases 6.x; this PRD still treats the SDK as pre-1.0.

| Item | Version |
| --- | --- |
| PICO CLI (`@picoxr/pico-cli`) | ≥ 0.5.0; 0.6.1 is current (2026-10-20, needs Node.js 20+); exact version recorded in Phase 0 |
| PICO Spatial SDK (BOM `com.pico.spatial:bom`) | Whatever the CLI template installs; record in Phase 0 (this PRD was researched against 6.1.9) |
| Kotlin / AGP / Gradle wrapper | From the template; record in Phase 0 |
| compileSdk / minSdk / targetSdk | From the template; record in Phase 0 (PICO samples: 35 / 26 / 35, arm64-v8a) |
| Jetpack Compose + PICO Spatial UI | From the template BOM; record in Phase 0 |
| `kotlinx-serialization-json` + Kotlin serialization plugin (`:core`) | Added in Phase 3: the newest release whose required Kotlin version ≤ the pinned Kotlin; plugin version = Kotlin version; record in Phase 3 |
| JUnit | The version the template declares; `:core` uses the same |
| Python 3 (tools) | ≥ 3.9 on the dev machine; record in Phase 0 |
| Pillow (tools, Phase 5) | ≥ 10.0; record in Phase 0 (installed only with the human's approval) |
| OurAirports data | Commit `b529623d2a0b09a9be78d37fc7a7a5e1e16e3451` (2026-10-22) |
| NASA Blue Marble NG imagery | `world.topo.bathy.200412.3x21600x10800.jpg` (December 2004, topography + bathymetry) |
| PICO Emulator bundle | Matching the SDK major.minor; record in Phase 0 |
| Headset | PICO Space Pro, PICO OS 6; the human records the OS build and refresh rate in Phase 0 |

### 5.2 Project configuration
- applicationId and namespace `com.uaybalam.globehop`; versionCode 1, versionName "1.0.0".
- SDK levels and ABI filters from the template, recorded in Phase 0.
- Manifest spatial declarations (confirm each in the knowledge base for the pinned version): the template's launcher `platform/LaunchActivity` (extends `SpatialLaunchActivity`) with its WindowContainer meta-data (id `search`, style Planar, default size `1280x272`, resize ContentSize, material background on); the Application class calls `launch(::mainApp)`; `mainApp` declares the default container (SearchWindow), `WindowContainer(id = "globe", form = Volumetric, …)` (SP-02), `WindowContainer(id = "settings", …)` (SP-03) and, in debug builds only, `WindowContainer(id = "webprobe", …)` (Planar 1024×768 dp, Phase 1). Keep every other value the template generates.
- `app/build.gradle.kts`: `noCompress` for `jpg` and `glb` (the DSL the pinned AGP documents, e.g. `androidResources { noCompress += listOf("jpg", "glb") }`).
- Debug-only `app/src/debug/AndroidManifest.xml`: exported `DebugCommandReceiver` for action `com.uaybalam.globehop.DEBUG`; `android.permission.INTERNET` (WebView probe, D-29).

**Permissions**
| Permission | Why | When requested | Behavior if denied |
| --- | --- | --- | --- |
| None (release) | No network, location, camera or storage access | — | — |
| `android.permission.INTERNET` (debug manifest only) | Phase 1 WebView probe | Install time (normal permission) | n/a |
| Anything the template declares | Template default | n/a | Keep; record in PROGRESS.md. Add nothing else. |

### 5.3 Architecture
- Modules: `:app`, `:core`.
- `:core` packages under `com.uaybalam.globehop.core`:
  - `config/` AirportConfig, SearchConfig, TripConfig, GlobeConfig, LevelSpec, LabelConfig, RouteConfig, BasemapConfig, LinkConfig.
  - `math/` Vec3, Quat, LatLon, GlobeMath, Geo, Easing.
  - `airports/` Airport, AirportKind, Tier, AirportCodec, AirportIndex, AirportSearch, TextNorm, DefaultFocus.
  - `trip/` Field, TripType, TripDraft, TripAction, TripReducer, TripRules, BlockReason, SearchThrottle, TripCodec and RecentsCodec (Phase 3), Recents.
  - `links/` FlightProvider, LinkQuery, FlightLinkBuilder.
  - `globe/` GlobeViewState, GlobeAction, GlobeEffect, GlobeReducer, GlobePicker, PickResolver, CandidateList, VisibleSet, OrientationAnimator, AutoSpin.
  - `mesh/` MeshData, SphereMeshBuilder, CapMeshBuilder, DotMeshBuilder, LabelPlanner, LabelQuadBuilder, RouteArcBuilder, PlaneTrack, BoundsCheck.
  - `basemap/` RegionBox, TileMath, BasemapManifest.
  - `log/` EvtFormat.
- `:app` packages under `com.uaybalam.globehop`:
  - `platform/` GlobeHopApp (Application), LaunchActivity, MainApp.kt (`mainApp`), AppContainer, DebugHooks, SystemClock.
  - `ui/windows/search/` SearchWindow, SearchViewModel, AirportField, SuggestionList, DatesButtonRow, StatusLine, BrowserFailureDialog, RecentMenu (Phase 3).
  - `ui/windows/settings/` SettingsWindow, SettingsViewModel.
  - `ui/volumes/globe/` GlobeVolume, GlobeViewModel, GlobeToolbar, CandidateListPopup.
  - `ecs/` MeshFactory, GlobeAssembler, DotsAssembler, PinAssembler, LabelAtlas, LabelAssembler, RouteAssembler, PlaneLoader, FrameDriver, GlobeGestures.
  - `domain/` TripRepository (app-scoped `StateFlow<TripDraft>`), GlobeSession (app-scoped `StateFlow<GlobeViewState>` + effects), SearchCoordinator.
  - `data/` `airports/` AssetAirportRepository; `basemap/` BasemapSource, PlaceholderBasemap, TileBasemap; `links/` LinkOpener, ExternalLinkOpener; `store/` FileTripStore, FileRecentsStore, PrefsSettingsStore.
  - `config/` UiConfig, GlobeVisualConfig.
  - `log/` GhLog.
  - debug source set `debug/`: DebugHooksImpl, DebugCommandReceiver, DebugSettings, FakeLinkOpener, WebProbeWindow, and `debug/probes/` TapProbe, BlendProbe, UiProbes (installed through DebugHooks; TECH-03). Release source set: a no-op DebugHooksImpl.
- State: `SearchViewModel`, `GlobeViewModel` and `SettingsViewModel` expose `StateFlow<…UiState>`. Unidirectional: UI intent or debug command → ViewModel → TripRepository / GlobeSession → pure reducers → state. Both windows read the same `TripRepository`, so a globe pick shows up in the fields and a field change shows up on the globe.
- DI: constructor injection; `AppContainer` (created in `GlobeHopApp.onCreate`) holds appScope, clock, airportRepository, tripRepository, globeSession, basemapSource, linkOpener, stores (Phase 3), debugHooks, debugCommands.
- Threading:
  - Main: Compose, SDK entity/component writes, gesture callbacks, FrameDriver, reducers (pure and fast).
  - `Dispatchers.Default`: `MeshData` builders, label planning, atlas and placeholder bitmap drawing, region compositing.
  - `Dispatchers.IO`: airport parsing, tile decoding, JSON files, GLB copy and load (unless the SDK loader dispatches itself).
  - `:core` has no threading; everything is synchronous and deterministic (time is passed in).

### 5.4 Container plan and space transitions
| Container | Type | Default size | Placement | Resize policy | On close |
| --- | --- | --- | --- | --- | --- |
| SearchWindow | Default WindowContainer, Planar | 1280×272 dp (672 dp tall when INLINE) | System default at launch | Fixed (ContentSize, min = max) | With GlobeVolume closed the app exits; with it open, recorded in Phase 1 (SP-09) |
| GlobeVolume | WindowContainer `globe`, Volumetric, Gravity-aligned | 0.70 × 0.70 × 0.70 m | Below SearchWindow if `Placement` supports it, else system default | Fixed | `GlobeSession` kept; "Show globe" appears |
| GlobeToolbar | Toolbar (or Augment / AttachmentPanel, SP-04) | ≈ 680×72 dp | Bottom center of GlobeVolume | None | With the volume |
| Candidate list | SpatialPopup above the toolbar | ≈ 560×480 dp | Above the toolbar | None | Dismissed on choice, Cancel, zoom or level change |
| SettingsWindow (Phase 3) | WindowContainer `settings`, Planar | 720×760 dp | System default | Fixed | Nothing lost (settings apply live) |
| Suggestions / dates / menus / dialogs | SpatialPopup, DatePickerDialog, Menu, AlertDialog | Component defaults | Anchored to their controls | None | Dismissed |
| Browser | Another app's window (VIEW intent) | Browser's | Browser's | Browser's | Independent of GlobeHop |
| WebProbe (debug, Phase 1) | WindowContainer `webprobe`, Planar | 1024×768 dp | System default | Fixed | Probe ends |

Space transitions: none. GlobeHop stays in the Shared Space.

### 5.5 Input map
| Action | Gaze + pinch | Controller | Keyboard/mouse | SDK component | Feedback |
| --- | --- | --- | --- | --- | --- |
| Type an airport | Look at the field + pinch opens the keyboard | Ray + trigger on the field | Physical keyboard via the system IME | `SearchField` | Suggestions within 120 ms of the last key |
| Choose a suggestion, menu item, list row | Look + pinch | Ray + trigger | Click | `ListItem`, `MenuItem` | Hover state; the field fills |
| Buttons, segments, dialogs | Look + pinch | Ray + trigger | Click | `Button`, `IconButton`, `ButtonChip`, `SegmentControl`, `DatePickerDialog`, `AlertDialog` | Hover state; system click |
| Pick an airport | Pinch on the globe | Ray + trigger on the globe | Click on the globe, if the pointer reaches volume entities (record in Phase 1) | `detectSpatialTapGesture` targeted to the globe entity | Pin + label, or the candidate list |
| Spin the globe (L0) / recentre (L1–L3) | Pinch and drag on the globe | Trigger-drag | Drag, if supported | `detectSpatialDragGesture` (targeted) | Globe follows the hand (L0); crossfade to the new centre (L1–L3) |
| Zoom | Two-hand pinch-scale on the globe, or the toolbar's + / − | Toolbar + / − | Click + / − | `detectSpatialScaleGesture`, `IconButton` | Crossfade to the next level; level name changes |
| Switch the picking field | Toolbar segment or tap a field | Same | Click | `SegmentControl`, `SearchField` | Globe icon moves to the active field |
| Reset view | Toolbar ⟲ | Same | Click | `IconButton` | Fly to From (or the default focus) at Globe level |
| Move or close a window or the volume | System | System | System | System controls | System |
| Recenter | System gesture | System button | — | System | SP-09 |

All 2D targets are ≥ `MIN_TARGET_DP = 56` dp with the Spatial UI hover state. No custom keyboard shortcuts.

### 5.6 Performance budget
| Metric | Budget | Measured by |
| --- | --- | --- |
| Cold start to interactive SearchWindow | ≤ 2.0 s | `launch_window_shown elapsed_ms` (headset is the gate) |
| Airport data load | ≤ 300 ms | `airports_loaded ms` |
| Globe open → ready | ≤ 1.5 s | `globe_open_requested` → `globe_ready` |
| Level change / recentre | ≤ 300 ms p95 placeholder; ≤ 450 ms p95 tiles | `globe_level_ready ms` |
| Suggestions | ≤ 50 ms p95 | `suggestions ms` |
| Frame rate | Native refresh; no dropped frames during drag, fly-to, spin, fades, plane | `pico-cli perf` on the headset |
| Main-thread tasks | None > 16 ms; FrameDriver ≤ 0.5 ms p95, zero allocations | perf trace; `perf_frame` (debug) |
| Triangles / draw calls | ≤ 40k visible; ≤ 16 draw calls in GlobeVolume (≤ 24 during a crossfade) | `globe_level_ready tris`; perf trace |
| Textures | 2 × 2048² hemispheres, 1 region ≤ 2048², 1 atlas 1024² | code + `region_texture_composed w h` |
| Memory | Phase 1 baseline; ≤ baseline + 150 MB with GlobeVolume open | `dumpsys meminfo` |
| Size | `assets/basemap/` ≤ 60 MB; APK ≤ 120 MB | `tools/build_basemap.py` report; Phase 7 checks |
| Network | 0 requests from app code | No network code (DATA-07) |

### 5.7 Data, persistence, network and platform services
- Data: DATA-01 (airports), DATA-02 (basemap). Persistence: DATA-03–DATA-06 (Phase 3). Network: none from app code; Search hands a URL to the browser. Platform services: none (D-30).

**EVT catalog** (logcat tag `GlobeHop`, message `EVT <name> k=v …`):
- App and windows: `app_started` · `launch_window_shown elapsed_ms` · `airports_loaded count t1 t2 t3 skipped ms` · `lifecycle container=search|globe|settings state=background|foreground` · `globe_open_requested reason=launch|button|debug` · `globe_opened ms` · `globe_closed reason=user|system|debug` · `settings_opened` · `settings_closed`
- Search: `suggestions field query count first ms` · `airport_selected field iata source=search|globe|list|recent|restore` · `field_active field reason=auto|user` · `field_cleared field` · `swapped from to` · `trip_type value` · `passengers count` · `dates_set dep ret` · `search_blocked reason` · `search_ignored reason=repeat` · `search_started provider from to type pax dep ret` · `link_built provider host chars` · `link_opened provider ok handler reason` · `link_captured url` (debug) · `link_copied`
- Globe: `globe_ready level ms tris textures` · `basemap_ready source ms` · `globe_focus lat lon reason=drag|pan|fly|reset|route|search|debug` · `globe_level from to lat lon reason` · `globe_level_ready level ms tris dots labels` · `globe_pick lat lon level candidates result` · `candidate_list_shown count` · `candidate_chosen index iata` · `candidate_list_dismissed reason` · `labels_planned level count dropped` · `spin state reason` · `region_texture_composed level tiles w h ms` (Phase 5) · `route_shown from to km` · `route_hidden reason` (Phase 5) · `plane_started` · `plane_parked` (Phase 5)
- Memory and settings (Phase 3): `trip_saved` · `trip_restored from to dep ret cleared` · `recents_saved count` · `recent_applied index` · `recents_cleared` · `settings_changed key value`
- Probes (Phase 1, debug): `probe_container id size unit` · `probe_tap raw_x raw_y raw_z lat lon` · `probe_drag phase dx dy dz` · `probe_scale value` · `probe_browser ok handler reason` · `probe_webview ok load_ms` · `probe_dates start end tz` · `probe_popup` · `probe_blend` · `probe_hover on` · `probe_mesh_thread main_ms` · `probe_result key value`
- Debug builds only: `debug_cmd cmd arg` · `state from to active trip pax dep ret status globe_open level lat lon anim transitioning spin route candidates toolbar_mode suggest_mode` · `perf_frame p95_us max_us` (every 10 s while GlobeVolume is open)

**Debug commands** (debug builds): `pico-cli adb:shell "am broadcast -a com.uaybalam.globehop.DEBUG -p com.uaybalam.globehop --es cmd <cmd> --es arg '<value>'"` (confirm the shell subcommand in Phase 0; phases write this as `DBG <cmd> [arg]`).
| cmd | arg | Effect | Phase |
| --- | --- | --- | --- |
| open_globe / close_globe | — | Opens or closes GlobeVolume | 1 |
| open_settings / close_settings | — | Opens or closes SettingsWindow | 1 |
| focus | "lat lon" | Sets the focus instantly (`globe_focus reason=debug`) | 1 |
| frame_probe | on/off | FrameDriver rotates λ0 at 4°/s (per-frame path probe) | 1 |
| probe_browser / probe_webview / probe_dates / probe_popup / probe_blend | — | Runs that Phase 1 probe | 1 |
| probe_hover | on/off | Adds or removes HoverEffectComponent on the globe | 1 |
| probe_result | "key=value" | Records a human probe answer (`probe_result`, `globehop_debug`) | 1 |
| dump_state | — | Emits `state …` | 1 |
| field | from/to | Same as tapping that field | 2 |
| type | text | Types into the active field (suggestions follow) | 2 |
| suggest | 1–6 | Chooses that suggestion | 2 |
| clear | from/to | The field's clear icon | 2 |
| swap | — | Swap button | 2 |
| trip | round/oneway | Trip-type menu | 2 |
| pax | 1–9 | Passengers menu | 2 |
| dates | "YYYY-MM-DD[ YYYY-MM-DD]" | Same as confirming the date dialog | 2 |
| today | "YYYY-MM-DD" or "off" | Fixed debug clock (persisted) | 2 |
| tap | "lat lon" | Converts that lat/lon to the current view's surface point and sends it through the real tap path (`result=invisible` if it isn't shown) | 2 |
| pick_list | 1–5 | Chooses that candidate row | 2 |
| cancel_list | — | Cancel in the candidate list | 2 |
| drag | "dx dy" | One complete drag with that translation in meters | 2 |
| reset_view | — | Toolbar Reset | 2 |
| search | — | Search flights (emits `search_blocked` when blocked) | 2 |
| link_opener | fake/real | Swaps in FakeLinkOpener (persisted) | 2 |
| provider | google/kayak/skyscanner | Settings provider | 3 |
| recent | 1–8 | Chooses that recent search | 3 |
| clear_recents | — | Clear recent searches (no confirm) | 3 |
| reduce_motion / auto_rotate | on/off | Settings switches | 3 |
| label_scale | 1.0/1.25/1.5 | Settings label size | 3 |
| units | km/mi | Settings distance unit | 3 |
| kill_now | — | `Process.killProcess(myPid())` | 3 |
| level | 0–3 | Sets the level at the current focus (`reason=debug`) | 4 |
| zoom | in/out | Toolbar + / − | 4 |
| zoom_here | — | "Zoom in here" in the open list | 4 |
| scale | factor | One complete scale gesture ending at that factor | 4 |
| basemap | placeholder/tiles | Switches BasemapSource (Phase 5 tiles must exist) | 5 |
| stress | n | n zoom-in/zoom-out cycles; each step waits for `globe_level_ready`, then 300 ms | 6 |

## 6. Content inventory
### 6.1 Windows, volume and screens
| Item | Kind | Placeholder | Final |
| --- | --- | --- | --- |
| SearchWindow (UI-01–UI-06, UI-10) | Planar window | Spatial UI components, PicoTheme | Same |
| GlobeVolume + GlobeToolbar (UI-07, UI-08) | Volume + toolbar | Generated meshes, PlaceholderBasemap | Blue Marble tiles (Phase 5) |
| SettingsWindow (UI-09) | Planar window | Phase 1: title + "Settings arrive in a later build." | Phase 3 UI |
| WebProbe (debug) | Planar window | WebView probe | Removed from release |

### 6.2 3D content (all generated in code unless noted)
| Item | Source | Budget |
| --- | --- | --- |
| Globe hemispheres (L0) | `SphereMeshBuilder` | 2 × 8,192 triangles |
| Region caps (L1–L3) | `CapMeshBuilder` | 3,008 triangles |
| Airport dots | `DotMeshBuilder`, ≤ 3 meshes | ≤ 6 triangles per airport |
| Pins | SDK primitive cylinder + sphere | Primitive defaults |
| Labels | `LabelQuadBuilder` + `LabelAtlas` | ≤ 45 quads (90 triangles), 1024² atlas |
| Route arc (Phase 5) | `RouteArcBuilder` | 96 × 6 × 2 = 1,152 triangles |
| Plane (Phase 5) | `models/PH_plane.glb` from `tools/gen_placeholder_models.py` (`KHR_materials_unlit`; nominal length 1.0 m along +z, pivot at the center; fuselage cylinder r 0.06 length 0.9 + nose cone 0.1; wings box 0.9 × 0.02 × 0.16 at z +0.05; stabilizer 0.32 × 0.015 × 0.08 at z −0.38; fin 0.015 × 0.16 × 0.10 at z −0.38, y +0.08; fuselage `#F5F7FA`, wings `#C9D3DD`, fin `#3D8BFD`); `--self-test` checks magic, version, chunk lengths and ≤ 600 triangles | ≤ 600 triangles |
| Phase 1 probe markers | SDK primitive spheres r 0.006 m | 6 entities |

### 6.3 Airport data (`tools/build_airports.py`)
- Python 3 stdlib only (`csv`, `json`, `urllib.request`, `argparse`, `io`). Usage: `python3 tools/build_airports.py --commit b529623d2a0b09a9be78d37fc7a7a5e1e16e3451 --out app/src/main/assets/data` (downloads `https://raw.githubusercontent.com/davidmegginson/ourairports-data/<commit>/airports.csv` and `…/countries.csv` into `tools/input/ourairports/<commit>/`), or `--src-dir <dir>` with both CSVs already present.
- Keep rows with `scheduled_service == "yes"`, `iata_code` matching `^[A-Z]{3}$`, and `type` in {large_airport → tier 1 / L, medium_airport → 2 / M, small_airport → 3 / S, seaplane_base → 3 / W, heliport → 3 / H}. On a duplicate IATA code, keep the lower tier number (then the lower OurAirports `id`) and print the dropped row. `city` = `municipality`; `country_name` from countries.csv by `iso_country`; `region` = `iso_region`; lat/lon rounded to 5 decimals; tabs and newlines in values become spaces. Sort by IATA. Write DATA-01's two files.
- Prints counts per tier and the output size (≈ 450 KB). `--self-test` reads the outputs back and checks: 4,133 rows (only when `--commit` is the pinned one); tiers 1,151 / 2,093 / 889; unique IATA; TIJ = `TIJ	MMTJ	1	L	32.54104	-116.96998	General Abelardo L. Rodriguez International Airport	Tijuana	MX	Mexico	MX-BCN`.
- Refreshing the data later = rerun with a newer commit, update `AirportConfig` expectations and the tests, and note the counts in PROGRESS.md.

### 6.4 Earth imagery (Phase 5, `tools/build_basemap.py`)
- Source: NASA Earth Observatory, Blue Marble: Next Generation with Topography and Bathymetry, December 2004, `world.topo.bathy.200412.3x21600x10800.jpg` (equirectangular, 21600 × 10800). Claude Code first tries the legacy URL `https://eoimages.gsfc.nasa.gov/images/imagerecords/73000/73909/world.topo.bathy.200412.3x21600x10800.jpg`. If it fails, the human downloads the file from NASA's Blue Marble Next Generation pages (science.nasa.gov/earth/earth-observatory/blue-marble-next-generation/ → "Base Map + Topography + Bathymetry") into `tools/input/basemap/`. Any 2:1 equirectangular JPEG/PNG ≥ 5400 px wide works; below 21600 px the t2 level is skipped.
- Usage: `python3 tools/build_basemap.py --src tools/input/basemap/<file> --out app/src/main/assets/basemap` (Pillow ≥ 10; sets `Image.MAX_IMAGE_PIXELS = None`; resampling LANCZOS; JPEG quality 82, optimize, 4:2:0).
- Output:
  - `t0/west.jpg` (λ −180…0) and `t0/east.jpg` (0…180), each 2048 × 2048 covering 180° × 180° (11.4 px/°).
  - `t1/r{r}_c{c}.jpg`: 4 rows × 8 columns of 45° tiles at 1024 × 1024 (22.8 px/°). Row 0 covers 90…45°N; column 0 covers 180…135°W.
  - `t2/r{r}_c{c}.jpg`: 12 × 24 tiles of 15° at 1024 × 1024 (68.3 px/°), only when the source is ≥ 21600 px wide.
  - `manifest.json`: `{"version":1,"source":"<file>","sourceWidth":21600,"sourceHeight":10800,"credit":"NASA Earth Observatory — Blue Marble: Next Generation","levels":[{"id":"t0","tiles":2,"px":2048},{"id":"t1","rows":4,"cols":8,"deg":45,"px":1024},{"id":"t2","rows":12,"cols":24,"deg":15,"px":1024}]}`.
- `--self-test`: tile counts (2 / 32 / 288), every tile's pixel size, the manifest, and total size ≤ 60 MB (PERF-09). Prints the total size. If it's over 60 MB, rerun with `--quality 75` and record it.

### 6.5 Strings (`res/values/strings.xml`, en)
`app_name` GlobeHop; `tagline` "Spin the globe. Pick your flight."; `round_trip` "Round trip"; `one_way` "One way"; `passengers_n` plurals "%1$d passenger"/"%1$d passengers"; `from_hint` "From — city or airport"; `to_hint` "To — city or airport"; `airport_display` "%1$s (%2$s)"; `swap` "Swap airports"; `departure` Departure; `return_label` Return; `search_flights` "Search flights"; `show_globe` "Show globe"; `recent` "Recent searches"; `settings` Settings; `loading_airports` "Loading airports…"; `data_failed` "Airport data couldn't be loaded. Reinstall GlobeHop."; the UI-05 messages as `status_<reason>` (`status_ready` "Ready. Search opens %1$s in your browser."); `no_matches` "No airports match \"%1$s\". Try a city, airport name or 3-letter code."; `suggestion_headline` "%1$s · %2$s"; `suggestion_supporting` "%1$s, %2$s"; `browser_failed_title` "Couldn't open your browser"; `browser_failed_body` "Copy the link and open it in PICO Browser."; `copy_link` "Copy link"; `close` Close; `link_copied` "Link copied"; `level_0` Globe; `level_1` Region; `level_2` Area; `level_3` "Close-up"; `zoom_in` "Zoom in"; `zoom_out` "Zoom out"; `pick` Pick; `from` From; `to` To; `reset_view` "Reset view"; `which_airport` "Which airport?"; `zoom_in_here` "Zoom in here"; `cancel` Cancel; `no_airports_here` "No airports here. Zoom out or type a city."; `label_from` "FROM · %1$s"; `label_to` "TO · %1$s"; `route_label` "%1$s → %2$s · %3$s"; `km` "%1$s km"; `mi` "%1$s mi"; `dates_passed` "Those dates have passed. Choose new dates."; `no_recents` "No recent searches"; `recent_title` "%1$s → %2$s"; `settings_provider` "Search flights with"; `provider_google` "Google Flights"; `provider_kayak` Kayak; `provider_skyscanner` Skyscanner; `settings_globe` Globe; `auto_rotate` "Auto-rotate"; `reduce_motion` "Reduce motion"; `label_size` "Label size"; `settings_distance` Distance; `clear_recents` "Clear recent searches"; `tap_again_clear` "Tap again to clear"; `about` About; `credit_airports` "Airport data: OurAirports (public domain), snapshot %1$s"; `credit_imagery` "Earth imagery: NASA Earth Observatory — Blue Marble: Next Generation"; `about_privacy` "Flight results open on third-party websites. GlobeHop doesn't see or store anything you do there."; `about_trademarks` "Google Flights, Kayak and Skyscanner are trademarks of their owners. GlobeHop isn't affiliated with them."; `settings_placeholder` "Settings arrive in a later build."

### 6.6 UI reference images (docs/ui/)
| File | Shows | Screens / requirements | Phases |
| --- | --- | --- | --- |
| docs/ui/01_concept_sketch.png | The concept: a slim search bar ("Round Trip ▾", a person icon with "1 ▾", two airport fields, Departure, Return) labeled Spatial 2D; below it a globe with a plane flying over it labeled Spatial 3D; to the right a "Google Flights" results window labeled Spatial 2D | SP-01, SP-02, UI-01–UI-04, UI-07, FR-17 (plane); the right panel = the browser window (FR-07, D-27) | 1, 2, 5 |

Claude Code opens the image before building or changing SearchWindow, GlobeVolume or the toolbar. The PRD's numbers win where they disagree with the sketch (for example, the sketch has no Search button; UI-01 adds one).

### 6.7 Audio
None (AUD-01).

## 7. Phases

### Phase 0 — Environment & scaffold
**Goal:** An empty GlobeHop spatial app, built from the PICO CLI `planar` template, launches on the emulator and on the headset.
**Depends on:** —
**Implements:** TECH-01 (`:core` shell), TECH-02, TECH-06 (prerequisites), DATA-02 (`noCompress`)

**Part A — Claude Code with the human**
1. Run `node --version`, `npm --version`, `git --version` and `python3 --version` (≥ 3.9), and report. The project baseline is Node 18+, but PICO CLI 0.6.x needs Node 20+: if Node is below 20, ask the human to install Node 20 LTS or newer with their preferred version manager before step 4, and don't install it yourself without approval.
2. Check Pillow with `python3 -c "import PIL; print(PIL.__version__)"`. It's needed only in Phase 5; if it's missing, ask whether to install it now (`python3 -m pip install --user "Pillow>=10"`) and install only after a yes. Record the answer.
3. Confirm docs/ui/01_concept_sketch.png exists. If it doesn't, ask the human to copy docs/ui/ from the PRD bundle, and stop.
4. If `pico-cli --version` fails or is < 0.5.0, ask the human to approve `npm install -g @picoxr/pico-cli@latest`. Install only after a yes.
5. Confirm the setup parameters with the human: project = the repo root's absolute path, scope local, platform spatial, agent tool claude-code.
6. Show the complete command and run it only after explicit approval: `pico-cli setup --agent-tool claude-code --platform spatial --scope local --project "<absolute repo path>"` (check `pico-cli setup --help` first, adjust the flags to what it lists, and show the adjusted command before running).
7. Run `pico-cli doctor --agent-tool claude-code --project "$(pwd)" --platform spatial --format json` and summarize each check as pass/warn/fail. Never run a `--fix` without approval.
8. Create docs/PROGRESS.md (all phases "not started") if it doesn't exist. Tell the human to restart Claude Code in the repo, then stop.

**Part B — Claude Code tasks**
0. Repeat Part A step 3; if the sketch is missing, ask the human for it and stop.
1. Run `pico-cli project create --help` and record its templates and options in CLAUDE.md. Create the project with `--template planar`, name `GlobeHop`, package `com.uaybalam.globehop`, into the sibling directory `../globehop-scaffold`; move its contents into the repo root without touching docs/. Record the exact command in CLAUDE.md.
2. Record in CLAUDE.md: Spatial SDK BOM, Kotlin, AGP, Gradle wrapper, compileSdk/minSdk/targetSdk, ABI filters, PICO CLI version, Python version, Pillow (version or "not installed"). In PROGRESS.md, note whether the BOM differs from 6.1.9.
3. Run `pico-cli emulator doctor --format json`. Install or create the emulator bundle matching the SDK major.minor (per the PICO emulator skill; long downloads are normal). Record the AVD name and bundle version and, per the PICO knowledge base, whether the emulator supports Volumetric WindowContainers and spatial gestures. Check whether the emulator has a browser: `pico-cli adb:shell "cmd package resolve-activity --brief -a android.intent.action.VIEW -d https://example.com"`; record the result.
4. Confirm the window size unit from the generated manifest meta-data (expected dp, `pico.spatial.windowcontainer.defaultsize`) and how the knowledge base declares a Volumetric container's size (`WindowContainerSize` with Dp or with a `LengthUnit`). Record both in CLAUDE.md.
5. Create CLAUDE.md from Appendix A, or merge into the one the CLI wrote, keeping everything the CLI wrote. Record the exact `pico-cli` forms for install, launch, logcat, screenshot, recording, shell and perf from `--help`.
6. Add module `:core` (Kotlin JVM, the pinned Kotlin plugin, JUnit from the template). Include it in `settings.gradle.kts`, make `:app` depend on it, and add `core/src/main/kotlin/com/uaybalam/globehop/core/CoreInfo.kt` (`const val CORE_VERSION = 1`).
7. Create `core/.../log/EvtFormat.kt` (`fun format(name: String, vararg kv: Pair<String, Any?>): String`, TECH-02) and `app/src/main/java/com/uaybalam/globehop/log/GhLog.kt` (`object GhLog { const val TAG = "GlobeHop"; fun evt(name: String, vararg kv: Pair<String, Any?>) }` → `Log.i(TAG, EvtFormat.format(...))`). Emit `app_started` from the template's Application `onCreate`.
8. `app/build.gradle.kts`: `noCompress` for `jpg` and `glb` (§5.2; confirm the DSL for the pinned AGP).
9. `.gitignore`: .gradle/, build/, */build/, local.properties, .idea/, *.iml, captures/, .cxx/, *.keystore, *.jks, tools/input/, tools/__pycache__/. Keep docs/evidence/ tracked.
10. Build, install and launch on the emulator; capture the evidence below.

**Files:** Create: CLAUDE.md, .gitignore, core/build.gradle.kts, core/src/main/kotlin/com/uaybalam/globehop/core/CoreInfo.kt, core/src/main/kotlin/com/uaybalam/globehop/core/log/EvtFormat.kt, core/src/test/kotlin/com/uaybalam/globehop/core/{CoreSmokeTest,log/EvtFormatTest}.kt, app/src/main/java/com/uaybalam/globehop/log/GhLog.kt / Modify: settings.gradle.kts, app/build.gradle.kts, the template Application class
**Unit tests:**
- `CoreSmokeTest.coreVersionIsOne` → `CORE_VERSION == 1`.
- `EvtFormatTest.formatsNumbers` → `format("globe_ready", "ms" to 812L, "x" to 0.3f)` equals `EVT globe_ready ms=812 x=0.30`.
- `EvtFormatTest.formatsLatLon` → `format("globe_focus", "lat" to LatLonValue(32.541043))` renders `lat=32.541` (lat/lon wrapper type with 3 decimals).
- `EvtFormatTest.nullRendersDash` → `format("airport_selected", "iata" to null)` equals `EVT airport_selected iata=-`.
- `EvtFormatTest.quotesSpaces` → `format("search_blocked", "reason" to "no from")` equals `EVT search_blocked reason="no from"`.

**Emulator verification (Claude Code):**
- Install and launch → logcat contains `GlobeHop: EVT app_started` → docs/evidence/phase-0/logcat.txt.
- `pico-cli capture:screenshot` into docs/evidence/phase-0/launch.png → the file exists (a black image is acceptable; note it).
- Error-level logcat for the package shows no FATAL or ANR → docs/evidence/phase-0/errors.txt.

**Human device steps (PICO Space Pro):**
- [ ] Record the headset's PICO OS build and display refresh rate in CLAUDE.md.
- [ ] Record whether controllers are available for testing.
- [ ] Install the debug APK on the headset with the recorded `pico-cli` install command and launch the app; the template window appears.

**Perf gate:** —
**Out of scope:** app UI, containers, airport data, globe.

### Phase 1 — Spatial shell & probes
**Goal:** On the headset, SearchWindow shows the search bar (static controls). GlobeVolume opens beside it at launch with a placeholder globe (graticule texture, six probe markers) and its toolbar. The probes answer the open SDK questions: tap and drag coordinates, texture orientation, blending, hover, popups beyond the window, the date dialog, the browser hand-off and the WebView. Closing and reopening the globe, background, and process death behave as specified.
**Depends on:** Phase 0
**Implements:** SP-01, SP-02, SP-03 (placeholder), SP-04, SP-05 (L0), SP-06 (L0 sphere), SP-07 (probes), SP-08, SP-09 (records), SP-11, FR-09 (GlobeMath, sphere mesh), FR-18 (PlaceholderBasemap hemispheres), FR-23, UI-01 and UI-07 (static), TECH-03, TECH-04, TECH-07, TECH-08 (skeleton), TECH-09, PERF-01, PERF-02, PERF-08 (baseline)

**Claude Code tasks:**
1. `platform/`: rename the template entry points to `GlobeHopApp` (Application, calls `launch(::mainApp)`) and `LaunchActivity` (extends `SpatialLaunchActivity`). In `MainApp.kt`, declare the default container (SearchWindow, SP-01), `WindowContainer(id = "globe", form = Volumetric)` (SP-02), `WindowContainer(id = "settings")` (SP-03) and, in debug builds, `WindowContainer(id = "webprobe")`. Manifest meta-data per §5.2. Emit `probe_container id size unit` for each container from its content's first composition. Confirm the API in the PICO knowledge base for the pinned SDK version first; if it isn't there, stop and report.
2. Config and math in `:core`:
   - `config/GlobeConfig.kt`: VOLUME_M 0.70, TOOLBAR_MODE TOOLBAR, R0_M 0.28, DISPLAY_HALF_W_M 0.30, CONTENT_CENTER_Y_M 0.0, the PANEL set (PANEL_R0_M 0.26, PANEL_DISPLAY_HALF_W_M 0.27, PANEL_CONTENT_CENTER_Y_M 0.03, used when TOOLBAR_MODE = PANEL), CAP_APEX_Z_M 0.20, BOUNDS_MARGIN_M 0.02, SPHERE_LAT_SEGMENTS 64, SPHERE_LON_SEGMENTS 128, CAP_RINGS 24, CAP_SEGMENTS 64, DOT_LIFT_M 0.001, PICK_RADIUS_M 0.020, LIST_MAX 5, PAN_MAX_FRAC 0.9, FLY_DEG_PER_S 150, FLY_MIN_MS 400, FLY_MAX_MS 1200, LEVEL_FADE_MS 200, IDLE_BEFORE_SPIN_MS 8000, SPIN_DEG_PER_S 4, SCALE_ZOOM_IN 1.30, SCALE_ZOOM_OUT 0.77, FLIP_V false, WINDING_CCW true, GLOBE_HOVER false, plus `scale = VOLUME_M / 0.70`.
   - `config/LevelSpec.kt`: the FR-09 table (L1–L3 present but unused until Phase 4).
   - `math/{Vec3,Quat,LatLon,GlobeMath,Easing}.kt` and `mesh/{MeshData,SphereMeshBuilder,BoundsCheck}.kt` (FR-09).
   - `app/.../config/{UiConfig,GlobeVisualConfig}.kt` (UI-01, UI-07, UI-11 values; MIN_TARGET_DP 56, CONFIRM_ARM_MS 3000).
3. `ecs/MeshFactory.kt` (TECH-07) and `ecs/GlobeAssembler.kt`: `GlobeRoot` → `L0Group` (rotation O(focus)) with the west and east hemisphere entities, each an `UnlitMaterial` textured with `TextureResource.create(bitmap)` from the BasemapSource; `InteractableComponent` + `CollisionComponent(ShapeResource.createSphere(R0))` on `L0Group`. Measure the main-thread time of the SDK mesh and texture calls and emit `probe_mesh_thread main_ms`; record in CLAUDE.md which calls must run on Main. Confirm `MeshModel`, `MeshResource.createWithMeshModel`, `UnlitMaterial` texturing, `TextureResource.create`, `ShapeResource`, `CollisionComponent` and `InteractableComponent` in the PICO knowledge base for the pinned SDK version first; if any isn't there, stop and report.
4. `data/basemap/{BasemapSource,PlaceholderBasemap}.kt` (FR-18 hemispheres), drawn on `Dispatchers.Default`. `basemap_ready source=placeholder ms`.
5. `ui/windows/search/SearchWindow.kt` + `SearchViewModel.kt`: the UI-01 layout with disabled controls and the status line "Probe build"; "Show globe" (opens GlobeVolume, `globe_open_requested reason=button`); the gear opens SettingsWindow. `ui/windows/settings/SettingsWindow.kt`: title "Settings" and `settings_placeholder`. SearchWindow opens GlobeVolume once after its first composition (`reason=launch`). Emit `launch_window_shown elapsed_ms=<SystemClock.elapsedRealtime() − Process.getStartElapsedRealtime()>` on the first composition. Record the PicoTheme type-role mapping in CLAUDE.md. Confirm the API (`SearchField`, `ButtonChip`, `Menu`, `IconButton`, `Button`, `LocalSpatialNavigator`) in the PICO knowledge base for the pinned SDK version first; if it isn't there, stop and report.
6. `ui/volumes/globe/GlobeVolume.kt` + `GlobeViewModel.kt` + `GlobeToolbar.kt`: a SpatialView hosting GlobeAssembler, with initial focus (20.0, 0.0). The toolbar per SP-04: try `Toolbar`, then `Augment`, then `AttachmentPanel`; record `TOOLBAR_MODE` and emit it in `state`. The toolbar and SearchWindow each expose a DebugHooks slot; in debug builds the slots show the probe buttons (Browser, WebView, Dates, Popup, Blend, Hover), and in release they're empty. `globe_opened ms`, `globe_ready level=0 ms tris textures`; the system close → `globe_closed reason=user`. Confirm the API in the PICO knowledge base for the pinned SDK version first; if it isn't there, stop and report.
7. `ecs/FrameDriver.kt` (TECH-08), registered as an ECS System with `registerSystem` (or the documented SpatialView update path), with DBG `frame_probe on` rotating λ0 at 4°/s through a preallocated quaternion; record which path was used. Confirm the API in the PICO knowledge base for the pinned SDK version first; if it isn't there, stop and report.
8. Gestures and coordinate probes:
   - `ecs/GlobeGestures.kt` (main) registers `detectSpatialTapGesture`, `detectSpatialDragGesture` and `detectSpatialScaleGesture` targeted to `L0Group` and forwards the raw values to a `GestureSink`. In Phase 1 the sink is `debug/probes/TapProbe.kt`, installed through DebugHooks (the release sink does nothing); Phase 2 replaces it with the reducer path.
   - TapProbe adds six markers (primitive spheres, r 0.006 m, unlit white) at (0°, 0°), (0°, 90°), (0°, −90°), (45°, 0°), (−45°, 0°), (60°, 135°) as children of `L0Group`.
   - Tap: emit `probe_tap raw_x raw_y raw_z lat lon`, where lat/lon assume `raw` is in volume coordinates (D-24). If the knowledge base says otherwise, apply its conversion and record `TAP_SPACE` in CLAUDE.md.
   - Drag: `probe_drag phase=start|update|end dx dy dz` (records whether `dragAmount` is cumulative and in meters). Scale: `probe_scale value`.
   - Confirm the gesture APIs, `TargetEntity` and the coordinate spaces of `SpatialTapValue.position` and `SpatialDragValue` in the PICO knowledge base for the pinned SDK version first; if they aren't there, stop and report.
9. UI and platform probes (`debug/probes/UiProbes.kt` and `debug/probes/BlendProbe.kt`, shown in the DebugHooks slots or run by DBG):
   - Popup: `SpatialPopup` anchored under the From field with 6 placeholder `ListItem`s (≈ 420 dp tall) → `probe_popup`; the human says whether it extends below the window (`SUGGEST_MODE` POPUP or INLINE).
   - Dates: `DatePickerDialog` with `DateRangePicker` → `probe_dates start end tz` (raw millis and the converted LocalDates; record whether values are UTC midnight).
   - Browser: `ExternalLinkOpener` opens `https://www.google.com/travel/flights?q=Flights+from+TIJ+to+CUN+on+2026-12-10+returning+2026-12-17` → `probe_browser ok handler reason`; record the intent flags the knowledge base documents for launching another app from a spatial app.
   - WebView: opens the `webprobe` window, a WebView in an `AndroidView` loading the same URL → `probe_webview ok load_ms`.
   - Blend: a 0.10 × 0.03 m quad in front of the globe textured with a runtime bitmap (white "FROM · TIJ" on a 55% black plate) with the blending mode the knowledge base documents for transparency → `probe_blend`.
   - Hover: DBG `probe_hover on|off` adds or removes `HoverEffectComponent` on `L0Group`.
   - Confirm each API in the PICO knowledge base for the pinned SDK version first; if one isn't there, record it as failed and continue with the others.
10. Lifecycle: emit `lifecycle container state` for every container from its lifecycle owner. Record in PROGRESS.md: what happens to GlobeVolume when SearchWindow is closed and the reverse, whether the system restores containers after process death, and whether the knowledge base documents reopening the default container.
11. Debug source set: `app/src/debug/AndroidManifest.xml` (receiver + INTERNET, D-29), `debug/DebugHooksImpl.kt`, `debug/DebugCommandReceiver.kt` (parses `cmd`/`arg`, emits `debug_cmd`, pushes to `debugCommands`), `debug/DebugSettings.kt` (`globehop_debug`), `debug/WebProbeWindow.kt`. Commands: the Phase 1 rows of §5.7. Enable TECH-09 StrictMode. Memory baseline: `dumpsys meminfo` (through the recorded shell command) with SearchWindow only and 10 s after GlobeVolume is ready → docs/evidence/phase-1/meminfo_{search,globe}.txt; write the TOTAL PSS values into CLAUDE.md.

**Files:**
- Create:
  - app/src/main/java/com/uaybalam/globehop/platform/{GlobeHopApp,LaunchActivity,MainApp,AppContainer,DebugHooks,SystemClock}.kt
  - app/src/main/java/com/uaybalam/globehop/ui/windows/search/{SearchWindow,SearchViewModel}.kt, ui/windows/settings/SettingsWindow.kt, ui/volumes/globe/{GlobeVolume,GlobeViewModel,GlobeToolbar}.kt
  - app/src/main/java/com/uaybalam/globehop/ecs/{MeshFactory,GlobeAssembler,FrameDriver,GlobeGestures}.kt
  - app/src/main/java/com/uaybalam/globehop/data/basemap/{BasemapSource,PlaceholderBasemap}.kt, data/links/{LinkOpener,ExternalLinkOpener}.kt
  - app/src/main/java/com/uaybalam/globehop/config/{UiConfig,GlobeVisualConfig}.kt
  - core/src/main/kotlin/com/uaybalam/globehop/core/config/{GlobeConfig,LevelSpec}.kt, core/.../math/{Vec3,Quat,LatLon,GlobeMath,Easing}.kt, core/.../mesh/{MeshData,SphereMeshBuilder,BoundsCheck}.kt
  - app/src/debug/AndroidManifest.xml, app/src/debug/java/com/uaybalam/globehop/debug/{DebugHooksImpl,DebugCommandReceiver,DebugSettings,WebProbeWindow}.kt, app/src/debug/java/com/uaybalam/globehop/debug/probes/{TapProbe,UiProbes,BlendProbe}.kt, app/src/release/java/com/uaybalam/globehop/debug/DebugHooksImpl.kt
  - core/src/test/kotlin/com/uaybalam/globehop/core/{math/GlobeMathTest,mesh/SphereMeshBuilderTest,mesh/BoundsTest,config/LevelSpecTest}.kt
- Modify: app/src/main/AndroidManifest.xml, app/build.gradle.kts, app/src/main/res/values/strings.xml, the template's launcher and Application classes (renamed)

**Unit tests** (in this and every later phase, `:core` tests use VOLUME_M = 0.70 and TOOLBAR_MODE = TOOLBAR, FR-09):
- `GlobeMathTest`:
  - n(0°, 0°) = (0, 0, 1); n(0°, 90°) = (1, 0, 0); n(90°, any) = (0, 1, 0).
  - For foci (0, 0), (32.541043, −116.969976), (−33.9461, 151.177), (70, 179.9) and (−70, −179.9), O·n(focus) = (0, 0, 1) within 1e-6.
  - North stays up: for focus (40, −100), O·(0, 1, 0) has x = 0 (within 1e-6) and y > 0.
  - Round trip lat/lon → u → lat/lon within 1e-4° for 1,000 seeded random points.
- `SphereMeshBuilderTest`: each hemisphere has 65 × 65 vertices and 8,192 triangles; every |p| = R0 within 1e-5; UVs in [0, 1]; west u = 0 at λ −180 and u = 1 at λ 0; a triangle in the band just north of the equator (away from the poles, so it isn't degenerate) winds counter-clockwise seen from outside (its face normal · its centroid > 0).
- `BoundsTest`: every L0 sphere vertex is inside SP-05's box at scale 1.0, at VOLUME_M 0.50 (scale 0.714), and with the PANEL geometry.
- `LevelSpecTest`: R1 = 0.6000, R2 = 1.7276, R3 = 4.9141 (± 0.0001); L0 pick radius ≈ 455 km (± 1); everything scales by VOLUME_M / 0.70.

**Emulator verification (Claude Code):**
- Launch → `launch_window_shown`, `globe_open_requested reason=launch`, `globe_opened`, `basemap_ready source=placeholder`, `globe_ready level=0 tris=16384` (plus probe markers), and `probe_container` lines for search and globe → 01_launch.txt, 01_search.png, 01_globe.png.
- DBG `focus "32.54 -116.97"` → `globe_focus lat=32.540 lon=-116.970 reason=debug` → 02_focus.txt, 02_focus.png.
- DBG `frame_probe on`, wait 5 s, `frame_probe off` → `state` before and after shows λ0 advanced by 20° ± 3° → 03_frame.txt.
- DBG `probe_browser` → `probe_browser ok=… handler=…` (ok=false with reason=no_handler is acceptable on the emulator; record it) → 04_browser.txt.
- DBG `probe_webview` → `probe_webview` → 05_webview.txt, 05_webview.png.
- DBG `probe_dates`, `probe_popup`, `probe_blend` → their EVT lines and screenshots → 06_probes.txt, 06_*.png.
- DBG `close_globe` → `globe_closed reason=debug`; "Show globe" visible (screenshot); DBG `open_globe` → `globe_ready` → 07_close_reopen.txt, 07_show_globe.png.
- DBG `open_settings`, `close_settings` → `settings_opened`, `settings_closed` → 08_settings.txt.
- Background/foreground with the recorded HOME keyevent → `lifecycle … state=background|foreground` for each container → 09_lifecycle.txt (if the keyevent has no effect on PICO OS, record it and move the check to the human steps).
- Process death: background, kill the package through the shell, relaunch → `app_started`, `launch_window_shown`, `globe_open_requested reason=launch`, no crash → 10_process_death.txt.
- Error scan (FATAL/ANR) → 99_errors.txt.

**Human device steps (PICO Space Pro):**
- [ ] SearchWindow is readable at its default distance; record the apparent widths of SearchWindow and GlobeVolume and where the volume appears relative to the bar (below / beside / elsewhere).
- [ ] The globe looks like a ball (not inside-out) and the graticule labels read correctly (not mirrored, not upside down) with north up. If not, Claude Code sets `WINDING_CCW` or `FLIP_V` and repeats this step.
- [ ] Size: if the globe feels too small or too large, choose a `VOLUME_M` between 0.50 and 1.00 (a Phase 2 start value).
- [ ] Tap probe: pinch each of the six markers. Claude Code reads `probe_tap` and checks each lat/lon is within 3° of the marker; record `TAP_SPACE` (DBG `probe_result "tap=ok"` or the needed conversion).
- [ ] Drag probe: a slow 10 cm drag to the right logs dx ≈ 0.10 (record units and whether it's cumulative). Scale probe: a two-hand pinch-out logs a value > 1.
- [ ] Popup probe: does the list extend below SearchWindow's bottom edge, fully visible? (yes → POPUP, no → INLINE.)
- [ ] Date probe: the range picker opens, a range can be chosen, and the logged dates match what you picked.
- [ ] Browser probe: the PICO browser opens a window showing Google Flights for TIJ → CUN, Dec 10–17. Record what it shows (airports, dates, passengers).
- [ ] WebView probe: the window shows the same page; record whether it scrolls and accepts taps (input for OQ-02).
- [ ] Blend probe: the "FROM · TIJ" plate is see-through around the text.
- [ ] Hover probe: with `probe_hover on`, is the globe's hover highlight subtle and pleasant? (yes → `GLOBE_HOVER = true`.)
- [ ] Close the globe with its system control; "Show globe" brings it back. Close SearchWindow while the globe is open and record what happens.
- [ ] With Claude Code, record the headset memory baseline in CLAUDE.md.

**Perf gate:** On the headset: `launch_window_shown elapsed_ms` ≤ 2000; `globe_ready` ≤ 1500 ms after `globe_open_requested`; no dropped frames with `frame_probe on`.
**Stop rule:** if the tap position can't be mapped to the right lat/lon within 3° by any documented conversion, stop and report (R-01).
**Out of scope:** airport data, search logic, dots, picking, links, persistence, zoom.

### Phase 2 — Core vertical slice
**Goal:** On the headset (debug build), the user picks From and To by pinching large-airport dots on the Globe level or by typing, chooses trip type, passengers and dates, and Search flights opens Google Flights in the browser with exactly those values.
**Depends on:** Phase 1
**Implements:** FR-01–FR-07, FR-08 and FR-10 (L0, no zoom), FR-11 (L0 drag, fly-to), FR-13 (L0 T1), FR-14 (From/To labels), FR-15, FR-21, FR-22, DATA-01, UI-01–UI-08, UI-11, UI-12, SP-06, SP-07, PRIV-01, PRIV-02, TECH-05, D-04–D-06, D-12, D-13, D-19, D-20

**Claude Code tasks:**
1. Apply the Phase 1 answers (VOLUME_M, FLIP_V, WINDING_CCW, TAP_SPACE, SUGGEST_MODE, TOOLBAR_MODE, GLOBE_HOVER) from CLAUDE.md to the config objects; ask the human for any that are still empty.
2. `tools/build_airports.py` per §6.3; run it with the pinned commit and `--self-test`; commit `app/src/main/assets/data/{airports.tsv,airports_meta.json}`. Configure `core/build.gradle.kts` so tests get `systemProperty("dataDir", rootProject.file("app/src/main/assets/data").absolutePath)`.
3. `:core/airports`: `Airport`, `AirportKind`, `Tier`, `AirportCodec`, `AirportIndex`, `AirportSearch`, `TextNorm`, `DefaultFocus`; `config/{AirportConfig,SearchConfig}.kt`; `math/Geo.kt` (FR-22). `:app/data/airports/AssetAirportRepository.kt` (FR-01) wired into AppContainer.
4. `:core/trip`: `Field`, `TripType`, `TripDraft`, `TripAction`, `TripReducer` (FR-03), `TripRules` + `BlockReason` (FR-04), `SearchThrottle` (FR-07), `config/TripConfig.kt` (MAX_PASSENGERS 9, MAX_DAYS_AHEAD 330, SEARCH_REPEAT_MS 1500, MAX_RECENTS 8). `:core/links`: `FlightProvider`, `LinkQuery`, `FlightLinkBuilder` (GOOGLE_FLIGHTS only this phase), `config/LinkConfig.kt`.
5. `:core/globe`: `GlobeViewState`, `GlobeAction`, `GlobeEffect`, `GlobeReducer` (FR-08, L0), `GlobePicker`, `PickResolver`, `CandidateList` (FR-10 Phase 2 subset), `VisibleSet` (L0), `OrientationAnimator` (FR-11). `:core/mesh`: `DotMeshBuilder` (FR-13), `LabelPlanner` and `LabelQuadBuilder` (FR-14 L0 rules), with `config/LabelConfig.kt`.
6. `domain/TripRepository.kt`, `domain/GlobeSession.kt` and `domain/SearchCoordinator.kt` (FR-04 → FR-06 → FR-07); `data/links/ExternalLinkOpener.kt` (FR-07) and `debug/FakeLinkOpener.kt`; `Clock` with the debug override (DBG `today`).
7. ecs: `DotsAssembler` (T1 mesh, UI-11 color), `PinAssembler` (FR-15), `LabelAtlas` + `LabelAssembler` (FR-14), `GlobeGestures` sink → the reducer path (tap → GlobePicker with the Phase 1 TAP_SPACE; drag → FR-11 live rotation at L0), fly-to through FrameDriver. The Phase 1 TapProbe and its markers are no longer installed; they stay in the debug source set. Confirm the API in the PICO knowledge base for the pinned SDK version first; if it isn't there, stop and report.
8. SearchWindow live (UI-01–UI-06): `AirportField` (SearchField + suggestions per SUGGEST_MODE), `SuggestionList`, swap, trip-type and passenger `Menu`s, `DatesButtonRow` + `DatePickerDialog` (FR-05), `StatusLine` (UI-05), Search flights, `BrowserFailureDialog` (UI-06), `SnackbarHost`. Open docs/ui/01_concept_sketch.png first. Confirm the API in the PICO knowledge base for the pinned SDK version first; if it isn't there, stop and report.
9. GlobeToolbar live (UI-07): the Pick segment bound to the active field, Reset (fly to From or the D-19 default), zoom buttons visible and disabled. `CandidateListPopup` (UI-08, no "Zoom in here").
10. Debug commands: the Phase 2 rows of §5.7; `dump_state` adds the trip, the status reason and the candidate count.

**Files:**
- Create:
  - tools/build_airports.py, app/src/main/assets/data/{airports.tsv,airports_meta.json}
  - core/src/main/kotlin/com/uaybalam/globehop/core/airports/{Airport,AirportKind,Tier,AirportCodec,AirportIndex,AirportSearch,TextNorm,DefaultFocus}.kt
  - core/src/main/kotlin/com/uaybalam/globehop/core/trip/{Field,TripType,TripDraft,TripAction,TripReducer,TripRules,BlockReason,SearchThrottle}.kt
  - core/src/main/kotlin/com/uaybalam/globehop/core/links/{FlightProvider,LinkQuery,FlightLinkBuilder}.kt
  - core/src/main/kotlin/com/uaybalam/globehop/core/globe/{GlobeViewState,GlobeAction,GlobeEffect,GlobeReducer,GlobePicker,PickResolver,CandidateList,VisibleSet,OrientationAnimator}.kt
  - core/src/main/kotlin/com/uaybalam/globehop/core/mesh/{DotMeshBuilder,LabelPlanner,LabelQuadBuilder}.kt, core/.../math/Geo.kt
  - core/src/main/kotlin/com/uaybalam/globehop/core/config/{AirportConfig,SearchConfig,TripConfig,LinkConfig,LabelConfig}.kt
  - app/src/main/java/com/uaybalam/globehop/data/airports/AssetAirportRepository.kt
  - app/src/main/java/com/uaybalam/globehop/domain/{TripRepository,GlobeSession,SearchCoordinator}.kt
  - app/src/main/java/com/uaybalam/globehop/ecs/{DotsAssembler,PinAssembler,LabelAtlas,LabelAssembler,GlobeGestures}.kt
  - app/src/main/java/com/uaybalam/globehop/ui/windows/search/{AirportField,SuggestionList,DatesButtonRow,StatusLine,BrowserFailureDialog}.kt, ui/volumes/globe/CandidateListPopup.kt
  - app/src/debug/java/com/uaybalam/globehop/debug/FakeLinkOpener.kt
  - core/src/test/kotlin/com/uaybalam/globehop/core/{airports/AirportCodecTest,airports/AirportSearchTest,airports/TextNormTest,airports/DefaultFocusTest,trip/TripReducerTest,trip/TripRulesTest,trip/SearchThrottleTest,links/GoogleFlightsLinkTest,globe/GlobePickerTest,globe/PickResolverTest,globe/OrientationAnimatorTest,mesh/DotMeshBuilderTest,mesh/LabelPlannerTest,math/GeoTest}.kt
- Modify: core/build.gradle.kts, AppContainer.kt, SearchWindow.kt, SearchViewModel.kt, GlobeVolume.kt, GlobeViewModel.kt, GlobeToolbar.kt, GlobeAssembler.kt, FrameDriver.kt, GlobeConfig.kt, DebugHooksImpl.kt, DebugCommandReceiver.kt, DebugSettings.kt, strings.xml

**Unit tests:**
- `AirportCodecTest` (real asset via `dataDir`): 4,133 rows, tiers 1,151 / 2,093 / 889, 0 skipped; unique IATA; TIJ's row equals §6.3; HNL city "Honolulu, Oahu"; every lat/lon in range; a fixture with a 10-column row and a lowercase IATA → both skipped and counted.
- `TextNormTest`: the four FR-02 examples; blank → "".
- `AirportSearchTest` (real asset): every FR-02 expectation; "" → empty; "zzzz" → empty; results ≤ 6.
- `DefaultFocusTest`: MX → (22.01, −100.51) ± 0.05°; US → (38.11, −95.95) ± 0.05°; "AQ" → (20.0, 0.0).
- `GeoTest`: TIJ–CUN 3,234.8 km ± 0.5; JFK–LHR 5,539.8 km ± 0.5; HNL–CUN 7,296.2 km ± 0.5; formatting "3,235 km" and "2,010 mi" (Locale.US).
- `TripReducerTest`: From then To auto-advance; selecting into FROM while TO is set keeps the active field; Swap; Clear makes the field active; ONE_WAY clears the return; passengers clamp to 1 and 9.
- `TripRulesTest` (today 2026-10-22): every BlockReason in order; departure today → Ready (one way); 2027-09-17 (today + 330) ok and 2027-09-18 → TOO_FAR_AHEAD; return = departure → Ready.
- `GoogleFlightsLinkTest`: the two FR-06 example URLs exactly; a three-passenger round trip ends with `+3+adults`.
- `SearchThrottleTest`: a second started search 1,499 ms later is ignored; 1,501 ms later is allowed; a blocked attempt in between doesn't reset the clock.
- `GlobePickerTest` (real asset, L0, R0 0.28, focus on the hit): a hit exactly on ANC → [ANC]; on AKL → [AKL]; on HNL → [HNL, OGG, LIH, KOA]; on TIJ → 10 candidates starting TIJ, SAN, PSP, SNA, SBD; on JFK → 14 candidates with JFK first; at (0°, −150°) → none; latLonAt(point for (51.47, −0.46)) → (51.47, −0.46) ± 1e-4.
- `PickResolverTest`: 1 → Select(source=globe); 7 → List of 5 ordered by distance; 0 → None at L0 (Phase 2 rule).
- `OrientationAnimatorTest`: t = 0 → start; t = duration → target; duration for a 180° turn = 1,200 ms and for 30° = 400 ms; the angle to the target decreases monotonically.
- `DotMeshBuilderTest`: L0 T1 → 1,151 × 7 vertices and 6,906 triangles, excluding From/To when set (1,149 dots for HNL + CUN); every center at R0 + 0.001.
- `LabelPlannerTest`: From/To labels always present when visible; with From = JFK and To = LGA (about 0.76 mm apart at L0) the TO label is moved up until it clears the FROM label by ≥ 0.002 m; quad sizes follow the widthEm rule (widthEm 5.2 → 0.0638 m wide × 0.0176 m tall at labelScale 1.0; × 1.5 at labelScale 1.5).

**Emulator verification (Claude Code):** between DBG commands, wait for the EVT line confirming the previous step, and wait at least 1.6 s between two `search` commands that should both start (FR-07). DBG `drag` distances in this and later phases assume VOLUME_M 0.70; if Phase 1 changed it, multiply them by VOLUME_M / 0.70 (the expected angles don't change).
- Launch → `airports_loaded count=4133 t1=1151 t2=2093 t3=889 skipped=0`, `globe_ready` with `tris` including 6,906 dot triangles → 01_load.txt, 01_globe.png.
- DBG `today "2026-10-22"`, `link_opener fake`, `type "tij"` → `suggestions field=FROM query=tij count=2 first=TIJ`; `suggest 1` → `airport_selected field=FROM iata=TIJ source=search`, `field_active field=TO reason=auto`, `globe_focus … reason=search` → 02_from.txt, 02_from.png.
- DBG `tap "61.179 -149.993"` (ANC) → `globe_pick … candidates=1 result=select`, `airport_selected field=TO iata=ANC source=globe` → 03_globe_pick.txt.
- DBG `field to`, `tap "40.639 -73.779"` → `globe_pick … candidates=14 result=list`, `candidate_list_shown count=5`; `pick_list 1` → `candidate_chosen index=1 iata=JFK`, `airport_selected field=TO iata=JFK source=list` → 04_list.txt, 04_list.png.
- DBG `search` → `search_blocked reason=NO_DEPARTURE`; `dates "2026-12-10 2026-12-17"` → `dates_set`; `search` → `search_started provider=GOOGLE_FLIGHTS from=TIJ to=JFK type=ROUND_TRIP pax=1 dep=2026-12-10 ret=2026-12-17`, `link_captured url=https://www.google.com/travel/flights?q=Flights+from+TIJ+to+JFK+on+2026-12-10+returning+2026-12-17` → 05_search.txt, 05_ready.png.
- DBG `trip oneway`, `pax 2`, `search` → `link_captured url=…+on+2026-12-10+one+way+2+adults` → 06_oneway.txt.
- DBG `dates "2026-10-20"` → `search` → `search_blocked reason=DEPARTURE_PAST`; DBG `field to`, `type "tij"`, `suggest 1` → `search_blocked reason=SAME_AIRPORT` on the next `search` → 07_blocked.txt, 07_status.png.
- DBG `swap` → `swapped`; `drag "0.05 0"` → `globe_focus … reason=drag` with λ0 decreased by deg(0.05 / 0.28) = 10.2° ± 0.1 → 08_drag.txt.
- DBG `field to`, `type "cun"`, `suggest 1`, `dates "2026-12-10"` → the status line reads Ready (one way TIJ → CUN, 2 passengers); DBG `link_opener real`, `search` → `search_started … to=CUN …`, `link_opened ok=…` (ok=false reason=no_handler is acceptable on the emulator; the dialog is visible in the screenshot) → 09_real_link.txt, 09_dialog.png.
- Error scan → 99_errors.txt.

**Human device steps (PICO Space Pro, debug build):**
- [ ] Type "cancun", "sao paulo" and "new york": the suggestions are the right airports, and choosing one turns the globe to it with a labeled pin.
- [ ] Pinch an isolated dot (Anchorage, Auckland or Papeete): it's selected directly. Pinch on Tijuana or in Western Europe: the "Which airport?" list appears with the nearest airports first, and choosing a row selects it.
- [ ] Drag spins the globe smoothly in the direction of the hand; north stays up.
- [ ] The toolbar's From | To segment and tapping a field both move the "on globe" icon; the next pick fills that field.
- [ ] Dates dialog: pick a range; the buttons show the dates; One way disables Return.
- [ ] Search flights opens the browser on Google Flights with the right airports, dates and passengers, for a round trip with 1 passenger and a one-way trip with 2 passengers. Record anything Google Flights ignores (R-03, OQ-01).
- [ ] FROM / TO labels and pins are readable at the default distance.

**Perf gate:** On the headset: `airports_loaded ms` ≤ 300; `suggestions ms` ≤ 50 p95 over 20 queries; no dropped frames while dragging the globe (`pico-cli perf`).
**Out of scope:** zoom levels, T2/T3 airports, IATA labels, persistence, Settings, other providers, imagery, route and plane.

### Phase 3 — Trip memory, settings & providers
**Goal:** On the headset, the trip and the last 8 searches survive app and headset restarts, recent searches can be reused, and Settings switches the provider (Google Flights, Kayak, Skyscanner), auto-rotate, reduce motion, label size and units.
**Depends on:** Phase 2
**Implements:** FR-06 (Kayak, Skyscanner), FR-19, FR-20, FR-22 (unit setting), UI-09, UI-10, UI-13, DATA-03–DATA-06, SP-03, SP-09 (process death), PRIV-03 (About)

**Claude Code tasks:**
1. Add `kotlinx-serialization-json` and the serialization plugin to `:core` (record versions). `:core/trip/{TripCodec,RecentsCodec,Recents}.kt` (DATA-03, DATA-04; `Recents.add` de-duplicates and caps at 8).
2. `data/store/{FileTripStore,FileRecentsStore,PrefsSettingsStore}.kt` (DATA-05, DATA-06); `TripRepository` saves 500 ms after the last change (`trip_saved`) and restores at launch through `TripRules.sanitize` (`trip_restored`); `SearchCoordinator` records each search (`recents_saved count`).
3. `FlightLinkBuilder`: KAYAK and SKYSCANNER (FR-06); `SearchCoordinator` uses the provider from settings (falling back to GOOGLE_FLIGHTS when the stored provider is disabled); the status line names the provider.
4. `ui/windows/search/RecentMenu.kt` (UI-10) on the clock icon; choosing an item restores it per FR-19 (`recent_applied`).
5. SettingsWindow + `SettingsViewModel` (UI-09): provider, Auto-rotate (stored now, used in Phase 4), Reduce motion (fly-to and fades become instant), Label size (applies to globe labels), Distance units, Clear recent searches (two taps), About with the credits and the data snapshot date from `airports_meta.json`. Confirm the API (`ListItem`, `Option`, `SegmentControl`, the switch composable) in the PICO knowledge base for the pinned SDK version first; if it isn't there, stop and report.
6. Debug commands: the Phase 3 rows of §5.7.

**Files:**
- Create: core/src/main/kotlin/com/uaybalam/globehop/core/trip/{TripCodec,RecentsCodec,Recents}.kt, app/src/main/java/com/uaybalam/globehop/data/store/{FileTripStore,FileRecentsStore,PrefsSettingsStore}.kt, app/src/main/java/com/uaybalam/globehop/ui/windows/search/RecentMenu.kt, app/src/main/java/com/uaybalam/globehop/ui/windows/settings/SettingsViewModel.kt, core/src/test/kotlin/com/uaybalam/globehop/core/{trip/TripCodecTest,trip/RecentsTest,trip/SanitizeTest,links/KayakLinkTest,links/SkyscannerLinkTest}.kt
- Modify: core/build.gradle.kts, FlightLinkBuilder.kt, LinkConfig.kt, TripRepository.kt, SearchCoordinator.kt, AppContainer.kt, SearchWindow.kt, SearchViewModel.kt, StatusLine.kt, SettingsWindow.kt, LabelAssembler.kt, FrameDriver.kt, DebugCommandReceiver.kt, strings.xml

**Unit tests:**
- `TripCodecTest`: a round trip of DATA-03's example; nulls; an unknown field is ignored; malformed JSON → the corrupt signal.
- `RecentsTest`: newest first; the same search twice → one entry moved to the top; the ninth search drops the oldest.
- `SanitizeTest` (today 2026-10-22): departure 2026-10-21 → both dates cleared; return before departure → return cleared; future dates kept.
- `KayakLinkTest`: `https://www.kayak.com/flights/TIJ-CUN/2026-12-10/2026-12-17/2adults`; one way with 1 passenger → `https://www.kayak.com/flights/TIJ-CUN/2026-12-10`.
- `SkyscannerLinkTest`: `https://www.skyscanner.com/transport/flights/tij/cun/261210/261217/?adultsv2=1`; one way with 2 passengers → `https://www.skyscanner.com/transport/flights/tij/cun/261210/?adultsv2=2`.

**Emulator verification (Claude Code):**
- Set TIJ → CUN, 2 passengers, Dec 10–17 by DBG; DBG `search`; DBG `kill_now`; relaunch → `trip_restored from=TIJ to=CUN dep=2026-12-10 ret=2026-12-17 cleared=false`, fields filled (screenshot) → 01_restore.txt, 01_restored.png.
- DBG `today "2026-12-11"`, kill, relaunch → `trip_restored … cleared=true`, status "Choose your dates." → 02_sanitize.txt.
- DBG `today "2026-10-22"`, `clear_recents`; then three searches 1.6 s apart, all Dec 10–17 with 2 passengers: TIJ → CUN, TIJ → MEX, MEX → CUN → `recents_saved count=1`, `2`, `3`; DBG `recent 2` → `recent_applied index=2` and the fields show TIJ → MEX → 03_recents.txt, 03_menu.png.
- DBG `provider kayak`, `search` → `link_captured url=https://www.kayak.com/flights/TIJ-MEX/2026-12-10/2026-12-17/2adults`; wait 1.6 s; DBG `provider skyscanner`, `search` → `link_captured url=https://www.skyscanner.com/transport/flights/tij/mex/261210/261217/?adultsv2=2` → 04_providers.txt.
- DBG `open_settings` → screenshot of every group → 05_settings.png. DBG `reduce_motion on`, `field to`, `type "lhr"`, `suggest 1` → `globe_focus … reason=search` follows `airport_selected` with no animation (`state` shows `anim=false` right after); DBG `label_scale 1.5` → `settings_changed key=label_scale value=1.5` and a larger TO label (screenshot) → 05_settings.txt, 05_labels.png.
- Write a corrupt `trip.json` through the shell (`run-as` if available; otherwise skip and note) → relaunch → no crash, empty trip, a `.corrupt-` file → 06_corrupt.txt.
- Reset what this phase changed, so later phases start from defaults: DBG `reduce_motion off`, `label_scale 1.0`, `provider google`, `auto_rotate on`, `today off` → `settings_changed` for the four settings and `debug_cmd cmd=today arg=off` → 07_reset.txt.
- Error scan → 99_errors.txt.

**Human device steps (PICO Space Pro):**
- [ ] Restart the headset: the last trip and recent searches are still there.
- [ ] Each provider opens with the right airports, dates and passengers for a round trip with 2 passengers and a one-way trip with 1. Record per provider; Claude Code sets `LinkConfig.ENABLED` to false for any provider that gets airports or dates wrong.
- [ ] Settings changes apply at once; label size visibly changes the FROM/TO labels.

**Perf gate:** `trip_restored` ≤ 100 ms after `airports_loaded`; no frame drops while saving.
**Out of scope:** zoom levels, imagery, route, cloud sync, accounts.

### Phase 4 — Zoom levels, all airports & labels
**Goal:** On the headset, the user zooms Globe → Region → Area → Close-up with the toolbar, a two-hand pinch or a pinch on an empty spot; each level reveals more airports (medium, then small) with IATA labels; dragging recentres the magnified view; busy areas resolve through "Zoom in here"; the idle globe spins slowly.
**Depends on:** Phase 3
**Implements:** FR-08 (all levels), FR-09 (caps), FR-10 (zoom rules, busy), FR-11 (cap panning), FR-12, FR-13 (all tiers), FR-14 (IATA labels), FR-16, FR-18 (placeholder regions), SP-05 (caps, labels), SP-06 (CapGroup), UI-07 (zoom), UI-08 ("Zoom in here"), PERF-03

**Claude Code tasks:**
1. `:core/mesh/CapMeshBuilder.kt` (FR-09), `:core/basemap/RegionBox.kt` (FR-18) and `:core/config/BasemapConfig.kt` (BBOX_MARGIN_DEG 0.5, PX_PER_DEG_L1 22.76, PX_PER_DEG_L2_L3 60.0, REGION_MAX_PX 2048; Phase 5 adds the tile values). `VisibleSet` for caps (FR-13: tiers per level, u.z ≥ cos(θ_k − 0.3°)).
2. `GlobeReducer` for every level: ZoomIn/ZoomOut, tap-to-zoom, ZoomInHere, ScaleEnd, cap DragEnd pan, Reset, the busy rule and focus clamping (FR-08–FR-12). `:core/globe/AutoSpin.kt` (FR-16).
3. `LabelPlanner` for L1–L3 (FR-14: label tiers, priority, ≤ 40, overlap and limit rules).
4. `PlaceholderBasemap.region(box, maxPx)` (FR-18 graticule spacing) and cap UVs from the RegionBox.
5. `GlobeAssembler` `CapGroup`: the cap mesh with the region texture, `InteractableComponent` + `CollisionComponent(ShapeResource.createStaticMesh(cap))` (fallback `createConvexMesh`; record which), tier dot meshes, pins and labels. Level-change pipeline: `MeshData` and bitmaps on `Dispatchers.Default` → SDK objects per TECH-07 → attach the new group hidden → crossfade over `LEVEL_FADE_MS` with the opacity component (instant if unconfirmed or reduce motion is on) → destroy the old group and release its textures. Emit `globe_level` and `globe_level_ready level ms tris dots labels`. Confirm the API (static-mesh shapes, the opacity component, resource release) in the PICO knowledge base for the pinned SDK version first; if it isn't there, stop and report.
6. `GlobeGestures`: register tap, drag and scale on both collider entities (`L0Group` and the cap entity, SP-06); drag at L1–L3 → `DragEnd` pan; scale → `ScaleEnd`; taps go through the full FR-10 rules. The app sends `TransitionDone` when a crossfade ends (FR-08).
7. Toolbar: + / − enabled with the level name (disabled during a transition); `CandidateListPopup` shows "Zoom in here" below L3. FrameDriver runs AutoSpin at L0 per FR-16 using the Auto-rotate and Reduce motion settings.
8. `BoundsTest` additions for caps, dots and labels at every level and for a focus at each level's latitude limit.
9. Debug commands: the Phase 4 rows of §5.7.

**Files:**
- Create: core/src/main/kotlin/com/uaybalam/globehop/core/mesh/CapMeshBuilder.kt, core/.../basemap/RegionBox.kt, core/.../config/BasemapConfig.kt, core/.../globe/AutoSpin.kt, core/src/test/kotlin/com/uaybalam/globehop/core/{mesh/CapMeshBuilderTest,basemap/RegionBoxTest,globe/VisibleSetTest,globe/GlobeReducerZoomTest,globe/PanTest,globe/AutoSpinTest}.kt
- Modify: GlobeReducer.kt, GlobePicker.kt, PickResolver.kt, VisibleSet.kt, LabelPlanner.kt, LabelQuadBuilder.kt, DotMeshBuilder.kt, PlaceholderBasemap.kt, GlobeAssembler.kt, DotsAssembler.kt, PinAssembler.kt, LabelAssembler.kt, GlobeGestures.kt, FrameDriver.kt, GlobeToolbar.kt, CandidateListPopup.kt, GlobeViewModel.kt, DebugCommandReceiver.kt, BoundsTest.kt, PickResolverTest.kt, LabelPlannerTest.kt, strings.xml

**Unit tests:**
- `CapMeshBuilderTest` (each level): 1,537 vertices and 3,008 triangles; apex at (0, 0, 0.20); every edge vertex at x² + y² = 0.30² (± 1e-5) with z = 0.1196 / 0.1738 / 0.1908 (± 1e-4) for L1 / L2 / L3; every vertex inside SP-05's box; normals point toward +z (n.z > 0).
- `RegionBoxTest`: L1 at (0, 0) → lat [−30.5, 30.5], Δλ ± 31.0; L1 at (59, 0) → lat [28.5, 89.5], Δλ ± 80.71; L2 at LHR → lat [40.97, 61.97], Δλ ± 17.511; region bitmap sizes 1412 × 1389 (L1 equator), 2048 × 1389 (L1 at 59°), 693 × 480 (L3 at JFK).
- `VisibleSetTest`: L1 shows only T1 and T2; L2 and L3 show all tiers; every shown airport is within θ_k − 0.3° of the focus and every airport of a shown tier within θ_k − 0.4° is shown; L3 centered on JFK shows 48 airports (± 2).
- `GlobeReducerZoomTest`: ZoomIn at L3 and ZoomOut at L0 do nothing; a 0-candidate tap at L0 on (0°, −150°) → L1 focused there; ScaleEnd 1.4 → +1, 0.7 → −1, 1.1 → no change; Reset → L0 facing From; the focus latitude is clamped to 59° when zooming to L1 at 75°; after a `Rebuild`, TapAt, ZoomIn, ZoomOut, ZoomInHere, ScaleEnd and DragEnd are ignored (`busy`) until `TransitionDone`, then accepted again.
- `PickResolverTest` additions (focus on JFK at each level): L1 → 16 candidates → list with "Zoom in here"; L2 → 9; L3 → 5 (JFK, LGA, NYS, TSS, JRA in distance order) → list without "Zoom in here"; a 0-candidate tap at L3 → none.
- `PanTest`: at L1 with focus (0°, 0°), a drag of (+0.10, 0) m → focus (0°, −9.594°); (0, +0.10) → (−9.594°, 0°); a 0.50 m drag is clamped to 0.27 m.
- `LabelPlannerTest` additions: ≤ 40 labels at every level; T1 labels before T2; no overlaps; every label inside |x|, |y| ≤ 0.32; From/To kept even when 40 IATA labels compete.
- `AutoSpinTest`: no spin before 8 s idle; 4°/s after; an interaction stops it; never with reduce motion, the setting off, a route shown or a list open.
- `BoundsTest` additions per task 8.

**Emulator verification (Claude Code):**
- DBG `focus "51.47 -0.46"`, `level 1`, `level 2`, `level 3`, `level 0` → four `globe_level` lines and `globe_level_ready` with `ms`, `dots`, `labels` ≤ 40; one screenshot per level → 01_levels.txt, 01_L{0..3}.png.
- DBG `focus "40.639 -73.779"`, `tap "40.639 -73.779"` → `result=list`; `zoom_here` → `globe_level from=0 to=1 reason=list`; repeat `tap` + `zoom_here` to L3; `tap` → `candidates=5 result=list`; `pick_list 1` → `airport_selected … iata=JFK source=list` → 02_drilldown.txt, 02_L3_list.png.
- DBG `reset_view`, `tap "0 -150"` → `globe_pick … result=zoom`, `globe_level from=0 to=1` focused at (0.000, −150.000); DBG `level 3`, `tap "0 -150"` → `result=none` and the snackbar → 03_zoom_tap.txt.
- DBG `level 1`, `focus "0 0"`, `drag "0.10 0"` → `globe_focus lat=0.000 lon=-9.594 reason=pan` → 04_pan.txt.
- DBG `scale 1.4` → level +1; `scale 0.7` → level −1; `scale 1.1` → no `globe_level` → 05_scale.txt.
- DBG `level 0`, `auto_rotate on`, wait 9 s → `spin state=on reason=idle`; DBG `tap "0 0"` → `spin state=off reason=interaction` → 06_spin.txt.
- DBG `zoom in` twice in quick succession → the second is dropped (`result=busy` or a disabled button; one `globe_level`) → 07_busy.txt.
- Error scan → 99_errors.txt.

**Human device steps (PICO Space Pro):**
- [ ] Zoom with + / −, with a two-hand pinch, and by pinching an empty ocean spot: each step is a quick crossfade, never a jump or a frozen frame.
- [ ] Region shows medium airports, Area and Close-up show small ones, and labels are readable and don't overlap.
- [ ] A drag at Region and below recentres where you expect when you let go.
- [ ] From the Globe level, reach JFK through "Zoom in here" in 4 pinches or fewer; reach Monaco's heliport (MCM).
- [ ] Nothing ever extends outside the volume, at any level, including near the poles (Svalbard, LYR) and across the date line (Fiji, NAN).
- [ ] The idle spin starts after about 8 seconds, is calm, and stops the moment you interact.
- [ ] Controller only: zoom, pick, list and pan all work.

**Perf gate:** On the headset: `globe_level_ready ms` ≤ 300 p95 over 20 level changes; no dropped frames during crossfades or spin; GlobeVolume memory ≤ baseline + 150 MB.
**Out of scope:** satellite imagery, route and plane, live panning (OQ-07).

### Phase 5 — Earth imagery & route
**Goal:** On the headset, the globe shows NASA Blue Marble imagery at every level, and once From and To are set an arc grows between them with a small plane flying along it and a distance label.
**Depends on:** Phase 4
**Implements:** D-15, FR-17, FR-18 (tiles), FR-22 (route label), DATA-02, PERF-03 (tiles), PERF-08, PERF-09 (basemap size)

**Claude Code tasks:**
1. `tools/build_basemap.py` per §6.4 (Pillow; confirm it's installed, or ask the human to approve the install). Get the source: try the legacy URL in §6.4 with `curl -L --fail` into `tools/input/basemap/`; if that fails, ask the human to download the file, and wait. Run the script with `--self-test`; commit `app/src/main/assets/basemap/**` and record the total size in PROGRESS.md.
2. `:core/basemap/{TileMath,BasemapManifest}.kt`: tiles intersecting a RegionBox at t1 or t2, including the wrap across ±180°; the manifest parser. `data/basemap/TileBasemap.kt` (FR-18): hemispheres from t0, regions composited from t1 or t2 with a filtered `Canvas` on `Dispatchers.Default`, an LRU of `BasemapConfig.TILE_CACHE = 12` decoded tiles (`inSampleSize` when a tile is larger than needed). AppContainer picks `TileBasemap` when `basemap/manifest.json` exists, else `PlaceholderBasemap` (DBG `basemap`).
3. `tools/gen_placeholder_models.py` (§6.2; stdlib; `--self-test`) → `app/src/main/assets/models/PH_plane.glb`. `ecs/PlaneLoader.kt`: copy the GLB to `filesDir/models/<versionCode>/` once and load it with the SDK's model loader off the main thread; attach on Main. Confirm the loader API in the PICO knowledge base for the pinned SDK version first; if it isn't there, stop and report.
4. `:core/mesh/{RouteArcBuilder,PlaneTrack}.kt` and `config/RouteConfig.kt` (FR-17). `ecs/RouteAssembler.kt` (arc tube, plane, route label from the atlas). `GlobeReducer` route mode: entering it when both airports are set, leaving it when either is cleared, hidden at L1–L3 (`route_shown`, `route_hidden reason=level|cleared`). FrameDriver: arc growth and plane motion with zero allocations; reduce motion parks the plane (`plane_parked`).
5. Memory: `dumpsys meminfo` at L0 with a route, and at L2 over LHR → docs/evidence/phase-5/meminfo_{L0,L2}.txt.
6. Debug commands: the Phase 5 rows of §5.7.

**Files:**
- Create: tools/build_basemap.py, tools/gen_placeholder_models.py, app/src/main/assets/basemap/** (generated), app/src/main/assets/models/PH_plane.glb, core/src/main/kotlin/com/uaybalam/globehop/core/basemap/{TileMath,BasemapManifest}.kt, core/.../mesh/{RouteArcBuilder,PlaneTrack}.kt, core/.../config/RouteConfig.kt, app/src/main/java/com/uaybalam/globehop/data/basemap/TileBasemap.kt, app/src/main/java/com/uaybalam/globehop/ecs/{PlaneLoader,RouteAssembler}.kt, core/src/test/kotlin/com/uaybalam/globehop/core/{basemap/TileMathTest,basemap/BasemapManifestTest,mesh/RouteArcTest,mesh/PlaneTrackTest}.kt
- Modify: BasemapConfig.kt (TILE_CACHE 12), AppContainer.kt, GlobeReducer.kt, GlobeAssembler.kt, LabelPlanner.kt, FrameDriver.kt, GlobeViewModel.kt, DebugCommandReceiver.kt, BoundsTest.kt, .gitignore (if needed), strings.xml

**Unit tests:**
- `TileMathTest`: L1 at (0°, 0°) → t1 rows 1–2 and columns 3–4; L1 at (0°, 179°) → columns 7 and 0 (wrap); L2 at LHR → the t2 tiles covering lat 40.97–61.97 and Δλ ± 17.511.
- `BasemapManifestTest` (real asset): t0 2 tiles at 2048 px, t1 4 × 8, t2 12 × 24 (or absent when the source was < 21600 px); the credit string.
- `RouteArcTest`: TIJ–CUN → 3,234.8 km (± 0.5), midpoint (27.601°, −101.139°) ± 0.01°, h = 0.0198 m (± 0.0001); JFK–LHR → h = 0.0233 m; the endpoints at radius R0; the apex at R0 + h; 97 samples; every tube vertex inside SP-05's box for the longest possible route (h = 0.030), in TOOLBAR and PANEL geometry; an antipodal pair ((0°, 0°), (0°, 180°)) yields finite, non-degenerate samples.
- `PlaneTrackTest`: t = 0 → From; at 5,000 ms → To; until 5,800 ms → still at To (dwell); then restart; tangents are unit length.
- `BoundsTest` additions: the route and the plane's bounding sphere at the arc apex.

**Emulator verification (Claude Code):**
- Launch → `basemap_ready source=tiles ms`; L0 screenshot showing imagery → 01_tiles.txt, 01_L0.png.
- DBG `focus "51.47 -0.46"`, `level 2` → `region_texture_composed level=2 tiles=… w=2048 h=1260 ms` → 02_region.txt, 02_L2.png.
- DBG `level 0`, then select From TIJ and To CUN by DBG (`type`/`suggest`) → `route_shown from=TIJ to=CUN km=3234.80`, `globe_focus lat=27.601 lon=-101.139 reason=route`, `plane_started`, and no `globe_focus … reason=search` after the CUN selection (FR-11) → 03_route.txt, 03_route.png.
- DBG `level 1` → `route_hidden reason=level`; `level 0` → `route_shown` again; DBG `clear to` → `route_hidden reason=cleared` → 04_route_rules.txt.
- DBG `reduce_motion on` with a route → `plane_parked` → 05_reduce_motion.txt.
- Memory evidence from task 5. Error scan → 99_errors.txt.

**Human device steps (PICO Space Pro):**
- [ ] The imagery lines up with the dots: HNL sits on Oahu, LHR just west of London, TIJ at the US–Mexico border on the Pacific coast, CUN on the northeast tip of the Yucatán Peninsula.
- [ ] No visible seam at the 0° and 180° meridians or between hemispheres.
- [ ] Region, Area and Close-up are sharp enough to recognize coastlines; record whether Close-up is too blurry (OQ-04).
- [ ] The route arc grows smoothly, the plane flies nose-first along it, and the distance label is readable. The route hides when you zoom in and returns at the Globe level.
- [ ] With reduce motion on, the plane is parked mid-route and nothing animates.

**Perf gate:** On the headset: `globe_level_ready ms` ≤ 450 p95 with tiles; no dropped frames while the plane flies or the arc grows; memory ≤ baseline + 150 MB at every level; `assets/basemap/` ≤ 60 MB.
**Out of scope:** photoreal 3D terrain, city lights, live flight data, multiple routes.

### Phase 6 — Polish, performance & accessibility
**Goal:** The app meets every §5.6 budget on the headset, handles the edge cases below, and passes the accessibility and comfort audits.
**Depends on:** Phase 5
**Implements:** PERF-01–PERF-09, SP-10, SP-11, UI-13, FR-07 (repeat guard), FR-10 (busy) audits

**Claude Code tasks:**
1. Run the PICO performance-analysis skill with `pico-cli perf` on the headset (the human connects it) for: (a) launch and typing in the fields; (b) L0 drag, spin and the plane; (c) DBG `stress 20` (zoom cycles). Save the reports to docs/evidence/phase-6/perf_*. Fix every main-thread task over 16 ms and every per-frame allocation; record the draw-call count against PERF-07.
2. Memory soak: 50 level changes and 20 searches; `dumpsys meminfo` before and after → growth ≤ 10 MB → docs/evidence/phase-6/meminfo_soak.txt.
3. Edge cases, each with an EVT check or a unit test:
   - A double Search → one link (`search_ignored`).
   - Taps and zoom during a transition → `busy`.
   - Closing GlobeVolume mid-transition → no crash, resources released.
   - An airport selected while the list is open → the list is dismissed.
   - Swap with one empty field.
   - The same airport in both fields → SAME_AIRPORT.
   - The date rolling past midnight while the app is open → rules re-checked on every state change and on foreground.
   - A pinch on a pin or label → handled as a globe tap at that point.
   - A 70-character airport name → suggestion rows and list rows ellipsize at one line each.
   - No browser → the dialog and Copy link.
   - Airport data missing (debug: rename the asset in a test build) → the F6 data-failure state.
4. Accessibility audit → docs/evidence/phase-6/a11y.md:
   - Every 2D target ≥ 56 dp with a hover state; text uses PicoTheme roles and meets the Spatial UI size and contrast guidance.
   - Icon buttons have content descriptions.
   - Every globe fact is also available as text (fields, status line, list rows); FROM / TO are text, never color alone.
   - The full F1–F5 flows work with a controller only and with hands only; label size 150% is readable; reduce motion removes all motion.
5. Comfort audit → docs/evidence/phase-6/comfort.md: fly-to speeds within SP-10, crossfades, spin speed, nothing head-locked, no flashing.
6. `./gradlew :app:lintDebug`: fix errors; list warnings in PROGRESS.md. Strings audit: no hard-coded user-facing strings in Kotlin.

**Files:**
- Create: docs/evidence/phase-6/{a11y.md,comfort.md,perf_*}
- Modify: the files the audits flag (list them in PROGRESS.md); SearchCoordinator.kt, GlobeReducer.kt, SuggestionList.kt, CandidateListPopup.kt, DebugCommandReceiver.kt, TripRulesTest.kt, strings.xml

**Unit tests:**
- `TripRulesTest` addition: a draft that was Ready at 23:59 on 2026-12-09 for a departure on 2026-12-09 is DEPARTURE_PAST at 00:00 on 2026-12-10.
- Every existing test still passes (the repeat guard, `SearchThrottleTest`, and the busy rule, `GlobeReducerZoomTest`, were added in Phases 2 and 4).

**Emulator verification (Claude Code):**
- Each task-3 edge case → its EVT evidence → 01_edge_cases.txt.
- DBG `stress 20` (each step waits for `globe_level_ready` + 300 ms) → 40 `globe_level` lines, no crash, `globe_level_ready ms` p95 recorded → 02_stress.txt.
- DBG `label_scale 1.5` and `reduce_motion on` screenshots at L0 and L2 → 03_a11y_*.png.
- Lint → 04_lint.txt. Error scan → 99_errors.txt.

**Human device steps (PICO Space Pro):**
- [ ] Three complete searches in one sitting: no stutter, no crash, no discomfort.
- [ ] Controller only, then hands only: every control and globe action works.
- [ ] Text and labels are readable in a bright room and a dim room at 100% and 150%.
- [ ] Run the perf captures with Claude Code and confirm every §5.6 row.

**Perf gate:** every §5.6 row is met on the headset.
**Out of scope:** new features.

### Phase 7 — Store readiness
**Goal:** A signed release build installs and runs on the headset with no permissions and no debug code, and the listing, privacy text, attributions and store assets are ready for the PICO Developer Console.
**Depends on:** Phase 6
**Implements:** D-01, D-30, PRIV-01–PRIV-03, TECH-10, PERF-09, OQ decisions recorded

**Claude Code tasks:**
1. Release build type: enable R8 only if the template or the knowledge base documents keep rules for the pinned SDK (keep rules for kotlinx.serialization per its docs); otherwise keep minify off and record why.
2. Signing from the TECH-10 env vars; never in source. Without them, build an unsigned release artifact and say so.
3. Confirm in the PICO developer docs whether the store takes an APK or an AAB for PICO OS 6 spatial apps, and its size limit; build that and record the size against PERF-09. If it's over, rerun `tools/build_basemap.py --quality 75` and record it.
4. Release checks → docs/evidence/phase-7/release_checks.txt:
   - The merged release manifest has no `DebugCommandReceiver`, no `webprobe` container and no permissions (§5.2).
   - The package has no `app/src/debug` code or assets and no `probe_` or `debug_cmd` code paths.
   - `basemap/manifest.json` is the tile set, not the placeholder.
   - `airports_meta.json` shows the snapshot date.
   - Every remaining `PH_` asset is listed. `PH_plane.glb` ships only after the human approves it as final, renamed `plane.glb`; otherwise it's a blocker for the studio.
5. `docs/store/`:
   - `listing.md`: name, short description ≤ 80 characters, long description, feature bullets, and the line "GlobeHop opens flight results on third-party websites and isn't affiliated with them."
   - `privacy.md` (PRIV-02).
   - `attribution.md`: OurAirports public domain with the snapshot date and commit; "NASA Earth Observatory — Blue Marble: Next Generation"; the trademark line.
   - `assets-checklist.md`: icon sizes, screenshot count and resolution, and trailer length and format per PICO's listing requirements, recorded from the docs.
   - `capture-plan.md`: the DBG sequence that stages each screenshot (launch, the Europe list, Area level with labels, a route with the plane, the ready search bar) and a 30–60 s trailer recorded with `pico-cli capture:record`.
6. Icon: the studio's icon from `design/icon/` if present; otherwise a generated placeholder (a globe with a dotted arc, PicoTheme accent on dark) listed in PROGRESS.md for approval.
7. `docs/maintenance.md`: refreshing airport data (rerun `tools/build_airports.py` with a new commit, update `AirportConfig` expectations and the counts in the tests) and re-checking the provider links (FR-06) before each release.
8. Record in PROGRESS.md the decisions on OQ-01–OQ-08.

**Files:**
- Create: docs/store/{listing,privacy,attribution,assets-checklist,capture-plan}.md, docs/maintenance.md, docs/evidence/phase-7/release_checks.txt
- Modify: app/build.gradle.kts, app/proguard-rules.pro (if R8 is enabled), app/src/main/res/mipmap-* (icon), app/src/main/assets/models/ (rename if approved)

**Unit tests:** all existing tests pass on the release variant (`./gradlew testReleaseUnitTest`, plus `:core:test`).
**Emulator verification (Claude Code):**
- Install and launch the release build → `launch_window_shown`, `airports_loaded`, `globe_ready`; sending DBG `dump_state` produces no `debug_cmd` line → 01_release.txt.
- Error scan → 99_errors.txt.

**Human device steps (PICO Space Pro):**
- [ ] Create the app in the PICO Developer Console and record the App ID in CLAUDE.md.
- [ ] Generate a keystore, set the env vars, rebuild signed, install, and run F1 end to end.
- [ ] Review the listing, privacy and attribution text; run the store-name and trademark check for "GlobeHop" (OQ-06).
- [ ] Capture the screenshots and the trailer with Claude Code per docs/store/capture-plan.md.

**Perf gate:** release cold start ≤ 2.0 s on the headset; package size within PERF-09.
**Out of scope:** submitting or publishing the listing, monetization, accounts, in-app results.

## 8. Risks & open questions
- OQ-01 **Undocumented result links.** Google Flights, Kayak and Skyscanner don't document their search URLs, and Google Flights has no public API. The `q=` format may ignore passengers or one-way, or change without notice. Blocks: Phase 2 (Google), Phase 3 (others). Fallback: the human verifies each provider; failing ones are disabled in `LinkConfig`; at least one working provider is required to ship.
- OQ-02 **In-app results window.** The concept sketch shows results beside the globe; v1 hands off to the browser. The Phase 1 WebView probe records whether Google Flights is usable in an app window. Google blocks sign-in inside embedded browsers, and framing their site raises terms questions. Blocks: none (v1.1 decision).
- OQ-03 **"Available" means scheduled service, not routes.** OurAirports says which airports have scheduled service, not which destinations connect to the chosen origin, and it can lag reality. Blocks: none. Fallback: refresh the snapshot per release (docs/maintenance.md); route-aware destinations would need a paid routes API and a server (a later version).
- OQ-04 **Imagery resolution vs size.** About 2 km per pixel makes Close-up soft, and t2 is about 87% of the basemap's pixels. Blocks: Phase 5 human check. Fallback: drop t2 (Area and Close-up then use t1, saving roughly 50 MB but softening them further), or add a crisp vector coastline overlay from Natural Earth (public domain) in a later version.
- OQ-05 **Photorealistic globe.** Google's Photorealistic 3D Tiles (the 3D data behind Google Earth) need a 3D Tiles renderer, paid Map Tiles API sessions and on-screen attribution; Cesium for Unity provides that renderer. Whether a Unity app can sit beside 2D windows in PICO OS 6's Shared Space is unconfirmed. Blocks: none (a v2 stack decision).
- OQ-06 **Name check.** "GlobeHop" needs a store-name and trademark check. Blocks: Phase 7 listing. Fallback: rename `app_name` and the listing; the package stays.
- OQ-07 **Live panning of magnified views.** Recentring on release (D-11) avoids content leaving the volume; live panning needs larger caps clipped to the volume (if the platform clips volumes) or per-frame cap rebuilds. Blocks: none (a later version).
- OQ-08 **Monetization and store policy.** Kayak and Skyscanner run affiliate programs that would change the link formats; PICO's policy on apps that link out to booking sites should be confirmed. Blocks: Phase 7 review only.
- R-01 `SpatialTapValue.position` may be in a coordinate space the docs don't make clear. Blocks: Phase 1 (stop rule). Fallback: `detectSpatialPointerEvent` with `SpatialPointerInfo` (ray or hit) and the ray–sphere intersection in `:core`.
- R-02 `Toolbar` may not attach to a Volumetric container. Blocks: Phase 1. Fallback: `Augment`, then `AttachmentPanel` (SP-04).
- R-03 The emulator may have no browser or WebView, and the headset's browser may not take the VIEW intent from a spatial app. Blocks: Phase 1–2 checks. Fallback: `FakeLinkOpener` on the emulator; on device the Copy-link dialog; a PRD revision if no intent works.
- R-04 Building `MeshModel`s from boxed lists may be slow for 4k dots or may need the main thread. Blocks: PERF-03. Fallback: split SDK calls across frames; `MeshInstancesResource` for dots.
- R-05 Transparent blending may not be available for unlit materials. Blocks: Phase 1 blend probe. Fallback: opaque dark plates behind white text (still readable).
- R-06 `SpatialPopup` may be clipped to the window. Blocks: Phase 1. Fallback: SUGGEST_MODE = INLINE (window 672 dp tall).
- R-07 `DatePickerDialog` may misbehave in a spatial window or use UTC millis that shift dates. Blocks: Phase 2. Fallback: convert via UTC as the probe records; a custom month grid if the dialog fails (a PRD revision).
- R-08 Volumes and gestures may not render or fire on the emulator. Blocks: emulator checks. Fallback: DBG commands drive the same code; acceptance on the headset.
- R-09 Texture memory (two 2048² hemispheres, a 2048² region, the atlas) may exceed the memory gate. Blocks: Phase 5. Fallback: region textures capped at 1536 px; release the hemispheres while a cap is shown.
- R-10 Dense metro areas still need a list at Close-up (NYC has 5 airports within 26 km). Blocks: none; the list is the design.
- R-11 Gaze precision on 5–8 mm dots is limited. Blocks: none; picking uses a 2 cm radius and the list, never exact hits.
- R-12 PICO Space Pro availability. Blocks: the human device steps. Fallback: emulator evidence first; device checklists run when hardware is available.

## Appendix A — CLAUDE.md
Project: GlobeHop. A flight-search launcher for PICO OS 6: spin a 3D globe of every airport with scheduled service, pick From and To on the globe or by typing, and Search opens the results in the browser. Full spec: docs/PRD.md. Progress: docs/PROGRESS.md. Evidence: docs/evidence/.
Stack (recorded in Phase 0): PICO CLI, PICO Spatial SDK, Kotlin, AGP, Gradle, compileSdk/minSdk/targetSdk, emulator image, headset OS version, Python, Pillow.
Window size unit: dp (manifest `pico.spatial.windowcontainer.defaultsize`, per PICO's samples; confirmed in Phase 0). Volume size declaration: <recorded in Phase 0>. Probe answers (VOLUME_M, FLIP_V, WINDING_CCW, TAP_SPACE, drag units, SUGGEST_MODE, TOOLBAR_MODE, GLOBE_HOVER, date millis convention, intent flags, mesh threading): <recorded in Phase 1>.
Log tag: GlobeHop

Commands:
- Build: ./gradlew :app:assembleDebug
- Unit tests: ./gradlew testDebugUnitTest, plus :core:test if the core module exists.
- Lint: ./gradlew :app:lintDebug
- Environment check: pico-cli doctor --agent-tool claude-code --project "$(pwd)" --platform spatial --format json
- Airport data: python3 tools/build_airports.py --commit b529623d2a0b09a9be78d37fc7a7a5e1e16e3451 --out app/src/main/assets/data · python3 tools/build_airports.py --self-test
- Basemap: python3 tools/build_basemap.py --src tools/input/basemap/<file> --out app/src/main/assets/basemap · --self-test
- Placeholder models: python3 tools/gen_placeholder_models.py --out app/src/main/assets/models · --self-test
- Emulator, install, launch, logs, screenshot, recording, profiler (verify each with `--help` in Phase 0 and correct this list; 0.6.x accepts both `group:cmd` and `group cmd`):
  - Emulator: `pico-cli emulator doctor --format json` · `pico-cli emulator start` · `pico-cli emulator status --format json` · `pico-cli emulator stop`
  - Install: `pico-cli app:install app/build/outputs/apk/debug/app-debug.apk`
  - Launch: `pico-cli app:launch com.uaybalam.globehop`
  - Stop: `pico-cli app:stop com.uaybalam.globehop`
  - Logs: `pico-cli app:logcat --package com.uaybalam.globehop` (errors: add the level filter `--help` lists)
  - Crash watch: `pico-cli app:watch-crash com.uaybalam.globehop`
  - Screenshot: `pico-cli capture:screenshot` (output path per `--help`) → docs/evidence/phase-N/<name>.png
  - Recording: `pico-cli capture:record` → docs/evidence/phase-N/<name>.mp4
  - Profiler: `pico-cli perf doctor` · `pico-cli perf session|trace|live` (options from `--help`)
  - Shell: `pico-cli adb:shell "<command>"` (or `pico-cli device:shell`; never `input tap` for spatial containers)
  - Debug input (debug builds): `pico-cli adb:shell "am broadcast -a com.uaybalam.globehop.DEBUG -p com.uaybalam.globehop --es cmd <cmd> --es arg '<value>'"` (written "DBG <cmd> [arg]" in docs/PRD.md)

Rules:
- Work one phase at a time. Stop at the end of each phase and wait for the human.
- The PICO Spatial SDK is pre-1.0. Confirm every SDK API in the PICO knowledge base for the pinned version before using it. Stop and report if it's missing. Never use APIs from Meta's Spatial SDK, Android XR (Jetpack XR), or visionOS.
- Don't add dependencies, change toolchain or SDK versions, or add permissions unless the current phase says to.
- Domain logic lives in pure Kotlin with JVM unit tests. ViewModels expose StateFlow. Composables stay as stateless as possible.
- Use Spatial UI components and PicoTheme tokens before writing custom composables. No color or size literals outside the theme and config files.
- Asset loading, I/O, and ML run off the main thread. SDK calls that must run on the main thread stay there.
- Every tunable number lives in a config object.
- Every acceptance-relevant state change logs "GlobeHop EVT <event_name> key=value" through the Log wrapper.
- Never hand-edit PICO Spatial Editor scene files unless the PICO docs mark the format as text-editable.
- Placeholder assets use the PH_ prefix.
- Secrets go in local.properties or environment variables, never in source.
- Project-specific: the app has no network code (only the debug WebView probe); results open in the browser through `LinkOpener`. No Google Maps Platform, Google Earth or other map-tile service, ever (D-03). Airport data comes only from `tools/build_airports.py` at the pinned commit; imagery only from `tools/build_basemap.py`. Globe meshes are generated in `:core` and stay inside the volume (`BoundsTest`). Picking is lat/lon math in `:core`, never per-airport entities. All globe meter values scale with `GlobeConfig.VOLUME_M`.

Definition of done: the app builds, unit tests pass, it installs and launches on the emulator without a crash or ANR, the evidence is saved, docs/PROGRESS.md is updated, and the human checklist is printed.

## Appendix B — Changelog
v1.0 — Initial PRD.
