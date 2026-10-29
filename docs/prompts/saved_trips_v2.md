# GlobeHop: saved trips and the Trips window (boards 3 and 4), prompt v2

> **Human:**
> 1. Unzip `GlobeHop_SavedTrips_Kit_v2.zip` into the repo root. It adds:
>    - three canvas pages in `docs/ui/mockups/`, with their images in `docs/ui/mockups/assets/`;
>    - the placeholder photos in `docs/ui/trips/places/`.
> 2. Paste this whole prompt into Claude Code in the repo.
>
> Claude Code builds Part 1 and stops. Say "Continue with Part 2 of docs/prompts/saved_trips_v2.md" when you want Part 2.
>
> Written against branch `globe-left` at ee6e43d (2026-10-28): 292 tests, fares from SerpApi (D27), the fares window (D28), the globe left of the bar (D29).

## 0. How to run this increment
1. **First step.** Save this prompt unchanged as `docs/prompts/saved_trips_v2.md`.
2. **Read before coding:**
   - CLAUDE.md;
   - docs/PROGRESS.md's sections "Fares from SerpApi", "Fares window" and "Globe left of the bar";
   - docs/ui/README.md;
   - the kit's pages:
     - `docs/ui/mockups/TripsWindowSaved.dc.html`: board 3, "Save turns the window into Trips";
     - `docs/ui/mockups/TripsWindowThings.dc.html`: board 4, "Trips window, Things to do";
     - `docs/ui/mockups/PickFlights.dc.html`: board 2, for its bookmark icon only (D30 explains why its flow isn't built);
     - `docs/ui/mockups/FindDates.dc.html`: board 1, for the search bar's Trips pill only.
3. **This isn't a PRD phase.** It's a feature increment like `fares-window`.
   - Work on branch `saved-trips`. Create it from `globe-left`, or from `main` if `main` already contains ee6e43d.
   - Commit at the end of each part. Don't push.
4. **Two parts.** Do Part 1 (§3), finish it (step 6) and stop. Start Part 2 (§4) only when the human asks for it.
5. **Every CLAUDE.md rule applies.** These are the ones this increment touches most.
   - **Confirm SDK APIs.** Confirm every PICO Spatial SDK API in the 6.1 knowledge base, and check signatures with `javap` of the 6.1.9 jars. If an API is missing, stop and report. Confirm at least these:
     - whether `SnackbarHostState.show` takes an action label and reports that it was pressed (UI-36 depends on it);
     - `TextField`'s multi-line parameters (`singleLine`, `minLines`, `maxLines` or their 6.1.9 equivalents);
     - `Menu`/`MenuItem` with an `onClick` that keeps the menu open, for the armed Delete row;
     - a divider component in `com.pico.spatial.ui.design` (otherwise use a 1 dp `Box` filled with a PicoTheme separator role);
     - `SegmentControl`'s item API.
   - **Dependencies.** Add none. `LazyVerticalGrid` (`androidx.compose.foundation.lazy.grid`) is part of Compose foundation, which is already on the classpath. If it doesn't resolve, stop and report.
   - **Network code.** It lives only in `data/fares` (Part 1). Part 2 amends the rule (D31).
6. **Finish each part the way `fares-window` finished:**
   1. Build the debug and release variants.
   2. Run `./gradlew testDebugUnitTest :core:test`.
   3. Run `:app:lintDebug`: 0 errors, and the 48 existing warnings plus any new warning explained.
   4. Run the design-style verifier with the D3 tokens.
   5. Install the app and run the part's emulator checks.
   6. Save the evidence:
      - Part 1 in `docs/evidence/saved-trips/`, Part 2 in `docs/evidence/trip-destination/`;
      - always a `99_errors.txt`: the crash buffer, GlobeHop exceptions, StrictMode, NetworkOnMainThread and ANR lines.
   7. Add a docs/PROGRESS.md section with the house headings: Why, the D-number, Done, Emulator verification (a table), Deviations and findings, Known issues, Human steps, Next. Add its row to the status table at the top.
   8. Update CLAUDE.md: notes, EVT additions, DBG commands and any rule change.
   9. Update docs/ui/README.md (§4.5). Part 1 adds both boards' PNGs and the differences that apply to it; Part 2 adds the rest.
   10. Commit, print the human checklist and stop.
7. **SerpApi budget.**
   - Part 1 spends no searches: every check runs on DBG `fares fake`.
   - Part 2 spends at most 3 searches (§4.8). Record each one in PROGRESS, as the fares sections did.
   - The key never goes into source, a log, an EVT or a committed file.
8. **Before coding each part:** restate its goal, list the files you'll create or modify, and flag anything ambiguous. Proceed unless something blocks you.

## 1. Where the code stands (don't re-derive it)
- **Fares.** `domain/FareRepository` owns the trip's fares:
  - `FareState` is Off, Idle, Loading, Ready(query, result, cached) or Failed.
  - It keeps a private `FareCache` (CACHE_TTL_MS = 1 h, 16 entries) and a swappable `source`: `SerpApiFareSource`, `FakeFareSource` in debug builds, or null without a key.
- **`:core/fares`:**
  - `FareQuery(link: LinkQuery, currency, language, country)` with `cacheKey`;
  - `FareResult(lowestPrice, priceLevel, typicalRange, options, error)`;
  - `FareOption(price: Int?, minutes, stops, airlines, departure, arrival, segments, logoUrl)` with `flightNumbers`;
  - `FareSegment(from, to, departure, carrier, number)`.
  - Times are the airports' local times from SerpApi (`yyyy-MM-dd HH:mm`).
- **Round trips list outbound itineraries** priced for the whole trip. `departure_token` is never called (D28: no extra searches).
- **`domain/SearchCoordinator`:**
  - `search` runs the fares or the browser hand-off;
  - `openFare(context, index)` opens `GoogleFlightsItinerary.itinerary(query, option)`, or the `q=` search when that returns null;
  - `failedUrl` drives the search bar's UI-06 dialog;
  - `opener()` is swappable (FakeLinkOpener logs `link_captured url`).
- **The fares window.**
  - `ui/windows/fares/FaresWindow` and `FaresViewModel` make up the `fares` container: Planar, 560×640 dp, ContentSize, at `beside(debugHooks.faresSpot)`.
  - Its rows are `ListItem` + `Modifier.clickable`; a click opens the flight. `FaresViewModel` handles DBG `fare_open` and `fares_close`.
- **Containers.**
  - `platform/ContainerController` opens and closes containers with their id as the tag (single instance) and logs `fares_window state reason`.
  - `platform/MainApp` declares the containers. `beside(WindowSpot)` maps LEFT, RIGHT, ABOVE, BELOW and DEFAULT to `Placement`.
  - `platform/DebugHooks` exposes `globeSpot`, `settingsSpot` and `faresSpot`; the release `DebugHooksImpl` fixes them.
- **Persistence pattern to copy.**
  - `data/store/JsonFile`: tmp file, fsync, atomic move; a file that doesn't parse becomes `*.corrupt-<epochMs>`.
  - `data/store/FileRecentsStore`, with `:core/trip/RecentsCodec` over the internal `StoreJson`.
  - `domain/RecentsRepository`: an async first load, a Mutex, NonCancellable writes on Dispatchers.IO, `store_corrupt` and `store_write_failed`.
- **Logos.** `data/fares/LogoCache` (`cached(url)`, `suspend load(url)`) gives `ImageBitmap`s for the airline logos. `FaresWindow.FareLogo` shows how to use it.
- **Formatting and units.**
  - `FareFormat.money(amount, currency, locale)` gives "$142 USD". Every price uses it.
  - `Geo.distanceKm` and `Geo.format(km, unit, locale)` give distances, with `AppSettings.effectiveUnits(country)`.
  - `AirportIndex[iata]` gives `displayCity`, `countryCode`, `countryName`, `lat` and `lon`.
- **Debug.**
  - `debug/DebugHooksImpl` handles repository-level DBG commands.
  - `VIEW_MODEL_COMMANDS` lists the ones ViewModels handle; ViewModels collect `app.debugCommands`.
  - `state` (`dumpState`) prints one EVT line.
- **UI tokens.**
  - `config/UiConfig`: `MIN_TARGET` 56 dp, `CONFIRM_ARM_MS` 3000, the fares sizes.
  - `ui/theme/GlobeHopColors`: `activeField`, `armedFill`.
  - `SearchWindow`'s `ToolIcon`.
- **Names already taken.** Don't reuse them for new events:
  - `trip_saved` is trip.json's 500 ms write;
  - `trip_restored`, `recents_saved` and `fares_*`.

  New events use the `saved_trip_`, `saved_trips_`, `trips_window`, `destination_`, `photo_` and `places_` prefixes. The new file is `saved_trips.json`, never `trips.json`, which is too easily confused with `trip.json`.

## 2. Decisions
### D30. Saved trips (Part 1)
- **What a saved trip is:** a snapshot of one fare row. It holds:
  - the `FareQuery` it came from (trip, currency, `hl`, `gl`);
  - that row's `FareOption`, with its segments, local times, price and logo;
  - its price checks and a note.

  Prices compare only within the saved currency.
- **Save is a bookmark button on each fare row.** The row itself still opens the flight on Google Flights (D28 unchanged).
  - Board 2's flow (select an outbound, choose the return in-app, then Save in a footer) isn't built. Listing return flights costs a SerpApi search per outbound (`departure_token`), and D28 chose no extra searches.
  - The Trips window's **Book** opens the same link the row opens. For a round trip, that's Google Flights' return list for the saved outbound.
- **Saving swaps the windows.** Saving closes the fares window and opens the Trips window in its place (`Placement.right(search)`), with the new trip selected (board 3).
  - The two windows share that spot: opening either one closes the other.
  - The Trips button on the search bar opens the window directly.
- **Prices are checked only on request** (More → Refresh price), through FareRepository's cache and source, so DBG `fares fake` applies.
  - A check within CACHE_TTL_MS of the same query reuses the cache and costs nothing.
  - The search bar's fares state, its status line and the globe's fare label don't change.
- **Storage:** `filesDir/saved_trips.json`.
- **Not built:**
  - no globe changes (board 6), no Compare (board 5), no "Change flights", no Find dates (board 1);
  - saving never changes the search bar's trip.

### D31. Destination details (Part 2)
Ask the human once at the start of Part 2 to confirm these sources, especially SerpApi's Google Maps engine. It isn't a map-tile service or Google Maps Platform, so it doesn't break D-03's letter, but it's Google Maps data.
- **If they decline Things to do,** build Part 2 without it: no tabs and no places search. About and "From the airport" stay.
- **The banner image:** the destination city image in SerpApi's Google Flights response (`airports[0].arrival[0].image`). It comes with the fares search, so it costs no extra search, and it's stored with the saved trip.
- **About and "From the airport":** Wikivoyage's page summary (free, no key, CC BY-SA 4.0, credited on the card). Its coordinates give the distance from the airport.
- **Things to do:**
  - Source: SerpApi's Google Maps engine (`engine=google_maps`, `type=search`) around the destination airport.
  - Cost: 1 search per destination per 30 days, cached on disk.
  - Photos: from the hosts the live response uses, through an allowlisted cache.
- **No Weather row.** None of these sources gives climate normals; the human can choose one later.
- **The rule change.** Network code lives only in `data/fares` and `data/destination`. Hosts:
  - `serpapi.com` (D27, D31);
  - `www.gstatic.com/flights/airline_logos/` (D28);
  - `<lang>.wikivoyage.org` (D31);
  - the photo hosts in `DestinationConfig.PHOTO_HOSTS` (D31).

  The About text and credits say so.

## 3. Part 1: save a flight, the Trips window, Overview
### 3.1 Goal
On the headset:
1. After Search flights, each fare row has a Save button.
2. Save closes the fares window and opens the Trips window in its place, as on board 3, without the About card and tabs, which Part 2 adds:
   - **the sidebar:** saved trips, newest first, the new one selected and tagged New;
   - **the detail pane:** the route, dates, nights, passengers and price; Book; More (Refresh price, Delete trip); the Flights card; Notes; When you land (Local time, Money).
3. "Trip saved at $142 USD" offers Undo.
4. Trips, notes and price checks survive restarts.

### 3.2 Model and rules (`:core`, new package `core/saved/`; an addition to §5.3's packages)
- **FR-30 Model (`SavedTrip.kt`).**
  ```kotlin
  data class SavedTrip(
      val id: String,                // UUID string, made by the repository
      val query: FareQuery,          // as searched
      val fare: FareOption,          // the row as saved
      val savedAtEpochMs: Long,
      val prices: List<PricePoint>,  // [0] = the price at save; empty when the row had no price
      val lastCheck: PriceCheck?,    // the latest Refresh price
      val note: String,
      val noteEditedEpochMs: Long?,
  )
  data class PricePoint(val epochMs: Long, val price: Int)
  data class PriceCheck(val epochMs: Long, val listed: Boolean, val cheapest: Int?)
  ```
- **FR-31 Rules (`SavedTrips.kt`, a pure object like `Recents`).**
  - **Same flight.** Two trips are the same flight when their `query.link` is equal and their `fare.flightNumbers` are equal and not empty. When either list is empty, compare `airlines`, `departure` and `arrival` instead.
    - Two different flights on the same dates are two trips.
  - **`add(items, trip, max = SavedTripsConfig.MAX_SAVED_TRIPS)`** returns one of:
    - `Added(items)`, with the new trip first;
    - `Duplicate(existingId)`;
    - `Full`.
  - **`remove(items, id)`** returns `Removal(items, trip, index)?`.
  - **`restore(items, removal)`** puts the trip back at `index`, clamped to the list's size.
  - **`withNote(items, id, text, nowMs)`** caps the note at `NOTE_MAX_CHARS` without trimming it, and sets `noteEditedEpochMs`.
  - **`withCheck(items, id, check, price: Int?)`** sets `lastCheck`.
    - When `check.listed` and `price != null`, it appends `PricePoint(check.epochMs, price)`.
    - It keeps `prices[0]` and the newest `MAX_PRICE_POINTS - 1` points after it.
- **FR-34 `PriceLine.kt` (pure).** `PriceLine.of(trip, nowMs, today, zone): PriceLine` returns the first case that applies:

  | # | Condition | Value | Text (UI-33) |
  | --- | --- | --- | --- |
  | 1 | `query.link.departure < today` | `DatesPassed` | "Dates passed" |
  | 2 | `prices` is empty | `NoPrice` | "No price" |
  | 3 | `lastCheck?.listed == false` | `NotListed(checkDate)` | "Not listed {MMM d}" |
  | 4 | One point, and `nowMs - savedAt < JUST_SAVED_MS` | `JustSaved` | "Saved just now" |
  | 5 | One point | `SavedOn(saveDate)` | "Saved today" when `saveDate == today`, else "Saved {MMM d}" |
  | 6 | Last point lower than the first | `Down(first - last, saveDate)` | "↓ {money} since {MMM d}" |
  | 7 | Last point higher than the first | `Up(last - first, saveDate)` | "↑ {money} since {MMM d}" |
  | 8 | Otherwise | `Same(saveDate)` | "Same since {MMM d}" |

  Dates come from epoch ms in `zone`. The card's price is the last point.
- **FR-35 Arrival facts (pure).**
  - **`ArrivalClock.offsetMinutes(fare)`** is `Duration.between(fare.departure, fare.arrival).toMinutes() - fare.minutes`, rounded to the nearest `LOCAL_TIME_STEP_MIN`.
    - It's null when either time is null, `minutes <= 0`, or the result exceeds ±14 h.
    - It works because SerpApi's times are local at each airport. No time-zone data is needed.
  - **`CountryCurrency.code(countryCode)`** is `Currency.getInstance(Locale("", cc)).currencyCode`, or null when Java has none.
  - **`TripNights.of(link)`** is the days from departure to return for round trips, else null.

### 3.3 App behavior
- **FR-32 Save (`SearchCoordinator.saveFare(context, index)`, 0-based).**
  1. **Precondition.** It needs `FareState.Ready` and an option at `index`; otherwise it does nothing.
  2. **Save.** It calls `SavedTripsRepository.save(query, option)`.
  3. **Added:**
     1. It logs `saved_trip_added`.
     2. It calls `TripsSession.select(id, isNew = true, source = "save")`.
     3. It closes the fares window (`reason=save`) and opens the Trips window (`reason=save`).
     4. The Trips window shows "Trip saved at {money}" with Undo, or "Trip saved" when the row had no price.
  4. **Duplicate:**
     1. It logs `saved_trip_duplicate id`.
     2. It selects the existing trip and swaps the windows the same way (`reason=saved`).
     3. The Trips window shows "Already in your trips".
  5. **Full:** it logs `saved_trip_refused reason=max`. The fares window stays and shows "You have 50 saved trips. Delete one to save another."
- **FR-33 New badge.** `TripsSession.newId` is set on Added. It's cleared when another trip is selected or the Trips window goes.
- **FR-36 Notes.**
  - Each edit is saved `NOTE_SAVE_DELAY_MS` after the last keystroke, and at once when another trip is selected or the window goes (`onTripsGone`).
  - It logs `saved_trip_note id chars`.
- **FR-37 Delete.**
  1. More → "Delete trip" takes two taps within `UiConfig.CONFIRM_ARM_MS`. Armed, it reads "Tap again to delete".
  2. Deleting selects the trip now at the same index, else the one before it, else none.
  3. "Trip deleted" offers Undo for `UNDO_MS`. Undo restores the trip at its index and selects it.
  4. Only one delete can be undone. A second delete finalizes the first.
  5. EVT: `saved_trip_deleted id index` and `saved_trip_restored id index`.
- **FR-38 Refresh price.**
  - **Availability.** More → "Refresh price" is disabled when the fares are Off or the dates have passed.
  - **New `FareRepository.lookup(query, force = false): FareResponse?`.**
    - It returns null when `source` is null.
    - Otherwise it reads the shared cache (unless `force`), then fetches on Dispatchers.IO and caches an Ok.
    - It never changes `state` and never logs `fares_*`.
  - **Matching.** The saved flight is the option whose `flightNumbers` equal the saved ones. `listed` is true when that option is found and has a price.
  - **Recording.** The result goes through `withCheck`, then:
    - `saved_trip_checked id ms listed price cheapest cached`;
    - a message: "Price checked: {money}", or "This flight isn't listed now. Fares start at {money}." / "This flight isn't listed now."
  - **A failure** logs `saved_trip_check_failed id reason` (`FareFailure.code`) and shows "Couldn't check the price. Try again later."
- **FR-39 Book (`SearchCoordinator.bookSaved(context, trip)`).**
  - It opens `GoogleFlightsItinerary.itinerary(trip.query, trip.fare)`, or `FlightLinkBuilder.build(GOOGLE_FLIGHTS, trip.query.link)` when that's null, through `opener()`.
  - It logs `saved_trip_booked id link=flight|search ok handler reason`.
  - On failure it sets `failedUrl`, so the search bar shows its dialog.
  - Book is disabled when the dates have passed.
- **`domain/TripsSession`** (app-scoped, in AppContainer) holds `selectedId`, `newId` and, from Part 2, `tab`.
  - It survives the window closing, not process death. After a relaunch the newest trip is selected.
  - It logs `saved_trip_selected id index source=save|saved|tap|debug|delete|restore|default`.
- **`domain/SavedTripsRepository`** follows the shape of `RecentsRepository`.
  - It holds `items: StateFlow<List<SavedTrip>>` and loads the file on IO at startup (`saved_trips_loaded count ms`).
  - Every change waits for that load, then writes through a Mutex on IO under NonCancellable.
  - Its methods: `save`, `delete`, `undoDelete`, `setNote`, `recordCheck` and, for debug builds, `replaceAll`.

### 3.4 Containers and placement
- **SP-20 The Trips window.**
  - `ContainerIds.TRIPS = "trips"`: Form.Planar, `UiConfig.TRIPS_WIDTH` × `TRIPS_HEIGHT` (1440 × 860 dp), ContentSize, pinned with `windowConstraints` (min = max).
  - Placement: `beside(debugHooks.tripsSpot)`. Add `tripsSpot` to `DebugHooks`: RIGHT in release, and DBG `trips_spot left|right|above|below|default` in debug builds.
  - It keeps the system glass: nothing is painted over it, and the sidebar has no fill of its own.
- **ContainerController additions.**
  - `openTrips(reason, context)`, `closeTrips(reason)`, `toggleTrips(context)` and `tripsOpen: StateFlow<Boolean>`.
  - `onTripsShown` and `onTripsGone` log `trips_window state=open|closed reason`, mirroring `fares_window`.
  - `openTrips` closes the fares window first (`fares_window … reason=trips`). `openFares` closes the Trips window first (`trips_window … reason=search`).
- **Record where the system puts it.** Log the window's solved pose with `pico-cli log -n 0 | grep onCreateSolveTransform`, as D29 did, and add a row to D29's placement table in PROGRESS. A 1440 dp window at the right may sit far off-center; the headset judges it (§3.12).

### 3.5 UI (sizes in UiConfig; copy in strings.xml, §3.7)
- **UI-30 The search bar.** Row 1 gets a Trips pill between the Spacer and RecentMenu.
  - It's 56 dp tall, with corner `MIN_TARGET / 2`, holding the bookmark icon (22 dp), "Trips" and, when there are saved trips, the count in a 28 dp round PicoTheme-filled surface (board 1's bar in `FindDates`, the same pill).
  - Content description: "Saved trips, {n}". Enabled when idle and the saved trips have loaded.
  - It toggles the Trips window (`reason=button`).
- **UI-31 Fare rows.** The trailing slot holds the price, then a 56 dp `IconButton`.
  - **Not saved:** the outline bookmark, labeled "Save trip". It runs FR-32.
  - **Already saved** (same flight, FR-31): the filled bookmark tinted `GlobeHopColors.activeField`, labeled "Saved. Open in Trips". It selects that trip and swaps the windows (`reason=row`).
  - A click on the row itself still opens the flight.
- **UI-32 The Trips window** (board 3).
  - **The sidebar column:** 380 wide, padding 24 top, 16 sides, 16 bottom.
    - Header (padding 4 / 8 / 10): "Trips" (`titleLarge`) beside "{n} saved" (`bodySmall`, labelSecondary).
    - A `LazyColumn` of cards, 8 apart.
  - **A divider.**
  - **The detail column:**
    - **Header** (padding 26 top, 24 end, 32 start):
      - the title "{fromCity} → {toCity}" (`headlineLarge`; `AirportIndex.displayCity`, or the IATA code while the airports load);
      - the subtitle (`bodyLarge`, labelSecondary; §3.7);
      - Book: a `Button` 56 dp tall, corner 28, `fillSecondary`, with its label and `ic_gh_arrow_up_right`;
      - More: a 56 dp `IconButton` with `ic_gh_more`, anchoring the `Menu`.
    - **Body** (padding 20 top, 32 sides, 28 bottom), a Row with a 20 gap:
      - left (weight 1): the Flights card over the Notes card, which fills the rest;
      - right (400 wide): the When you land card.
    - **Cards:** corner 24, padding 20 / 22, on the same PicoTheme surface fill the Settings groups use.
- **UI-33 Sidebar cards.** Each is a `ListItem` + `Modifier.clickable(role = Role.Tab)`, corner 18, padding 14 / 16. `ListItemDefaults.listItemColors` gives the background:
  - selected: `GlobeHopColors.selectedTripFill`, a new token, `activeField` at 14%;
  - otherwise: the Settings group surface.

  Content:
  - line 1: "TIJ → SJD" in DM Mono (`titleSmall`), and the New chip (`labelSmall`, corner 10, PicoTheme fill) when it's the new trip;
  - line 2: "{fromCity} → {toCity}" (`bodySmall`, labelSecondary);
  - line 3: "Wed, Dec 9 – Wed, Dec 16", or "Wed, Dec 9 · One way" (`bodySmall`);
  - trailing: the last price (`titleSmall`, `FareFormat.money`) over the FR-34 line (`bodySmall`, labelSecondary).
- **UI-34 Overview.**
  - **The Flights card:**
    - The heading "Departing · {EEE, MMM d}" (`labelLarge`, labelSecondary).
    - The outbound row:
      - the airline logo (40 dp, `LogoCache`; a blank of the same size without one);
      - "{h:mm a} → {h:mm a}", with " +{n}" when it lands {n} days later (`titleSmall`);
      - "{airlines} · {Nonstop | 1 stop in MEX | 2 stops in MEX, CDG} · {h} h {m} m · {FROM} → {TO}" (`bodySmall`). Stop codes are the intermediate segments' `to`;
      - the flight numbers in DM Mono (`bodySmall`).
    - For a round trip: a divider, "Returning · {EEE, MMM d}", and "Pick your return flight on Google Flights. Book opens the return flights for this outbound." (`bodyLarge`, labelSecondary).
  - **The Notes card:**
    - "Notes" (`labelLarge`, labelSecondary), with "Edited {MMM d}" at the right when `noteEditedEpochMs` is set;
    - a multi-line `TextField` filling the card, with the placeholder "Add a note for this trip".
  - **The When you land card:** the title "When you land" (`titleSmall`). Each row is a caption (`bodySmall`, labelSecondary) over a value (`bodyLarge`):
    - **Local time:** "1 hour ahead of {fromCity}", "2 hours behind {fromCity}", "1 h 30 m ahead of {fromCity}" or "Same time as {fromCity}". Hidden when FR-35 gives null.
    - **Money:** "{Currency.getDisplayName(locale)} ({code})" for the To airport's country, e.g. "Mexican peso (MXN)". Hidden when null.
- **UI-35 Empty states.**
  - Sidebar: "No saved trips yet".
  - Detail: "Save a flight from the fares window to see it here."
- **UI-36 Messages with Undo.**
  - **If the 6.1.9 snackbar takes an action,** use it: the message plus "Undo", shown for `UNDO_MS`.
  - **Otherwise,** a bar at the bottom of the detail pane: `ic_gh_check`, the message and an "Undo" text button, gone after `UNDO_MS`.
  - Record which in PROGRESS.
  - Messages without Undo use the window's snackbar host as it stands (`SnackbarDuration.custom(UiConfig.TRIPS_MESSAGE_MS)`).
- **Icons.** Add vector drawables transcribed from the kit's pages, in the `ic_gh_*` style:
  - `ic_gh_bookmark`: stroke 1.9, from `M6.5 3.5h11a1 1 0 0 1 1 1v16l-6.5-4.2-6.5 4.2v-16a1 1 0 0 1 1-1z`;
  - `ic_gh_bookmark_filled`: the same path, filled;
  - `ic_gh_more`: three dots, r 1.8, at x 5.5, 12 and 18.5, y 12;
  - `ic_gh_check`: `M5 12.5l4.5 4.5L19 7.5`, stroke 2.2.
- **Dates.** Format them with `DateFormat.getBestDateTimePattern(locale, "EEEMMMd")` and `"MMMd"`, so "Wed, Dec 9" localizes.
- **SP-21.** Every control is at least `MIN_TARGET` and shows SpatialUI's hover state. The sidebar scrolls past what fits.

### 3.6 Data, config, performance
- **DATA-20 `saved_trips.json`.**
  - `FileSavedTripsStore` over `JsonFile` and `:core/saved/SavedTripsCodec` (private `@Serializable` records, `StoreJson`).
  - Shape: `{"version":1,"trips":[…]}`. Each trip:

    ```json
    {"id":"…","from":"TIJ","to":"SJD","tripType":"ROUND_TRIP","passengers":1,"departure":"2026-12-09","return":"2026-12-16",
     "currency":"USD","language":"en","country":"US",
     "fare":{"price":142,"minutes":215,"stops":0,"airlines":["Volaris"],"departure":"2026-12-09T08:05","arrival":"2026-12-09T11:40",
             "logoUrl":"https://www.gstatic.com/flights/airline_logos/70px/Y4.png",
             "segments":[{"from":"TIJ","to":"SJD","departure":"2026-12-09T08:05","carrier":"Y4","number":"940"}]},
     "savedAtEpochMs":0,"prices":[{"epochMs":0,"price":142}],"lastCheck":null,"note":"","noteEditedEpochMs":null}
    ```
  - Unknown fields are ignored. Missing `prices`, `lastCheck`, `note` and `noteEditedEpochMs` take their defaults.
  - A file that doesn't parse → `store_corrupt file=saved_trips.json renamed reason`, and it reads as empty.
- **`core/config/SavedTripsConfig`:**

  | Constant | Value |
  | --- | --- |
  | `MAX_SAVED_TRIPS` | 50 |
  | `MAX_PRICE_POINTS` | 30 |
  | `UNDO_MS` | 5000 |
  | `JUST_SAVED_MS` | 60_000 |
  | `NOTE_MAX_CHARS` | 2000 |
  | `NOTE_SAVE_DELAY_MS` | 600 |
  | `LOCAL_TIME_STEP_MIN` | 15 |
- **`config/UiConfig` additions:**

  | Constant | Value |
  | --- | --- |
  | `TRIPS_WIDTH` | 1440.dp |
  | `TRIPS_HEIGHT` | 860.dp |
  | `TRIPS_SIDEBAR_WIDTH` | 380.dp |
  | `TRIPS_RIGHT_COLUMN` | 400.dp |
  | `TRIPS_DETAIL_PADDING` | 32.dp |
  | `TRIPS_SECTION_GAP` | 20.dp |
  | `TRIPS_CARD_CORNER` | 24.dp |
  | `TRIP_CARD_CORNER` | 18.dp |
  | `TRIP_CARD_GAP` | 8.dp |
  | `NEW_BADGE_CORNER` | 10.dp |
  | `TRIPS_COUNT_BADGE` | 28.dp |
  | `TRIPS_MESSAGE_MS` | 4000L |

  Add the paddings above as you need them.
- **PERF-20.**
  - The Trips window is interactive within 500 ms of Save on the headset. On the emulator, record the time from `saved_trip_added` to `trips_window state=open` (informative only).
  - JSON and files stay off Main.
  - No per-frame recomposition.
  - Memory: record TOTAL PSS and the SDK image pool with the Trips window open, against the fares-window numbers in PROGRESS.

### 3.7 Strings (`res/values/strings.xml`; keep this copy)
- **The search bar and the fares window:**
  - `trips` "Trips"; `trips_cd` "Saved trips, %1$d";
  - `save_trip` "Save trip"; `saved_open` "Saved. Open in Trips";
  - `trips_full` "You have %1$d saved trips. Delete one to save another."
- **The sidebar and empty states:**
  - `trips_count` "%1$d saved";
  - `trips_empty` "No saved trips yet";
  - `trips_empty_detail` "Save a flight from the fares window to see it here."
  - `trip_new` "New".
- **Messages:**
  - `trip_saved_at` "Trip saved at %1$s"; `trip_saved_no_price` "Trip saved";
  - `trip_already` "Already in your trips";
  - `undo` "Undo"; `trip_deleted` "Trip deleted".
- **The header:**
  - `trip_title` "%1$s → %2$s";
  - `trip_subtitle_round` "%1$s – %2$s · %3$s · %4$s · %5$s" (dates, nights, passengers, price);
  - `trip_subtitle_oneway` "%1$s · One way · %2$s · %3$s";
  - plurals `trip_nights`: "%d night" / "%d nights";
  - passengers: reuse `passengers_n`;
  - price parts: `trip_price_round` "%1$s round trip", `trip_price_oneway` "%1$s one way", `trip_price_none` "No price".
- **Actions:**
  - `book` "Book"; `more_options` "More options";
  - `refresh_price` "Refresh price"; `delete_trip` "Delete trip"; `tap_again_delete` "Tap again to delete".
- **Price checks:**
  - `price_checked` "Price checked: %1$s";
  - `price_not_listed_from` "This flight isn't listed now. Fares start at %1$s.";
  - `price_not_listed` "This flight isn't listed now.";
  - `price_check_failed` "Couldn't check the price. Try again later."
- **The Flights card:**
  - `departing` "Departing · %1$s"; `returning` "Returning · %1$s";
  - `return_on_google` "Pick your return flight on Google Flights. Book opens the return flights for this outbound.";
  - `flight_times` "%1$s → %2$s"; `flight_times_next_day` "%1$s → %2$s +%3$d";
  - `flight_detail` "%1$s · %2$s · %3$s · %4$s → %5$s";
  - plurals `stops_in`: "%1$d stop in %2$s" / "%1$d stops in %2$s";
  - reuse `fare_nonstop`, `fare_duration_hm` and `fare_duration_m`.
- **Notes:** `notes` "Notes"; `notes_hint` "Add a note for this trip"; `notes_edited` "Edited %1$s".
- **When you land:**
  - `when_you_land` "When you land"; `local_time` "Local time";
  - plurals `local_ahead_h` "%1$d hour ahead of %2$s" / "%1$d hours ahead of %2$s";
  - plurals `local_behind_h` "%1$d hour behind %2$s" / "%1$d hours behind %2$s";
  - `local_ahead_hm` "%1$d h %2$d m ahead of %3$s"; `local_behind_hm` "%1$d h %2$d m behind %3$s";
  - `local_same` "Same time as %1$s";
  - `money` "Money"; `money_value` "%1$s (%2$s)".
- **Price lines:**
  - `line_just_saved` "Saved just now"; `line_saved_today` "Saved today"; `line_saved_on` "Saved %1$s";
  - `line_down` "↓ %1$s since %2$s"; `line_up` "↑ %1$s since %2$s"; `line_same` "Same since %1$s";
  - `line_not_listed` "Not listed %1$s"; `line_no_price` "No price"; `line_dates_passed` "Dates passed".

### 3.8 EVT additions (debug and release, through GhLog)
- **The list:**
  - `saved_trips_loaded count ms`;
  - `saved_trip_added id from to dep ret pax price currency flights`, where `flights` is `flightNumbers` joined with ",";
  - `saved_trip_duplicate id` and `saved_trip_refused reason=max`;
  - `trips_window state=open|closed reason=save|saved|row|button|search|debug|user|system`;
  - `saved_trip_selected id index source`, with a 1-based `index`;
  - `saved_trip_note id chars`;
  - `saved_trip_deleted id index` and `saved_trip_restored id index`;
  - `saved_trip_checked id ms listed price cheapest cached` and `saved_trip_check_failed id reason`;
  - `saved_trip_booked id link ok handler reason`;
  - `store_corrupt` and `store_write_failed` with `file=saved_trips.json`.
- **The fares window** also logs `fares_window state=closed reason=save|saved|row|trips`.

### 3.9 DBG commands (debug builds) and `state`
- **Handled by ViewModels.** Add them to `VIEW_MODEL_COMMANDS`; indices are 1-based, like `fare_open`.
  - FaresViewModel: `save_fare <n>`.
  - SearchViewModel: `trips`, which works like the Trips pill.
  - TripsViewModel, while the Trips window is open (the checks open it first):
    - `trip_select <n>`;
    - `trip_note "<text>"`, saved after the debounce;
    - `trip_refresh [force]`;
    - `trip_delete <n>`, which skips the two-tap arm;
    - `trip_undo`;
    - `trip_book`.
- **Handled by DebugHooksImpl:**
  - `trips_close`;
  - `trips_spot left|right|above|below|default`;
  - `trips_seed`: the three trips in §3.10, through `replaceAll`, keeping the existing trips;
  - `trips_clear`: logs `saved_trips_cleared`;
  - `fake_fare_shift <int>`: adds the value to every FakeFareSource price, including the lowest, and logs `debug_fares action=shift value`.
- **`state` adds:**
  - `saved_trips`, the count;
  - `trips_window open|closed`;
  - `trip_selected`, a 1-based index or `-`;
  - `trip_new`, the id or `-`.

### 3.10 Seed trips (`debug/TripSeeds.kt`, DBG `trips_seed`; made-up flights on real carriers, like FakeFareSource)
All three:
- round trip, 1 passenger, currency USD, language `en`, country `US`;
- note `""`;
- `savedAt` and the points at 10:00 local on their dates;
- logos from `FareConfig.LOGO_URL_PREFIX + "70px/<code>.png"`.

| Route | Dates | Flight (local times, minutes) | Saved | Points | lastCheck |
| --- | --- | --- | --- | --- | --- |
| TIJ → SJD | 2027-01-13 to 2027-01-20 | Volaris Y4 942, nonstop, 07:00 → 09:50, 110 | 2026-10-20 | 214 (Oct 20), 198 (Oct 27) | Oct 27, listed, cheapest 198 |
| TIJ → PVR | 2026-12-09 to 2026-12-16 | Viva VB 1290, nonstop, 13:20 → 17:55, 155 | 2026-10-18 | 234 (Oct 18), 256 (Oct 27) | Oct 27, listed, 256 |
| TIJ → CUN | 2026-12-10 to 2026-12-17 | Volaris Y4 960, nonstop, 23:30 → 06:50 (+1), 260 | 2026-10-22 | 312 (Oct 22), 312 (Oct 27) | Oct 27, listed, 312 |

The local times are consistent with the real zones in December (Baja California Sur UTC−7, Jalisco UTC−6, Quintana Roo UTC−5, Tijuana UTC−8). FR-35 therefore gives +60, +120 and +180 minutes.

### 3.11 Tests and verification
**Unit tests (`:core`):**
- **SavedTripsCodecTest:**
  - the three seeds plus a one-way trip survive a round trip with every field;
  - unknown fields are ignored;
  - missing `prices`, `lastCheck` and `note` take their defaults;
  - text that isn't JSON gives `Corrupt("json")`, and a bad date gives `Corrupt("date")`.
- **SavedTripsTest:**
  - newest first;
  - the same query and flights give `Duplicate(existing id)`;
  - the same query with other flights gives `Added`;
  - the 51st trip gives `Full`;
  - remove then restore keeps the index, and restore into a shorter list clamps it;
  - `withNote` caps at 2000 and sets the edited time;
  - `withCheck` appends a point and caps at `MAX_PRICE_POINTS`, keeping `prices[0]`;
  - `withCheck(listed = false)` adds no point.
- **PriceLineTest** (zone America/Tijuana, today 2026-10-28):
  - a trip saved 30 s ago → `JustSaved`;
  - one point saved today at 08:00, now 12:00 → `SavedOn(2026-10-28)`;
  - the SJD seed → `Down(16, 2026-10-20)`;
  - PVR → `Up(22, 2026-10-18)`;
  - CUN → `Same(2026-10-22)`;
  - `lastCheck` not listed on Oct 27 → `NotListed(2026-10-27)`;
  - no points → `NoPrice`;
  - departure 2026-10-27 → `DatesPassed`, ahead of every other case.
- **ArrivalClockTest:**
  - the seeds give +60, +120 and +180 (CUN lands overnight);
  - SJD 10:40 → TIJ 11:40 in 120 min gives −60;
  - FakeFareSource's Y4 940 gives 0;
  - a null arrival gives null;
  - a 61-minute offset rounds to 60.
- **CountryCurrencyTest:** MX → MXN, US → USD, ZZ → null.
- **TripNightsTest:** Dec 9 → Dec 16 is 7; one way is null.

**Emulator verification** (`emulator-5554`; evidence in `docs/evidence/saved-trips/`):
1. **Setup.** DBG `today 2026-10-28`, `fares fake`, `link_opener fake`, `fares_spot default`, `trips_spot default`, `trips_clear`.
   - Set the draft with the §5.7 commands: TIJ → SJD, round trip, `dates "2026-12-09 2026-12-16"`, `pax 1`.
   - Then DBG `search` → `fares_ready … count=4 lowest=142`.
   - The fares window shows a Save button on each row → `01_fares_save.png`.
2. **Save.** DBG `save_fare 1`. Expect:
   - `saved_trip_added … from=TIJ to=SJD dep=2026-12-09 ret=2026-12-16 pax=1 price=142 currency=USD flights="Y4 940"` (EvtFormat quotes values with spaces);
   - `fares_window state=closed reason=save`, then `trips_window state=open reason=save`;
   - the selected card tagged New with "Saved just now", and the message with Undo.

   Evidence: `02_saved.png` and `02_run.txt`. Record the time from `saved_trip_added` to `trips_window state=open`.
3. **Duplicate.** DBG `search`, then `save_fare 1` → `saved_trip_duplicate`, and the same trip is selected.
4. **Seed.** DBG `trips_seed` → `state … saved_trips=4`.
   - Sidebar, newest first: the new SJD trip, CUN "Same since Oct 22", SJD (Jan) "↓ $16 USD since Oct 20", PVR "↑ $22 USD since Oct 18".
   - DBG `trip_select 3`: the SJD (Jan) Overview shows "1 hour ahead of Tijuana" and "Mexican peso (MXN)".

   Evidence: `04_sidebar.png`.
5. **A note.** DBG `trip_note "Whale tour Thursday"` → `saved_trip_note … chars=19`.
6. **Refresh.** On the new trip (`trip_select 1`), DBG `fake_fare_shift -16`, then `trip_refresh force`. Expect:
   - `saved_trip_checked … listed=true price=126 cached=false`;
   - the line "↓ $16 USD since Oct 28" and "Price checked: $126 USD".

   Evidence: `06_refresh.png`.
7. **Delete and undo.** DBG `trip_delete 2`, then `trip_undo` → `saved_trip_deleted … index=2`, then `saved_trip_restored … index=2`, and `state … saved_trips=4`.
8. **Book.** DBG `trip_book` → `link_captured url=https://www.google.com/travel/flights/search?tfs=…`, then `saved_trip_booked … link=flight ok=true handler=fake`.
9. **The windows swap.** DBG `search` while Trips is open → `trips_window state=closed reason=search` and `fares_window state=open`. Then the Trips pill (DBG `trips`) → `fares_window state=closed reason=trips` and `trips_window state=open reason=button`.
10. **Restart.** DBG `kill_now`, relaunch, then `trips`.
    - `saved_trips_loaded count=4`.
    - The newest trip is selected; SJD (Jan) still has its note.

    Evidence: `10_restored.png` and `10_run.txt`.
11. **A corrupt file.** Kill, write `x` into `files/saved_trips.json` with run-as, relaunch.
    - Expect `store_corrupt file=saved_trips.json renamed=saved_trips.json.corrupt-…`, and `saved_trips_loaded count=0`.
    - The empty states show → `11_corrupt.png`.
12. **Placement.** The solved pose from `onCreateSolveTransform`, at `trips_spot right` and `default` → `12_placement.txt`.
13. **Memory and errors.** `dumpsys meminfo` and the image-pool sum with the Trips window open → `13_meminfo.txt`. Then `99_errors.txt`.

Release builds have no DBG, seeds or fake.

### 3.12 Human device steps (PICO Space Pro)
- [ ] Each fare row shows a Save button. Save swaps the fares window for the Trips window in the same spot.
- [ ] The 1440 × 860 dp Trips window sits comfortably right of the bar. If it doesn't, say whether to shrink it or move it, for example above the bar.
- [ ] Sidebar cards, Book, More, the armed Delete and Undo respond to gaze and pinch, with hover states.
- [ ] Pinching Notes opens the keyboard, and the note is still there after relaunching.
- [ ] Book opens Google Flights' return list for the saved outbound (round trip).
- [ ] With live fares (`fares real`, one search): Save, then Refresh price within the hour, reports `cached=true` and costs nothing.

### 3.13 Out of scope (Part 1)
- About, the banner, tabs and Things to do (Part 2);
- the in-app return-flight choice;
- Compare, Find dates, the globe;
- "Change flights";
- editing a saved trip's dates or passengers;
- clearing saved trips from Settings;
- accounts and sync.

## 4. Part 2: destination details and Things to do (board 4)
### 4.1 Goal
On the headset, a saved trip shows:
- **Overview:** an About card above When you land, with the banner photo, the city, the country, a short Wikivoyage summary and its credit. When you land gains "From the airport".
- **Things to do:** places near the destination airport in a 3-column grid of photo cards (name, kind, distance, rating), with All, Beaches, Food and Tours filters.

Everything is cached on the device. Places cost one SerpApi search per destination per 30 days.

### 4.2 Start by capturing the live answers (≤ 2 SerpApi searches, from the Mac)
Ask the human to confirm D31 first. Then capture these with curl from the repo root. Read the key from `.env`, never echo it, and strip it from every saved file.
1. **The flights search.** `engine=google_flights`, TIJ → SJD, round trip 2026-12-09 to 2026-12-16, 1 adult, USD, `hl=en`, `gl=us`.
   - Save the response, trimmed to `airports`, `price_insights` and two itineraries, as `core/src/test/resources/serpapi/google_flights_tij_sjd_airports.json`, with a `_note`.
   - Record whether `airports` is there and which host its `image` uses.
2. **The places search.** `engine=google_maps`, `type=search`, `q=Things to do`, `ll=@23.1519,-109.7207,11z` (SJD in airports.tsv, 4 decimals, the same string the app builds), `hl=en`.
   - Save 8 `local_results` as `core/src/test/resources/serpapi/google_maps_sjd_things.json`, with a `_note`.
   - Record the hosts of `thumbnail` and `serpapi_thumbnail`, and the `type_ids` that occur.
3. **Wikivoyage (free).** Request `https://en.wikivoyage.org/api/rest_v1/page/summary/San_Jos%C3%A9_del_Cabo` with the User-Agent in §4.6.
   - **If it answers 200 with `extract`,** use this endpoint.
   - **Otherwise,** use the Action API:
     `https://<lang>.wikivoyage.org/w/api.php?action=query&format=json&formatversion=2&redirects=1&prop=extracts|coordinates|info&inprop=url&exintro=1&explaintext=1&titles=<title>`.
   - Save the response as `core/src/test/resources/wikivoyage/summary_san_jose_del_cabo.json` and record the choice.

Write the recorded hosts into `DestinationConfig.PHOTO_HOSTS` and the type ids into the FR-43 rules before building. Run the in-app live check (§4.8) within the hour, so SerpApi serves the same queries from its cache for free.

### 4.3 Requirements
- **FR-40 The destination from the fares.**
  - `SerpApiFlights.parse` reads `airports[0].arrival[0]` into `FareResult.destination: FareDestination?(city, country, countryCode, imageUrl)`. It defaults to null, and so does FakeFareSource's.
  - `SavedTrip` gains `destination: FareDestination?`, set at Save, and the codec gains an optional field.
  - Part 1's files still decode (test).
- **FR-41 About (`:core/destination/WikivoyageSummary`: url + parse; `data/destination/WikivoyageSource`).**
  - **Titles tried, in order:** `destination.city`, then the To airport's `displayCity`. The first page that's a standard article (not a disambiguation page) with a non-blank extract wins.
  - **Language:** the device language when it's in `WIKIVOYAGE_LANGUAGES`, otherwise `en`.
  - **Parsed:** title, extract, coordinates (nullable) and the page URL.
  - **Redirects** are followed only within the same host; a final URL on another host fails.
- **FR-42 From the airport.**
  - The value is "{title} {distance}", from `Geo.distanceKm` between the To airport and the article's coordinates, in the Settings units.
  - It's hidden when there are no coordinates or the distance is under 1 km.
  - Example: "San José del Cabo 10 km" (6 mi).
- **FR-43 Places (`:core/destination/SerpApiPlaces`: url, parse, `redacted`; `data/destination/SerpApiPlacesSource`).**
  - **The request:** `engine=google_maps`, `type=search`, `q=<string places_query>`, `ll=@<lat>,<lon>,<PLACES_ZOOM>z` (the To airport, 4 decimals, `Locale.ROOT`), `hl=<query.language>`.
  - **Parsed per result:** `title`, `rating`, `reviews`, `type`, `type_ids` (else `types`), `gps_coordinates`, `place_id`, and a photo URL: `serpapi_thumbnail` when its host is allowed, else `thumbnail` when its host is allowed, else none.
  - **Filtering:**
    - drop results without coordinates or farther than `PLACES_MAX_KM` from the airport;
    - keep the API's order;
    - take `PLACES_MAX`.
  - **`PlaceCategory.of(typeIds)`** applies substring rules, in this order:
    1. "beach" → BEACH;
    2. "restaurant", "cafe", "bar", "food", "bakery", "winery" or "market" → FOOD;
    3. "tour" → TOUR;
    4. anything else → SIGHT.

    Adjust the lists to the recorded ids and record the final lists in DestinationConfig.
  - **`PlaceFilter`:** All, Beaches (BEACH), Food (FOOD), Tours (TOUR).
- **FR-44 `domain/DestinationRepository`.**
  - **The key** is (To IATA, language). Records live in `filesDir/destinations/<IATA>_<lang>.json` (`:core/destination/DestinationCodec`, written through `JsonFile`), holding about, places and each part's `fetchedAtEpochMs`.
  - **Freshness:** a part is fresh for `DESTINATION_TTL_DAYS`.
  - **When a trip is selected,** it loads the parts that aren't fresh: Places only on the Things to do tab, About at once.
  - **One load per key at a time.** A failed part isn't stored, and isn't retried until the Trips window opens again.
  - **No places without a key.** With the fares source null, places don't load (UI-40). About still loads.
  - **EVT:**
    - `destination_requested iata lang parts`;
    - `destination_loaded iata lang about places source=disk|network|fake ms`;
    - `destination_failed iata part=about|places reason`.
- **FR-45 Photos (`data/destination/PhotoCache`, modeled on LogoCache).**
  - **What it fetches:** https URLs on `PHOTO_HOSTS` only, with no redirects, at most `PHOTO_MAX_BYTES`.
  - **Decoding:** off Main with `inSampleSize`, so the long side is ≤ `PHOTO_MAX_PX`.
  - **Caches:** a memory LruCache of `PHOTO_MEMORY_ENTRIES`, and files in `cacheDir/place_photos/<sha1 of url>`. Rows sharing a photo share one fetch.
  - **EVT:** `photo_loaded host source ms bytes` and `photo_failed host reason`.
  - **The banner** uses the same cache.
  - It sits behind `interface PhotoLoader { fun cached(url): ImageBitmap?; suspend fun load(url): ImageBitmap? }`, so debug builds can swap it (DATA-22).
- **UI-37 Tabs.** A `SegmentControl` "Overview | Things to do" sits in a tab row under the header (padding 18 top, 32 sides). Give it an explicit width: 2 × 156 + `ItemSpace` + 2 × `ContainerPadding`.
  - `TripsSession.tab` remembers the tab.
  - It logs `saved_trip_tab tab=overview|things`.
  - If the human declined Things to do, there's no tab row.
- **UI-38 The About card** (the right column, above When you land):
  - a banner of `TRIPS_BANNER_HEIGHT` (132), `ContentScale.Crop`, clipped to the card's top corners;
  - the title, `destination.city` or the article title (`titleSmall`);
  - the country (`bodySmall`, labelSecondary);
  - the summary (`bodyLarge`, at most `ABOUT_MAX_LINES`, with an ellipsis);
  - "From Wikivoyage · CC BY-SA 4.0" (`bodySmall`, labelSecondary).

  While About loads, show a `CircularProgressIndicator`. Without a summary, show the banner and name only. With neither, there's no card.
- **UI-39 When you land.** Add "From the airport" (FR-42) between Local time and Money.
- **UI-40 Things to do.**
  - **The filters:** a `SegmentControl` (All | Beaches | Food | Tours) at the right end of the tab row, with an explicit width.
  - **The grid:** `LazyVerticalGrid(GridCells.Fixed(PLACE_COLUMNS))` with 16 gaps.
  - **Each card:** corner 20, the card surface fill, and:
    - the photo, `PLACE_IMAGE_HEIGHT` (156), Crop, a blank fill until it loads;
    - the name (`titleSmall`, 1 line);
    - "{type} · {distance}" (`bodySmall`, labelSecondary);
    - "★ {rating} ({reviews})" (`bodySmall`), with the reviews grouped per locale.

    Cards aren't clickable in this pass.
  - **The footer:** "Distances from {IATA} · places, photos and ratings from Google Maps, through SerpApi".
  - **States:**
    - loading: a progress indicator;
    - failed: "Couldn't load places. They'll load the next time you open this trip.";
    - no key: "Places use GlobeHop's fares service, which is off in this build.";
    - an empty filter: "Nothing in this list for that filter."
  - It logs `places_filter value count`.
- **PRIV-10 About and credits (Settings → About).**
  - **`about_privacy` becomes:** "When you search, GlobeHop sends your trip's airports, dates and passengers to SerpApi to fetch fares from Google Flights, and loads airline logos from Google's servers. For a saved trip, it asks SerpApi for places near the destination airport and Wikivoyage for a guide to the city, and loads their photos. All of it is kept on this device. Flights and booking open on third-party websites, and GlobeHop doesn't see or store anything you do there."
  - **Add `credit_guides`:** "Travel guides: Wikivoyage (CC BY-SA 4.0)".
  - **Add `credit_places`:** "Places, photos and ratings: Google Maps, through SerpApi".
- **DATA-22 Debug fakes.**
  - **`debug/FakeDestinationSource`** serves SJD only:
    - About: title "Los Cabos", the summary below, coordinates 23.0636, −109.6973, with the attribution text "Sample text (debug build)";
    - six places (below);
    - city image `null`.
  - **`debug/AssetPhotoLoader`** reads `asset://fake_destination/<file>` URLs from `app/src/debug/assets/fake_destination/`. Copy the kit's `docs/ui/trips/places/PH_*.jpg` there; they are PH_ placeholders.
  - **DBG `destination fake|real|off|refresh`** swaps the source and the photo loader, or drops the cache (`debug_destination action`).
  - **Release builds** contain none of this.

  The summary: "Two towns at the tip of Baja. San José del Cabo, by the airport, is quieter, with an old town and a Thursday art walk. Cabo San Lucas, 30 km west, has the marina and El Arco."

  The places:

  | Title | type | type_ids | lat, lon | rating (reviews) | photo |
  | --- | --- | --- | --- | --- | --- |
  | El Arco de Cabo San Lucas | Landmark | landmark | 22.8746, −109.8978 | 4.8 (21,034) | PH_place_arch.jpg |
  | Playa del Amor | Beach | beach | 22.8775, −109.8985 | 4.8 (9,812) | PH_place_lovers.jpg |
  | Playa Chileno | Beach | beach | 22.9467, −109.8064 | 4.7 (6,420) | PH_place_chileno.jpg |
  | Cabo San Lucas Marina | Boat tour agency | boat_tour_agency | 22.8820, −109.9120 | 4.6 (3,150) | PH_place_marina.jpg |
  | Flora Farms | Farm restaurant | farm_restaurant | 23.0857, −109.6532 | 4.6 (2,877) | PH_place_farm.jpg |
  | Art District, San José del Cabo | Art gallery | art_gallery | 23.0626, −109.6976 | 4.6 (1,204) | PH_place_art.jpg |

### 4.4 `core/config/DestinationConfig`
| Constant | Value |
| --- | --- |
| `PLACES_ENGINE` | `"google_maps"` |
| `PLACES_ZOOM` | 11 |
| `PLACES_MAX` | 12 |
| `PLACES_MAX_KM` | 60.0 |
| `DESTINATION_TTL_DAYS` | 30 |
| `ABOUT_MAX_LINES` | 4 |
| `WIKIVOYAGE_LANGUAGES` | en, es, de, fr, it, pt, nl, pl, ru, zh, ja, sv, fi |
| `WIKIVOYAGE_FALLBACK` | `"en"` |
| `USER_AGENT` | `"GlobeHop/<versionName> (+https://github.com/UayBalam-Studios)"`, with the version passed in from BuildConfig |
| `PHOTO_HOSTS` | recorded in §4.2 |
| `PHOTO_MAX_BYTES` | 262_144 |
| `PHOTO_MAX_PX` | 480 |
| `PHOTO_MEMORY_ENTRIES` | 24 |
| `PHOTO_DIR` | `"place_photos"` |
| Timeouts | FareConfig's |

UiConfig adds `TRIPS_TAB_WIDTH` 156, `TRIPS_BANNER_HEIGHT` 132, `PLACE_IMAGE_HEIGHT` 156, `PLACE_COLUMNS` 3, `PLACE_CARD_CORNER` 20 and `PLACE_GRID_GAP` 16.

The new strings, under the same rule as §3.7:
- `tab_overview` "Overview" and `tab_things` "Things to do";
- `filter_all` "All", `filter_beaches` "Beaches", `filter_food` "Food" and `filter_tours` "Tours";
- `places_query` "Things to do". It's sent to SerpApi, so translations change the search;
- `about_attribution` "From Wikivoyage · CC BY-SA 4.0";
- `from_airport` "From the airport";
- `place_meta` "%1$s · %2$s" and `place_rating` "★ %1$s (%2$s)";
- `places_footer` "Distances from %1$s · places, photos and ratings from Google Maps, through SerpApi";
- `places_failed`, `places_off` and `places_empty_filter`, with the copy in UI-40.

### 4.5 Rule and doc changes
- **CLAUDE.md:**
  - Replace the network rule with D31's wording (§2).
  - Under "Never use Google Maps Platform…", add: "SerpApi's Google Maps engine (D31) is a search API, approved by the human on <date>."
  - Add a "Destination details (D31)" notes block in the style of the Fares block, with EVT and DBG.
- **docs/ui/README.md:**
  - Add rows for `12_trips_saved.png` (board 3) and `13_trips_things.png` (board 4). Render both from the kit's pages at 1560×980 with the README's headless-Chrome command.
  - Under "Known differences", add:
    - no return flight in the Flights card (D30);
    - no Compare button;
    - no Weather row (D31);
    - no "Change flights" or "See all";
    - the system glass instead of the dark tint;
    - prices with their currency code;
    - "passenger" rather than "traveller", the app's existing word.

  Render the two PNGs in Part 1 already, since Part 1 builds board 3.

### 4.6 Threading and network details
- **Off Main:** every fetch, parse, file read or write and photo decode runs on Dispatchers.IO.
- **On Main:** repositories expose StateFlow and do their bookkeeping there, like FareRepository.
- **HttpURLConnection** with FareConfig's timeouts and `Accept: application/json`.
  - Wikivoyage requests also send `User-Agent: DestinationConfig.USER_AGENT`.
- **The key.** The SerpApi places URL carries the key. Never log it: `SerpApiPlaces.redacted` mirrors `SerpApiFlights.redacted`.

### 4.7 Tests (`:core`)
- **SerpApiFlightsTest:** the new fixture gives `destination` (city, country, MX, the image URL). The two existing fixtures give `destination == null`.
- **SerpApiPlacesTest:**
  - the URL has `engine=google_maps`, `type=search`, `ll=@23.1519,-109.7207,11z` and an encoded `q`;
  - `redacted` hides the key;
  - the fixture parses to 8 places with coordinates, ratings and allowed photo URLs;
  - a disallowed host gives no photo;
  - a result without coordinates is dropped.
- **WikivoyageSummaryTest:** the fixture gives the title, extract, coordinates and page URL. A disambiguation page or a blank extract gives null.
- **PlaceCategoryTest:**
  - beach → BEACH; farm_restaurant → FOOD; boat_tour_agency → TOUR; landmark → SIGHT;
  - plus every type id recorded in §4.2.
- **PlaceFilterTest** (the fake's six places, from SJD at airports.tsv's 23.15192, −109.72073):
  - All 6, Beaches 2, Food 1, Tours 1;
  - distances in km: 36, 36, 24, 36, 10, 10 (35.77, 35.53, 24.45, 35.83, 10.10 and 10.21 by `Geo.distanceKm`);
  - in mi: 22, 22, 15, 22, 6, 6.
- **FromAirportTest:** SJD → (23.0636, −109.6973) is 10.11 km: "10 km", or "6 mi".
- **DestinationCodecTest:** a round trip, unknown fields ignored, the corrupt signal.
- **DestinationFreshnessTest:** fresh at 29 days, stale at 30 days and 1 ms.
- **SavedTripsCodecTest:** a Part 1 file without `destination` decodes.

### 4.8 Emulator verification (evidence in `docs/evidence/trip-destination/`)
**Fake, no searches:**
1. **Overview.** DBG `destination fake`, `trips`, `trip_select` the SJD (Jan) seed. Expect:
   - `destination_loaded iata=SJD lang=en about=true places=0 source=fake`;
   - About with the sample text;
   - When you land: "1 hour ahead of Tijuana", "Los Cabos 10 km" and "Mexican peso (MXN)".

   Evidence: `01_overview_fake.png`.
2. **Things to do.** DBG `trip_tab things` → `saved_trip_tab tab=things` and `destination_loaded … places=6`. Six cards with photos → `02_things_fake.png`.
3. **A filter.** DBG `places_filter beaches` → `places_filter value=beaches count=2` → `03_beaches.png`.
4. **Miles.** DBG `units mi`: the cards read 22, 22, 15, 22, 6 and 6 mi, and "Los Cabos 6 mi". Then `units km`.
5. **Memory.** TOTAL PSS and the image-pool sum before and after the grid → `05_meminfo.txt`.
   - If the pool grows by more than 16 MiB, decode the photos as RGB_565 or smaller, record it and measure again.

**Live, within the hour of §4.2, so these searches come from SerpApi's cache:**

6. **The flights search.** DBG `fares real` and `destination real`. Set the draft to TIJ → SJD, Dec 9–16, 1 passenger, then `search` → `fares_ready …`. Then `save_fare 1`: the About banner shows the SerpApi city image.
   - Record `fares_ready ms`. A cache hit is fast; note SerpApi's `created_at` as the fares sections did.
   - Evidence: `06_live_overview.png`.
7. **The places search.** DBG `trip_tab things` → `destination_loaded … places=<n> source=network` and `photo_loaded host=… source=network` lines → `07_live_things.png` and `07_run.txt`.
8. **The disk cache.** DBG `kill_now`, relaunch, `trips`, the same trip, `trip_tab things` → `destination_loaded … source=disk`. No new SerpApi request appears.
9. **The key.** No log line, EVT or file holds it, or the full places URL → `99_errors.txt`, along with the usual error checks.

Count the SerpApi searches spent: §4.2's 2, plus any the live steps missed the cache on. Record the count in PROGRESS and ask the human to check the dashboard.

### 4.9 Human device steps
- [ ] The About banner, summary and credit read well; "From the airport" makes sense for the destination.
- [ ] Things to do: the photos look sharp, the grid scrolls without stutter, and the filters respond with hover states.
- [ ] The places feel useful for SJD. If they don't, say whether to change `q`, the zoom or `PLACES_MAX_KM`.
- [ ] Confirm D31's sources for release: the Settings → About text and credits are right.

### 4.10 Out of scope (Part 2)
- the Weather row;
- opening a place (cards aren't clickable);
- "See all";
- hotels;
- Compare;
- the globe's saved-trip pins and arcs;
- prefetching destinations at Save;
- translations of the new strings beyond what the app has now.
