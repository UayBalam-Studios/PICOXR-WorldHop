# GlobeHop UI mockups

Imported on 2026-10-25 from the claude.ai design canvas "GlobeHop Mockups" (https://claude.ai/artifact/DWhike76iSeJQDR3F7z9b9, version 1792955004-09b7, created 2026-10-22). The human chose to use them in place of `docs/ui/01_concept_sketch.png`. PRD §6.6 lists that sketch, but it was never supplied (docs/PROGRESS.md, D1). Wherever docs/PRD.md says to open the concept sketch, open `01_main.png` and the boards below.

The PNGs render each board at its canvas size. Read the ones a phase touches before building SearchWindow, GlobeVolume, the toolbar or Settings. The pages in `mockups/` hold the exact sizes, colors and copy.

| File | Board | Shows | PRD | Phases |
| --- | --- | --- | --- | --- |
| `01_main.png` | In your space — ready to search | The whole app in the room: the search bar ready for TIJ → CUN on Dec 10–17, the globe with pins, route, plane and distance label, its toolbar, and the browser window showing Google Flights. That window belongs to another app (D-27) | SP-01, SP-02, SP-04, UI-01, UI-07, FR-17, D-06 | 1, 2, 5 |
| `02_search_start.png` | Search bar — first launch | Empty fields, From active (globe icon and outline), Search flights disabled, the NO_FROM status line | UI-01, UI-02, UI-05, F1 step 1 | 1, 2 |
| `03_search_typing.png` | Search bar — typing a destination | From = Tijuana (TIJ). To is active with "Can" typed and its clear icon showing. The suggestion popup below the field has 6 rows, one with the hover state | UI-02, SP-07 (SUGGEST_MODE POPUP), FR-02 | 2 (popup probe in 1) |
| `04_search_dates.png` | Search bar — choosing dates | The date dialog with a range picker: Dec 10–17 selected, Cancel and OK | FR-05, UI-04, SP-07 | 2 (date probe in 1) |
| `05_search_ready.png` | Search bar — ready | Every field set. Search flights is enabled (primary, hover state) and the status reads "Ready. Search opens Google Flights in your browser." | UI-04, UI-05, UI-06 | 2 |
| `06_search_recent.png` | Search bar — recent searches | The clock icon's menu with 4 recent searches | UI-10, F5, FR-19 | 3 |
| `07_globe_pick.png` | Globe — Which airport? at Globe level | The globe facing Mexico (T1 dots), the toolbar with Pick From, and the list after a pinch on Tijuana: TIJ, SAN, PSP, SNA, SBD, then "Zoom in here" and Cancel | UI-07, UI-08, FR-10, F1 step 3, F2 | 2 ("Zoom in here" in 4) |
| `08_globe_region.png` | Globe — Region level over London | The Region lens over London: T1 gold dots, T2 white dots and IATA labels. The toolbar shows "Region" with both zoom buttons on. A London list (LHR, LCY, LGW, LTN, STN) is open with "Zoom in here" | FR-09 (L1 cap), FR-13, FR-14, UI-07, UI-08 | 4 |
| `09_globe_route.png` | Globe — route TIJ → CUN | The globe turned to the route's midpoint: FROM · TIJ (blue) and TO · CUN (coral) pins, the arc, the plane and "TIJ → CUN · 3,235 km" | FR-17, FR-15, FR-14, FR-22, UI-11 | 5 (pins and labels in 2) |
| `10_settings.png` | Settings — top | SettingsWindow (720×760) at the top of its scroll: provider, Globe switches, Label size, Distance | UI-09, FR-20, SP-03 | 3 (placeholder in 1) |
| `11_settings_end.png` | Settings — end of scroll | Clear recent searches armed ("Tap again to clear"), and About with the credits | UI-09, FR-20, PRIV-03 | 3 |
| `12_trips_saved.png` | 3 · Save turns the window into Trips, new trip selected | The Trips window (1440×860): the sidebar with 4 saved trips, the new TIJ → SJD selected and tagged New, each with its price line. Tijuana → Los Cabos's Overview has Book and More, the Flights card, Notes, About Los Cabos and When you land, and "Trip saved at $214" with Undo | D30, SP-20, UI-30 to UI-36, FR-30 to FR-39 (About: D31) | Saved trips Part 1 (About and tabs: Part 2) |
| `13_trips_things.png` | 4 · Trips window — Things to do | The same window on Things to do: the All, Beaches, Food and Tours filters and six place cards with photos, kinds, distances and ratings | D31, UI-37, UI-40, FR-43 | Saved trips Part 2 |

The mockups set the layout, the states and the copy. Where they differ, the PRD's numbers and PicoTheme win (D-27; §4 UI: "Spatial UI components and PicoTheme tokens; no custom palette except the globe colors in UI-11").

## Known differences from the PRD
Each one is settled in the phase that builds it. Until the human decides otherwise, the PRD wins.
- **Look (settled in Phase 1, D3).** The human chose to follow the mockups' look closely (2026-10-25).
  - Every PicoTheme type role is set in Inter, and IATA codes use DM Mono. The fonts are bundled in `res/font` (SIL OFL 1.1).
  - The mockups' accents are app-owned tokens in `ui/theme/GlobeHopColors`: `#7CB0FF` on the active field, `#2563EB` for a ready Search flights, and `#F5F5F7`/`#16181D` for the selected segment.
  - Two things stay native, per the SpatialUI design-style rules:
    - Text and neutral fills use PicoTheme's adaptive roles, so they stay readable on the system glass.
    - Windows keep the system glass instead of the mockups' dark tint, because nothing may be painted over it.
  - Icons are vector drawables transcribed from the mockups' SVGs (`res/drawable/ic_gh_*`).
- **Field captions.** Filled airport fields show a small "From"/"To" caption above the value, and the date buttons show "Departure"/"Return" above the date. UI-02 and UI-04 show only the value. Phase 2 follows the PRD (no captions). 6.1.9's SearchField has no caption slot, and the leading pin and globe icons tell the fields apart. The human kept them out again in the search bar pass (2026-10-26).
- **Dates (settled 2026-10-26).** The date picker follows 04: a panel floating in front of the search bar and hanging below it.
  - It shows "Select dates" over the range being picked, the month grid with month arrows only, then Cancel and OK. The picked days use `searchPrimary`, and the days between use it at 30%.
  - It's an Augment, not SpatialUI's `DatePickerDialog`. PICO caps a dialog at its window's height minus 64 dp, which left the dialog 208 dp in the 272 dp bar and cut off its grid and OK (docs/PROGRESS.md, search bar pass).
  - 04's Cancel is a plain text button; GlobeHop's uses SpatialUI's default Button fill, like the other dialogs.
- **Corners.** Since the search bar pass, the date buttons, Search flights and Show globe use the mockups' 22 dp corner, like the fields.
- **Debug builds.** They no longer show the Phase 1 probe chips (Popup, Dates, Browser, WebView, Blend, Hover), which no board has. Their DBG commands run the probes.
- **Swap.** The swap button is disabled on the first-launch board (02). FR-03 lets Swap run at any time; Phase 6 tests a swap with one empty field.
- **Suggestions.** The rows for "Can" (03) are only an example. FR-02's scoring sets the real rows and order.
- **"Zoom in here".** 07 and 08 show it on the candidate list. Phase 2 hid it (FR-10's Phase 2 subset); since Phase 4 it shows below Close-up, with the mockups' magnifier-plus icon (`ic_gh_zoom_in_here`) on the left and Cancel on the right, over a divider. It uses SpatialUI's default Button fill, like Cancel, without the mockups' brighter fill and glow.
- **Status line.** 01 leaves it blank. UI-05 shows the Ready line there, as 05 does.
- **Settings (settled in Phase 3).** The human chose the mockups' "Units" row label (2026-10-25), so the Distance row reads "Units" beside km | mi; UI-09 has only the segment. Three differences stay (docs/PROGRESS.md, D11 and D12):
  - The provider rows lead with PICO's round `Checkbox` (a check mark) instead of the mockups' radio dot. 6.1.9's `Option` is a filled chip that centers its content.
  - The group surfaces have no hairline border.
  - The armed "Tap again to clear" row is a faint accent fill with an accent icon instead of an outline. SpatialUI has no border API, and the verifier forbids app-authored borders.
- **Labels.** Some icon-button labels differ from the strings in §6.5, which win. The toolbar's "Reset globe" is `reset_view` "Reset view"; "Swap From and To" is `swap` "Swap airports".
- **Globe renders.** The globe images on 01 and 07–09 are concept renders. FR-09, FR-13 to FR-17 and UI-11 set the real geometry, sizes and colors.
- **Saved trips (Part 1, D30; docs/prompts/saved_trips_v2.md).** Board 3 differs in these ways:
  - **No "Trip saved" message.** The human dropped it (2026-10-28); the New badge and "Saved just now" mark the save.
  - **The Flights card shows the outbound only.** The return flight is picked on Google Flights, where Book leads (D30), so there's no return row and no "Change flights".
  - **No Compare trips** (board 5 isn't built).
  - **The selected card** has the accent fill without the outline. The verifier forbids app-authored borders.
  - **The system glass** instead of the dark tint, and **prices with their currency code** ("$214 USD").
  - **"Passenger"**, the app's word, rather than "traveller".
  - **City names come from the airport data:** SJD is "San José del Cabo", not "Los Cabos".
  - **Part 2 (D31)** adds the About card and the tab row. The Weather row isn't planned (D31), and neither is board 4's "See all".
- **Destination details (Part 2, D31).** Boards 3 and 4 differ in these ways:
  - **About** shows the city photo from the fares search, which fake fares don't have. Its name is the fares' city ("San José del Cabo"), else the Wikivoyage article's title. Its country line has the country only, not "Baja California Sur, Mexico". The credit reads "From Wikivoyage · CC BY-SA 4.0".
  - **When you land** has no Weather row (D31). "From the airport" shows one place, the Wikivoyage article's ("San José del Cabo 10 km"), not board 3's two towns.
  - **Things to do** shows Google Maps' places for "Things to do" near the airport, so the real list differs from board 4's six. The kind is Google's ("Tourist attraction"), without board 4's town ("Landmark · Cabo San Lucas"). The rating line adds the review count, "★ 4.8 (21,034)".
  - **Each card line is one line** (ellipsized), so a row's cards line up; board 4's Flora Farms wraps.
  - **The credit line** adds "through SerpApi". Board 4's "See all 40" isn't built.
  - **The filters' segments** are 96 dp each, so the control is wider than board 4's.
  - **Cards aren't clickable** in this pass.

## `mockups/`
- **`*.dc.html`.** The canvas's 11 search pages, and 4 of its "Trip planner" pages. The only change from the canvas is that image URLs `/_blob/<id>` now point at `assets/<id>.<ext>`, so the pages open straight from disk (Chrome or the browser pane).
  - **Trip planner pages,** imported on 2026-10-28 from canvas version 1793226009-1226:
    - `FindDates` (board 1, for its Trips pill);
    - `PickFlights` (board 2, for its bookmark icon);
    - `TripsWindowSaved` (board 3);
    - `TripsWindowThings` (board 4).
  - The saved-trips prompt names a kit (`GlobeHop_SavedTrips_Kit_v2.zip`) that wasn't supplied, so they came from the canvas the human linked. Its other trip boards (In your space, Compare, the globe) aren't imported.
- **`canvas.json`.** The canvas index: board titles, sizes and order.
- **`assets/`.**
  - `905ffa83…jpg` is the room photo behind every board (a mockup backdrop only).
  - `3348d81e…webp` is the Globe level facing Mexico.
  - `6e600ed4…webp` is the Region lens over London.
  - `4e633d34…webp` is the TIJ → CUN route.
  - `f5344180…jpg` is board 3's Los Cabos banner.
  - Board 4's six place photos:
    - `4271d0dd…` the arch, `f1be40f9…` the cove, `1601ff2e…` the beach;
    - `c0472304…` the marina, `15781670…` the farm, `2ffea2ab…` the art district.
  - None of these images ship in the app.

The design runtime (`support.js`) isn't included. The pages render as static markup, and every board looks right that way: the only prop, `room` (show the photo), defaults to true. The browser logs a harmless 404 for `support.js`.

To render a board again after the canvas changes, import its page again, then run this with the size listed in `canvas.json`:

```bash
"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=1 --user-data-dir="$TMPDIR/globehop-chrome" --window-size=1600,1000 --virtual-time-budget=8000 --screenshot="$PWD/docs/ui/01_main.png" "file://$PWD/docs/ui/mockups/Main.dc.html"
```
