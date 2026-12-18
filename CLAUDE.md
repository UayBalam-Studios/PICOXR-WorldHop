<!-- pico-cli:plugin-context:pico-spatial-agentic-tools:start -->
@./PICO-SPATIAL-AGENTIC-TOOLS.AGENTS.md
<!-- pico-cli:plugin-context:pico-spatial-agentic-tools:end -->

<!-- pico-cli:plugin-context:pico-general-agentic-tools:start -->
@./PICO-GENERAL-AGENTIC-TOOLS.AGENTS.md
<!-- pico-cli:plugin-context:pico-general-agentic-tools:end -->

# GlobeHop

GlobeHop, called World Hop on the device since D40, is a flight-search launcher for PICO OS 6. Since D59 it speaks English and Simplified Chinese. You spin a 3D globe showing every airport with scheduled service, pick From and To on the globe or by typing, and Search shows the fares. The code and these docs keep the name GlobeHop. Since D61 the package is `com.uaybalam.worldhop`: the applicationId, the namespace and every Kotlin package (it was `com.uaybalam.globehop`, which an earlier PICO submission holds).
- Full spec: docs/PRD.md
- Progress: docs/PROGRESS.md
- Evidence: docs/evidence/
- UI references: docs/ui/ (start with docs/ui/README.md). The mockups replace the PRD's concept sketch (docs/PROGRESS.md, D1).

## Stack (recorded in Phase 0, 2026-10-25)
| Item | Version |
| --- | --- |
| PICO CLI | 0.6.1, public npm `@picoxr/pico-cli`, installed globally under /opt/homebrew |
| PICO Spatial SDK | BOM `com.pico.spatial:bom` 6.1.9 (planar template 6.1). This is the version the PRD was researched against |
| PICO development knowledge | 6.1 (agent-vault 6.1.2 in ~/Library/PICO/sdk/6.1/agent-vault), project-local setup, region `us`. Served by the `pico-dev-knowledge` MCP |
| PICO plugins | pico-spatial-agentic-tools 0.6.1 and pico-general-agentic-tools 0.1.1 (local scope) |
| Kotlin / AGP / Gradle wrapper | 2.1.20 / 8.13.2 / 8.13 (from the template) |
| compileSdk / minSdk / targetSdk | 35 / 35 / 35 |
| ABI filters | arm64-v8a |
| JVM target | 11 (`:app` and `:core`) |
| JDK for Gradle | primer-cli's JDK 21.0.12 at `~/.pico/primer-cli/jdk/jdk-21.0.12.1+1/Contents/Home`. This Mac has no system Java and shells don't set JAVA_HOME, so each Gradle command sets it |
| Android SDK | `~/Library/Android/sdk` (platform 35, build-tools 35.0.0 and 37.0.0). `pico-cli project create` wrote it to local.properties |
| Jetpack Compose + PICO Spatial UI | From the spatial BOM: `com.pico.spatial.ui:platform`, `foundation` and `design`, plus `com.pico.spatial.core:core`, `sense` and `tracking` |
| JUnit | 4.13.2 (template); `:core` uses the same |
| kotlinx-serialization (Phase 3) | `kotlinx-serialization-json` 1.8.1 and the plugin `org.jetbrains.kotlin.plugin.serialization` 2.1.20 (= Kotlin), in `:core` only (`implementation`). 1.8.1 is the newest release whose POM needs kotlin-stdlib ≤ 2.1.20; 1.9.0 needs 2.2.0 (Maven Central, 2026-10-25). No PICO artifact depends on it |
| Emulator | AVD `Pico_Emulator_6_1`, bundle 6.1.0 (arm64-v8a, API 36), in ~/.pico/avd. The adb id is `emulator-5554` |
| Spatial Editor | 6.1.7 on the Mac; 6.1.9 (the SDK's version) on the Windows PC, which packed D52's bundle (`%LOCALAPPDATA%\PICO\sdk\6.1\editor\SpatialEditor`, `pico-cli editor doctor`) |
| Headset | PICO Space Pro, PICO OS 6. OS build and refresh rate: <recorded by the human> |
| Python | 3.14.6 (Homebrew, PEP 668-managed) as `python3` |
| Pillow (Phase 5) | 13.0.0, in the git-ignored project venv `tools/.venv` over Homebrew's Python 3.14.6 (the human's decision, 2026-10-25). Only `tools/build_basemap.py` and `tools/app_icon/build_app_icon.py` (D40) need it |
| Dev machine | Apple M5 Pro, 24 GB, macOS 26.5.2 |
| Fares (D27, 2026-10-26) | SerpApi's Google Flights API (`engine=google_flights`), with no SDK: the JDK's `HttpURLConnection` and `:core`'s kotlinx-serialization-json. The free plan has 250 searches a month (50 an hour); a repeat within an hour is free (SerpApi's cache). Since D60 the key is the user's, entered in Settings → Your API keys and kept encrypted on the headset; without one the fares are off. Airline logos (D28) come from `www.gstatic.com` and are cached in `cacheDir/airline_logos` |
| Trip plans (D38, 2026-11-05) | The Claude Messages API (`api.anthropic.com`, `anthropic-version` 2026-10-21, the template's model: `claude-sonnet-5-5`, the human's choice, which is also the default), streamed, with the prompt kept in the app since D60 (`BundledPlanPrompt`; PromptLayer's Prompt Registry until then), and no SDK: the JDK's `HttpURLConnection` and `:core`'s kotlinx-serialization-json. Since D60 the Anthropic key is the user's, entered in Settings; without one, Plan my trip uses Chupi's guide |
| Chupi's chat (D50 C4, 2026-11-23) | The Claude Messages API with the system prompt from PromptLayer's `globehop-companion` (label `prod`), streamed, Sonnet 5.5 by default (Haiku 5.5 allowed; thinking off), and no SDK: D38's `ClaudePlanner` and `PlannerHttp` and `:core`'s kotlinx-serialization-json. The keys Plan my trip uses; `.env`'s optional `PROMPTLAYER_COMPANION_NAME` and `PROMPTLAYER_COMPANION_LABEL` name another template. Without both keys the box says it can't chat. **Since D54 the gate makes this request** with its own keys (`server/chupi-gate/src/chat.js`, checked against `contract/claude_body.json`), and the app makes none for Chupi. **Since D56 the chat is off** (`ChupiChatConfig.CHAT_ON`): Chupi's box holds the offline trip finder, and nothing of the chat runs |
| Chupi's daily limit and answers (D53, 2026-11-26; D54, 2026-11-27) | World Hop's gate, `server/chupi-gate/`: a Cloudflare Worker (JavaScript, no dependencies) with one SQLite-backed Durable Object class, tested with Node 20+'s built-in runner (`npm test`; Node 24.21 on the Windows PC). It counts the questions and, since D54, asks Claude with its own `ANTHROPIC_API_KEY` and `PROMPTLAYER_API_KEY` (Worker secrets). It's deployed by the human with `npx wrangler deploy` and their Cloudflare account; Wrangler isn't a repo dependency. The app reaches it at `.env`'s `CHUPI_GATE_URL` (https only; empty means Chupi can't chat) with the JDK's `HttpURLConnection`, D38's `PlannerHttp` and `ClaudeStream`, and `:core`'s kotlinx-serialization-json. No new app dependency or permission |
| Marker fade (D42, 2026-11-17) | The Shader Graph material MarkerFade in the prebuilt `app/src/main/assets/globe_materials.bundle` (`globe_markers.bundle` until D45; 168 KB with GlobeSurface and its oceans, D47; 171 KB with D52's polar mip bias), authored with Spatial Editor 6.1.7's MCP material tools and packed by `pico-cli editor pack` from `tools/globe_materials/`. No Gradle plugin and no new dependency; the app's build doesn't need Spatial Editor |
| Relief (D45, 2026-11-19) | NASA's plain Blue Marble (`world.200412`, no painted relief) and the GEBCO elevation (0–6400 m) and depth (0–8000 m) images NASA made for it, turned by `tools/build_basemap.py` into 8-bit square-root terrain codes (`basemap/terrain/t0.png`, 0.8 MB, since D48 dropped its t1 tiles). The Shader Graph material GlobeSurface in the same bundle. Since D46 the whole globe is a 1° terrain mesh (`:core`'s TerrainGlobeBuilder, 82,530 triangles). No new dependency: `:core` decodes the PNGs itself (`terrain/GrayPng`, java.util.zip) |
| Living oceans (D47, 2026-11-20) | GlobeSurface's water branch in the same bundle: the Water Lab's "Today", eight wind-driven wave trains that shade the water and break up a soft glint, switched by `ocean_mode`; `tools/globe_materials/ocean_branch.py` writes it. The motion comes from `:core`'s OceanClock, not the graph's Time node. No new dependency, data or image |
| Sharp globe (D48, 2026-11-20) | The whole globe at one detail: `assets/basemap/sharp/earth.ktx` (16384 × 8192, sRGB ASTC 6×6 in Display P3, 79.6 MB) and `relief.ktx` (8192 × 4096, ASTC 4×4, 44.7 MB), full mip chains, compressed at build time by Xcode's TextureConverter 4.0 (`/Applications/Xcode.app/Contents/Developer/usr/bin/TextureConverter`, ARM ASTC; the human's choice, 2026-11-20) through `tools/build_basemap.py --sharp-ktx`. Loaded with the SDK's `TextureResource.load(FROM_ASSETS)`. In git since 2026-11-23 (the human's choice, ahead of the headset check: the Windows PC's headset builds lacked them and drew t0); `binary` in .gitattributes. No app dependency |
| Chupi's assets (D50 C2, 2026-11-21) | Blender 5.2 (headless; on the Windows PC at `C:\Program Files\Blender Foundation\Blender 5.2`) builds `models/chupi.glb` with `tools/companion_model/build_chupi.py`, and Chupi's perch `models/PH_chupi_perch.glb` with `build_perch.py` (C3; since 2026-11-23 its look is baked from procedural materials into a 1024 px color map and normal map with Blender's Cycles); the app's build doesn't need it. The sounds come from `tools/companion_audio/build_chirps.py`, standard library only. No new dependency |
| Destination details (D31, 2026-10-28) | Wikivoyage's REST page summary (free, no key, CC BY-SA 4.0) and SerpApi's Google Maps engine (`engine=google_maps`, `type=search`) with the user's SerpApi key (D60), with no SDK: the JDK's `HttpURLConnection` and `:core`'s kotlinx-serialization-json. Destinations are kept in `filesDir/destinations` for 30 days, and their photos, from `DestinationConfig.PHOTO_HOSTS`, in `cacheDir/place_photos` |
| Offline mode (D57, 2026-11-29) | Settings' Live services switch, off on a fresh install: while it's off the app makes no network request (`platform/NetworkGate`). Chupi's ideas for offline Plan my trip are `app/src/main/assets/finder/ideas.json` (version 2 since D58: 869 sights and 1,007 meal picks in 454 areas for the guide's 60 places, drafted by Claude for the human's review; `tools/finder_ideas/build_ideas.py`) and `:core`'s GuidePlanner. No new dependency or permission |
| Simplified Chinese (D59, 2026-11-29) | `res/values-b+zh+Hans` and `res/xml/locales_config.xml` (en, zh-Hans), the per-app language through `LocaleManager`. Chupi's guide, its ideas and the shelf get Chinese overlays beside the English (`*.zh-Hans.json`); 3,109 airports get Chinese names in `assets/data/airports.zh-Hans.tsv`, built offline by `tools/build_airports.py --zh-names` from a committed snapshot of Wikidata (CC0) and Chinese Wikipedia (`tools/l10n/data/wikidata_airports_zh.jsonl`). `tools/l10n/build_l10n.py` (standard library) checks and merges the translations. Han draws in the system's PICO Sans SC; no font is bundled. No new dependency or permission |
| Your API keys (D60, 2026-11-30) | The Android Keystore (AES-256-GCM through `javax.crypto`; no new dependency or permission) encrypts the user's SerpApi and Anthropic keys into the private prefs file `globehop_keys`, which the backup rules leave out. Each key gets a free check: SerpApi's `account.json` and Anthropic's `GET /v1/models`. Plan my trip's prompt is `:core`'s `BundledPlanPrompt`; the app asks PromptLayer for nothing |

**Window size unit: dp.** The generated manifest sets `pico.spatial.windowcontainer.defaultsize.unit` to `dp`; the only other value is `meters`.

**Volume size declaration.** From knowledge base 6.1 (`spatial-sdk_spatial-container_manage-windowcontainers_declare-a-windowcontainer.md` and the `com.pico.spatial.ui.foundation.dsl` API reference):
- In code there are two constructors:
  - `WindowContainerSize(width: Float, height: Float, depth: Float, unit: LengthUnit?)` with `com.pico.spatial.ui.platform.LengthUnit.Meters`.
  - `WindowContainerSize(width: Dp, height: Dp, depth: Dp)`.
- In the manifest, `pico.spatial.windowcontainer.defaultsize` is `"<width>x<height>x<depth>"`, with the unit from `pico.spatial.windowcontainer.defaultsize.unit`.
- Depth applies only to Volumetric containers. Planar depth is fixed at 640 dp; the Volumetric default is 1280x1280x1280 dp.
- Since D41 the globe is the launch window, sized by the manifest's `1.42x1.42x1.42` in `meters`. Until then GlobeVolume used `WindowContainerSize(0.70f, 0.70f, 0.70f, unit = LengthUnit.Meters)`.

**Emulator capabilities.** From knowledge base 6.1 (`spatial-toolkit_pico-emulator_understand-the-differences-between-the-pico-emulator-and-the-actual-device.md`, `spatial-toolkit_pico-emulator_hand-tracking.md`) and Phase 0 checks:
- **Volumetric WindowContainers** aren't on the emulator's unsupported list. Phase 1 confirms they open and render.
- **Spatial gestures.**
  - Eye-hand mode works with the mouse, but the hand can't move along z; move the camera instead.
  - Settings → Labs → Hand Tracking uses the Mac's camera and supports every Spatial SDK gesture (tap, drag, scale). Near-field interaction is still preliminary.
- **Not supported:** body and object tracking, SpatialML, 8K/HEVC video, high-definition UI rendering and foveated rendering. The emulator renders at 2K, with a smaller FOV than the headset.
- **Browser.** `cmd package resolve-activity --brief -a android.intent.action.VIEW -d https://example.com` resolves to `com.picoxr.browser/com.google.android.apps.chrome.IntentDispatcher` (PICO Browser), with or without the BROWSABLE category. The system WebView (`com.android.webview`) is installed (2026-10-25).

**PicoTheme type roles (Phase 1).** Every role is set in Inter (D3) and keeps PICO's size and weight.

| PRD role | PicoTheme role | Used for |
| --- | --- | --- |
| headline | `headlineLarge` | Settings title |
| title | `titleSmall` (`titleLarge` for dialog titles) | Globe level name in the toolbar; "Which airport?" from Phase 2 |
| body | `bodyLarge` | Status line, Settings text |
| label | `labelLarge` (the ButtonChip default) | Chips, "Pick", button labels |
| caption | `bodySmall` | Field captions from Phase 2 |

In Chinese (D59) the roles keep their sizes and change weight (`Typography.forCjk()`): up to 17 sp each is Medium, larger SemiBold is Bold, none is under 12 sp, and bodyLarge and bodyMedium take their multiline line heights.

**Phase 1 probe answers** (emulator, 2026-10-25; headset answers replace them when the human records them).

| Question | Answer | Evidence |
| --- | --- | --- |
| Container sizes | **Since D41:** the globe, the launch window, 1775 dp = 1.42 m; its Augments draw at the volume's 0.8 mm a dp, so the 656 × 96 dp dock and the 72 × 349 dp column are drawn at `DOCK_SCALE` 1.3 (0.68 × 0.10 m, 0.07 × 0.36 m). Before: SearchWindow 1280×272 dp = 1.02 × 0.22 m. GlobeVolume 875 dp = 0.70 m: `windowConstraints` from `LocalPhysicalLengthConverter.lengthToDp(0.70, Meters)`, so 0.0008 m/dp on the emulator. SettingsWindow 720×760 dp. webprobe 1024×768 dp | `probe_container` in docs/evidence/phase-1/01_launch.txt, 05_webview.txt and 08_settings.txt |
| Placement | **Since D41:** the globe opens 1.75 m straight ahead (its solved pose against `open stage headPose` in the log), results and Trips right of it (`Placement.right(globe)`, turned about 44° and 53° toward you), Settings left (`Placement.left`, −46°); the dock and the column are Augments on a plane in front of the sphere (`:core`'s GlobeLayout). The camera's ±40° sees the globe and its Augments, not the side windows. Before: since D29 (2026-10-27), GlobeVolume opened left of the bar (`Placement.left(search)`), Settings below it (`Placement.bottom`) and the fares window right of it (D28). The system logs each container's solved pose: `pico-cli log -n 0 \| grep onCreateSolveTransform` (`windowPlacement` 1 top, 2 bottom, 3 left, 4 right). On the emulator the bar sits 1.75 m away at dynamic world scale 2.21. The fixed-scale globe lands 2.33 m left of the bar's center, 3.0 m from the user and about 51° off-center, outside the camera's ±40°. Settings sits 1.03 m under the bar's center, 41° down. Before D29 the globe opened 1.56 m under the bar, 2.6 m away. In debug builds DBG `globe_spot`, `settings_spot` and `fares_spot` (`left\|right\|above\|below\|default`) move a container for screenshots; `default` is `Placement.none()`, below the bar | globe-left/02_placement.txt, 01_launch.png, 03_settings_below.png |
| VOLUME_M | 0.70 m: the default, adopted for Phase 2 by the human's decision (2026-10-25) until the headset checks run; the human may still pick 0.50–1.00 there | — |
| TOOLBAR_MODE | AUGMENT since D41: the controls are an Augment column left of the globe and the search dock an Augment under it; the system `Toolbar` is gone. Until then TOOLBAR (system `Toolbar`, as Conjure ran it under a volume), under the volume, out of the emulator's view | docs/evidence/v2-layout/ |
| FLIP_V / WINDING_CCW | **`true`** / `true`. The runtime samples `MeshModel.uv0` with a bottom-left origin, which the knowledge base doesn't document. Phase 2's emulator captures with FLIP_V false showed every basemap label upside down at the opposite latitude ("30S 120W" next to Tijuana), and the label quads drew nothing (they sampled the atlas's empty rows). Phase 2 sets FLIP_V true, as Phase 1's human step prescribes; the headset confirms the labels read correctly. WINDING_CCW: the emulator shows the outer surface | phase-1/01_globe.png, phase-2/09_labels_*.png |
| Globe orientation (D-24) | GlobeMath matches the rendered frame. At focus (32.54, −116.97), the (60°N, 135°E) marker, 108° west of center, shows on the left, and (45°N, 0°), 117° east, on the right. `frame_probe`'s eastward λ0 turn brings the east side toward the front. In-place `setQuaternion` updates render | 02_focus.png, 03_frame.png |
| Transform updates | Every `Entity` is created with a `TransformComponent`. `components.set(TransformComponent(…))` replaces it, but the SDK's Scene Inspector logs each replacement at error level (8 per globe build), so GlobeHop changes it in place through `Entity.transform` | 99_errors.txt |
| TAP_SPACE | `SpatialTapValue.position` is px in the view's local space (knowledge base). GlobeHop converts it with `content.convertPosition(p, ViewCoordinateSpace.Local, content.localSpatialCoordinateSpace)`, giving meters from the volume center. `probe_tap` logs raw and converted values plus the nearest marker's error. Not yet checked: computer use can't target the emulator's bare `qemu-system-aarch64` window. Adopted for Phase 2: `GlobePicker.latLonAt` picks with it, and `globe_pick lat lon` lets the headset check that a pinch lands on the airport under it | — |
| Drag | `dragAmount` is a per-event delta in px, +y down (knowledge base). GlobeHop sums the deltas and converts with `dpToLength`, flipping y. The headset checks that a 10 cm drag logs `dx_m≈0.10` | — |
| Scale | `scaleValue` is a per-event ratio; GlobeHop multiplies the ratios | — |
| Intent flags | None. `ACTION_VIEW` + `CATEGORY_BROWSABLE` from SearchWindow's Activity context; NEW_TASK only from a non-Activity context. The handler is PICO Browser (`com.picoxr.browser`, BrowserActivity in its own window). Google Flights read TIJ→CUN, Dec 10–17, round trip, 1 passenger from the `q=` link | 04_browser.txt |
| WebView | Works in a `webprobe` window: Google Flights loaded in 5.0 s with the same trip filled in | 05_webview.txt |
| Mesh threading | `MeshResource.createWithMeshModel` and `TextureResource.create(Bitmap)` run on `Dispatchers.Default` without error. On the emulator, meshes took 0.10–0.44 s and textures 0.22–1.18 s; meshes took 9.7 s on the first launch after a cold boot. Entities, components and materials stay on Main: 8.5–48.6 ms with the final APK (above the 16 ms frame on a fresh launch; Phase 6 audits it). With everything on Main, the build took 1,986–2,402 ms there | `probe_mesh_thread` in 01_launch.txt, 07_close_reopen.txt and 10_process_death.txt |
| Per-frame path | ECS System, `registerSystem<FrameDriver>()` while GlobeVolume is open. `frame_probe` turned λ0 21.2° in 5.33 s (3.97°/s) | 03_frame.txt, 03_frame.png |
| Date millis | UTC midnight. The knowledge base doesn't say, but the 6.1.9 design library's `CalendarModelImpl` builds the picker's values with `ZoneOffset.UTC` and `atStartOfDay` (`javap`). `DateMillis` (SearchWindow) converts through UTC, so no time zone shifts a day (`DateMillisTest`). The headset's Dates probe confirms it | — |
| SUGGEST_MODE | **Since D41:** an Augment above the dock (`DockPanels`), as tall as its rows, not a SpatialPopup, which is cut to about its window's height (one row in the 96 dp dock). Before: POPUP, the human's Phase 2 decision (2026-10-25). Emulator: the `SpatialPopup` extends below SearchWindow's bottom edge, but it stops at about 280 dp tall (the window is 272 dp): of the probe's 6 rows (≈450 dp), 3.7 show. So the suggestion list scrolls inside the popup. The knowledge base documents only minimum sizes (`defaultMinWidth`/`defaultMinHeight`). The headset may show the whole list | phase-1/06_popup.png |
| GLOBE_HOVER | `false`, adopted for Phase 2 until the human judges `probe_hover on` | — |
| Default container | The globe since D41. The knowledge base documents no way to reopen it, so closing it closes the app's other windows too (the human's choice); relaunching from the library opens it again | v2-layout/03_events.txt |
| Lifecycle | **Since D41:** closing the globe logs `globe_closed`, closes the fares, Trips and Settings windows (`reason=globe`), the shelf and the landmark preview (D43) and the landmarks Stage, and resets the Globe level, so a relaunch in the same process opens at 1.42 m; Show globe is gone. Before: closing the globe logged `lifecycle globe background`, then `globe_closed`, and SearchWindow showed "Show globe". KEYCODE_HOME has no effect on the emulator; KEYCODE_SLEEP backgrounds both containers. After a force-stop the system restores nothing: relaunching shows SearchWindow, which opens the globe once (`reason=launch`) | 07_close_reopen.txt, 07_show_globe.png, 09_lifecycle.txt, 10_process_death.txt |
| Memory baseline (TOTAL PSS) | Emulator: 144,073 KB with SearchWindow only (after `close_globe`); 176,615 KB 10 s after `globe_ready`. The +32.5 MB is almost all ashmem (523 → 33,299 KB): one copy of the two 2048² RGBA hemisphere images (2 × 16 MiB). Graphics reads 0 on the emulator. Headset: <the human's values> | meminfo_search.txt, meminfo_globe.txt |

**SpatialUI notes (Phase 2, 6.1.9).** Each was checked in the knowledge base's component pages and, for signatures, with `javap` of the design jar.
- `SearchField` has no trailing slot. The airport fields keep it, because it centers its text in the 88 dp row, and add the clear icon as an `IconButton` over the field's end. `SearchField` takes a plain String, so a focused field starts a fresh query.
  - `TextField` has leading and trailing content and IME options, but it top-aligns its text when it's taller than its default height. Its undocumented `clearable` flag (seen only through `javap`) isn't used (rule 5).
  - `TextFieldColors` has only text, background, focused, placeholder and error colors, so there's no persistent "selected" outline. The active field is marked by its accent globe icon.
- `DatePicker`/`DateRangePicker` take only initial and displayed-month millis (`rememberDatePickerState`, `rememberDateRangePickerState`); there's no selectable-dates bound. `DatePickerDialog` is in `design.windows`.
- Snacks: PicoTheme provides the host. Use `com.pico.spatial.ui.design.windows.LocalSnackbarHostState` and `show(message = …, duration = SnackbarDuration.custom(ms))`. The doc page's `LocalSnackHostState` is an older name.
- `Menu(onDismissRequest) { MenuItem(title = …, onClick = …) }` anchors to its direct parent `Box`. `AlertDialog` (`design.windows`) has `title`, `content` and `buttons` slots.
- `ListItem` has no click parameter: rows use `Modifier.clickable`. `Text` takes an `AnnotatedString` (DM Mono IATA codes in rows).
- `VerticalPlacement.above(offset)` anchors a `SpatialPopup` above its parent (the candidate list over the toolbar).
- **A SpatialPopup is focusable by default.** `javap` of 6.1.9's `SpatialPopupDefaults` shows `PopupProperties(focusable = true, dismissOnBackPress = true, dismissOnClickOutside = true, clippingEnabled = false)`. So a popup beside a text field takes the key focus as soon as it shows, and the field gets no more keys: on the headset only the first letter typed. The suggestion list passes `properties = PopupProperties(focusable = false, clippingEnabled = false)`.
- ECS: `ModelComponent.mesh` is settable and `Entity.enabled` hides an entity, so meshes swap in place without replacing components.

**EVT additions to §5.7 (Phase 2).** `globe_focus reason=default` (the startup DefaultFocus), `airports_failed reason ms` (F6), and in debug builds `debug_settings link_opener today` at launch.

**SpatialUI notes (Phase 3, 6.1.9).** Checked the same way.
- `Switch(checked, onCheckedChange, modifier, enabled, colors, interactionSource)` exists, so UI-09 needs no ToggleButton. `SwitchDefaults.switchColors(checkedTrackColor = …)` gives the mockups' blue track.
- `Option(selected, onSelectChange, modifier, icon, colors, enabled, gap, shape, contentPadding, interactionSource, content)` is a filled 48 dp chip, and it centers its content in a full-width row. The provider rows are therefore `ListItem`s led by the round `Checkbox` (PICO's single-choice pattern in sample_material_light), with `Modifier.selectable(role = Role.RadioButton)` on the row (PROGRESS D12).
- `SegmentControl` fills the width it's given and its items share it equally, whatever their own `Modifier.width` (seen with Things to do's filter, 2026-11-04: a long label was clipped while a short one had room to spare). In a `ListItem`'s trailing slot that hides the headline, so the control gets an explicit width: segments × item width + `SegmentControlDefaults.ItemSpace` gaps + 2 × `ContainerPadding`.
- `MenuItem(title, modifier, subMenu, onClick, subtitle, leadingIcon, trailingIcon, contentColors, paddings, cornerSize, interactionSource)`: UI-10 uses `subtitle`, and a MenuItem without `onClick` is inert ("No recent searches"). A Menu scrolls past its maximum height.
- `ScrollIndicator(state = scrollState, orientation = Orientation.Vertical)` goes in a `Box` over a `verticalScroll` Column.
- `ListItemDefaults.listItemColors(backgroundColor, leadingColor, …)` colors the armed Clear row; `com.pico.spatial.ui.design.LocalDisableAlpha` dims the disabled one.
- `Button` has no border parameter, and `Modifier.border`/`BorderStroke` are verifier R10 errors, so no outlines.
- The emulator draws a window placed above the bar with a perspective tilt: text near its right edge looks slanted. It isn't the font or the strings.

**SpatialUI notes (search bar pass, 2026-10-26, 6.1.9).**
- **Dialogs are capped** at the main window's height minus 64 dp (knowledge base `spatial-design_foundation_component_presentation_dialog-alert.md`): `DatePickerDialog` gets 208 dp in the 272 dp SearchWindow. A Subwindow is 360 dp wide and as tall as its window. For content taller than its window, use an `Augment` (`com.pico.spatial.ui.foundation.window`): a real system window sized to its content.
  - It takes `anchor` (`NormalizedPoint3D.TopFront` and the other presets, in `foundation.geometry`), `alignment` (`AugmentContentAlignment`), `offset` (`DpOffset3D`, +y down) and `cornerRadius`.
  - It's glass by default (`enableMaterialBackground`), and its content inherits the composition's theme.
- **Corners.** `Button` takes `shape`. With a custom `ButtonDefaults.buttonSize(...)` and no shape it comes out square.
- **Date pickers.**
  - `DatePicker` and `DateRangePicker` take `headerStyle`: `HeaderStyle.Navigation(yearSwitchable = false)` shows month arrows only, and `HeaderStyle.Dropdown` is the other option.
  - They take `colors` from `DatePickerDefaults.datePikerColors(...)` (sic). Its `selectedDateBackgroundColor` gets white numbers, and `rangeBackgroundColor` fills the days between. There's no selected-text color.
  - `DateRangePickerState` is `@Stable`: read `selectedStartDateMillis` and `selectedEndDateMillis` in composition, and set both with `setSelection(start, end)`.

**EVT additions to §5.7 (search bar pass).**
- `dates_panel state=open reason=user|tour` and `state=closed reason=ok|cancel` (step 3 of the first-flight tour opens it, D44).
- Debug builds: DBG `dates_panel open|cancel|ok|pick "YYYY-MM-DD[ YYYY-MM-DD]"`, and `field_focus from|to` (focuses a dock field for key events; Commands, "Real typing"); `show_globe` went with SearchWindow (D41). The Phase 1 probe chips are gone; run the probes with `probe_popup`, `probe_dates`, `probe_browser`, `probe_webview`, `probe_blend` and `probe_hover on|off`.

**Fares (D27, 2026-10-26; the fares window, D28, 2026-10-27).**
- **Flow.** Fares load only when Search flights runs (D28):
  - With fares on, `SearchCoordinator` logs `search_started mode=fares`, and `FareRepository.search(draft)` serves the query from `FareCache` (1 h) or searches through `data/fares/SerpApiFareSource` on `Dispatchers.IO`. The query is `core/fares/FareQuery`: the trip plus the locale's currency, `hl` and `gl`.
  - `ContainerController.openFares` opens the fares window.
  - When the trip changes after a search, the fares go back to Idle (`fares_cleared reason=trip_changed`) and the window closes.
  - Without a key (the user's, in Settings, since D60), Search opens the browser as before (`mode=browser`).
  - `core/fares/SerpApiFlights` builds the URL and parses the response, now with each segment's airports, local departure, carrier and number (`FareSegment`) and the itinerary's `airline_logo`.
- **UI.**
  - **Status line** (the dock's hint pill since D41). Before Search: "Ready. Search shows fares from Google Flights.". Then "Finding fares…", then "From $X, a low price. Choose a flight to open it.". With fares off it names the provider, as before. Search flights shows its open-outside arrow only then.
  - **The fares window** (`ui/windows/fares/FaresWindow`) is a 560×640 dp WindowContainer `fares` at `Placement.right(search)`, right of the globe since D41 (`beside(…)` anchors to it). Its rows are `ListItem`s with `Modifier.clickable`; each shows the logo (40 dp), airlines and stops, times and duration over the flight numbers in DM Mono, and the price. The flight numbers tell apart look-alike itineraries that differ only in a connecting flight. With no fares or a failure, it offers "Open {provider}" (today's browser link).
  - **Settings** moved to `Placement.left(search)` (`WindowSpot`); D29 has since moved it below the bar, with the globe on the left. The old `FaresPanel` Subwindow is gone: a Subwindow is fixed at 360 dp × its window's height.
  - **On the globe,** "from $…" mirrors the route label across the arc (`RouteLabel.price`); stacked above it, it left the PANEL volume. It follows `FareState.Ready`, which now comes only after Search.
  - **Every price carries its currency code** (`core/fares/FareFormat.money`, 2026-10-27): the locale's format, then a no-break space and the ISO code ("$142 USD", "MX$2,345 MXN"), unless the locale already writes the code ("CHF99"). Mexico writes the peso as a bare "$", so the code is what tells it from the dollar.
- **Flight links (D28).** `core/links/GoogleFlightsItinerary` builds `https://www.google.com/travel/flights/search?tfs=…&hl&gl&curr`. `tfs` is Google's undocumented state, a base64url protobuf:
  - fields 1: 28, 2: 2 and 14: 1 are always these values;
  - 3 is a leg: 2 its date, 4 a chosen flight {1 from, 2 date, 3 to, 5 carrier, 6 number}, 13/14 its airports {1: 1, 2: code};
  - 8 is 1 per adult, 9 is 1 for economy, and 19 is the trip type (1 round trip, 2 one way).

  The encoder rebuilt SerpApi's own `google_flights_url` byte for byte.
  - A round trip opens Google Flights' return list for that outbound, and a one-way trip its booking page.
  - Google's `tfu` fare token isn't needed. A fare that sold out shows "Price unavailable".
  - When a segment lacks a part, the row opens the `q=` search instead (`fare_opened link=search`).
- **Logos (D28).** `data/fares/LogoCache`:
  - fetches only URLs under `https://www.gstatic.com/flights/airline_logos/` (`core/fares/LogoUrls`), with no redirects and at most 64 KB;
  - keeps decoded logos in memory (an LruCache of 32) and files in `cacheDir/airline_logos/` (`70px_MU.png`);
  - shares one fetch among the rows with the same logo.
- **EVT:**
  - `search_started mode=fares|browser …`;
  - `fares_requested from to dep ret pax type currency`;
  - `fares_ready ms count lowest level currency cached`;
  - `fares_failed reason detail ms`, where reason is `http_401`, `http_429`, `http`, `timeout`, `offline`, `parse` or `api_error`;
  - `fares_cleared reason=trip_changed|debug`;
  - `fares_window state=open|closed reason=search|trip_changed|user|debug|system`;
  - `fare_opened index link=flight|search ok handler reason`;
  - `logo_loaded code source=network|disk ms bytes` and `logo_failed code reason`;
  - `fares_skipped reason=no_key`.
- **Debug builds:**
  - DBG commands:
    - `fares fake|real|off|refresh` (`debug_fares action`);
    - `fare_open <n>` (a row's click);
    - `fares_close`;
    - `fares_spot left|right|above|below|default`, read at the next open.
  - `FakeFareSource` gives four made-up itineraries with real carrier codes and logo URLs, without spending searches. Two of them look alike but for their connecting flight.
  - `state` adds `fares fare_lowest fares_window`.
- **Live answers** (LAX → KUL, 2026-10-26):
  - A price is Google's total for all passengers. Most itineraries cost exactly twice as much for 2 adults.
  - Some routes come without `price_insights` (`level=-`).
  - Round-trip itineraries carry `departure_token`. `other_flights` came sorted by price, cheapest first.
  - The same query within the hour comes from SerpApi's cache, free; `search_metadata.created_at` shows when the original search ran.
  - A wrong key gets HTTP 401 with an `error`.

**Saved trips (D30, 2026-10-28; spec: docs/prompts/saved_trips_v2.md, Part 1).**
- **Flow.**
  - Each fare row's bookmark runs `SearchCoordinator.saveFare`. `SavedTripsRepository.save` returns Added, Duplicate or Full (`core/saved/SavedTrips.add`).
  - On Added, the trip is selected and tagged New (`TripsSession`), the fares window closes (`reason=save`) and the Trips window opens in its place. There's no message after Save (the human's decision, 2026-10-28).
  - A saved row shows the filled bookmark, which opens its trip (`reason=row`).
  - Duplicate selects the saved trip with "Already in your trips"; Full keeps the fares window and says so.
  - The fares and Trips windows share `beside(…)`'s right spot: `openTrips` closes the fares window (`reason=trips`), and `openFares` closes Trips (`reason=search`). A close already on its way keeps its reason.
  - The search bar's Trips pill toggles the window (`reason=button`).
- **A saved trip** is a snapshot of one fare row: the `FareQuery` it came from, the `FareOption`, its price points (the first is the price at save), the last check and a note.
  - Two rows are the same flight when the trip is equal and the flight numbers match; without numbers, the airlines and local times decide (`SavedTrips.sameFare`).
  - At most 50 trips and 30 points each (`core/config/SavedTripsConfig`).
- **Refresh price** (More menu) calls `FareRepository.lookup(query, force)`. It uses the shared cache, unless forced, then the source on IO, and never changes the fares state or the `fares_*` EVTs. The flight is found with `sameFare`. It's disabled when the fares are off or the dates have passed.
- **Book** opens `GoogleFlightsItinerary` (a round trip's return list), else the `q=` search, through `opener()`; `failedUrl` drives the bar's dialog.
- **Delete** takes two taps within CONFIRM_ARM_MS. Afterwards the trip at the same index shows, else the one before it. "Trip deleted" offers Undo for UNDO_MS, and only the last delete can be undone.
- **Notes** save NOTE_SAVE_DELAY_MS after the last keystroke, and at once when another trip is selected or the window goes.
- **Data.** `filesDir/saved_trips.json` (never `trips.json`) goes through `:core`'s `SavedTripsCodec` over `StoreJson` and `data/store/FileSavedTripsStore` over `JsonFile` (DATA-06's rules).
- **`:core` additions.** `saved/`: SavedTrip, SavedTrips, PriceLine, ArrivalFacts (`ArrivalClock`, `CountryCurrency`, `TripNights`) and SavedTripsCodec. This is an addition to §5.3's packages.
  - `ArrivalClock` takes the time difference from SerpApi's local times: the gap between them less the time in the air, with no time-zone data.
- **UI.**
  - `ui/windows/trips/TripsWindow`, `TripsViewModel`: a 1440×860 dp Planar WindowContainer `trips`, with a 380 dp sidebar of `ListItem` cards and a `VerticalDivider`.
  - The detail pane has the header (Book, More), the Flights card, Notes (a multi-line `TextField`) and When you land.
  - Cards use the Settings groups' `fillTertiary`; the selected card uses `GlobeHopColors.selectedFill` (Eye Indigo at 55%, D33).
  - **Placement on the emulator.** Right of the bar, the Trips window centers 2.08 m away and 70° off the user's view of the bar. At the bar's dynamic scale it's about 2.5 × 1.5 m, so the camera can't show it. Captures use DBG `trips_spot below`, which shows most of it (docs/evidence/saved-trips/12_placement.txt).
- **SpatialUI notes (6.1.9, knowledge base and `javap`).**
  - `SnackbarHostState.show(message, description, leadingIcon, action, duration, …)` returns `SnackbarResult.ActionPerformed`, `Dismissed` or `Failure`; Undo uses its `action`.
  - **Snack colors (D33).** Both `show` overloads end with `enableBackgroundMaterial: Boolean = true` and `backgroundColor: Color? = null`. The composable overload takes `message`, `description` and `leadingIcon` as composables, and `trailingActions: @Composable SnackbarAction.() -> Unit`, whose buttons call `performAction()` or `dismiss()`. With `enableBackgroundMaterial = false` and a `backgroundColor`, the snack is opaque.
  - `TextField` takes `singleLine`, `minLines` and `maxLines`.
  - `ListItem`'s padding parameter is `padding` (singular), beside `shape` and `colors`.
  - `HorizontalDivider`/`VerticalDivider(modifier, color, thickness)` exist.
  - A `MenuItem`'s `onClick` doesn't close its `Menu`, so the armed Delete stays open.
  - `ButtonChip` takes `leadingIcon` and a nullable `trailingIcon`.
  - Read resources with `LocalResources.current`; lint flags `LocalContext.current.resources` (`LocalContextResourcesRead`).
  - **Color APIs (D33, `javap` and the knowledge base).**
    - `Checkbox(checked, onCheckedChange, modifier, enabled, size, colors, interactionSource)` takes `CheckBoxDefaults.checkboxColors(backgroundColor, contentColor, borderColor)`. GlobeHop passes them only to the checked box, so the others keep the native ring.
    - `DatePickerDefaults.datePikerColors` has seven colors: `primaryContentColor`, `weekTextColor`, `inactiveDateColor`, `selectedDateBackgroundColor`, `todayBackgroundColor`, `todayTextColor` and `rangeBackgroundColor`. None sets the chosen days' numbers. On the emulator's light glass they're near-black on the chosen and range fills.
    - `Badge`, `NumberBadge` and `BadgeDefaults.badgeColors(backgroundColor, contentColor)` exist. GlobeHop's two badges are still its own `Box` and `Text`.
    - **On the emulator's light glass** (before D34) the native labels stay dark on `selectedFill`. The selected trip card measured `#657096` behind near-black text, about 4.3:1 (docs/evidence/brand-colors/06_trips_saved.png).
  - **Theming facts behind D34 (`javap`, the knowledge base and an emulator test).**
    - **One palette.** `systemColorScheme(context)` ignores the context. It returns `vibrantColorScheme()` when `isSupportVibrant()`, else `defaultColorScheme()`, and its `ColorTokens` have only `Default` (no dark variant, no `values-night`). Its labels are `Color.Vibrant` levels tuned to the system glass.
    - **Vibrant labels stay dark** on an app-painted dark background: a test Settings window on `#1A1C21` at 78% had near-black text. Under `vibrantEffect(Vibrant.Darkest).background(Color.Vibrant)`, the whole fares window, its content included, rendered black.
    - **`ColorScheme`** has 16 roles: fillPrimary/Secondary/Tertiary/Light, labelPrimaryLight, labelPrimary/Secondary/Tertiary/Quaternary, lightenHover/Pressed, error, alert, passable, interaction and dividerLine. It has a `copy(…)` of all 16. 6.1.9 has no accent role.
    - **`Material`** has `None`, `Regular`, `Thick`, `Thickest` and `Thin`: glass styles, none of them dark.
    - **Glass switches.** `WindowContainer`, the launcher's manifest, `Augment(…, cornerRadius, enableMaterialBackground, focusable, windowSizeBehaviors, content)` and `Toolbar(followViewpoints, focusable, contentConfiguration, supportingConfiguration, supportingContent, content)` can turn the glass off. For the Toolbar, `ToolbarDefaults.contentConfiguration(enableMaterial, backgroundColor, cornerSize, contentPadding, itemGap, minWidth)` takes the glass off and paints the color in its own pill, with no rim. `SpatialPopup(onDismissRequest, modifier, popupPositionProvider, cornerRadius, defaultMinWidth, defaultMinHeight, disableMaterialBackground, properties, content)` has one too (knowledge base `spatial-ui_spatial-window-related_spatialpopup.md`): `disableMaterialBackground = true` drops its glass and the modifier draws the background. GlobeHop doesn't use it yet. `Menu(onDismissRequest, modifier, positionProvider, scrollState, properties, padding, cornerRadius, hasScrollIndicator, content)` and `AlertDialog` have no switch.
    - **`PicoTheme`** only provides CompositionLocals (no layout node), so wrapping a Menu in `OnSystemGlass` keeps its anchor Box.
    - **`com.pico.spatial.ui.design.LocalContentColor`** defaults to black, and PicoTheme doesn't set it. A `Text` outside a component's slot uses it.
- **EVT:**
  - `saved_trips_loaded count ms`;
  - `saved_trip_added id from to dep ret pax price currency flights`, `saved_trip_duplicate id` and `saved_trip_refused reason=max`;
  - `trips_window state=open|closed reason=save|saved|row|button|search|debug|user|system`, and `fares_window … reason=save|saved|row|trips`;
  - `saved_trip_selected id index source=save|saved|tap|debug|delete|restore|default`, with a 1-based index;
  - `saved_trip_note id chars`, `saved_trip_deleted id index` and `saved_trip_restored id index`;
  - `saved_trip_checked id ms listed price cheapest cached` and `saved_trip_check_failed id reason`;
  - `saved_trip_booked id link ok handler reason`;
  - `store_corrupt` and `store_write_failed` with `file=saved_trips.json`.
- **Debug builds:**
  - DBG commands:
    - `save_fare <n>` (FaresViewModel) and `trips` (SearchViewModel);
    - while the Trips window is open (TripsViewModel): `trip_select <n>`, `trip_note "<text>"`, `trip_refresh [force]`, `trip_delete <n>` (no arm), `trip_undo` and `trip_book`;
    - DebugHooksImpl: `trips_close`, `trips_spot left|right|above|below|default`, `trips_seed` (`debug/TripSeeds`' three trips), `trips_clear` (`saved_trips_cleared`) and `fake_fare_shift <n>` (`debug_fares action=shift value`).
  - `state` adds `saved_trips trips_window trip_selected trip_new`.

**Destination details (D31, 2026-10-28; spec: docs/prompts/saved_trips_v2.md, Part 2; sources approved by the human on 2026-10-28).**
- **Sources.**
  - **The city photo** is the fares search's `airports[0].arrival[0]`: `FareResult.destination` (city, country, country code, image), saved with the trip (`SavedTrip.destination`). It costs no extra search. Fake fares have none.
  - **About** comes from Wikivoyage's REST page summary, `https://<lang>.wikivoyage.org/api/rest_v1/page/summary/<title>` (`data/destination/WikivoyageSource`). It's free, needs no key, and is sent with `User-Agent: GlobeHop/<versionName> (+https://github.com/UayBalam-Studios)`.
    - Titles are tried in order: the fares' city, then the To airport's `displayCity`. Only a `standard` page with an extract counts; a 404 tries the next title.
    - The language is the device's when it's in `WIKIVOYAGE_LANGUAGES`, else `en`.
    - Redirects are followed only within the same host, at most 3.
  - **Things to do** comes from SerpApi's Google Maps engine with the fares' key, the user's since D60 (`data/destination/SerpApiPlacesSource`): `engine=google_maps`, `type=search`, `q=<places_query>`, `ll=@<lat>,<lon>,11z` at the To airport (4 decimals, `Locale.ROOT`) and `hl`.
    - Results without coordinates or beyond 60 km are dropped; 12 are kept, in the API's order.
    - "No results" is an empty answer, not a failure.
  - Both sit behind `DestinationSource` (`NetworkDestinationSource`), so debug builds swap in a fake.
- **Caching** (`domain/DestinationRepository`).
  - A destination is keyed by the To IATA and the language, and kept in `filesDir/destinations/<IATA>_<lang>.json` (`core/destination/DestinationCodec`, `data/store/FileDestinationStore` over `JsonFile`). Each part is fresh for 30 days.
  - About loads when a trip shows; the places only on Things to do, and never without the fares' key.
  - One load per key runs at a time. A failed part isn't stored, and isn't asked again until the Trips window opens again.
  - The fake's answers stay in memory and never mix with stored ones.
- **Photos** (`data/destination/PhotoCache`, like LogoCache, behind `PhotoLoader`).
  - Only https URLs on `PHOTO_HOSTS`, with no redirects and at most 512 KB. The live photos are 1000×1000 JPEGs of 125 KB to 2.3 MB; the prompt's 256 KB fit 8 of SJD's 12. A photo that's too big, answers an HTTP error or isn't an image isn't asked for again while the app runs.
  - Decoded off Main with a power-of-two `inSampleSize` until the long side is ≤ 480 px, so a 1000 px photo comes out at 250 px. Decoded photos stay on the native heap, outside the SDK's image pool (docs/evidence/trip-destination/05_meminfo.txt).
  - An LruCache of 24, and files in `cacheDir/place_photos/<sha1 of url>`.
  - **A photo's state is keyed by its url** (`remember(url)` and `LaunchedEffect(url)` in TripsWindow's `Photo`). `produceState(initial, url)` keeps one state across url changes, and it loaded only while that state was empty, so a grid cell that got another place (a filter, another trip) kept the last photo (fixed 2026-11-04).
  - The live hosts (2026-10-28): `serpapi.com` (`serpapi_thumbnail`), `lh3.googleusercontent.com` (`thumbnail`) and `encrypted-tbn0` to `encrypted-tbn3.gstatic.com` (the city image).
- **UI.**
  - **The tab row** (`TripsSession.tab`, kept while the app runs): Overview | Things to do, a 2 × 156 dp SegmentControl. On Things to do, the filter sits at its end: All, then the categories the trip's places are in, most places first (ties in the catalog's order), as many as fit beside the tabs (`ui/windows/trips/PlaceFilters`). Every segment is as wide as the widest shown label in the SegmentControl's text style plus `PLACE_FILTER_PADDING_H` a side, because SegmentControl shares its width equally among its items; the ones left out have the fewest places, and with no category there's no filter. The filter starts at All each time the window opens, and a chosen category the trip doesn't offer shows as All.
  - **Overview's right column** (it scrolls if it overflows): the About card above When you land.
    - About has the 132 dp banner, the name (the fares' city, else the article's title), the country, the summary and "From Wikivoyage · CC BY-SA 4.0". The summary sits in a box about six lines tall (`ABOUT_SUMMARY_MAX_HEIGHT`) that scrolls, with a ScrollIndicator; while there's more above or below, that edge fades out (`ui/theme/fadingEdges`, an alpha mask). A progress indicator shows while it loads; with neither a summary nor a photo there's no card.
    - When you land adds "From the airport": the article's title and its distance from the To airport, in the Settings units. It's hidden under 1 km or without coordinates.
  - **Things to do:** a 3-column `LazyVerticalGrid` of place cards, over the credit line. Each card has a 156 dp photo, the name, "{type} · {distance}" and "★ {rating} ({reviews})", each one line, so a row's cards line up. Its states are loading, failed, no key and none found. A card opens the place on Google Maps in the browser (D36, the human's request 2026-11-04): `core/links/GoogleMapsPlace` builds the Maps URLs search link, `https://www.google.com/maps/search/?api=1&query=<name>&query_place_id=<place id>` (every live place has Google's `place_id`), else `query=<lat>,<lon>`, else the name; `SearchCoordinator.openPlace` opens it through `opener()`, and a failure shows the bar's Copy link dialog, as for Book. The card has PICO's hover highlight (`spatialHoverEffect()`, it's the app's own composable) and the link-out arrow at the end of its name.
  - **Categories** (the human's set, 2026-11-04): Food, Museums, Landmarks, Parks, Beaches, Tours, Shopping, Nightlife, Entertainment, Hotels and Transit, in that catalog order. `PlaceCategory.of(typeIds)` gives every category one of a place's ids matches, by DestinationConfig's `CategoryRule`s: ids match as substrings, tokens as a whole `_`-separated word, and excludes veto an id ("amusement_park" isn't a park). A place can be in several (Baja Brewing is Food and Nightlife), but Food, Shopping and Nightlife are amenities: they count only for a place in no other category, so a museum with a cafe and a gift shop is a Museum (Edinburgh's Dynamic Earth). Landmarks exclude museums ("archaeological_museum"). A place that's only a `tourist_attraction` is in none, so it shows under All only. Tours match agencies and operators only. Only 1 live result in 20 had `type_ids`, so ids also come from `types` ("Boat tour agency" → `boat_tour_agency`). The stored places keep their ids, so cached destinations get the categories without loading again.
  - **Settings → About** adds `credit_guides` and `credit_places`, and `about_privacy` names the new requests (PRIV-10).
- **`:core` additions.** `destination/`: Place (PlaceCategory, CategoryRule, RankedCategory, PlaceFilter); in `links/`, GoogleMapsPlace (MapsLink, D36), PhotoUrls, SerpApiPlaces, WikivoyageSummary, Destination (DestinationFreshness, FromAirport), DestinationCodec and JsonFields; and `config/DestinationConfig`. This is an addition to §5.3's packages.
- **EVT:**
  - `destination_requested iata lang parts`;
  - `destination_loaded iata lang about places source=disk|network|fake ms`, when a load read the file or got an answer;
  - `destination_failed iata part=about|places reason`, where reason is `http_401`, `http_429`, `http`, `timeout`, `offline`, `parse`, `api_error` or `redirect`;
  - `photo_loaded host source=network|disk ms bytes` and `photo_failed host reason`;
  - `saved_trip_tab tab=overview|things` (on every choice), `places_filter value count`, and `places_categories iata ranked shown` (the trip's categories with their counts, `tours:3,landmarks:2`, and the ones the filter shows; once per change);
  - `place_opened iata index link=place|location|name ok handler reason` (D36), `index` 1-based in the trip's places; the URL isn't logged;
  - `store_corrupt` and `store_write_failed` with `file=destinations/<IATA>_<lang>.json`.
- **Debug builds:**
  - DBG `destination fake|real|off|refresh` (`debug_destination action`, not persisted):
    - `fake` is `debug/FakeDestinationSource`, SJD only: a sample About for "Los Cabos" and six places. Its photos come through `debug/AssetPhotoLoader` from `asset://fake_destination/PH_place_*.jpg` (board 4's images); other URLs go to PhotoCache.
    - `refresh` drops the memory and the files.
  - DBG `trip_tab overview|things` and `places_filter all|food|museums|landmarks|parks|beaches|tours|shopping|nightlife|entertainment|hotels|transit` (TripsViewModel). A category the trip doesn't offer logs its count, and the grid stays on All.
  - DBG `place_open <n>` (TripsViewModel, D36): the trip's nth place, in the API's order as All shows them. With DBG `link_opener fake`, `link_captured url` shows the exact link.
  - `state` adds `trip_tab destination`.

**Trip landmarks (D37, 2026-11-05; the human's request: "props whenever we open a saved trip … in the room in full space XR").**
- **The human's choices:** they appear automatically, with Settings → Trips → "Landmarks in your room" to turn them off; the editor saves into the repo only (a rebuild shows its changes); miniatures, about 2 m tall by default. The PRD's D-07 ("No Stage or Full Space") no longer holds for this.
- **The manifest** is `app/src/main/assets/landmarks/landmarks.json`, with the models in `landmarks/models/` (the human's Blender exports: SpaceNeedle.glb for SEA, TijuanaArch.glb for TIJ; no PH_ prefix). `{"version":1,"destinations":{"SEA":[{"id","name","model","heightM","scale","position":[x,y,z],"yawDeg"}]}}`:
  - `scale` is what the app applies: `heightM` / the model's own height, which the editor computes from its bounds;
  - `position` is the base's spot in meters in the Stage's floor frame (the origin on the floor under the headset when the Stage opened, +y up, −z ahead, +x right), and `yawDeg` turns it about +y.
  - **The rules** (`:core`'s `LandmarkCodec`, mirrored in `tools/landmark_editor`, so a change goes in both): IATA keys; at most `LandmarkConfig.MAX_PER_DESTINATION` (6) landmarks with unique slug ids and a non-blank name; `model` matches `models/<name>.glb`; every number finite, `scale` above 0, `heightM` in [0.05, 500] and each coordinate within ±300 m.
- **SDK facts (6.1 knowledge base, `javap` of 6.1.9):**
  - `SpatialAppScope.Stage(id, immersion, brightness, upperLimbRenderMode, activityClass) { content }` declares a non-default Stage (only the id and the content are needed). `Context.openStage(id, style, bundle, upperLimbRenderMode)` is a suspend function returning `OpenStageResult.Allowed`, `NotAllowed` (an object) or `Error(code, reason)`; the top-level suspend `closeStage()` closes the one open Stage.
  - **Styles:** `Mixed` keeps passthrough on and lights virtual entities from the real room, so it needs no skybox or IBL; `Full` (and `Progressive` at 100) goes black without a virtual environment.
  - **Full Space:** while a Stage is open the app is in Full Space and other apps go to the background; its own WindowContainers stay, and their content always draws in front of the Stage.
  - A `SpatialView` in a Stage adds entities in the Stage's floor frame. glTF's `KHR_materials_specular` (the Space Needle's glass) isn't in the SDK's supported list, so it's ignored.
- **Flow.**
  - `data/landmarks/AssetLandmarkRepository` reads the manifest once on IO (`landmarks_loaded destinations landmarks ms` or `landmarks_failed reason`; then the feature stays off).
  - `domain/LandmarkDirector` decides with `:core`'s `LandmarkPlan`: while the Trips window is open, the switch is on, and the selected trip's destination (`query.link.to`) has landmarks, `shown` holds them and `ContainerController.openLandmarks()` opens the `landmarks` Stage in the Mixed style. When they stop showing, the Stage closes after `CLOSE_DELAY_MS` (1.5 s), so clicking through trips doesn't flicker in and out of Full Space. A Stage the system refused or closed itself isn't asked for again until other landmarks show.
  - `ui/stage/LandmarksStage` (the Stage's content) holds `ecs/LandmarkProps`: one root in a `SpatialView`, each landmark's model loaded by `ecs/LandmarkLoader` (as `PlaneLoader`: `Entity.load` on IO, else `loadSuspend`), placed in place through `Entity.transform` and kept, disabled, while another trip's landmarks show. Its `ContainerLifecycle` reports the Stage going (`onLandmarksGone`).
- **`:core` additions.** `landmarks/`: Landmark, LandmarkCatalog, LandmarkCodec (LandmarkManifest), LandmarkPlan (ShownLandmarks, LandmarksHidden, LandmarkDecision); and `config/LandmarkConfig`. `AppSettings.landmarks` (prefs `landmarks`, default true).
- **EVT:**
  - `landmarks_loaded destinations landmarks ms` and `landmarks_failed reason errors`;
  - `landmarks_shown iata count source=trip|debug` and `landmarks_hidden reason=no_catalog|switch|window|no_trip|no_landmarks`;
  - `landmarks_stage state=open result=allowed|not_allowed|error code reason` and `state=closed reason=switch|window|no_trip|no_landmarks|system`;
  - `landmark_loaded iata id ms thread=io|main` and `landmark_load_failed iata id reason`;
  - `settings_changed key=landmarks value`.
- **Debug builds:** DBG `landmarks on|off` (the switch) and `landmarks_show <IATA>|auto` (`debug_landmarks destination`): a destination that stands in for the trip's, so the emulator can show SEA, which no saved trip goes to; the Trips window and the switch still decide. `state` adds `landmarks landmarks_stage landmarks_shown`.
- **The editor** (`tools/landmark_editor/`, with a README; Commands, Tools): a local page at http://127.0.0.1:8770 that edits the manifest and the models, on the standard library only.
  - **Its preview** is the Stage's floor frame (three.js's own frame, so positions and yaws carry over), with you at the origin and a box where the windows open. three.js r160 comes from cdn.jsdelivr.net.
  - **Saving.** It writes the manifest atomically in the repo's format (2-space JSON, each position on one line), and keeps the files' modes.
  - **Models.** Uploads are checked GLBs of at most 20 MB. A model is deleted only when no landmark uses it.
  - **Safety.** It answers only requests addressed to 127.0.0.1 or localhost.
  - **Model warnings:** glTF extensions the SDK doesn't support, over 100,000 triangles, cameras or lights, a base off the origin, an origin off the middle, no height.
  - **From the command line** (Commands, Tools):
    - `add` is the editor's Add landmark: the model is copied in or reused, the landmark is named from the file, 2 m tall, at the first free spot and unturned, and every rule is checked before anything is written.
    - `find` lists GlobeHop's airports.
    - A new landmark's defaults (`DEFAULT_HEIGHT_M`, `SLOTS`, `SLOT_GAP_M`) live in `landmark_editor.py`, and the page reads them from `/api/info`.
- **The Cowork skill** `globehop-add-landmark` (`tools/landmark_editor/skill/`; `.claude/skills/` is git-ignored here) runs `add` for a GLB the user gives Claude in Cowork or Claude Code.
  - **What it does:** it finds the repo, picks the airport (checking it with `find`), runs `add` and the self-test, and reports the warnings and the next steps.
  - **Airports:** a city with several big airports gets the landmark only on the airports that have it, so the skill asks which ones (`--iata CDG,ORY`).
  - **Installing:** it's installed by uploading its `.skill` package to the Claude account. The Desktop app's local skill folder is a cache of the account, so copying into it doesn't last.

**Plan my trip (D38, 2026-11-05; board 4b, docs/ui/15_trips_plan.png; the prompt's contract: docs/prompts/plan_my_trip_prompt.md).**
- **Since D60:** the prompt is `BundledPlanPrompt`, kept in the app, and the Anthropic key is the user's (Settings → Your API keys). The PromptLayer fetch and the `.env` keys below are the record.
- **The human's choices (2026-11-05):**
  - raw HTTPS to Claude, like SerpApi and Wikivoyage;
  - plan and show first; moving stops and Add a stop came in step 2 (D39, below);
  - PromptLayer holds the prompt only: no request logging, and no trip data sent to it;
  - the model settings come from the template, else the defaults: `claude-sonnet-5-5` (the human's choice for the template, 2026-11-06; it was `claude-opus-5-5`) at medium effort.
- **Keys.** `.env` adds `ANTHROPIC_API_KEY`, `PROMPTLAYER_API_KEY`, `PROMPTLAYER_PROMPT_NAME` and `PROMPTLAYER_PROMPT_LABEL`; an empty name or label means `globehop-itinerary` and `prod`.
  - app/build.gradle.kts's `envValue(name)` reads each: the first `NAME=` line, trimmed and unquoted, else the environment; an empty value counts as none.
  - The planner exists only with both keys (`AppContainer.networkPlanner()`); without them the tab says it's off.
- **Flow** (`domain/ItineraryRepository`, on the app scope):
  1. **Places.** `DestinationRepository.load(trip, airport, withPlaces = true)` now returns its Job, and the plan waits for it at most `PLACES_WAIT_MS` (45 s). Cached places cost nothing; otherwise this is Things to do's one SerpApi search. Without the fares' key or the To airport, there are none.
  2. **The template** (`data/itinerary/PromptLayerSource`): `POST https://api.promptlayer.com/prompt-templates/<name>` with `{"label","provider":"anthropic"}`, kept `TEMPLATE_TTL_MS` (10 min). A template that broke a rule is fetched again next time.
  3. **Filling it in.** `:core`'s `PromptLayerTemplates.prepare` fills the ten variables on the device and checks the rules (the contract's table). A model outside `ALLOWED_MODELS` gets `DEFAULT_MODEL`, `claude-sonnet-5-5` (`plan_model_substituted`): PromptLayer serves `claude-sonnet-4-6` though the human set Sonnet 5.5.
  4. **Claude** (`ClaudePlanner` over `PlannerHttp`): one streamed `POST https://api.anthropic.com/v1/messages`.
     - Headers: `anthropic-version: 2026-10-21`, `anthropic-beta: server-side-fallback-2026-07-01`, `accept-encoding: identity`.
     - Body: `stream: true`, `output_config: {effort, format: {type: json_schema, schema: ItinerarySchema}}` and `fallbacks: "default"`; no sampling parameters and no `thinking`.
     - `ClaudeStream` reads the events: text deltas are joined (a mid-stream fallback continues the text), thinking and pings are skipped, and in-band errors and the stop reason count.
     - One retry after `RETRY_DELAY_MS` (2 s), only for an overload before any text (`PlanRetry`).
  5. **The answer.** `ItineraryParser` makes an `Itinerary`:
     - exactly the requested days, with the app's dates;
     - the landing pinned on Day 1, and the trip home on the return date's day when it's in the plan;
     - at most 5 stops a day, the flights included;
     - titles cut at 60 and notes at 40 code points;
     - unknown place ids dropped, and each place stop's place kept as a snapshot.
  6. **Saving.** Network plans go to `filesDir/itineraries/<tripId>.json` (`ItineraryCodec`, `FileItineraryStore` over `JsonFile`); the fake's stay in memory. After a clean saved-trips read, the plans of trips no longer saved are pruned.
  - **Cancel** cancels the job, and `PlannerHttp` disconnects, so a blocked read ends. Closing the window or picking another trip doesn't stop a plan. A trip's file read and its plans run in order.
- **States** (`PlanState`): Loading, Empty (the ask card), Planning(days, previous), Ready(itinerary, failure?) and Failed(days, failure, stage).
- **Days** (`PlanDays`). Day 1 is the landing's local date, so an overnight flight starts the next day. The stepper starts at the days through the return date (at most 14), or 3 for one way; on a plan it shows the plan's days. A changed value is kept per trip until the Trips window closes (TripsViewModel), and sets the next Plan again.
- **UI** (`ui/windows/trips/PlanTab`). `TripsTab.PLAN` is the third tab (3 × 156 dp, so Things to do's filter has about 160 dp less room).
  - **The ask card:** a 72 dp NumberField and Plan my trip in `action`. The progress card has Cancel, and the failed card Try again.
  - **The board:**
    - the stepper with Plan again;
    - "Your plan · 8 days · 20 stops" with ‹ ›, 3 days a page;
    - a `LazyRow` of 300 dp day columns with `rememberSpatialScrollBehavior`;
    - `ListItem` stop cards: the time of day and the title in the headline, the detail line, and a 48 dp photo;
    - the pinned flights in `GlobeHopColors.pinnedStop`, with the plane and the lock;
    - the footnote.
  - **A place stop** opens Google Maps through `SearchCoordinator.openPlace` (`place_opened`).
  - **`TripsParts.kt`** holds what the tabs share: Photo, Notice, placeDistance, joinMeta and rememberDatePattern.
- **SDK facts (6.1.9, `javap` and the knowledge base):**
  - `NumberField(value: Int, onValueChange, modifier, increaseIcon, decreaseIcon, stepLength, valueRange, colors, size: NumberFieldSize, cornerSize, gap, enabled, editable, textStyle, keyboardOptions, unit, spacerWidth)`, with `NumberFieldDefaults.size(height)`, `defaultSize()`, `smallSize()` and `numberFieldColors(contentColor, backgroundColor, focusedColor, errorColor)`.
  - `rememberSpatialScrollBehavior(springParams, flingParams)` (`foundation.customscoll`) is both the fling behavior and the overscroll effect: `Modifier.overscroll(it)` plus `flingBehavior = it` (`spatial-ui_spatialscrollbehavior.md`).
  - `Button` takes `leadingIcon` and `contentPadding`. `ListItem`'s leading and trailing slots are `BoxScope` lambdas.
  - **NumberField on the emulator:** at `NumberFieldDefaults.size(72.dp)` it drew no value between its buttons, while 56 dp showed it, so both steppers are 56 dp (`MIN_TARGET`). It also calls `onValueChange` with the value it already shows, so `onPlanDays` ignores a value that changes nothing.
- **The live runs** (2026-11-06, the human's TIJ → SEA trip, 6 days):
  - the first two fetched versions 2 and 3 and refused their model before any Claude request: PromptLayer starts a chat template with `claude-sonnet-4-6`, "You are a helpful assistant." and an empty user message, formats it as jinja2, and kept serving Sonnet 4.6 after the human set Sonnet 5.5. The app now skips empty user and assistant messages and substitutes `DEFAULT_MODEL` for a model it can't use;
  - the third planned it with Sonnet 5.5 in 6.7 s (first byte 2.0 s, longest gap 295 ms; 2,223 tokens in, 849 out): 6 days, 21 stops, 6 of the 12 places;
  - its stream, the template and the places are fixtures (`stream_live_sea.txt`, `template_live_v3.json`, `destination/SEA_en.json`; LivePlanTest, `theLiveTemplate`).
- **Captures.** The Trips window is taller than the emulator's view: with DBG `trips_spot above` the camera shows its lower half (the stop cards, the footnote), and with `below` its upper half (the header, the tabs, the stepper, the day headers).
- **`:core` additions.** `itinerary/`: Itinerary (ItineraryDay, ItineraryStop, StopKind, TimeOfDay, FlightFacts, PlaceSnapshot), PlanDays, PlanFacts, PromptLayerTemplates (PromptTemplate, PlanPrompt, PromptRefused), ClaudeMessages, ClaudeStream (StreamResult), ItinerarySchema (SchemaStop), PlanFailures (PlanFailure, PlanStage, PlanRetry), ItineraryParser and ItineraryCodec; and `config/ItineraryConfig`. This is an addition to §5.3's packages.
- **EVT:**
  - `plan_requested trip iata days places` and `plan_places count ms timed_out`;
  - `plan_prompt_loaded name label version ms cached`, `plan_model_substituted from to`, `plan_retry reason delay_ms` and `plan_fallback to_model`;
  - `plan_ready trip days stops model ms tokens_in tokens_out source=network|fake`;
  - `plan_failed trip stage=prompt|claude|parse reason detail ms`, where reason is `http_401`, `http_429`, `overloaded`, `http`, `timeout`, `offline`, `prompt`, `declined`, `too_long` or `parse`;
  - `plan_cancelled trip`, `plan_loaded trip days stops`, `plan_pruned count`, `plan_days trip value` and `saved_trip_tab tab=plan`;
  - `store_corrupt` and `store_write_failed` with `file=itineraries/<id>.json`.
- **Debug builds:**
  - DBG `plan fake|fake slow|real|off` (`debug_plan action source`) and `plan_fail <reason>`, which fails the fake's next plan (`parse` answers text that isn't a plan).
  - TripsViewModel's DBG `plan_run [days]`, `plan_cancel`, `plan_days <n>`, `plan_page next|prev`, `plan_open <day>:<n>` and `plan_clear`, and `trip_tab plan`.
  - `debug/FakeItinerarySource` answers board 4b's SJD plan in the schema's JSON after 600 ms (20 s when slow); it finds place ids by name.
  - DBG `plan_capture on|off`: `debug/FilePlanCapture` copies PromptLayer's and Claude's answers to `cacheDir/plan_capture/` (`template_<code>.json`, `stream.txt`, `stream_ms.txt` with each line's ms since the request, `claude_error_<code>.json`), through `AppContainer.planCapture` (`data/itinerary/PlanCapture`). Bodies only, never headers or requests. Read them with `run-as com.uaybalam.worldhop cat cache/plan_capture/<file>`.
  - `state` adds `plan plan_state plan_days`.

**Edit my plan (D39, 2026-11-06; board 4b's drag state; the human's request: "allow dragging the cards so we can make modifications to the itinerary").**
- **The human's choices:** a stop lands exactly where it's dropped and its time of day moves only as far as its new neighbors need; moving, removing (a drop area) and adding; Plan again on an edited plan asks for a second tap; an Undo toast after a move or a removal.
- **The rules** (`:core`'s `ItineraryEdits`; `StopRef(day, index)` is 0-based, DBG and EVTs 1-based):
  - a stop goes anywhere from just after the landing to just before the trip home (`insertRange`); the pinned flights never move or go;
  - **the slot:** `slotBetween(own, before, after)` = `clamp(own, before's slot or EARLY_MORNING, after's slot or NIGHT)`, the trip home counting as night, so every day stays in `ItineraryStop.ORDER`;
  - **an added stop** goes at the end of the day, before the trip home, one slot after the day's last timed stop (night at most; morning on a day with none); text is one line of MAX_TITLE (`ItineraryParser.clean`), a place keeps its snapshot, neither has a note;
  - each edit stamps `Itinerary.editedAtEpochMs` (in the file; absent before D39, read as null). The AI's MAX_STOPS_PER_DAY doesn't bind the human; the codec doesn't count stops.
- **`ItineraryRepository`:** `move`, `remove` and `add(tripId, expected, …, source)` apply only while the plan that shows equals `expected` (else `plan_edit_refused reason=stale`), publish `Ready(edited)` (which drops a "Couldn't plan again" notice) and save. `undo(editId)` (`PlanUndo.check`) takes back only the last move or removal, while the plan is still what it left and within `EDIT_UNDO_WINDOW_MS` (6 s: the toast's 5 s plus a little); an add, `plan()`, `use()` or `clear()` ends that.
  - **Saves go one at a time** behind a `Mutex`, each writing the trip's plan as it is then: `JsonFile` writes every save through the same `<name>.tmp`, so two quick edits could leave the older plan on disk. `clear()`'s delete takes the same lock.
- **`PlanEditor`** (`ui/windows/trips`, owned by TripsViewModel): the drag (`PlanDrag`: id, trip, expected plan, `from`, the stop, `over`, debug), Add a stop's sheet (`AddSheet`), Plan again's arm and the toasts (`PlanToast`, conflated). A drag ends without an edit (`plan_drag_ended result=cancelled`) when its plan, trip or tab changes, or the window goes.
- **The gesture** (`PlanDrag.kt`), app-drawn, not Android's drag-and-drop:
  - **Why** (`javap` of the 6.1.9 fork): `dragAndDropSource` starts on its own `detectTapGestures(onLongPress)`, which needs an unconsumed down, and a place card's `clickable` consumes it, so tap-to-open and dragging can't share a card (short of the deprecated block overload or a hand-made click). Its lifted card is the OS's snapshot, which can't be tilted or captured; a target attached mid-drag gets no events, one that leaves composition gets no `onEnded`, and a failed `startDragAndDrop` can't be seen. The knowledge base's OS 6 drag page (`spatial-sdk_interaction_drag-and-drop-ui-components.md`) stays the fallback if the headset says so.
  - **How:** one `pointerInput` on the board (the Box around the day row and the foot strip): `awaitFirstDown(requireUnconsumed = false)`, the movable stop under it from `BoardLayout`'s recorded `LayoutCoordinates`, then `awaitLongPressOrCancellation`. A tap ends it (the card's `clickable` opens Maps as before); so does a scroll, which consumes the moves. Once lifted, every event is read in `PointerEventPass.Initial` and consumed, so the card's click and the scrolls below see consumed events and cancel. A release is an unconsumed up; Compose's synthetic cancel (`SuspendingPointerInputModifierNodeImpl.onCancelPointerInput`) is an up that's already consumed; the board leaving composition cancels in a `finally`. An event without the holding pointer (a gaze hover, the other hand) is ignored, not taken as a cancel.
  - **The drop spot** is `:core`'s `DropTargets.spot` over the board's px: the remove area wins, then the column whose x range (widened by half the gap) holds the hand, then the count of card midpoints above it at their rest positions (the slot's push taken out, so the spot a slot shows is the spot it gives), clamped to `insertRange`. `edgeSpeed` drives the auto-scroll (`withFrameNanos`, `dispatchRawDelta`, the spot found again each frame).
  - **The day row is a `Row` + `horizontalScroll`** (at most 14 columns, all composed mid-drag), with the spatial scroll behavior as its `overscrollEffect` and `flingBehavior`; the pager pages its `ScrollState` by `PLAN_DAY_WIDTH + PLAN_COLUMN_GAP`, and each day's vertical `ScrollState` is hoisted for the auto-scroll.
  - **The lifted card** is the stop card's content in an overlay on `draggedStop`, tilted `PLAN_DRAG_TILT` with a `PLAN_DRAG_SHADOW` shadow, under the hand where it was taken; a card let go over nothing fades in `PLAN_DRAG_FADE_MS`. A DBG frozen drag draws it at `BoardLayout.debugAnchor`, Compose state set as the slot (or the remove area) is placed: a placement can't read a part placed in the same pass.
  - **Feedback:** `LocalAudioEffectPlayer.current.playSystem(SpatialSoundEffect.OpDragBegin / OpDragEnd)`. No controller haptic: the knowledge base's `change.interactionKindExtra` isn't in 6.1.9 (only an undocumented `readInteractionKindExtra()`).
- **UI** (`PlanBoard.kt`, split from PlanTab, which keeps the states and the shared pieces):
  - movable cards lead with the grip (`ic_gh_grip`, `planGrip`), start PLAN_STOP_PADDING_START in, have PICO's hover highlight and the board's spoken label;
  - while a stop is lifted: its column closes up, the day it's over tints `dropColumn`, a PLAN_DROP_SLOT "Drop here" slot (`dropSlot` under `onDropSlot`) opens where it would land, the counts show the move, the hint's polite live region says "Moving … from Day 3 to Day 2", and the PLAN_FOOT foot strip becomes "Drop here to remove" (filled `dropSlot` while the stop is over it);
  - "+ Add a stop" (MIN_TARGET) under each day opens `AddStopSheet`;
  - the board's Plan again arms first on an edited plan (`plan_again_armed`, its icon tinted `activeField`).
- **Add a stop's sheet is PICO's `Sheet`** (`design.windows.Sheet(modifier, properties: DialogProperties, onDismissRequest, cornerRadius, followViewpoints, contentPadding, contentSpace, title, leadingAction, trailingAction, bottom, content)`, `javap`; centered on the window, 32 dp forward, the window dimmed, a close button by default), not an `AlertDialog`: the knowledge base's Dialog Alert guideline says its content "must not be of the input data type, such as a text input box". Its glass has no switch, so it's inside `OnSystemGlass`.
  - It holds a single-line `TextField` (MAX_TITLE, IME Done adds) with Add, and Things to do's places (loaded through `destinations.load(…, withPlaces = true)`: cached, else Things to do's one SerpApi search), each marked with the day it's already on.
- **Toasts:** TripsMessages' second `LaunchedEffect` collects `planToasts` with `collectLatest`, dismissing the shown snack first, so a newer edit's toast replaces the older one; Undo passes its edit id. TripsSession and TripsMessage don't change.
- **EVT:**
  - `plan_drag_started trip from=D:N kind=place|text source=drag|debug`, `plan_drag_over trip target=D:I|remove|none` (on change) and `plan_drag_ended trip result=moved|removed|same|cancelled|refused reason=released|pointer|board_gone|window|tab|trip_changed|plan_changed|debug|<refusal>`;
  - `plan_stop_moved trip from to slot_from slot_to source`, `plan_stop_removed trip from kind source` and `plan_stop_added trip day index slot kind place_index source`;
  - `plan_edit_undone trip kind=move|remove` and `plan_edit_refused trip action=move|remove|add|undo reason=no_stop|pinned|before_landing|after_home|blank|no_place|stale|none|expired`;
  - `plan_again_armed trip`, `plan_add_sheet state=open|closed day places|reason`; `plan_loaded` adds `edited`.
- **Debug builds:**
  - DBG (TripsViewModel and its PlanEditor): `plan_move D:N D[:I]` (without I, the end of the day before the trip home), `plan_remove D:N`, `plan_add D <text>|place:<n>` (n in Things to do's order), `plan_undo`; the frozen drag `plan_drag D:N`, `plan_drag_over D:I|remove|none`, `plan_drag_drop` and `plan_drag_end`; `plan_add_open D` and `plan_add_close`; `plan_again` (through the arm; `plan_run` skips it) and `plan_edit_state` (`debug_plan_edit_state drag over sheet armed undo`).
  - `state` adds `plan_stops plan_edited`.
- **Captures:** the drag's slot and lifted card sit near the top of the day row, so `trips_spot below` shows them; the remove area is at the bottom, with `above`.

**V2 round 1: the World Hop icon, and the globe first (D40, D41, 2026-11-16; boards 16–20; the human's feedback: "the proportions should be reversed, so the earth is bigger and the search panel sits below it smaller").**
- **The human's choices:** the name World Hop; the globe as the launch window, with the dock attached (closing the globe closes the app); the zoom levels re-spaced; layout only; the board's 36°.
- **The icon (D40).** PICO's layered-icon rules are in the knowledge base (`spatial-design_foundation_icon_app-icon-and-layered-design.md`):
  - 1024 px layers, all inside the inscribed circle;
  - the background opaque there;
  - foregrounds with sharp edges and no translucency, highlights or shadows, since the system adds them;
  - the SDFs drive the glow. PICO's Android Studio plugin generates them; ours are the template's form, a ramp 0 → 255 over 32 px inside the edge, RGB = alpha.
  - `tools/app_icon/` builds them (Commands).
- **The name.** "World Hop" is in `app_name`, the visible strings and the clipboard label. Internal names (classes, the log tag, prefs, themes, the Wikivoyage User-Agent) stay GlobeHop; so did the package, until D61 made it `com.uaybalam.worldhop`.
- **The launch window (D41).** `DefaultWindowContainer` is the globe (`GlobeRoot`), Volumetric, 1.42 m, fixed scale.
  - `launch_window_shown` comes from its first composition, and `globe_opened` and `globe_ready` count from the container's creation.
  - Closing it (`closeWindowContainer(GLOBE)`: a default container has no tag) closes the fares, Trips and Settings windows, and `AppContainer.onGlobeClosed` resets the Globe level and the volume.
  - The volume follows each level through `windowConstraints`, capped at `GlobeConfig.MAX_VOLUME_DP` (2,700 dp, the knowledge base's maximum; `globe_volume_clamped`).
- **Augments of a volume** are documented (knowledge base `spatial-design_foundation_window.md`: they face the user by themselves) and work on the emulator.
  - **Their scale:** they draw at the volume's fixed 0.8 mm a dp, so `UiConfig.DOCK_SCALE` (1.3) scales the dock's, its panels' and the column's `LocalDensity` inside `DockScaled`, and `scaled()` their Augment corners.
  - **Text input:** a focusable Augment takes it.
  - **Defaults:** `focusable` and `enableMaterialBackground` default to true (`javap`), so the column and the panels pass false.
- **Where they sit** (`:core`'s `GlobeLayout`, `GlobeLayoutConfig`, `GlobeLayoutTest`):
  - On a plane `CLEAR_M` (10 cm) in front of the sphere's nearest point. At 3 cm the route's label drew over the lists.
  - The dock's top and the column's right edge sit `MARGIN_DEG` outside the sphere's silhouette, as seen from `VIEW_DISTANCE_M` (1.75 m, where PICO opens a window's center), and never past 30°.
  - `GlobeRoot`'s `anchorIn` turns a point into an anchor normalized to the current volume: +y down, and z = 1 is the front (`NormalizedPoint3D.Front`, `javap`).
- **The dock** (`ui/windows/search/SearchDock`, `DockDatesButton`, `DockPanels`, `RecentsPanel`, `StatusLine`'s `statusHint` and `HintPill`, `BrowserFailureCard`, `ui/volumes/globe/CandidateListPanel`):
  - **The fields** are SpatialUI `TextField`s. SearchField always keeps room for a leading icon, which cut the city to "Los A". The value is `bodyMedium`, because the TextField keeps room at its end. `TextField` takes `keyboardOptions`/`keyboardActions` for the search action, a nullable `trailingContent` (the clear icon while focused), and `TextFieldDefaults.textFieldColors(backgroundColor, focusedColor, …)`.
  - **The panels above the dock** are one non-focusable Augment, bottom-aligned on the dock's top. Its order: the browser card, the date panel, "Which airport?", the suggestions, the recents (focused empty field), then the hint pill.
  - **The date panel** adds Round trip | One way (`SegmentControl`) and Adults (`NumberField`, which reports the value it shows too, so only a change applies).
- **The controls column** (`GlobeControls`) has zoom in, the level's name, zoom out, Reset, Trips (`CountBadge`) and Settings, from `ui/common/ToolIcon`.
- **The zoom.** `VOLUME_M` is 1.42 and the caps are re-spaced: reference radii 0.33/0.39/0.46 in volumes 0.80/0.92/1.06 (D46; 0.78/0.92/1.04 until then), which is 0.67/0.79/0.93 m in 1.62/1.87/2.15 m on the device. Area's 0.92 is for its edge labels (BoundsTest `capLabelsInside`). `LevelSpecTest` checks every level's volume against 2,700 dp at the emulator's dp size (`GlobeConfig.EMULATOR_M_PER_DP`), on the device geometry.
- **Captures:**
  - The emulator's camera sees the globe and its Augments; the side windows are outside its ±40°.
  - Wait about 12 s after a level change: a capture during a growth caught Close-up's globe with its front missing.
  - The landmarks' first slots, (±0.9, −3.0), stand partly behind the globe.
- **EVT:** `recents_shown field count`, `hint kind` (on change: `blocked_<reason>`, `ready`, `ready_fares`, `finding`, `fares`, `fares_failed`, `dates_passed`, `data_failed` or `message_<message>`) and `globe_volume_clamped dp max_dp`; `fares_window` and `trips_window … reason=globe`.
- **DBG:**
  - `recents from|to` focuses an empty field, showing the recent searches; `recent menu` is gone.
  - `show_globe`, `open_globe`, `globe_spot` and `base_panel` are gone. `close_globe` stays.
  - `settings_spot` defaults to `left`.

**V2 round 2: the landmark shelf beside the globe (D43, 2026-11-17; boards 21–24; the human's request: "start planning out the implementation of the landmark shelf beside the globe").**
- **The human's choices:** the shelf opens at launch (board 21's start screen); Place in my room stays hidden; Claude drafts the fact and place lines and the human reviews them (docs/evidence/v2-landmarks/01_facts.md).
- **The data** is `landmarks/shelf.json`, a sidecar to `landmarks.json`, which doesn't change: `{"version":1,"cities":[{"id","name","place","region","airports":[{"iata","label"}],"landmarks":[ids]}],"facts":{"<id>":"<text>"}}`.
  - **The rules** (`:core`'s `ShelfCodec`, mirrored in the editor's `validate_shelf`, so a change goes in both):
    - every `landmarks.json` destination is in exactly one city, and each of a city's airports has exactly the city's landmark ids there;
    - a city has 1–8 airports and 1–6 landmarks; its first landmark is its card's;
    - ids are unique slugs; `name` ≤ 32 and `place` ≤ 48 aren't blank, `label` ≤ 24 (blank: the airport's name);
    - `region` is americas, europe, asia, middle_east, africa or oceania, the filter's order;
    - facts are keyed by known landmark ids, at most 60 code points.
  - A broken `shelf.json` turns off only the shelf (`shelf_failed reason errors`); `landmarks_loaded` adds `cities`.
  - City names on the cards, the globe's chip and the hint come from `shelf.json`: the airport data's cities aren't display names (KUL is "Sepang").
  - 22 cities, 56 landmarks, 56 facts. The editor's `add` joins the airport's city or creates one (`--city --place --region --label CODE=NAME`, and `--fact`).
- **The pictures** are `landmarks/thumbs/<Model>.png`, 264 × 176, drawn by `landmark_editor.py thumbs`:
  - headless Chrome opens `web/thumbs.html` (three.js, RoomEnvironment, three-quarters on, a transparent background);
  - each PNG carries its GLB's SHA-256 in a `tEXt` chunk (`GlobeHop-model-sha256`), and the editor's self-test fails on a stale or orphan picture;
  - the app reads them through `data/landmarks/LandmarkThumbnails`, a PhotoLoader for `asset://landmarks/thumbs/…` (an LruCache of 32; `thumb_failed model reason`).
- **Four windows share the globe's right:** the fares, Trips, the shelf (`shelf`, Planar 480 × 720 dp) and the preview (`landmark_preview`, Volumetric 0.48 × 0.54 × 0.48 m, fixed scale). `platform/RightSpots` (pure, RightSpotsTest) runs them:
  - each is CLOSED, OPENING, OPEN or CLOSING;
  - an open closes the others with the opener's reason (fares `search`, Trips `trips`, shelf `shelf`, preview `preview`), and a close already on its way keeps its reason;
  - a close sent while a window opens runs once it shows, and an open while it closes waits until it's gone (step 0's probe: a reopen 100 ms after a close was lost);
  - losing the globe closes them all (`reason=globe`) and drops a pending reopen.
  - `openFares`, `openTrips` and `toggleTrips` are wrappers, so their EVTs didn't change. Settings, on the left, isn't part of it, and `landmarks` stays the room Stage's id.
- **The shelf** (`ui/windows/shelf/ShelfWindow`; `domain/ShelfSession`, app-scoped):
  - **At launch** it opens once per globe container (`openAtLaunch`): after the landmark files load, if there are cities, after LAUNCH_DELAY_MS, and only while nothing holds the right side.
  - **The header:** "Landmarks", "56 in 22 cities · pinch one to see it in 3D" and the search button. Search is a `SearchField`; it covers every region and gives a card per matching landmark (`:core`'s `LandmarkShelf`, accents folded).
  - **The region chips** are `ToggleableChip`s in a sideways scroll on a `panelFill` pill (`SegmentControl` shares its width equally).
  - **The grid** is a 3-column `LazyVerticalGrid` of city cards: the picture, the name in two lines, "Los Angeles · LAX +4" with the codes in DM Mono, and a "+N" badge (`SmallBadge`), fading at its edges.
  - **Back** from the preview finds the region, the search and the scroll position as they were (`beginShow` returns where the grid starts); any other open starts at All.
  - **The column:** the Landmarks button (`ToolToggle`, SpatialUI's `ToggleIconButton`) is checked while the shelf or the preview is wanted; Trips and Settings are ToolToggles too.
- **The preview** (`ui/volumes/preview/PreviewVolume` and `PreviewViewModel`, `ecs/PreviewProp`):
  - **A card** opens it (`landmark_previewed`), closing the shelf (`reason=preview`) and flying the globe to the city's first airport (`globe_focus reason=landmark`).
  - **PreviewProp** holds the stand (a translucent cylinder) and a pivot. Each model loads through LandmarkLoader into a disabled holder, is measured with `getVisualBounds` and fitted by `:core`'s `PreviewFit`: the scale fits its turned extent and its height; the offset (−cx, −minY, −cz) stands it on the stand, the AMS models sunk under their origins included. A box collider covers any turn, with the system's hover highlight. The last KEPT_MODELS (3) stay, disabled, so More in switches back at once.
  - **Turning:** `detectSpatialDragGesture(…, TargetEntity.hit(pivot))`, TURN_DEG_PER_M a meter of hand travel; each landmark starts at START_YAW_DEG.
  - **Augments** at `PREVIEW_AUGMENT_SCALE` (1.3): the pill on top ("Pinch and drag to turn it", "Loading…", "Couldn't load this landmark") and the card under the volume (Back, the name, the place, the code chip for a one-airport city, the fact, "More in …", "Fly into" and Set as destination).
- **Set as destination** dispatches `TripAction.SelectAirport(iata, TO, SelectSource.LANDMARK)` (`landmark_destination`): From becomes active by itself, and the button turns into "Your destination" with a check.
- **The hints** are statuses: `SearchStatus.ShelfPrompt` (neither airport, the shelf showing: "Pick a landmark on the right, or pinch an airport on the globe", with the landmark icon) and `DestinationSet(to)` (a To and no From, however it was chosen: "%1$s is your destination. Now pick where you're flying from.").
- **The ring** (`:core`'s `GlobeRing`, `RingMeshBuilder` and `LabelKind.RING`; `ecs/RingAssembler`):
  - a white ring in a translucent gold halo around the preview's airport, flat RING_LIFT_M over its tangent plane, its radii RING_*_DOTS times the level's dot radius;
  - none on From or To, whose pins mark them; placed like the pins (since D42, the globe frame on the level's sphere at every level);
  - its chip ("Seattle · SEA", "Los Angeles · 5 airports") sits north of the halo, moved up off the other labels. The IATA labels keep clear of it and of the white ring, and the ring's airport gets no IATA label (D42: the whole-globe layout rebuilds when the ring moves).
- **SDK facts (6.1.9, the knowledge base and `javap`):**
  - `Entity.getVisualBounds(relativeTo, recursive, enabledOnly)` returns a BoundingBox (min, max, size, center). PreviewProp measures a model while its holder is disabled, so no frame shows it at the wrong size.
  - `ToggleIconButton(checked, onCheckedChange, modifier, colors, size, shape, enabled, …)` with `ToggleIconButtonDefaults.toggleIconButtonSize(dp)` and `toggleIconButtonColors(…)`.
  - `ToggleableChip(label, isToggleOn, onClick, modifier, leadingIcon, trailingIcon, enabled, chipSize, colors, interactionSource)` with `ChipsDefaults.chipSize(height)` and `toggleableChipColors(contentColor, backgroundColor, activeContentColor, activeBackgroundColor)`.
  - `SearchField(value, onValueChange, onSearch, placeholder, modifier)`; SpatialUI's `Text` takes `minLines`.
  - A Volumetric WindowContainer beside the globe (fixed scale, ContentSize, glass off, gravity, the default base panel) works on the emulator; its Augments draw at 0.8 mm a dp, like the dock's.
  - Placement.none (DBG spot `default`) places a window relative to the container that opened it: a preview opened from the shelf landed by the shelf.
- **EVT:**
  - `shelf_window state=open|closed reason=launch|button|back|search|trips|preview|globe|debug|user|system` and `preview_window … reason=card|button|back|search|trips|shelf|globe|debug|user|system`;
  - `shelf_region value count` and `shelf_search chars count` (never the text);
  - `landmark_previewed city id airport source=card|more|debug`, `preview_ready id ms cached`, `preview_failed id`, `preview_turned id deg source=drag|debug` and `preview_airport city iata`;
  - `landmark_destination city iata`, beside `airport_selected … source=landmark`;
  - `globe_focus reason=landmark` and `globe_ring iata` (`none` when it goes);
  - `hint kind=shelf_prompt|destination_set`;
  - `shelf_failed reason errors`, `thumb_failed model reason`, and `landmarks_loaded … cities`.
- **DBG:**
  - `shelf open|close|toggle`, `shelf_region <code>|all`, `shelf_search "<text>"`, `shelf_scroll <n>` and `shelf_card <n>` (1-based, in the grid's order);
  - while a preview shows: `preview_landmark <id>`, `preview_airport <IATA>`, `preview_turn <deg>`, `preview_destination` and `preview_back`;
  - `shelf_spot` and `preview_spot left|right|above|below|default` (not persisted), read when the window next opens;
  - `dump_state` adds `shelf shelf_region shelf_query shelf_scroll preview preview_landmark preview_airport ring`.
- **Captures:** the shelf and the preview open right of the globe, out of the camera's view. DBG `volume 0.25` with `shelf_spot above` and `preview_spot above` puts them over the small globe, in view. A relaunch resets all three.

**V2 round 3: the first-flight tour (D44, 2026-11-18; boards 25–29 and 20's card; the human's request: "Start planning out how to implement the first time user experience").**
- **The human's choices:**
  - only a fresh install gets it by itself (no trip.json, recents or saved trips); anyone replays it from Settings;
  - on that launch the welcome replaces the shelf, Skip opens the shelf, and later launches open the shelf as before;
  - it ends on today's results window with the third tip "Your saved trips are under Trips, on the left.";
  - a replay's Show me how starts a fresh search, after a complete one goes to Recent searches.
- **The record** is `tour` in `globehop_prefs` (`data/store/PrefsTourStore`, `:core`'s `TourRecord`): pending, skipped, done or existing.
  - **First sight** (no key) decides it once, after the trip, the recents and the saved trips load (`TourRecord.firstSight`, `TripRepository.hadFile`); the human's installs became existing.
  - Pending shows the welcome at each launch until Skip (skipped, while pending) or the last card (done, written as it shows). Closing the globe mid-tour leaves it pending; Show me how then starts at the first step left.
- **The cards** (`:core`'s `TourCards`, `TourReducer`; `domain/TourSession` runs them):
  - Welcome, then `Step(FROM|TO|DATES|SEARCH)` from the search's own `TripRules.check` (NO_FROM; NO_TO or SAME_AIRPORT; any date reason; Ready), then `Done(LOADING|READY|FAILED|BROWSER)`;
  - Done follows `FareState`, or BROWSER without a key (`SearchCoordinator.started` gives the mode). It ends with its Done or when the fares window goes after showing.
- **Where they sit** (`:core`'s `TourLayout`, GlobeLayoutConfig's `TOUR_*`, TourLayoutTest), on GlobeLayout's plane:
  - BESIDE: CenterLeft MARGIN_DEG right of the silhouette at the center's height; the far edge within `TOUR_MAX_DEG` (38°), so the 480 dp welcome and every zoomed-in card slide in over the globe's edge;
  - BESIDE_DOCK (step 4): BottomLeft `TOUR_DOCK_GAP_M` right of the dock, level with its bottom; beside the globe when that would pass 38° (from Region in);
  - OVER_GLOBE (Done with results): CenterRight `TOUR_DONE_INSET_DEG` inside the right silhouette, `TOUR_DONE_UP_DEG` (11°) up, clear of the route's label;
  - widths in meters from the volume's `LocalPhysicalLengthConverter` (dp × DOCK_SCALE).
- **The card** (`ui/volumes/globe/TourCard`): one Augment of the globe, keyed on its placement, `focusable = false`, glass off, in `DockScaled`, `popupPanel`; a triangle pointer for step 3 (left, near the top), step 4 (left, at the dock's middle) and Done (right). `probe_container id=tour` logs its size (480 dp welcome = 0.50 m).
- **The dock under a card** (`ui/windows/search/TourDock`, TourDockTest; `ui/common/TourHalo`):
  - the step's control gets `tourHalo` (Cobalt Light at 22%, TOUR_HALO around it, drawn behind, before the control's clip) and the light fill;
  - the board's dimmed controls go to TOUR_DIM_ALPHA (step 4: TOUR_SOFT_DIM_ALPHA); the welcome dims the dock and the column (TOUR_WELCOME_DIM_ALPHA);
  - DockPanels drops hints that aren't warnings (`HintLine.shownWithTour`);
  - step 3 opens the date panel TourConfig.DATES_DELAY_MS after it starts, once per entry (`TourSession.takeDatesOffer`);
  - the idle spin holds while a card shows (`GlobeSession.holdSpin`, `GlobeAction.HoldSpin`, `GlobeViewState.spinHeld`).
- **Launch:** GlobeRoot's launch effect calls `tour.atLaunch()`: pending waits for the airports, `GlobeSession.ready` (set at `globe_ready`) and TourConfig.LAUNCH_DELAY_MS, then shows the welcome; anything else runs `shelf.openAtLaunch()`. Skip runs `shelf.openAtLaunch(reason = tour)`.
- **Replay** (Settings → Help → Replay the tour, `SettingsViewModel.onReplayTour`): Settings and the right-side windows close (`ContainerController.closeRight`, reason=tour), then the welcome. Its Show me how records a complete search (`recents.record`) and dispatches `TripAction.StartOver` (keeps the trip type and passengers; `trip_cleared reason=tour`).
- **SDK facts (6.1.9, `javap` and the knowledge base):**
  - SpatialUI has `CoachmarkBox(coachmark, modifier, showCoachmark, direction, gap, content)` with `SimpleCoachmark`, `RichCoachmark`, `ImageCoachmark`, `CoachmarkDefaults.CoachmarkButton` and `CoachmarkDirection` (ToStart, ToEnd, Above, Below). It shows the card through `SpatialDialogAsPopup` with `CoachmarkDefaults.DefaultPopupProperties` = `PopupProperties(focusable = true, …)` and no parameter to change it, so beside a dock field it would take the keys. The tour's card is the app's own Augment instead.
  - PICO's design guidelines (`spatial-design_pico-design-guidelines.md`): core content within ±33.5° horizontally (at most ±42°) and ±20° vertically (at most ±22.5°). The Coach Mark page (`spatial-design_foundation_component_surface-content_coach-mark.md`): right of its parent by default, a title, subtext, at most two actions, one at a time, not blocking.
  - `AugmentContentAlignment` has CenterLeft, BottomLeft, TopLeft (and the Right and Center ones).
  - PicoTheme's typography has `labelSmall`, `labelMedium`, `bodyLargeMultiline` and `bodyMediumMultiline` besides the roles in the table above.
- **EVT:**
  - `tour_record value=pending|skipped|done|existing|- reason=fresh|existing|stored|skip|done|debug`;
  - `tour_shown card=welcome|from|to|dates|search|done result source=launch|settings|debug` (on every change of card);
  - `tour_started source cleared recent`, `tour_skipped card source`, `tour_done mode=fares|browser ms` and `tour_closed card reason=done|results_closed|globe`;
  - `spin state=off reason=tour`, `trip_cleared reason=tour`, `dates_panel state=open reason=tour`, and `reason=tour` on the shelf's and the right windows' EVTs.
- **DBG:**
  - `tour welcome|replay|show_me|skip|done|reset` (`reset` removes the record, decided again at the next start) and `tour_record pending|skipped|done|existing`;
  - `settings_replay_tour` (SettingsViewModel, while Settings is open);
  - `dump_state` adds `tour_record tour_card`.
- **Captures:** the cards are Augments of the globe, so the emulator's camera sees them. With the Mac's display asleep (2–3 FPS) a capture lags by about one action: wait 8–20 s. A fresh install is `pm clear` (back the human's data up first) or DBG `tour_record pending` and a relaunch.

**Globe relief (D45, 2026-11-19; idea B2 of the Living Globe brief; the human's request: "Mountains catch the light at the Globe level. At Area and Close-up the terrain rises for real, exaggerated").** Since D48 there's no detail patch, no region terrain and no t1 tiles: the whole globe wears the sharp relief (t1's resolution everywhere) with SHADE_SHARP per level, or t0's with 150 (see One sharp globe (D48)). What follows about patches is the record.
- **The human's choices:** the plain Blue Marble, so the lighting does the relief; relief only (flat land keeps today's brightness); a Blender preview first, from which they picked ×15 and the ocean coloured by depth (docs/evidence/relief/00_lookdev_*). After the before-and-after (`30`–`32`) they raised the defaults: shading 2.5× and the rise ×40. Then (D46, the same day): "ALL of the globe should have the relief applied at all time", since mountains went flat once off the detail patch: the whole globe is terrain, at every level.
- **The data** (`tools/build_basemap.py`, Commands, Tools): the plain map for t0/t1/t2, and the GEBCO elevation and depth images for `basemap/terrain/`: `t0.png` (2048 × 1024) and `t1/r{r}_c{c}.png` (32 tiles of 45° at 1024²), 8-bit gray.
  - **The code** (`:core`'s `TerrainCode`): land 128 + round(127 √(h / 6400)), water 127 − round(127 √(d / 8000)): any code under 128 is water, and the steps are finest near sea level (18 m at 200 m). The plan's linear code drew contour lines across the plains (`00_lookdev_plains_linear_vs_sqrt.png`).
  - **Land or water:** any elevation is land; with none, any depth is water; the shore's pixels with neither (within half a step of sea level) are water where the imagery's colour is water's. Lakes above sea level (Titicaca, the Great Lakes) are land at their surface.
  - **The ocean ramp** (manifest `terrain.oceanRamp`, 12 stops): per depth code, today's topography-and-bathymetry imagery's mean ocean colour less the plain map's, in linear light, area-weighted. Added to dark water, it gives back today's blue, with the shelves, ridges and trenches.
  - **The manifest** is version 2 (`terrain`: encoding, range, t0, t1, sources, credit, ramp); `BasemapManifest.readableTerrain` is null for a code this app doesn't read.
- **`:core`** (`terrain/`): TerrainCode; HeightField (codes on a lat/lon grid; bilinear, box-smoothed and highest-within reads; decoded grids aren't kept); TerrainRegion (a cap's grid from the t1 tiles over its RegionBox, ≤ 1024 px a side); TerrainSlopes (a 3 × 3 Sobel on land, water flat, packed with the code into the terrain texture); OceanRamp; ReliefLight; TerrainLift; GrayPng (8-bit gray PNGs, no Bitmap: a decoded bitmap takes a slot of the SDK's image pool, D23); GlobeHeights (D46: t0's land box-smoothed over the globe's spacing, which every globe vertex and marker reads; its 8 MB grid stays while the globe's built); `config/ReliefConfig`; `mesh/TerrainGlobeBuilder` (TerrainGlobe) and `mesh/PatchDrape` (TerrainPatch), D46.
- **The surface material** is GlobeSurface (`ecs/SurfaceMaterial`; tools/globe_materials/README.md has the graph): land shaded by its slopes, shade = clamp(1 + gain · (n'·L − n·L)), n' = normalize(n − relief · ∇h); dark water gets the ramp by its code.
  - **Instances:** one per surface (the globe, each patch): ShaderGraphMaterial has no deep copy, and each `loadFromAssetBundle` is independent (knowledge base). Three load at startup on IO; patches take one from the pool and give it back when disposed. All are global.
  - **The light** is fixed to the viewer, upper left (ReliefConfig.LIGHT_VIEW_*), turned into the globe frame wherever the fade's focus is (`GlobeAssembler.applyFocus`, `applyOrientation`), on every instance in use.
  - **Strength** per level (ReliefConfig.SHADE): 150 at the Globe level (t0's 19.5 km slopes are gentle), 62.5 at Region, 50 at Area and Close-up. The look-dev's 60, 25, 20 and 20 landed close to the relief painted into the imagery D45 replaced, so the change hardly showed. Each terrain texture has its own slope scale (SLOPE_MAX_WORLD 0.1, SLOPE_MAX_REGION 0.3).
  - **Without the material or the terrain** the surfaces wear today's unlit material (DBG `relief off` too). It's made fresh at each switch (`ecs/SurfaceLook`): the SDK closes a material a ModelComponent stops using (D42), and a reused one crashed the second `relief off`.
- **The terrain globe** (D46, `:core`'s TerrainGlobeBuilder, built by GlobeAssembler) is the whole sphere at every level; it replaced the two UV hemispheres (SphereMeshBuilder is gone; `Hemisphere` still names the basemap's halves).
  - **The grid:** rows of constant latitude GLOBE_SPACING_DEG (1°) apart, each round(360 cos φ / 1°) vertices from −180° to +180° (the last a copy of the first, so u runs 0 to 1), zipped; each pole row repeats the pole at one height. 82,530 triangles, 41,500 vertices.
  - **The rise:** each vertex is n · r0 · (1 + h · RISE / R_E), h being GlobeHeights' smoothed land, so L0Group's growth grows the relief with each level.
  - **The look:** it wears GlobeSurface with the world terrain's 2048 × 1024 texture beside the 4096 × 2048 imagery (`globe_ready tris=84828 textures=2`, the markers included).
  - DBG `relief_rise` builds it again (`GlobeAssembler.setRise`).
- **The patches** (`ecs/CapGroup`) are PatchDrape's (D46). D45's TerrainPatchBuilder grid rose on its own and faded flat at the patch's rim.
  - **The parts:** the terrain globe's triangles round the focus, each split into PATCH_SPLITS[level]² parts (1°, 0.5° and 0.33° at Region, Area and Close-up), scaled from r0 onto R_k. So the patch has the globe's shape exactly, BASE_SINK_M above the base that L0Group shows lower, and the two can't cross.
  - **Kept:** the parts with all three corners within θ_k, inside the region texture's box.
  - **No cracks:** a shared edge's points are worked out from its lower-numbered vertex, and a mountain keeps its vertices when the patch is rebuilt after a drag.
  - **Budget:** about 5,500 triangles at Region, 10,000 at Area and 10,700 at Close-up; with the markers, 22,985 at Close-up, over the terrain globe's 82,530.
  - **In the globe frame** on R_k: LevelDirector hangs them under L0Group unturned (`ZoomGeometry.patchTransform(pose)`), so the light and north are the globe's.
  - **The rise** (ReliefConfig.RISE, ×40) is the globe's, the same fraction of R_k at every level: the Andes about 30 mm and Tibet 32 mm at Close-up, about 18 mm at the Globe level. ×15's 11 mm was about 3.6 arcminutes of stereo disparity on the headset, near the smallest it shows. Normals stay the sphere's: the shading comes from the texture, risen or not.
  - **The region terrain** comes from the t1 tiles (6 kept decoded) at their 22.76 px a degree, for the patch's shading texture beside the region's imagery over the same RegionBox; the shape is the terrain globe's.
- **The markers stand on it** (`:core`'s TerrainLift, `ecs/MarkerLift`):
  - **The height** under a marker is GlobeHeights' highest smoothed land within its footprint plus LIFT_REACH (1.5) globe cells. The footprint is a dot's radius, a label's far corner, or the ring's halo for the trip markers. Every terrain-globe vertex of a triangle under the marker lies that close, and the patch lies on those triangles, so nothing pokes through a dot or a label (TerrainLiftTest). A label and its dot share one height. Valley airports float a little.
  - **The lift** is that height × RISE × R_k / R_E, the globe's own rise, wherever the patch is.
    - Each level's markers are built lifted (`MarkerLayer`, `MarkerLift(rise, heights)`) and rebuilt only when the rise or the terrain changes; D45's per-patch relift (`LevelLayers.lift`, `marker_lift`, the feather) is gone.
    - The pins, the ring and the trip labels lift at their airports, reaching the ring's halo or their label's far corner, whichever is farther (`MarkerLift.liftM`).
    - The route's ends stand on the terrain too (`RouteAssembler.lift`, `RouteArcBuilder.arc(…, liftFromM, liftToM)`).
  - **Picking** (`GlobePicker.lift`, D46): a pinch aims at the raised dot and lands on R_k, where the line of sight through it meets the sphere.
    - So candidates are measured from each raised dot's apparent spot, seen from VIEW_DISTANCE_M in front of the volume.
    - GlobePickerTest covers La Paz, Cusco, Quito, Kathmandu and Lhasa at every level, centered and 20° and 35° out.
    - Without it, a raised dot 30° out at Close-up would be pinched 460 km off, and 40° out 1,140 km off, past the 277 km pick radius.
    - GlobeSession keeps the lift (`pickLift`) for whichever picker it makes.
  - **Volumes:** Region's and Close-up's grew from 0.78 and 1.04 to 0.80 and 1.06 reference meters (1.62 and 2.15 m on the device, Close-up 2,688 dp of the 2,700), so long labels raised on the terrain stay inside (BoundsTest).
  - **Memory:** 288,685 KB TOTAL PSS at Close-up once the heap settles (PERF-08: 297,673 KB), up 22.5 MB from D45: the terrain globe's mesh and data and GlobeHeights' grid.
- **SDK facts (6.1.9, the knowledge base and `javap`):**
  - `TextureResource.create(Bitmap)` takes no `TextureCreateOption`; only the file-path constructor and `load` do (colorSpace SRGB, DISPLAY_P3, REC2020, ACES_CG or RAW; mipmapMode; textureEncoding). Bitmap textures are therefore sRGB, and GlobeSurface re-encodes its data channels (`data_srgb`, ReliefConfig.DATA_SRGB). The emulator agrees: flat land reads the same with the relief on and off.
  - `ND_image_color4`'s `uaddressmode`/`vaddressmode` take constant, clamp, periodic or mirror (the editor's catalog): GlobeSurface wraps u, so the globe needs no seam.
  - A headless Spatial Editor session closes itself when idle; open the GUI for material work (`ensure_editor_ready` with `open_gui`).
- **Not yet:** lakes above sea level as water (D47's oceans leave them matte, the human's choice); a grey spot at each pole, the imagery's convergence on its first row (the unlit globe shows it too).
- **EVT:**
  - `terrain_loaded ms width height` and `terrain_failed reason`;
  - `surface_material_loaded ms thread attempts params instances ramp`, `surface_material_failed reason detail` and `surface_param_failed name reason`;
  - `cap_build … terrain_ms tris rise_max_mm shaded`;
  - `globe_ready tris textures=2` with the terrain globe (`marker_lift` went with D45's relift, D46).
- **DBG:**
  - `relief on|off` (`debug_relief state`): GlobeSurface or the unlit fallback, on the globe and the patch;
  - `relief_shade "<level> <x>"` (`debug_relief_shade`): a level's slope strength, live;
  - `relief_rise <x>` (`debug_relief_rise value`, D46): the whole globe's rise; the terrain globe builds again, then the shown patch and the shown level's markers (D45's `"<level> <x>"` form uses the last number);
  - `relief_light "<x> <y> <z>"` (`debug_relief_light`): the light in the view frame;
  - `terrain_at "<lat> <lon>"` (`terrain_at code meters level lift_mm`): the world grid there and the lift at the level shown;
  - `dump_state` adds `relief` (on, off or unlit).
- **Captures:** a mono capture can't show the rise head-on (stereo does); markers move out with it (`12_compare_closeup_rise.png`).
  - **In profile:** at the globe's edge the rise shows against the room. DBG `focus "lat lon"` puts mountains there: the emulator's camera sits a little below the globe, so the top edge is about 25° above the center at Close-up. `40_everywhere_top_edge.png` has the Himalayas with the focus at (−5°, 80°), Close-up and Globe, against `relief_rise 0`; `41_everywhere_antarctica.png` has Antarctica at the bottom edge.
  - **While turning:** DBG `frame_probe on` turns the globe without moving the session's focus (`32_compare_rise_limb.png`, D45's patch-only rise); screenshots land ±4° apart, so record the turn (`pico-cli capture record`) and match frames by the disc's middle.
  - **Before and after:** the imagery D45 replaced had relief painted in, so compare with a pre-D45 build (`git worktree add`), not only with `relief off` (`30_compare_globe.png`, `31_compare_closeup.png`).
  - With the Mac's screen locked the emulator runs at 2 FPS and every SDK resource call waits a frame, so builds read 5–10× slower than they are.

**Living oceans (D47, 2026-11-20; idea A1 of the Living Globe brief; the human's request: "I want you to integrate living oceans").**
- **The human's choices:**
  - oceans only (lakes above sea level stay matte; the Caspian and the Dead Sea are water already);
  - the look is the **Water Lab's "Today"** (https://claude.ai/artifact/9279JFrZSJjpU7TvaM4xQy, a WebGL preview of the real globe with presets and sliders): "the simulator with today's look is a nice effect … match that effect in the actual app". D47's first look, two drifting noise layers with a capped glint (calm, medium, bold; `20_pick_sheet.png`), read as too subtle ("I need something more akin to water movement in a videogame").
  - The brief's rules still apply: everything still with Reduce motion on, no new images. Markers win as far as the chosen look allows (below).
- **The branch** (`tools/globe_materials/GlobeSurface.usda`, written by `tools/globe_materials/ocean_branch.py`; the README has the graph) is added to water only (× the existing `WetDark`), so land and sea ice don't change. Eight wave trains on the sphere's own east and north:
  - **the trade winds and the westerlies:** four trains round west in the tropics, four round east past about 35°, blended by |sin lat| (0.389 → 0.581);
  - **seamless:** each fits a whole number of waves round the equator, in u = lon / 2π + 0.5 and v = colatitude / π computed from N (atan2, acos), so the globe and the patches share them and the phase is the same either side of ±180°;
  - **each train:** phase = 2π (cycles · u + rows · v) + phase(t); slope = exp(sin φ − 1) cos φ (flat troughs, peaky crests) along its direction; east slopes × 1 / cos(lat);
  - **the warp:** `noise3d_vector3`(N × 3 + `warp_offset`) bends u and v by up to about 1.3 λ / circumference;
  - **the normal:** N − `wave_slope` × `wave_gain` × limb × poles × antialiasing × Σ slopes. The limb band is the lab's, N · V from 0.12 to 0.45, and the poles fade past 68°. The antialiasing fades the trains where a typical one (0.8 λ) changes by more than about a radian a pixel, from |ddx N| + |ddy N|, not ddx of the phase, which jumps at ±180°;
  - **water's own shade:** colour × (1 + clamp(`shade_gain` · (n·L − N·L), −1, 1)); **the glint:** pow(max(n·H, 0), `glint_power`) · `glint_strength` · `glint_color`, H = normalize(L + V);
  - **the switch:** `ocean_mode` drives `ND_switch_color3` (float `which`): 0 is D46's colour and the graph's default, so a parameter that fails to set leaves D46's surface; 1 the oceans; 2–5 probe taps (2 the wave slopes with the antialiasing in blue, 3 the waves' weight, 4 ten known linear greys by latitude, 5 (u, v, the westerlies' weight)).
  - The waves are angular: they fit the Globe level's sphere, so at the close levels they grow with the globe, as the imagery does (the lab keeps them 3.5 cm).
- **The "today" look** (OceanConfig.TODAY): 3.5 cm waves (each train 16% shorter than the last), speed 0.25 (phase speed √(2π/λ) × speed × 1.6, about 3 cm/s), height 0.12 (`wave_slope` = 3 × height / the summed amplitudes), glint 0.05 at size 0.55 (power 89), shade 2.5. `:core`'s OceanLook works out the trains (cycles, rows, east and north weights, speeds, starting phases) as the lab does.
- **Motion comes from Kotlin** (`:core`'s `ocean/OceanClock`), not the graph's Time node: each train's phase turns at its own speed, in double, at most `MAX_STEP_MS` a step, and wraps; the warp circles in noise space once every 500 s. So the inputs stay bounded and a pause (Reduce motion, the background, `ocean off`, `relief off`) holds them and a resume continues. Until D48 `wave_gain` faded the trains by the globe's turning speed (full to 6°/s, none from 20°/s); since D48 (the human's choice: nothing changes as you turn the globe) it's set to 1 once and the waves stay while the globe turns.
  - GlobeViewModel keeps the ticker running while the oceans move (`oceanMoving` in `updateTicker`) and pushes the eight phases and the warp each frame after anything that turned the globe (`stepOcean`).
- **The view direction** is one for the whole globe, the focus conj(O) · ẑ, set beside the light (`GlobeAssembler.setLight`, `ReliefLight.globeDirInto(q, out, ẑ)`); PICO's per-eye `ND__viewdirection_vector3` isn't used (a matrix inverse per pixel, and per-eye glints sit about R/2 behind the surface and sparkle differently in each eye).
- **`SurfaceMaterial`** (constructed with `OceanTuning`): `setOceanMode`, `setOceanLook`, `setView` and `setWaves` (every frame), each on every instance in use in one pass; `configure` gives each new patch the current values. A parameter that failed once isn't tried again.
- **Markers win, as far as the chosen look allows** (`app/src/test/.../config/MarkerContrastTest`): the brightest water (the ramp's brightest stop over the dark gate's albedo, shaded to twice it, plus the glint's centre) leaves every marker that can sit over water (the dots, the From and To pins; labels have their plate) at least OceanConfig.MIN_MARKER_CONTRAST in displayed luminance. The From pin (#3D8BFD) binds at about 1.34:1, so the floor is 1.3; D47's first look kept 1.5.
- **The tone curve** (`OceanConfig.TONE_CURVE_SRGB`), measured with `ocean_probe 4` at the disc's middle on the emulator: linear 0.1, 0.2, … 0.9 display as sRGB 59, 98, 126, 150, 168, 181, 191, 195, 201 (plain sRGB: 89 … 243). It darkens the darks and flattens the highlights; bands low on the disc read 10–13 brighter, so only the middle counts. The lab applies it too; the lab's ocean still reads a little darker than the emulator's.
- **`:core` additions.** `config/OceanConfig` (the "today" preset; the trains' spread, wavelength and amplitude steps; the westerlies' band; the warp; the limb; the gain speeds; the legibility floor; the tone curve) and `ocean/`: OceanLook (OceanInput, WaveTrain; the shader's mirror: `wet`, `dark`, `westerly`, `waveGain`, `twinkleHz`, `brightestWater`, `displayedLuminance`, `contrast`) and OceanClock. This is an addition to §5.3's packages. `core/build.gradle.kts` passes `materialGraph` and `materialBundle` to the tests (OceanBundleTest).
- **SDK facts (Spatial Editor 6.1.7's MaterialX nodedefs in `Spatial Editor.app/Contents/MacOS/resources/materialx/`, `nodeDef.json`, the engine's shader library `shader_sdk.db`):**
  - `ND_time_float` (`fps` defaults to 1) returns the renderer's uptime in seconds as one float (`getUserTime().x`); at mediump it's coarse after minutes and infinite after 18 h, and the app can't read its start, so the oceans don't use it.
  - `ND_noise3d_*` (`amplitude`, `pivot`, `position`, which defaults to object-space position: always connect it), `ND_fractal3d_*` (one Perlin call per octave), cell and Worley noise; no time-seeded noise. `ND_atan2_float` (`iny`, `inx`), `ND_acos_float`, `ND_exp_float`, `ND_sqrt_float`, `ND_absval_float` exist.
  - `ND_ddx_vector3` takes `x`; **`ND_ddy_vector3` takes `y`**. `ND_magnitude_vector3` is the length (there's no `ND_length`). **`ND_saturate` is colour saturation, not a clamp** (use `ND_clamp_float`). **`ND_switch_color4`'s nodedef is malformed**; `ND_switch_color3` takes a float `which` and in1–in10.
  - PICO's `ND__viewdirection_vector3` (double underscore; `space` model|object|tangent|world, the nodedef defaults to world) points from the surface to each eye's camera; "world" is a render-group root.
  - The packed parameter info (`*.shader_origin_parm_info.data`) is JSON: `writeParam.inputValues` lists each input's type (4 float, 6 float3) and default (`{x, y, z}` for a float3), stored as 32-bit floats; OceanBundleTest reads it with java.util.zip, so a graph edited but not packed again fails.
  - The editor's preview can't show the ocean: the carrier plate has one normal and the default terrain colour decodes as land. Validate in the editor, judge on the emulator. `preview_material_usda` validates too, so one call with the whole graph (46 KB with the indentation stripped) applies it.
  - **Precision:** the trains' phases reach about 1,100 radians (172 waves round the equator), fine at the emulator's fp32. If the headset runs these fragments at mediump, the waves would look stepped; that's the headset's check.
- **Memory:** 289,755 KB TOTAL PSS at Close-up once settled (PERF-08: 297,673 KB), 1.1 MB over D46 (the larger compiled shader; no texture). The bundle is 168 KB.
- **EVT:** `ocean_motion state=on|off reason=ready|reduce_motion|background|foreground|ocean|relief|debug` (on a change); `surface_material_loaded … params` lists the new inputs; `terrain_at` adds `wet westerly`.
- **DBG** (GlobeViewModel; names in DebugHooksImpl's VIEW_MODEL_COMMANDS):
  - `ocean on|off` (`debug_ocean state`): the branch on or off, the relief kept;
  - `ocean_preset today` (`debug_ocean_preset name`);
  - `ocean_param "<name> <value…>"` (`debug_ocean_param name value`): `wave_size` (metres), `wave_speed`, `wave_height`, `glint_strength`, `glint_size` (0–1), `glint_color` (three numbers) or `shade_gain`; the preset reads `custom`;
  - `ocean_probe 2–5|off` (`debug_ocean_probe mode`);
  - `ocean_glint` (`ocean_glint lat lon level`): the glint's centre, so a capture can park a marker in it with DBG `focus` (the glint sits about 19° north and 20° west of the focus);
  - `dump_state` adds `ocean` (on, off, still, unlit or probeN) and `ocean_preset`.
- **Captures:** at 2 FPS each frame steps the clock at most 100 ms, so the waves move at a fifth of their speed and recordings show little; the probes and stills don't depend on it. Motion and Reduce motion read as a pixel diff of `ocean_probe 2` 10 s apart, with DBG `auto_rotate off` (`33_motion.txt`). The lab's `#today` link renders the same view as `focus "-2 -50"` at the Globe level (`30_lab_vs_app.png`).

**One sharp globe (D48, 2026-11-20; the human's request: "I want everything at the highest level consistently, I don't want to catch the globe changing lod as I turn it around").**
- **The human's choices:**
  - full detail with a bigger app (PERF-07 to PERF-09 amended to the measured numbers);
  - the waves stay on while the globe turns;
  - Xcode's TextureConverter at build time;
  - the latitude limits as they were: 70° at the Globe level; 59°, 69° and 75° at Region, Area and Close-up, now explicit in LevelSpec.
- **One globe, uniformly sharp.** No detail patch at any level: the GPU's mipmapping, per pixel and continuous, is the only level of detail.
  - A level change is the growth, the markers' fade, the hit sphere and the relief's strength easing; no drag or fly-to rebuilds anything.
  - Gone: CapGroup, PatchDrape, RegionBox, TerrainRegion, the regions in the basemap sources, TerrainBasemap's tiles, `GlobeEffect.RefreshDetail` and BASE_SINK_M. The globe sits at R_k exactly.
- **The textures** (`assets/basemap/sharp/`, BasemapConfig's SHARP_*, manifest version 3's `sharp` section). Each has a full Box-filtered mip chain and is stored uncompressed in the APK (noCompress `ktx`):
  - **`earth.ktx`:** 16384 × 8192 (45.5 px a degree, the SDK's single-texture limit), sRGB ASTC 6×6 holding Display P3 colours;
  - **`relief.ktx`:** 8192 × 4096 (the t1 terrain's 22.76 px a degree), ASTC 4×4, raw: R and G TerrainSlopes' slopes (SLOPE_MAX_SHARP 0.3), B the code.
  - `readableSharpImagery` and `readableSharpRelief` read an entry only when its format, size, full mip chain, gamut and slope max are this app's.
  - The files are in git since 2026-11-23 (the human's choice). Kept out until the headset check, they never reached the Windows PC, whose headset builds drew t0 (`sharp_texture_failed reason=absent`). `.gitattributes` marks `*.ktx` binary: a KTX header holds CRLF bytes, so a line-ending conversion would break it. Every re-encode adds its full size to the history.
- **Loading** (`ecs/SharpTextures`, started in `AppContainer.start()`):
  - both load at once on IO with `TextureResource.load(FROM_ASSETS)`, retrying UnsatisfiedLinkError as MaterialBundle does;
  - the options: the imagery's colour space DISPLAY_P3 with sRGB encoding; the relief RAW and LINEAR; mipmap mode NONE;
  - each is made global and kept for the app's life;
  - the globe waits up to SHARP_WAIT_MS (8 s) while its terrain globe builds, so it never shows t0 and then sharpens.
- **The fallback, per texture:** t0's joined 4096 × 2048 imagery, or t0's relief texture (SLOPE_MAX_WORLD, `data_srgb` 1, SHADE_WORLD 150 at every level). The placeholder is reached only through DBG `basemap placeholder`.
- **The relief's strength** (`:core`'s ReliefShade, ReliefTuning.shade) is SHADE_SHARP = 125, 62.5, 50, 50, eased along a growth with `ZoomGeometry.progressAt`:
  - Region to Close-up keep their patches' values, since the resolution is the same;
  - the Globe level's 125 matches t0's 150 for the relief's mip 2, which the emulator samples there (a simulation of the box mips' sqrt-coded averaging: RMS slope 0.0091 on t0, and 0.0227, 0.0179, 0.0107 and 0.0056 at mips 0 to 3);
  - the headset samples finer, so its relief may show stronger.
- **SDK facts (6.1.9, the knowledge base, `javap` and D48's probes):**
  - **`TextureResource.load(path, LoadType.FROM_ASSETS|FROM_STORAGE, TextureCreateOption)`** reads KTX 1.1 ASTC files, sRGB (0x93D4) and linear (0x93B0).
    - TextureCreateOption has `colorSpace` (SRGB, DISPLAY_P3, REC2020, ACES_CG, RAW), `textureEncoding` (SRGB, LINEAR, the transfer), `mipmapMode` (NONE, GENERATE_ALL) and `name`; there are no sampler or format fields.
    - A KTX's own mips are used with either mode.
    - There's no in-place texture update.
    - Limits: 2D up to 16384² (ASTC), 256 MB a texture.
    - On the emulator, both files load in 240–290 ms.
  - **They don't count in the app's memory:** the SDK hands them to its runtime (`com.pico.spatial.runtime`), and ten probe loads (625 MB of KTX) raised the app's TOTAL PSS 4.4 MB. The emulator reports no GPU memory (Graphics 0).
  - **Colour management:** the SDK samples a Bitmap texture as sRGB and turns it into Display P3, its working space, in the Shader Graph and the unlit material. A KTX tagged SRGB isn't turned in the Shader Graph. So:
    1. data in a Bitmap gets its channels mixed: t0's relief read deep codes shallower (31 as 50, 58 as 68), with flat slopes (128) mixed into the code. The sharp relief is RAW, and its ocean ramp goes through `OceanRamp.legacyCode`, P3's blue of (128, 128, c), to keep the ocean the human approved on t0;
    2. the imagery is encoded in P3 (TextureConverter `--gamut_in=sRGB --gamut_out=DisplayP3`) and tagged DISPLAY_P3, so the graph and the unlit look match t0 within 1–3 levels. Plain sRGB values showed land a little too saturated in the graph.
    3. DBG `ocean_ramp_probe` measured it, through a grey ramp whose linear value is the code.
  - **The emulator resolves little.** A probe whose mip levels are solid colours showed the Globe level's centre sampling the imagery's mip 3 (about 6 px a degree) and Close-up's mip 2 (about 11). So the emulator can't show the sharpness; the headset resolves 2–4× more.
  - **Spatial Editor's bundles** also compress textures (ASTC, default 6×6), but its imports stop at 8192 and its per-texture settings live only in its GUI, so D48 doesn't use them.
- **TextureConverter traps** (4.0.200600):
  - `--gamma_in`/`--gamma_out` brighten the image; `--srgb_format` alone gives an sRGB format;
  - its mips are filtered in gamma space;
  - the converter's own `--metrics` mismeasured the gamma-flagged run (11.8 dB), so the gates decode it themselves;
  - `--decompressed` writes a float KTX whatever the extension, and `--mode=Decompress --decompression_format=RGBA8 --max_mipmaps=0 --decompressed=<file>` writes every level;
  - an uncompressed conversion needs `--mode=Convert`;
  - `--build_mips` wants each level exactly half the last;
  - `--channel_weighting` is Linear or Perceptual.
- **EVT:**
  - new: `sharp_texture_loaded name=imagery|relief ms bytes thread attempts` and `sharp_texture_failed name reason detail attempts` (reason `absent`, `manifest` or an error class);
  - `globe_ready … imagery=sharp|t0|placeholder relief=sharp|t0|none`;
  - `basemap_selected source imagery relief`, or `result=refused`;
  - `globe_level_ready level ms tris dots labels collider`: `tris` now counts the globe at every level, and `main_ms` went with the patch;
  - `surface_material_loaded … instances=1`; `basemap_ready source=t0|placeholder` only when t0 is built;
  - gone: `cap_build`, `region_texture_composed` and `globe_detail_ready`.
- **DBG:**
  - `basemap sharp|t0|placeholder` switches the globe's textures live (in GlobeViewModel since D48);
  - `relief_shade "<level> <x>"` sets the sharp relief's strength at a level, or t0's one strength;
  - `relief_data_srgb 0|1` sets the graph's re-encode of the terrain, until the textures change;
  - `ocean_ramp_probe on [lo hi]|off`;
  - `dump_state` adds `imagery` and `relief_source`.
- **Captures:**
  - Compare outside the old patch (more than 14° from the focus at Close-up) or on the headset; `basemap t0` shows the old base globe live.
  - Keep screen recordings to about 15 s: the emulator restarted after a 24 s one (2026-11-20).

**Marker layers and the fade (D42, 2026-11-17; the human's request: "render all of the airports and only show the ones that get into a focused view", with a Region capture sketching the band).**
- **The human's choices:** dots and labels both; a pinch picks any airport at least half visible; a gentle rim fade at the Globe level too (since their red line, one band at every level); the material as a prebuilt Spatial Editor bundle (no Gradle plugin).
- **Why:** at the caps, the dots and IATA labels belonged to the detail patch, limited to θ_k, and every drag ended in a patch rebuild (`cap_build` 0.2–0.9 s on the emulator, seconds at 2 FPS), so what turned into view had no dots until it landed (docs/evidence/marker-fade/00_baseline_*).
- **The layers.** Each level has a marker root under L0Group (`GlobeAssembler.markerRoot`), scaled by 1 / the level's growth (`ZoomGeometry.pose`), so its markers are built in meters on R_k in the globe frame and turn with the globe; only the shown level's root is enabled.
  - **`ecs/MarkerLayer`:** every airport of the level's tiers as a sprite quad (`:core`'s `DotMeshBuilder.layer`), then the level's IATA labels over the whole sphere (`LabelPlanner.planGlobe`, `GlyphLabelBuilder`), in one mesh with MarkerFade. Labels come after the dots, so they draw on top: one transparent mesh draws in index order.
  - **`LevelMarkers`:** the trip's pins, ring and labels (`LabelPlanner.planTrip`), per level, in the same root.
  - **Building:** the Globe level's at `globe_ready`, the others in the background right after (`reason=prebuild`); a level's rebuild only when From, To, the ring or the label size changes (`reason=trip`, the shown level at once, the others when they next show). Drags, fly-tos and the spin rebuild nothing.
  - **`CapGroup`** is imagery only, and `RefreshDetail` still rebuilds it after a drag, now without markers. (D48 removed both: no patch, nothing rebuilt.)
- **The fade.** MarkerFade's opacity is atlas alpha × smoothstep(cos θ_out, cos θ_in, dot(normalize(object-space normal), focus_dir)).
  - The meshes carry each airport's direction as every vertex's normal, so a label fades as one with its dot.
  - `GlobeAssembler.applyFocus`/`applyOrientation` set `focus_dir` (`MarkerFade.focusDirInto`, no allocation but the SDK Vector3).
  - **One band for every level, set on screen** (the human's red line, 2026-11-17: "equivalent on all zoom sizes"):
    - GlobeConfig's `FADE_INNER_DISC`/`FADE_OUTER_DISC` are fractions of the visible disc's radius seen from `GlobeLayoutConfig.VIEW_DISTANCE_M`: full opacity out to 90%, gone at the rim.
    - `MarkerFade.angleForDisc` turns them into each level's angles on R_k: 48.2° → 71.1° at Globe, 45.5° → 67.5° at Region, 42.1° → 63.1° at Area and 38.2° → 57.8° at Close-up. `applyBand` sets them when a level shows.
    - The first build set an angle band per level (55/75, then θ_k/1.5 θ_k), and those landed at different spots on screen as the globe grew.
  - `:core`'s `MarkerFade` is the same formula; `VisibleSet.pickable` is α ≥ 0.5 (60.3°, 57.2°, 53.3° and 48.7°, about 98% of the disc), for taps and DBG `tap`.
- **The material** is in `globe_materials.bundle` in assets (`noCompress` "bundle"; `globe_markers.bundle` until D45), built from `tools/globe_materials/` (its README has the graphs and how to pack them again; Commands, Tools).
  - `ecs/FadeMaterial` loads it once at startup on IO through `ecs/MaterialBundle` (`AssetBundle.load("asset://globe_materials.bundle")`, then `ShaderGraphMaterial.loadFromAssetBundle(bundle, "GlobeMaterials/Root/MarkerFadeCarrier/DefaultMaterial")`), and sets TRANSPARENT, depth write off, depth test on, cull BACK in code too.
  - It's made global (`toGlobal()`); so are the marker atlas texture and the unfaded fallback (`UnlitMaterial` TRANSPARENT with the atlas), used when the bundle fails or with DBG `fade off`.
- **The marker atlas** (`ecs/MarkerAtlas`, about 1024 × 512): the three tier discs (filling `DOT_SPRITE_FILL` of their 64 px cell) and Inter Bold 40 px letter cells for every character of the IATA codes, in FIRST/MIDDLE/LAST plate variants (the 55% plate's rounded ends and CELL_PAD_PX), each cell's edges repeated into a 4 px gutter so abutting letter quads don't seam. A label is its letters' quads; kerning is dropped. `LabelAtlas` keeps only the trip labels, at 1024 × 256.
- **The whole-globe labels** (`planGlobe`): placed as the caps did (LABEL_OFFSET_M east of the dot, LABEL_LIFT_M up); by tier, then fewest same-tier neighbors, then code, kept when clear of kept labels, the trip labels, the pin heads and the white ring (`conflicts`, a 3D grid finds neighbors); at most MAX_GLOBE_LABELS. No label box or 40-label cap: the fade decides what shows.
- **SDK facts (6.1.9, the knowledge base, `javap` and D42's probe):**
  - Only `ShaderGraphMaterial` runs a custom shader, and only from an editor AssetBundle. `setParameter(name, float | Vector3 | TextureResource | …)` takes the material's promoted inputs (`getParameterNames()`: `focus_dir,cos_outer,cos_inner,atlas`); per-frame calls are fine.
  - It draws on a code-built mesh; its Normal node in object space is the mesh's normal attribute in the entity's frame (the band followed `frame_probe`). Its image node samples UV0 with the same FLIP_V as UnlitMaterial. `OpacityControllerComponent` multiplies its opacity. With depth write off and depth test on, the opaque globe hides the back side.
  - **The SDK closes a material a ModelComponent stops using**, as it does meshes: swapping a ShaderGraphMaterial out and back in crashed ("You can't set material for ModelComponent with a closed ShaderGraphMaterial") until it was made global.
  - **Right after launch, `AssetBundle.load` on IO fails** with `UnsatisfiedLinkError` (`nativeLoadAssetBundleFromAssets`): the SDK hasn't registered its native loader yet. A retry 500 ms later on IO works (`fade_material_loaded … thread=io attempts=2`, 836 ms).
  - The editor writes a material's render state as customData on the Material prim: `blendingMode`, `cullingMode`, `depthTest`, `depthWrite`, `materialType = "SHADER_GRAPH"`, `opacityThreshold`, `applyToneMapping`.
  - `smoothstep` with low > high gives 0 everywhere (DBG `fade_band` refuses inner ≥ outer).
  - **Spatial Editor 6.1.7 and the managed workflow:** headless offscreen captures refuse `camera_mode=set_transform`, `preview_material_usda` needs the GUI (`show_editor_window`), and `get_viewport_screenshot`'s `look_at` takes the screenshot `height` (720) as the camera height unless `camera_height` is given. The workflow's final check needs orthographic captures, which 6.1.7 lacks, so the bundle is packed with `pico-cli editor pack` (`UNMANAGED_EDITOR_PACKAGE`).
- **EVT:**
  - `fade_material_loaded ms thread attempts params` and `fade_material_failed reason detail`; `fade_param_failed name reason` (once per input);
  - `marker_layer_ready level dots labels tris ms reason=first|prebuild|level|trip`;
  - `labels_planned level count dropped` (the whole-globe plan);
  - `cap_build` lost `markers_ms`; `globe_level_ready dots labels` count the level's layer and trip labels.
- **DBG:**
  - `fade on|off` (`debug_fade state`): every built layer swaps to MarkerFade or the unfaded fallback;
  - `fade_band "<level> <inner> <outer>"` (`debug_fade_band level inner outer inner_deg outer_deg`): a band as disc fractions (0 ≤ inner < outer ≤ 1) to tune by eye, until the volume closes;
  - `probe_fade on|off|band <inner> <outer>|opacity <0..1>|unlit|shader` (debug probes): D42's gate, a test mesh of the Globe-level airports and 50 labels;
  - `state` adds `probe_fade fade`.

**Chupi, the hummingbird companion (D50, 2026-11-21; the plan in docs/PROGRESS.md; C0's answers in docs/evidence/companion/00_probes.md).**
- **The human's choices:** the name Chupi; it flies anywhere in the room (a room Stage, Mixed, shared with D37's landmarks); it speaks in chirps with a wide range of sound expressions, its words in a speech bubble, never speech; **no voice input in this version** (you type or tap suggestions; voice is a possible later feature, PROGRESS D50 "Later"); it acts with your OK; it reacts with motion and speaks when asked. Phases C0–C6, one at a time; C0 (probes), C1 (boards 30–33, `docs/prompts/companion_lines.md` and `companion_prompt.md`) and C2 (the model and the sounds) are done; C3 (Chupi in the room, no AI) is built and was tuned on the headset over six rounds of the human's feedback (docs/PROGRESS.md), its checklist's open items noted there; C4, made a simple trip-planning chat (below), is built on the emulator with fake answers.
- **The model (C2):** `models/chupi.glb`, built by `tools/companion_model/build_chupi.py` (Blender 5.2; its README has the clip table).
  - **Shape:** 1 unit wingspan (the app sizes it; C0 drew 0.25 m); the origin at the body's center; +y up, faces +z, wings along x.
  - **Clips:** 18 at 60 fps. The loops are hover, dart, talk, listen, think, point, perch_idle and nap; the one-shots are greet, happy, excited, surprise, nod, shake, droop, perch_land, take_off and preen.
  - **Hand-backs:** one-shots start and end on `hover`'s or `perch_idle`'s first frame, so play them `repeat(0)` and cross-fade back.
  - **No bone turns past 120°:** whole-body flips and spins are the entity's transform (C3).
  - **Its source** (`hummingbird_detailed.glb`) is outside the repo, in the git-ignored `tools/input/chupi/`.
- **The sounds (C2):** `audio/chupi/`, synthesized by `tools/companion_audio/build_chirps.py`: 70 `PH_chupi_<sound>_<n>.wav` (mono, 16-bit, 32 kHz) for 26 sounds, and `sounds.json` (each sound's files, ms and loop), which the app reads.
  - **Talking** is one phrase per sentence: `talk_<short|medium|long>_<statement|question|exclaim>`.
  - **The loops** (`thinking`, `wing_hover`, `wing_dart`) are seamless.
- **C3: Chupi in the room, without AI** (`domain/CompanionSession`, app-scoped; `:core`'s `companion/` and `config/CompanionConfig`):
  - **The room Stage** is shared: ContainerIds.ROOM (`room`, D37's `landmarks` until then), `ui/stage/RoomStage` (the landmarks' props and Chupi in one SpatialView), and `ContainerController.openRoom(user)`/`releaseRoom(user, reason)` with `RoomUser.LANDMARKS|CHUPI`: it stays open while either wants it. Chupi wants it while its switch is on, once the globe is in front (ROOM_OPEN_DELAY_MS later); refused, it asks again every ROOM_RETRY_MS; closed by the system, not until the globe comes back to the front.
  - **The behaviour** is `:core`'s `CompanionDirector`, a reducer: it flies in and greets, waits at home (right of the globe, upper left while a window holds the right), points at the globe when From or To changes, thinks while fares load, reacts to what comes back, a saved trip and a landmark preview, perches and preens after IDLE_PERCH_MS idle and naps after IDLE_NAP_MS, keeps home and silent while a tour card shows, and flies off when switched off. A pinch sends it to its perch, where its bubble will show (C4), else near you.
  - **Spots and flights** (`RoomSpots`, `Flight`): planned round the head, every spot and flight keeps Chupi's whole body CLEAR_DEG outside the globe's silhouette and the controls column (windows draw over the Stage), and flights pass over the globe, never under it past the dock (`Flight.overTheTop`). It faces you up and down too (`Facing`), and the wings hum only in flight and HUM_TAIL_MS after (the human found a constant hum unnerving).
    - **No zoom moves it** (the human's feedback, 2026-11-23: zooming in sent Chupi across): `:core`'s `CompanionPlan` plans round the deepest level's sphere and the column at every level (`RoomGeometry.globeRadiusM` and `panels`; `nowRadiusM` and `nowPanels` are the globe as it is now, which only decide whether the movable perch window is hidden). So home is about 38° off the globe's middle at every level (33° right and 9° up from the human's seat), and the level no longer sends `Moved`.
    - **The column** is a `Panel` (its corners in the room: GlobeLayout's right-edge anchor, COLUMN_WIDTH_M wide and a generous COLUMN_FOOTPRINT_HEIGHT_M tall, since it turns to face you); `RoomSpots.outline` samples its edges, and the ring at a clock angle reaches out to whatever outline point Chupi's body could touch there.
    - **Which side:** the right windows hold the right (home goes upper left); Settings holds the left (home goes right, or above the globe when both are held; near-you mirrors). The tour's cards don't: they sit right of the globe at its middle, below the right home (the welcome's top is about 7° under your eyes, Chupi's body above +3°); counting them sent Chupi left as the welcome showed (2026-11-23). Chupi comes in and leaves beyond home's side (`RoomSpots.awayClockDeg`), never across the globe.
    - **The tour's card is a panel too** (the human's feedback, 2026-11-23: it hovered too close to the welcome's text): TourCardAugment reports the card as drawn (`CardFootprint`: its TourLayout anchor and its measured size in meters) through `CompanionSession.onTourCard`, `CompanionPlan.card` turns it into corners, and `RoomGeometry.card` adds it to the outlines Chupi keeps clear of. While it shows, home's clock is HOME_RIGHT_TOUR_CLOCK_DEG (20°, not 30°), so Chupi waits beside the card's right edge: about 41° right and 6° up from C0's seat, not 33° right and 9° up over the card (RoomSpotsTest's `withATourCardShowingItWaitsBesideTheCardNotOverIt`). A card appearing, changing or going re-plans the spots (`chupi_card`).
    - **Not before the globe:** Chupi appears only once the globe is built (`AppContainer.globe`) and converts into the room; without it there's no geometry. On the headset it flew in 2 s before `globe_ready`, to a spot planned from a guessed globe, over the column.
    - **Resting:** a re-flight to the same spot keeps the idle clock (only what you do restarts it), and Chupi re-flies only when its spot moved DRIFT_M (0.20 m) or it's now closer than CLEAR_DEG / 2 to the globe or the column (`chupi_drift spot m clear_deg`). Before, 5 cm re-flights restarted the clock and it never perched. It perches after IDLE_PERCH_MS (60 s) idle at home.
  - **The perch window** (the human's idea, 2026-11-22): ContainerIds.PERCH (`chupi_perch`), `ui/volumes/perch/PerchVolume` and `ecs/PerchProp`, a fixed-scale Volumetric WindowContainer like the landmark preview (0.44 × 0.50 × 0.38 m, gravity, glass off, the default base panel), left of the globe (`Placement.left(globe, gap)`, the gap from `CompanionPlan.perchGapM` and the globe's size then: Chupi on the twig clears the deepest level's globe and column, about 35° left of the human's seat, 0.53 m beside the Globe level's volume), holding the branch `models/PH_chupi_perch.glb`. It opens the first time Chupi goes to rest and stays open while Chupi is in the room, so it keeps the spot you drag it to; the branch fades in as Chupi heads there and out PERCH_HIDE_DELAY_MS after it leaves. `platform/WindowSlot` runs its open and close (RightSpots' rules, for one window). Settings opens above it while it's open.
    - **The hand-off:** Chupi flies in the room to a hover PERCH_APPROACH_UP_M over the branch; then the window's own copy of Chupi (`PerchProp.chupi`) takes over and settles onto the twig during perch_land (PERCH_LAND_MS), its feet on the branch's `perch_point` node and its center PERCH_LIFT_M above it. Being in the window, nothing draws over it and it moves with the window. To leave, the copy rises back to the hover during take_off (PERCH_RISE_MS) and the room's copy flies on from there. The room's copy stays hidden at the perch (its voice comes from there), following the window through `convertPositionTo`.
    - **When it goes:** closed by the player, from its window bar, it takes Chupi with it, and only Talk to Chupi brings Chupi back (since 2026-11-29, "Sent off by the player" below; before, Chupi flew home). Gone otherwise, a Chupi in it carries on home from where it last was (`CompanionEvent.PerchLost`); a globe grown over it (a closer level) sends Chupi home and closes it, so it opens beside the bigger globe next time; a level change or a window on the right doesn't move a perched Chupi (`Moved(perchKept)`).
  - **The settings:** Settings → Chupi: "Chupi" (`chupi`, default on) and "Chupi's sounds" (`chupi_sounds`, default on), in `AppSettings` and `globehop_prefs`.
  - **Pinching Chupi:** its pinch target is a faint ring round its body (`CompanionProp.halo`: an annulus from RingMeshBuilder, HALO_INNER_M to HALO_OUTER_M, in the plane Chupi faces, white at CompanionVisualConfig.HALO_OPACITY, double-sided PBR) that carries the collider, InteractableComponent and `HoverEffectComponent`, so the system's look-at highlight lights the ring, not the bird (the human, 2026-11-23: the full-body glow looked bad). `HoverEffectComponent` takes no settings (knowledge base and `javap`), and the SDK reports no gaze on an entity, so the app can only choose what lights up. DBG `chupi_halo <0..1>` sets the ring's opacity live. Both views log every press and release they receive (`chupi_input`, from `detectSpatialPointerEvent`, never consumed), and a press on Chupi released within TAP_MAX_MS (600 ms) in the same view is the tap (`CompanionSession.onPointer`). The SDK's `detectSpatialTapGesture(context, TargetEntity.hit(holder))` never fired on Chupi on the headset, though a gaze pinch's press and release both reached it with `targetedEntity` Chupi, 166 ms apart (2026-11-23), so neither view uses it. The knowledge base doesn't say whether a window's box (the globe's volume reaches about 28° off its middle at the Globe level, 47° at Close-up) takes a pinch before the room's entities behind or beside it.
  - **The keyboard closes** (the human's request, 2026-11-23): after a pick from the suggestions, a recent search or a globe pick while typing, and on the keyboard's enter key (`onSearch`, `onDone` or `onGo`; an unpicked query keeps its suggestions). SearchViewModel's `closeKeyboard` flow; the dock's Augment, which owns the fields' focus, hides the keyboard and clears the focus.
  - **The bar perch is gone:** Chupi perched on the controls column's top before the perch window. An Augment follows the viewer by default (`followViewpoints = ViewPoint.All`, knowledge base `spatial-ui_spatial-window-related_augment.md`), so its top edge moved with your head, and an entity in an Augment's SpatialView converted into the Stage gave a constant point about 1.9 m off: no way to keep Chupi's feet on it (docs/evidence/companion/43–47).
- **C4: a simple trip-planning chat** (2026-11-23; the human: "a simple chatbox so I can add questions and have it reply … the system prompt should be in prompt layer and use the claude platform … only focus on helping you figure out what kind of trip you should plan … not introduce the first time user experience"). The contract and the prompt are `docs/prompts/companion_prompt.md`; C1's tools, structured replies and confirmations wait for C5.
  - **The human's choices:** Sonnet 5.5 by default; only today's date goes with your questions (nothing about the trip, so Chupi asks where you fly from); no first-time experience (the canvas's "Chupi — first-time experience" row set the prompt's conversation, not its screens).
  - **The box** (`ui/volumes/perch/ChatBubble`, boards 30 and 32 without the chips): an Augment of the perch window, above it, `focusable = true` so its field takes the keyboard (as the dock's does), glass off, `darkPanel`, in `DockScaled`. "CHUPI" and the chirp mark, a close button, the app's greeting (no request), your questions as pills (`GlobeHopColors.chatYou`), the replies, three dots while Chupi waits, and `Ask Chupi…` with Send; sending closes the keyboard. A new or growing line scrolls the newest into view (a bottom-up `LazyColumn` otherwise kept the old line in place and hid the new ones). Without both keys it says it can't chat.
  - **Opening and closing** (`CompanionDirector`'s `chatting`, `Arrival.chat`, `CompanionCommand.Chat`, `ChatClosed`, `ChatThinking`): a call from the room flies Chupi to its perch and the box opens as it lands; a pinch on the perch toggles it; leaving the perch (a covering globe), the perch window going, a tour card, Chupi off or the room going close it, and `CompanionSession` closes it when Settings opens (above the perch). While it's open Chupi stays perched and awake, and a reaction is a sound only.
  - **Talking:** perched, Chupi keeps perch_idle (C2's talk, think and listen clips beat the wings); the burble plays until the first words, and each finished sentence chirps a talk phrase (`:core`'s `TalkPhrases`), queued back to back by `CompanionAudio.longestMs`.
  - **`domain/ChupiChat`** (app-scoped): the transcript (`ChatUi` StateFlow), the requests on the app's scope (closing the box doesn't stop one), the reply as it streams, an oops for a failure, the resets.
  - **`:core`'s `companion/chat/`:** `ChatTemplates` (one system message, no variables, Anthropic chat; Sonnet or Haiku 5.5, else Sonnet; effort low–high, else low; 256–2,048 max tokens, else 1,024), `ChatRequest` (the prompt as one cached block, thinking `between_tools` on Sonnet 5.5 and `disabled` on Haiku 5.5, the effort; no tools, structured output or fallbacks), `ChatConversation` (append-only; the date as a mid-conversation system message after the first question and on a new day; a failed question dropped with it; fresh after 30 answered questions or 30 idle minutes), `ChatTrouble` and `TalkPhrases`; `config/ChupiChatConfig`. `ClaudeStream` adds `textSoFar` and the cached input tokens.
  - **The network** (until D53): `data/companion/ClaudeChatSource` over D38's `PromptLayerSource`, which now takes its EVT name, and `ClaudePlanner`, which now has `stream(body, onText)`; one retry for an overload before any text. `AppContainer.companionChat()` was null without both keys. **D53 removed both:** the app has no route from Chupi to Claude, and since D54 the gate does this job (`GateChatSource`).
  - **The live run** (2026-11-23, the emulator, the human's OK):
    - **The template:** `globehop-companion` version 1 at `prod` was created through PromptLayer's publish API (`POST https://api.promptlayer.com/rest/prompt-templates`). PromptLayer serves its model as `claude-sonnet-4-6` (published as `claude-sonnet-5-5`, no warning), so `chupi_model_substituted` logs and Sonnet 5.5 answers.
    - **Five questions:** each an `end_turn` text block (thinking off), first words in 0.45–0.96 s. The 603-token prompt is written to the cache on a conversation's first request and read on every later one (`cache_read=603`). About 0.16 cents a question.
    - **Length:** the picks run about 440 characters in two paragraphs, over the prompt's 300.
    - **Fixtures:** `template_live_companion.json`, `stream_live_chupi.txt` and `stream_live_chupi_picks.txt` (`LiveChatTest`).
  - **Mid-conversation system messages** (claude-api guidance): Sonnet 5.5, Haiku 5.5 and Opus 5.5 take `{"role":"system"}` in `messages` with no beta header; each must follow a user message and be the last entry or be followed by an assistant turn. Opus 5.5 is left out of the chat: its thinking can't be turned off, and its thinking blocks would have to be replayed exactly.
- **Audio limits:** 40 object and ambient audio controllers per app, at most 39 playing at once; `AudioPlayerController` has volume, loop and fades but no pitch, so chirp variants are separate files (`Entity.playAudioStream` is the documented way to play live, synthesized audio).
- **Run builds on the headset** (PB321XPGL6110024G), not the emulator, on the Windows PC (the human's choice, 2026-11-21). A Stage opens only while the headset is worn (`NotAllowed` while it sleeps), and its screenshots need `pico-cli capture screenshot --spatial --size 1920x1080`.
- **SDK facts (6.1.9 on PICO OS 6.2.0; the knowledge base, `javap` and C0):**
  - **Clips:** `Entity.findSkeletonRootEntity()`, `getAnimationResources()`, `playAnimation(res, AnimationPlayConfig(transitionDuration, AnimationTransitionMode.CROSSFADE))`; skeletal clips loop by default, `repeat(0)` plays once; `content.subscribe(AnimationEvents.Completed|Looped|PostSystemUpdate::class.java)`. Blender's glTF exporter writes constant channels as STEP, which the SDK refuses: switch them to LINEAR after export.
  - **Bones:** joint nodes are entities (`findEntity(name)`, `getName`, `getParent`, `getChildren`); a rotation set every frame in `PostSystemUpdate` overrides a playing clip, and the skin follows.
  - **Windows draw over the Stage,** even when Stage content is nearer. `convertPositionTo(Vector3.ZERO, stageEntity)` from an entity in a WindowContainer gives its spot in the Stage's frame.
  - **`AttachmentPanelComponent(context)`** (a 2D Android View on an entity) needs an Activity context; the Application crashes it.
  - **Audio:** `ObjectAudioComponent()`, `AudioResource.load(name, "asset://<path>")` (FROM_ASSETS needs the scheme), `entity.playAudio(res)`.
  - **Head pose:** `HMDTrackingProvider` (`com.pico.spatial.tracking.hmd`; no API page, `javap`), `start()`/`stop()`, `latestData.hmdPose`, Full Space only.
  - **Speech:** the headset's only `SpeechRecognizer` service (`com.qualcomm.qti.voiceai.speech`) has no speech model, so it fails (errors 11, 4); RECORD_AUDIO comes through PICO's `PicoGrantPermissionsActivity`.
  - **Don't close or play resources inside an SDK event callback** (C3): `AudioPlayerController.close()` inside `AudioEvents.PlaybackCompleted` deadlocked the main thread (an ANR; its `runBlocking` waits on the SDK's thread). Clip, sound and landing work in answer to SDK events is posted after the callback (`ecs/AfterCallback`).
  - **An entity's scale doesn't scale its own translation.** `chupi.glb`'s top node carries the build's centering translation (−0.0098, −0.3293, 0.0332 model units), and `Entity.load` returns that node's entity. Scaled in place to 0.25, Chupi drew at 0.75 × that offset, 0.247 m under its spot, everywhere, with its collider in the air above it (`chupi_perch state=landed` measured −0.008, −0.247, +0.026; 2026-11-23). So the scale goes on a parent (`CompanionProp`'s scaler).
  - **A model added under a disabled entity** had no skeleton and no clips (`chupi_loaded clips=0`), so Chupi hides by scale (1e-4), never `enabled`.
  - **`HMDTrackingProvider`** reports all zeros right after `start()`: a head under MIN_HEAD_Y_M isn't one, and Chupi waits HEAD_WAIT_MS at most for a real one before it appears. Its position is in the world's frame: convert it into the room's root with `root.convertPositionFrom(position, null)` (knowledge base, HMD tracking). On the headset the two differed by 0.25 m in z (`chupi_head raw stage`); until 2026-11-23 Chupi planned from the raw one.
  - **`Placement.left|right|top|bottom(anchor, offset: Dp)`** (`javap`): the offset is optional; `PlacementContext.containers` lists the open containers (`ContainerProxy`: id, tag, state). There's no way to open a window at a pose of your own, so the perch window stays open to keep the spot you move it to.
  - **`OpacityControllerComponent(opacity)`** on a parent fades its children; the perch's branch fades through one, changed in place.
  - **`detectSpatialPointerEvent(context, target) { infos -> consumed }`** (`foundation.gesture`) gives each pointer's `SpatialPointerInfo`: `isDownEvent()`, `isUpEvent()`, `pressed`, `targetedEntity`, `kind` (`InteractionKind`: DirectPinch, Poke, GazePinch, RayBasedPinch, Pointer, Unknown) and its 3D position. `TargetEntity.hit(root)` matches `root` and its descendants by identity, walking `getChildren()`.
  - **A Stage's taps** (the knowledge base's Spatial Mesh sample): `detectSpatialTapGesture(context, TargetEntity.hit(entity))` on a Stage's SpatialView, the entity with InteractableComponent and a CollisionComponent.
- **EVT (C3):**
  - `room_stage state=open result by wanted` and `state=closed reason wanted`; `hmd_tracking state result support`; `chupi_room result=closed_by_system`;
  - `chupi_loaded ms thread clips missing`, `chupi_load_failed reason`, `chupi_sounds_loaded …`, `chupi_sounds_failed …`, `chupi_shown x y z`, `chupi_vanished`, `chupi_head raw stage`;
  - `chupi_state at pose shown event` (on a change), `chupi_fly to m ms dart clear_deg [reason=perch_moved]`, `chupi_clip name once|result`, `chupi_sound …`, `chupi_reaction reaction result`, `chupi_tap source=pinch|debug view kind ms`, `debug_chupi cmd=chupi_halo opacity`, `chupi_card state=shown|gone align w_m h_m`;
  - the perch: `perch_window state=open|closed reason=chupi|covered|globe|room|chupi_off|failed|debug|user|system`, `perch_window_spot gap_m volume_m`, `perch_loaded ms thread feet node`, `perch_load_failed part reason`, `chupi_perch state=in|out`, `chupi_perch state=landed body min max inside` (where its copy draws in the window's frame, against the window's box) and `chupi_perch result=lost reason=covered|timeout|window_gone|load_failed`;
  - `chupi_input view=room|perch event=down|up kind hit=chupi|other|none at in_perch` (every pinch's press and release either view receives), `chupi_drift spot m clear_deg` and `keyboard_closed reason=pick|recent|search_key|selection`;
  - `settings_changed key=chupi|chupi_sounds value`.
- **EVT (C4):**
  - `chupi_chat state=open|closed reason=pinch|perch_tap|left_perch|perch_gone|tour|chupi_off|gone|close|settings|debug`;
  - `chupi_prompt_loaded name label version ms cached` and `chupi_model_substituted from to`;
  - `chupi_asked turn chars` (never the text), `chupi_answer turn model ms first_ms chars sentences tokens_in tokens_out cache_read`, `chupi_failed turn stage=prompt|claude reason detail ms`, `chupi_retry reason delay_ms`;
  - `chupi_conversation reason=first|turns|idle|off|debug` and `keyboard_closed reason=chat_send`.
- **DBG (debug builds):**
  - C3: `chupi on|off`, `chupi_sounds on|off`, `chupi_tap`, `chupi_react <from|to|destination|route|fares|fares_low|fares_failed|saved|preview>`, `chupi_fly <home|point|near|perch|away>`, `chupi_clip <clip> [once]`, `chupi_sound <id>`, `chupi_halo <0..1>`, `chupi_idle [nap]` (as if idle long enough to perch, or to nap), `chupi_perch` (to its perch now; `open`/`close` the window by itself), `chupi_geometry` (`chupi_geometry head globe radius radius_now left_busy room_scale globe_deg perch in_perch perch_yaw_deg right_busy card at clear_deg`) and `perch_spot left|right|above|below|default` (read when the perch window next opens). `dump_state` adds `room_stage room_wanted chupi chupi_sounds chupi_shown chupi_at chupi_pose chupi_loop chupi_quiet chupi_in_perch perch_window`.
  - C4: `chupi_chat open|close` (with Chupi in the room, a call; without it, the box by itself), `chupi_ask "<text>"`, `chupi_chat_reset`, `chupi_field_focus` (the field takes the keys, for `input text`), `chupi_chat_source fake|fake slow|off` (`debug/FakeChupiChat`, the canvas's conversation as canned replies; not persisted; `real` and `chupi_capture` went with D53) and `chupi_chat_fail <reason>`. `dump_state` adds `chupi_chat chupi_chat_source chupi_turns chupi_answering`. Captures: DBG `volume 0.25` with `perch_spot right` puts the perch and its box beside the small globe, in the emulator's view.
  - C0's probes: `probe_chupi open|close|load [chupi]|clips|play <clip> [fade_s] [once]|stop|at "x y z"|joint <deg>|joint off|convert|front|bubble|chirp|head|sound <id> [n]|sound all|sound stop` (`debug/probes/ChupiProbe.kt`). `load chupi` loads C2's `chupi.glb` (bare `load`, C0's probe model), and `sound` plays the bank from Chupi. C0's speech probe went with the voice decision.
- **Blender, for the model's build:**
  - The glTF importer may turn the armature's parent (it turned `node_0` −90° about z), so write poses in world axes through the armature's world matrix.
  - A skinned mesh's positions are in world space.
  - Set the scene's frame rate before importing a GLB, since the importer turns key times into frames at the rate it finds.

**V2 round 4: a trip planner at first sight (D51, 2026-11-25; boards 34–39; the client's feedback: "the app is still not understood as a travel planner").**
- **The human's choices:** Chupi is the first thing you see and walks you through planning one trip; "Plan your trip" above the globe follows the trip; boards first, then the build (the drawn defaults stand until the client answers: the dock and the column at 28% under the welcome, the shelf titled "Pick a destination", 520 × 760).
- **The walk-through** is D44's tour reworked (`:core`'s `TourCards`, `TourReducer`; `domain/TourSession`; the lines in `docs/prompts/companion_lines.md`):
  - three stages (`TourStage`: Pick a place, Find a flight, Plan your days); the steps are destination first (`TourStep.of(check, hasTo)`: no To asks for one, whatever else is missing);
  - where you'd like to go opens the shelf; a fare saved from the results (`SearchCoordinator.saved`) shows the last card, `TourCard.Saved`, and opens Trips on Plan my trip;
  - **in Chupi's box:** `CompanionState.guiding` (`CompanionEvent.Guide`) sends Chupi to its perch, and the box (`ChatUi.guide`, `ChatBubble`'s `GuideBox`) shows `ui/common/TourContent` with no close button. Done keeps the box as the chat; Skip closes it. A pinch while it guides is a chirp;
  - **beside the globe** (`TourCardAugment`, the same content) only while Chupi can't show it: switched off, not landed within `TourConfig.CHUPI_WAIT_MS`, or it left its perch (Settings opens over it: the box is offered only without Settings, `boxOffered`).
- **The title** (`ui/volumes/globe/TripTitle`): an Augment of the globe at `GlobeLayout.titleBottom(level)`, MARGIN_DEG over the silhouette and at most `MAX_UP_DEG` (21°); the city is the shelf's name, else the airport's (`ui/common/cityName`). Strings `globe_title`, `globe_title_to` (`trip_title` is the Trips window's).
- **The shelf** (`ShelfWindow`): two columns of 262 dp cards, the plane and the code at the foot, and up to three round pictures of the city's other landmarks (`ShelfCard.others`), decorative.
- **EVT:** `tour_shown card=welcome|to|from|dates|search|done|saved`, `tour_saved source`, `tour_closed card=saved`, `chupi_chat … reason=guide|guide_done|guide_skip guide`, `trip_title city`, `shelf_window … reason=tour`.
- **DBG:** `tour welcome` shows the welcome without touching the record; `dump_state` adds `chupi_guiding` and `chupi_chat=guide`. A sleeping headset pauses the app, which then takes no DBG commands.
- **The globe stays clear** (the human, 2026-11-26: "The planet should look free, and no UI should appear in front"). At the Globe level nothing draws over the silhouette:
  - every panel by the dock (the hint, the suggestions, the recents, "Which airport?", the browser card; the date panel too until 2026-11-29) hangs under the dock (`DockPanels`, `TopCenter` from the dock's top, offset by its height), not above it as in D41;
  - the walk-through's card beside the globe reaches out to `TOUR_EDGE_MAX_DEG` (42°) instead of sliding in; the results' and the saved trip's cards hang under the dock (`TourPlacement.UNDER_DOCK`);
  - the column's edge sits `COLUMN_MARGIN_DEG` (3.5°) out and the title `TITLE_MARGIN_DEG` (3°) up (at most `MAX_UP_DEG`, 22.5°);
  - from Region in, the dock, the column and the title still cross the globe's edge by design (D41).
- **Chupi on the headset (2026-11-26):** a model loaded while the app is paused (the headset asleep) has no clips, so Chupi loads with the globe in front and reloads a clipless model (`chupi_reload`, `CompanionProp.hasClips`); the perch isn't offered with the globe in the background, and a perch window that never showed is dropped (`WindowSlot.abandonOpen`, `perch_window state=dropped`) so the next open asks again. Its box anchors at the perch window's middle depth (`CHAT_ANCHOR_DEPTH`). On the headset, DBG needs `am broadcast --receiver-foreground`, and the events must be streamed (`logcat -s GlobeHop:I`): SpatialPack's `ConvertPositionTo` spam wraps the buffer in seconds.

**A flick, the dots and the North Pole (D52, 2026-11-26; the human's requests).** Nothing in the app mentions the flick or the dots: people find them by playing (the human's choice). Keep them out of the hints, the walk-through, Chupi's lines and Settings.
- **The pole's star:** near a pole the equirectangular u runs about 1 / cos φ faster across the screen than the ground does, so the sampler picked mips 8–10 there. Their top rows average in Greenland's and Svalbard's ice: grey rays, too bright for the dark-water gate, so without the ocean's blue. The data is clean to the pole (docs/evidence/d52-globe-gestures/00_arctic_data.*), and no mesh can fix it.
  - **The fix:** GlobeSurface samples its imagery and relief with PICO's `ND_Texture2D_color4` and a per-pixel `bias` = clamp(log2(cos φ / cos POLAR_BIAS_FROM_DEG), −POLAR_BIAS_MAX, 0) (ReliefConfig 85° and 2.5; `:core`'s PolarBias mirrors it), through the inputs `polar_bias_offset` and `polar_bias_min`, which SurfaceMaterial sets.
  - **SDK facts (Spatial Editor 6.1.9's MaterialX libraries and the generated GLSL in `.CacheData/MaterialCache/*.mat`):**
    - `ND_Texture2D_*` (and `ND_Texture2DLOD_*`, with an explicit `lod`) take u/v wrap modes (repeat, mirrored_repeat, clamp_to_edge, …), mag, min and mip filters, `max_anisotropy`, `min_lod_clamp`, `max_lod_clamp`, `no_flip_v` and a non-uniform `bias`. Their GLSL is `texture(sampler, uv, bias)` (`textureLod` for the LOD node).
    - With `no_flip_v = true` it flips V exactly as `ND_image_color4` does (`FLIP_UV_ATTRIBUTE`, then `mx_transform_uv`'s identity), so swapping one for the other changes nothing else.
    - `ND_ln_float` is the natural log, and the catalog lists it.
- **The flick:** `:core`'s DragVelocity reads the hand's x speed over the drag's last FLING_WINDOW_MS (100 ms) as it lets go, and DragEnd carries it.
  - Over COAST_MIN_DEG_PER_S (20°/s on the level's sphere) the reducer starts a `Coast` (GlobeViewState.coast, capped at COAST_MAX_DEG_PER_S). Only the longitude turns, like a desk globe.
  - **The friction:** dω/dt = −ω/COAST_TAU_S − COAST_DECEL_DEG_PER_S2, so it stops at zero speed at a finite time: 100°/s turns about 121° in 3.3 s.
  - **Drawn like the idle spin:** `AutoSpin.focusAt` gives the drawn focus, GlobeViewModel's tick turns the globe, and CoastDone lands it (`globe_focus reason=coast`, and the idle timer starts over).
  - **What stops it:** any interaction stops it where it's drawn (a pinch grabs it), and so do a level change, the background, a new route and Reduce motion; with Reduce motion none starts. It works at every level.
- **The dots:** while `GlobeViewState.turning` (a drag or its coast), every level's MarkerLayer (the dots and their IATA labels) fades out over DOTS_FADE_OUT_MS (700 ms) and back in over DOTS_FADE_IN_MS (1.4 s; the human found 180/400 ms too quick) once it rests (`:core`'s DotsVeil; instant with Reduce motion). It's an OpacityControllerComponent on the layer's entity, changed in place. The trip's pins, ring, labels and route stay. The idle spin and fly-tos don't hide the dots.
- **EVT:** `globe_coast state=on deg_s ms`, `globe_coast state=off reason=done|interaction|level|route|setting`, `globe_focus reason=coast` and `dots_fade state=out|in`.
- **DBG:** `fling <deg/s>` (`debug_fling deg_s`; + turns the focus east), `dots_fade_ms "<out> <in>"` (`debug_dots_fade_ms out in`) and `polar_bias off|default|"<from_deg> <max>"` (`debug_polar_bias from_deg max bias_89`); `dump_state` adds `coast`.

**Chupi's daily questions (D53, 2026-11-26; board 40; the human's request: "ensure that the user cannot do multiple calls to Chupi and spend all of the credits … a maximum daily usage of 3 actions … not even if the user changes the local date … only with Internet … no workarounds whatsoever").**
- **The human's choices** (the plan's four questions, 2026-11-26):
  - "Just for the actual limitation without any API call": no question reaches an AI in this stage;
  - the server holds the keys;
  - only Chupi's questions count (Plan my trip doesn't);
  - the window is any 24 hours, not a calendar day.
- **The requirement** is CHUPI-Q-01 to 08 in docs/PROGRESS.md (D53). The PRD stays unchanged, as every decision since D1 has left it.
- **Why a server:** anything on the headset can be beaten. A key compiled into the APK can be pulled out and used directly; a counter in the app's files resets with Clear data or a reinstall; the headset's clock is the user's. So only World Hop's gate counts, on its own clock, and it will hold Chupi's AI keys. The app keeps no count of its own.
- **The gate** (`server/chupi-gate/`, its README has the contract, the settings and the deploy):
  - **Counting:** a rolling window of counted times per headset (`h:` + an HMAC of the app's HeadsetId with `HEADSET_ID_SECRET`), per network address and for everyone together, each a `QuotaWindow` Durable Object that runs one request at a time.
  - **Atomic:** `reserveAll` counts a question in all three windows or none, so no window ever passes its limit; 20 simultaneous questions let exactly 3 through.
  - **The limits:** HEADSET_LIMIT 3, WINDOW_HOURS 24, ADDRESS_LIMIT 12, GLOBAL_LIMIT 300.
  - **Fails closed:** a missing secret, a setting out of bounds or a storage error refuses.
  - **`ASK_OPEN`**, a constant: false in D53, so `POST /v1/chupi/ask` refused every question before counting anything. D54 opened it, with Claude between `reserveAll` and `releaseAll` (below).
  - **The contract** is `server/chupi-gate/contract/*.json`, version 1. The gate's tests and `:core`'s QuotaCodecTest (system property `gateContract`) read the same files.
- **`:core`'s `companion/quota/`:**
  - `QuotaAnswer` and `QuotaCodec`: the contract's rules, so an answer that breaks one is trouble, never trusted;
  - `GateError`; `QuotaState` (gate, answer, when it came on elapsed realtime, trouble, checking; `needsCheck`); `QuotaView` and `QuotaLine` (opens_soon, checking, offline, trouble, left, used_up, paused; `canAsk`, `canRetry`); `WaitParts`;
  - `HeadsetId` (SHA-256 of `worldhop-chupi:v1:` and the ANDROID_ID: Clear data and a reinstall keep it; a factory reset changes it); `GateUrl` (https only);
  - `config/ChupiQuotaConfig`.
- **The app:**
  - `data/companion/ChupiGate` (`NetworkChupiGate`: `GET /v1/chupi/quota` with `X-WorldHop-Headset`, no redirects; `GateReply`); `AppContainer.chupiGate()` is null without `CHUPI_GATE_URL`; `ClaudeChatSource`, `companionChat()` and the `PROMPTLAYER_COMPANION_*` BuildConfig fields are gone.
  - **`ChupiChat`** checks the count when the box opens, every TICK_MS while it's open once the answer is stale (FRESH_MS, or the wait it gave is over), after each answer, and on Try again. `send` refuses (`chupi_ask_refused`) unless there's a source and `QuotaView.canAsk`: an open gate's fresh answer with a question free. In this stage no build has a source but a debug build's fake.
  - **The box** (`ChatBubble`): the field shows only while a question can be asked, with "2 of 3 questions left" and its dots over it (`QuotaCount`). Otherwise its place shows the dots and why (`QuotaNotice`), with Try again after a failed check. The tokens are `GlobeHopColors.quotaFree`/`quotaUsed` and UiConfig's `QUOTA_*`; the strings `chupi_quota_*`.
  - `chupi_privacy` and `about_privacy` say what the gate sees.
- **Not covered:** without accounts (PICO's account APIs are Unity-only; the Spatial SDK has none), someone who writes their own client can make up headset IDs. ADDRESS_LIMIT and GLOBAL_LIMIT bound that, and the gate's Claude Console workspace should get a spend limit. **Plan my trip still calls Claude from the app with the key in the APK** (D38): out of D53's scope, and the remaining way to spend the account's credits.
- **EVT:**
  - `chupi_quota result=ok open limit used left wait_ms paused source=network|fake reason=open|tick|answer|retry|debug ms`;
  - `chupi_quota result=failed trouble=offline|timeout|http|parse|no_id detail source reason ms`;
  - `chupi_ask_refused reason=no_source|opens_soon|checking|offline|trouble|used_up|paused gate`.
- **DBG:**
  - `chupi_gate fake|real|off` (`debug/FakeChupiGate`: no network; it takes questions, unlike this stage's gate, and the fake chat counts on it as it takes one);
  - `chupi_gate_used "<n> [<wait_min>]"`, `chupi_gate_open on|off`, `chupi_gate_paused on|off`, `chupi_gate_fail offline|timeout|http|parse|no_id|none` and `chupi_quota_check`;
  - `dump_state` adds `chupi_gate chupi_quota chupi_quota_left chupi_can_ask`.
  - With `chupi_gate fake` and `chupi_chat_source fake`, three `chupi_ask`s go through and the fourth is refused (`used_up`), with no request.

**Chupi answers through the gate (D54, 2026-11-27; the human: "get rid of this [wall] when it is the first time the player is accessing the app", then "implement the failsafes that we discussed … make sure that the user can't abuse this system").** CHUPI-Q-05 and 08 to 11 in docs/PROGRESS.md (D54).
- **Tried and replaced the same day:** answers from the app again, counted on the headset by Anthropic's `Date` header (`LocalChupiGate`). It removed the wall, but a key in the APK and a count in the app's data can both be got around.
- **The gate's ask** (`server/chupi-gate/src/chat.js` and `index.js`; `ASK_OPEN = true`):
  - **The checks first:** the ID; no AI keys → `403 not_open`; `PAUSE_ASKS` → `503 paused`; over 64 KB → `413`; a conversation the app doesn't build → `400 bad_conversation` (`checkConversation`: the roles in order, the date line the only system message, questions ≤ 400, earlier answers ≤ 8,000, ≤ 31 questions).
  - **Then the count** (`reserveAll`): `429 used_up` for the headset, `503 paused` for the address or everyone.
  - **Then the AI:** `globehop-companion` from PromptLayer (kept 10 min, ChatTemplates' rules ported: `parseTemplate`, `prepare`, `render`), and Claude with ChatRequest's body (`chatBody`) and ClaudeMessages' headers. One retry after 2 s for an overload. PromptLayer's or Claude's failure before answering gives the question back (`502 prompt`, `502 claude` with `status` and `type`).
  - **Claude's stream** goes back as it comes (`x-chupi-model`, `x-chupi-substituted-from`, `x-chupi-prompt-version`).
  - **Settings:** `PROMPT_NAME`, `PROMPT_LABEL`, `PAUSE_ASKS` (it can only close); secrets `ANTHROPIC_API_KEY` and `PROMPTLAYER_API_KEY`, and the quota says `"open":false` without both.
- **The contract** adds `ask_request.json`, `promptlayer_companion.json`, `claude_body.json` and three refusals. `:core`'s GateAskTest checks that `claude_body.json` is what ChatTemplates and ChatRequest build, so the gate and the app can't drift.
- **The app:**
  - `GateChatSource`: `POST <gate>/v1/chupi/ask` with `GateAsk.body(history)`, streamed through PlannerHttp and ClaudeStream.
  - The gate's used up, paused, not open and bad ID come back as `ChatAnswer.Refused`: the question leaves the box and the count, checked again, says why. The prompt's and Claude's failures are `Failed` with Plan my trip's reasons.
  - `AppContainer.companionChat()` and `chupiGate()` both come from `CHUPI_GATE_URL`, and are null without it. The app holds no key for Chupi.
  - `QuestionCounter` stays for `debug/FakeChupiGate`, which counts with `:core`'s `QuotaWindowRule`, the gate's rule in Kotlin.
- **Plan my trip** still calls Claude from the app with both keys in the APK (D38). It's the remaining way to spend the Claude account's credits.
- **EVT:** `chupi_ask_refused reason` adds the gate's codes (`used_up`, `paused`, `not_open`, `bad_headset`); `chupi_answer model` is the stream's model.
- **DBG:** `chupi_chat_source real` is the gate's source (none without `CHUPI_GATE_URL`); `chupi_capture` is gone.

**Window depth, Chupi's ring and the trip labels (D55 step 0, 2026-11-27; the human: "move Chupi a little closer to the player … move closer to the player the menus at the right … in their local Z axis", then "the low white dot button is rendered behind the menu").** Tried, measured on the headset and undone the same day; what's built is the trip labels' fix.
- **No app can place or move a window nearer.** `Placement` takes only an anchor, Top/Bottom/Left/Right (`Placement.Orientation`) and a gap, and the system's own call (`com.pico.spatial.core.container.PlacementConfiguration`: anchor id, orientation, offset) has nothing more. `WindowContainerParamsUpdater` sets only the caption bar's type, the resize restriction, the base panel and the glass. No API moves an open window or its caption bar.
- **A volume opens with its front face where Placement puts it.** The perch at 0.38 m and at 0.98 m deep opened 0.31 m apart along its own z, its center moving back. So a deeper volume with its content moved forward leaves the content where it was, and only grows the base panel (the white footprint under a volume when you look at its bottom; `VolumeBasePanelType.None` hides it).
- **`Modifier.offset(z)`** (`com.pico.spatial.ui.foundation.layout.offset`; `zOffset { px }` is the dynamic form) moves a window's 2D content toward you, but the system's caption bar (the white dot under the window) stays on the window's plane: drawn nearer, the content covered it and took its pinches.
- **Chupi's ring can't hide until you look** (the human asked; rolled back to 0.10, "it was better before"):
  - at `HALO_OPACITY` 0 the system's look-at highlight (`HoverEffectComponent`) draws nothing, though the collider still takes the pinch;
  - a 2D ring in the perch window with SpatialUI's `spatialHoverEffect { alpha(if (it.isActive) a else 0f) }` (the system runs the hover, so the app needn't know where you look) still showed faintly at rest, with `scale(0.01f)` too;
  - `isSupportSpatialHoverEffect()` is internal to the SDK.
- **The trip labels:** on a short trip the arc's midpoint lies among the pins, so the route's label moves north and the fare's south, a label height + LABEL_GAP_M at a time (at most `LabelConfig.MAX_ROUTE_MOVES`, 6), until each clears the From and To labels (`LabelPlanner.planTrip`; LabelPlannerTest's SYZ → DXB).
- **The connection on PICO OS 6.2** (`debug/probes/NetworkProbe`, DBG `probe_network on|off|state|wifi_settings|panel`; ACCESS_NETWORK_STATE in the debug manifest until D55's build):
  - the default-network callback reports at once;
  - Wi-Fi off: `onLost` after about 1 s;
  - Wi-Fi on: `onAvailable` after about 3 s, first without VALIDATED, which comes 0.8 s later;
  - a sleeping headset blocked the app's network for 4 s (`onBlockedStatusChanged`).
- **Wi-Fi settings:** `Settings.ACTION_WIFI_SETTINGS` opens a usable Wi-Fi list from the app.
- **Window poses:** the system logs each as `WorldSpaceNative … onCreateSolveTransform … ContainerName=<id> … Position=vec3(…) … RotationEuler=vec3(…)`.
- **EVT:** `perch_window_spot side gap_m volume_m`, `probe_network event net internet validated captive transport ms gap_ms`.
- **DBG:** `perch_spot right` mirrors the perch's left spot, with the same gap; Settings then stays left of the globe.

**Talk to Chupi in the controls column (2026-11-28; the human: "add a button to summon Chupi again like it shows in this artifact … add it to the left side tool bar and make sure the current size is expanded"; the canvas's Chupi boards, `V2ChupiFtue*`, docs/ui/30).**
- **The button** (`GlobeControls`, `ToolToggle`, `ic_gh_chupi` from the boards' hummingbird, `chupi_button` "Talk to Chupi") sits after the divider, above Landmarks, as on the boards. It's pressed while Chupi's box shows (`ChupiChat.ui.open`, the walk-through's box too) and waits while the date panel is open.
- **What it does** (`CompanionSession.summon`, through `SearchViewModel.onChupi`): the call a pinch on Chupi makes (`CompanionEvent.Tapped`).
  - In the room, Chupi flies to its perch and its box opens there; with the box open, it closes. While the walk-through runs it's locked (below).
  - Switched off, Settings' Chupi switch turns on (`settings_changed key=chupi`), and Chupi is called once it has flown in.
  - Not in the room yet (the Stage opening, the model loading, the room closed by the system, which it asks for again), Chupi is called once it's there, within `CompanionConfig.SUMMON_WAIT_MS` (30 s).
  - Settings, which opens above the perch where the box sits, closes first.
  - A Chupi switched on again while it flies off now comes back once it has gone (`vanish`); before, it stayed away until the next launch.
- **The column** wraps its buttons, so it grew with the new one: about 480 dp (0.50 m at DOCK_SCALE), from about 418 dp (0.44 m). It still fits in Chupi's 0.6 m footprint (`CompanionConfig.COLUMN_FOOTPRINT_HEIGHT_M`), now 5 cm clear above and below instead of 8. Raising it to 0.66 m moved the perch 0.4° nearer the globe (RoomSpotsTest's 31.8°): `RoomSpots.outline` samples a taller box more sparsely, so it's kept.
- **Is Chupi on the scene** (2026-11-29; the human: "there was a bug that made Chupi disappear … keep track of when Chupi is and isn't on the scene"). `:core`'s `Presence`, `PresenceTracker` and `ChupiButton` (PresenceTest); `CompanionSession.presence`, looked at once a tick (`watch`).
  - **It goes by what's drawn,** not by the director's state: the room open and drawing frames, the model loaded and shown (in the room, or in an open perch window), its measured size, and within ASTRAY_M of the globe. The size counts only once the SDK has measured that model at a real size (`CompanionProp.drawsNothing`), so an SDK that can't measure it never raises a false alarm.
  - **States:** `off` (switched off), `waiting` (the globe not built, or in the background), `coming`, `on_scene`, `dismissed` (sent off by the player), `missing`. A first arrival or a call gets COMING_GRACE_MS (20 s), a Chupi that was here LOST_GRACE_MS (5 s). The absences: `no_room`, `no_frames`, `no_model`, `hidden`, `perch_window`, `empty`, `astray`.
  - **Not tracked:** a Chupi drawn behind a window you moved over it (windows draw over the Stage).
- **The button's rule** (the human's, 2026-11-29; `ChupiButton`): unusable while the walk-through runs (`TourSession.running`: a card shows, or a launch is on its way to the welcome; a replay counts), unless Chupi is missing or sent off by the player. Then it's usable at any time, the date panel open included. `summon` checks the same rule (`result=refused`).
- **The note** (`ui/volumes/globe/ChupiTip`): while Chupi is missing, in the walk-through or not, "Oops, seems like Chupi went for a walk! Press Talk to Chupi to summon it back." beside the column, its pointer on the button, which gets the tour's halo; the column isn't dimmed. It's an Augment left of the column, off the globe, where that stays within 42° (the Globe level and Region), else right of it (`GlobeLayout.noteFitsLeftOfColumn`). PICO's `Modifier.tooltip` shows only after a 1.5 s hover (knowledge base, Tooltip), so it can't announce anything.
- **Bringing it back** (`CompanionSession.recover`): the director forgets Chupi (its box closes), a perch window it sat in closes, and it comes in afresh, from a room opened again when the room went or stopped drawing (`ContainerController.closeRoom`, which the wants outlive), else from the open one, its model read again when it drew nothing. Then it's called to its perch; in the walk-through that shows the box again.
- **On the headset** (2026-11-29, docs/evidence/chupi-presence/): a hidden Chupi and a closed room were seen as missing after 5.0 s (20 s after a pause), and the human's press had Chupi on its branch with its box open 2.2–4.3 s later, in the walk-through too.
- **Sounds outlive the room:** an AudioResource is released with the entity that played it unless it's persistent (knowledge base, resource management overview), so `CompanionAudio` calls `toGlobal()` on each it caches. Before, the sounds Chupi had played failed once its room closed and opened again (`chupi_sound result=error`).
- **Sent off by the player** (the human, 2026-11-29: "if the player closes the volume, Chupi shouldn't reappear automatically but they should be forced to [press] the button … the tooltip shouldn't appear since it was the player who made that happen"). The perch window going with no close of ours on its way (`WindowSlot.closeAsked`) and the globe in front is the player's (`chupi_dismissed`).
  - Chupi in it goes with it, silently; elsewhere in the room it flies off with a goodbye (`CompanionEvent.Dismissed`, `CompanionState.dismissed`). No note, and the room stays open.
  - Nothing brings it back but Talk to Chupi (`CompanionEvent.Recalled`, `chupi_summon result=return`), its switch off and on, or the next globe window. Before, the walk-through's tick fetched it within 2 s, and an idle minute did otherwise.
  - In the walk-through the card shows beside the globe at once (`GlobeRoot`), and the button, undimmed, brings Chupi back to guide. Settings' Plan a trip with Chupi doesn't bring it back by itself.
- **The window bars** (the human, 2026-11-29: World Hop's icon "should only go on the one below the planet"). The bar is the system's (`com.picoxr.systemui`'s decor service), and the SDK has no icon setting (`CaptionBarType` only shows or hides it). Read from the headset's own service dump (`dumpsys activity service com.picoxr.systemui/.decor.SpatialDecorService`) and its code:
  - it draws the icon of the window's Activity (package and class): the Activity's own `android:icon`, else the app's; a plain dot (white at 56%, filling the slot) while it knows no class;
  - every window but the launch one is the SDK's `SpatialStubActivity`, so the app's manifest gives that Activity `@drawable/ic_window_dot`, the same dot. The globe's LaunchActivity keeps World Hop's icon. Confirmed worn by the human (2026-11-29: "Both look right", the dots and the onboarding's text).
- **The calendar on the right** (the human, 2026-11-29: "When choosing a date, the calendar view should appear on the right. Overlaying on top of the landmark window"). `domain/DatesSession` (app-scoped) holds the date panel; `ui/windows/search/DatesOverlay` shows it:
  - over the window on the globe's right, an Augment of that window, DATES_PANEL_LIFT (16 dp, PICO's depth for an Augment before its window) in front of it, so it goes wherever the window is moved: in the middle of the shelf, the preview (its volume's front) or the results, at the left of Trips, which is far wider. Each window calls `DatesOverWindow(spot)`; `platform/DatesSpot` picks (DatesSpotTest);
  - beside the globe, where the walk-through's cards sit (`TourLayout.beside`), with no window there;
  - nothing shows under the dock meanwhile, and the dates step's card, when Chupi can't show it, hangs there (`TourPlacement.UNDER_DOCK`).
  - EVT `dates_shown at=shelf|preview|search|trips|globe` (the results' code is `search`), and `dates_panel state=closed reason=globe`. Not yet seen worn.
- **No stretched text:** a system window resized to new content shows its old picture scaled into the new size for a few frames. Chupi's box went from 1248 × 1021 to 1248 × 482 px as the walk-through started (the headset's log, 2026-11-29). So its Augment keeps one size (TOUR_WELCOME_WIDTH × CHAT_WINDOW_HEIGHT, clear but for the box at its foot), and the card beside the globe is a new Augment for each card (`key(…, card)`).
- **The walk-through's last card** (the trip saved, or the browser opened) adds "Can't see Chupi later? Pinch Talk to Chupi, on the left." with the button's icon (`tour_talk_note`).
- **Ways it could be gone,** found reading the code (the human's own case left no log): the system closing the room with the globe still in front (nothing asks again until the globe goes to the back and returns); a new room attached before the old one said it went (fixed, `attach`); Chupi wanted again while our own close was on its way (fixed, `onRoomOpen`); the model failing to load (never retried); no geometry as it appears. The button recovers all of them.
- **EVT:** `chupi_summon source=button|debug result=call|close|switch_on|pending|recover settings_closed at absence`, `result=refused reason=walkthrough`, and `chupi_summon result=call when=shown` when a pending call goes; `chupi_presence state was absence gone_ms believed in_perch drawn_m` on a change; `chupi_tip side`; `chupi_dismissed with_window guiding` and `chupi_summon result=return`; `room_stage … reason=recover` and `perch_window … reason=recover`.
- **DBG:** `chupi_summon` (the button's path, the rule included) and `chupi_lose hide|room|close` (strands Chupi: hidden, or the room closed as the system closes it; `close` closes its volume as the player does). `dump_state` adds `chupi_presence chupi_absence chupi_dismissed walkthrough`.

**Chupi's offline trip finder (D56, 2026-11-28; the canvas row "Chupi — offline trip finder", boards 45–52; the human: "have chupy be available fully offline and without the need of AI capabilities. And ask basic questions to infer where you should go … a multi option questionnare").**
- **The human's choices:** a built-in guide of about 60 places that Claude drafts and the human reviews (docs/evidence/d56-finder/01_guide.md); how far, the weather and who's coming as extra questions; it starts at the walk-through's step 1, any pinch of Chupi and Talk to Chupi; only the picks window (boards 46–49's "Your first trip" panel isn't built); the AI chat switched off with its code kept for step 3 (a Convex sign-in gate in `uaybalam-website-tools`); answers and picks kept only while the app runs.
- **The guide** is `assets/finder/places.json` (version 1): the 22 landmark cities, with their shelf ids, and 38 more, each flying into one airport.
  - **Each place:** `id`, `name`, `country`, `iata`, `shelf`, `styles` and `who` (0–3 each), `months` (12 best-time scores 0–3, at least one 3), `snowMonths` (exactly when snow ≥ 2), `highs` (12 typical daily highs in °C: warm from 25, mild from 16, cool under), `peaks` (at most 3 windows `MM-DD`–`MM-DD` with what peaks; a window may wrap the year) and `pitch` (the card's line, ≤ 90).
  - **The rules** are `:core`'s `GuideCodec` (FinderConfig; path-prefixed errors), checked against airports.tsv and shelf.json (`BundledFinderGuideTest`).
  - **Loading:** `data/finder/AssetFinderGuide` decodes it on IO once the airports and the shelf load (`finder_guide_loaded places ms`). A broken file turns off only the finder (`finder_guide_failed`).
- **The questions** (`FinderReducer.STEPS`, 4):
  1. **From:** `HomeAirports.suggest` offers two airports: the trip's From, the recent searches' Froms, the time zone's city (the shelf city's first airport first), the zone's country's T1 airport nearest DefaultFocus, or the nearest T1 airport within 300 km. The app hands in the zone (`ZoneId.systemDefault()`) and its country (`android.icu.util.TimeZone.getRegion`, else the locale's), so `:core` stays pure. A choice sets the trip's From at once (`SelectSource.CHUPI`).
     - **Somewhere else opens a field in the box** (the human, 2026-11-28: "allow manual input … when clicking on somewhere else"; `FinderState.typingFrom`): a `SearchField` "Type a city or airport code" with a close icon, the shelf's search pattern.
       - After the dock's debounce, the dock's `AirportSearch` gives up to FROM_MATCHES (3) matches as chips, searched off Main (`FinderSession.fromTyping`).
       - The keyboard's search key picks as the dock's does (`AirportSearch.keyPick`: an exact code or the only match).
       - A pick, a home chip, its close icon or another step closes the field, and the keyboard goes with it.
       - A From that isn't a home chip shows as a picked chip in Somewhere else's place.
  2. **Who's coming** (`Company`) and **how far** (`Reach`: under 4 h, 4 to 8 h, anywhere).
  3. **What you love** (`TripStyle`, any number) and **the weather** (`WeatherWish`).
  4. **The months** or any time, and **how long** (`TripLength`: a long weekend, 3 nights from a Friday; a week or two, 7 or 14 nights from a Saturday).
- **The picks** (`:core`'s `FinderScorer`):
  - **Flight hours** = km / CRUISE_KMH (800) + GROUND_HOURS (0.5). A place under MIN_TRIP_KM (300 km) is a drive and is left out, the From's own city with it.
  - **The reach:** under 4 h widens to 6 h, 8 h, then anywhere; 4 to 8 h is a band, then ≤ 8 h, ≤ 12 h and anywhere, until there are PICKS (3). Chupi says so (`Ranking.relaxed`).
  - **The score** is a place's best month among those chosen: 0.35 style (half the best chosen style's score, half their mean; snow counts as the lower of its style score and that month's `snowMonths`), 0.30 season (the month's score, or its `snowMonths` when snow is chosen and higher), 0.15 weather (1 in the chosen band, 0.4 one band off), 0.10 who's coming and 0.10 length (a long weekend fully up to 4 h, nothing past 10 h; a week up to 12 h, nothing past 20 h). "Any" counts half. Ties go by distance, then id.
  - **Show me others** pages 3 at a time; **Somewhere closer** takes the 3 best places nearer than the nearest one shown, scoring at least CLOSER_SHARE (0.6) of the best.
- **The dates** (`TripDates.suggest`): stays from a Friday or a Saturday, starting LEAD_DAYS (14) out and back within TripConfig's 330 days, in the chosen months; ranked by the days inside a peak, then the month's season, then the date; DATE_OPTIONS (2) that don't overlap. With none of the chosen months bookable, the next good ones (`outsideMonths`). `BestTime.text` writes great months as "Mar – May, Oct – Nov".
- **The flow** is `:core`'s `FinderReducer`, pure (`FinderStep(state, effects, events)`): OFFER → ASK (steps 1–4, with Back) → PICKS → DETAIL → READY, and HINT for the walk-through's look-around. Edit answers goes back to step 1 with the answers kept; Pick again keeps only From. `domain/FinderSession` (app-scoped) runs it and carries out the effects (SetFrom, FocusFrom/To, OpenShelf, CloseBox, OpenPicks/ClosePicks, Preview, Show, ClearRing, SetUp). Nothing is stored.
- **Where it shows:**
  - **Chupi's box** while the chat is off (`ChatBubble`'s FinderBox, `ui/common/FinderContent`): each time the box opens outside the walk-through, the finder opens (`FinderAction.Open`) on the offer, or where it was ("Your picks are still here" once the picks window has closed). The box's Augment is focusable (C4's value), so Somewhere else's field takes the system keyboard.
  - **The walk-through's TO card in Chupi's box** (`TourContent`'s finder slot); the card beside the globe keeps D51's line. I know where I'm going and I'll look around open the shelf (HINT). Set up fills the trip, so the walk-through goes on by itself (to SEARCH).
  - **The picks window** (`ui/windows/picks/PicksWindow`, `chupi_picks`, Planar, PICKS_WIDTH 520 dp wide): one of `RightSpots` (`PICKS`, so it and the shelf, the preview, the fares and Trips close each other). The answers as chips, three cards (the landmark's picture or the globe tile, the name, the country and distance, the code, the pitch, "Best time" and `MonthBars`), and a detail view for a place without a landmark.
    - **As tall as what it shows** (the human, 2026-11-29: "This screen might need to dynamically change height based on how many entries are in the results"). It opens at PICKS_HEIGHT (780 dp). `ui/common/fitWindowHeight` lays the content out at its own height, from PICKS_MIN_HEIGHT (240 dp) to PICKS_HEIGHT, past which the list scrolls (its weight is `fill = false`). MainApp then pins the window to that height with `windowConstraints` (min = max), as the globe's side follows its level. The details with one date came to 397 dp, with two 469 dp; three picks stay at 780.
    - **While it resizes,** the content draws transparent until the window has the height, or for PICKS_FIT_WAIT_MS (1.5 s) at most. A resized system window can show its old picture scaled for a few frames (Chupi's box).
    - **On the emulator at 60 FPS** the window took each new height in 23–89 ms. The system keeps the window's center: one frame at the old top, one blank frame, then the window recentered. No squeezed frame showed in a recording at about 45 fps (docs/evidence/d56-finder/fit/). A window's first layout pass has no height yet (`window_dp=0`).
    - **EVT:** `window_fit id want_dp window_dp` (each new height), `window_size id h_dp ms` (the window has it, ms after the ask) and `window_fit_late id want_dp window_dp`.
  - **The landmark preview,** opened from the picks (`ShelfSession.previewFromPicks`): its card shows `ChupisDates` (the bars, `DateChoices`, Set up) until the trip's To is that airport, and its Back returns to the picks (`backToPicks`).
  - **The globe** flies to a place without a landmark and rings it (`FinderSession.ring`, merged in `GlobeViewModel.ringMarkers` with the shelf's).
- **Set up** is one trip change, `TripAction.SetUp(from, to, departure, returnDate, source)`: From, To, round trip and the dates, the passengers kept, logging `airport_selected` twice, `trip_type` and `dates_set`. Outside the walk-through the box then shows the Ready card: Not now, or Search (the dock's search).
- **The chat is off** (`ChupiChatConfig.CHAT_ON = false`): ChupiChat gets no answer source and no gate, so the app asks neither World Hop's gate nor PromptLayer nor Claude for Chupi; DBG `chupi_chat_source` and `chupi_gate` are refused (`debug_cmd_refused reason=chat_off`). `ChatBox` and D53/D54's code stay for step 3. The walk-through's done needs the finder's picks instead of the chat (`AppContainer`'s `tourDone`).
- **Chupi chirps each new line** (`ChupiChat.say`, TalkPhrases).
- **Privacy:** `chupi_privacy` and `about_privacy` say the finder works on the headset and sends nothing.
- **EVT:**
  - `finder_guide_loaded places ms` and `finder_guide_failed reason errors`;
  - `finder_state state=offer|ask|picks|detail|ready|hint step tour reason` and `finder_answer step value` (codes, never text);
  - `finder_picks ids count limit_h relaxed` and `finder_more kind=others|closer ids`;
  - `finder_tell id view=preview|panel options`, `finder_dates id option dep ret` and `finder_set_up id from to dep ret`;
  - `picks_window state=open|closed reason`, `chupi_box source result`, and `airport_selected … source=chupi`;
  - `finder_from_field state=open|closed reason=pick|close|step`, `finder_from_search chars count ms` (never the text) and `keyboard_closed reason=finder_field|finder_key`.
- **DBG:**
  - `finder start|next|back|others|closer|setup|see|edit|again|know|look|close|reset`;
  - `finder_answers "<from> <who> <how far> <styles,…> <weather> <months,…|any> <length>"` (all four steps, then the picks; e.g. `"SAN couple anywhere cities,food,history mild mar,apr week"`), `finder_tell <n>` and `finder_date <n>` (1-based);
  - `finder_ready search|not_now`, `finder_home <zone>` (`finder_home zone suggested`) and `picks_spot left|right|above|below|default`;
  - Somewhere else's field: `finder somewhere|close_from`, `finder_from "<text>"` (as typed), `finder_from_pick <n>`, `finder_from_key` (the search key) and `finder_field_focus` (the field takes the keys, for `input text`);
  - `dump_state` adds `finder finder_step finder_typing_from finder_picks finder_guide picks_window`.
- **Captures:** DBG `volume 0.25` shrinks the globe's window but not its sphere, which it then clips, so the globe disappears; side windows come into view. With `perch_spot below` (before the perch window opens: it opens the first time Chupi rests, about a minute after launch) Chupi's box sits under the title, and with `picks_spot right` the picks window beside it. `volume 1.42` shows the globe again but covers a perch placed beside the small window, so Chupi leaves it. A person can turn the emulator's camera: if the box is then off-camera, DBG `chupi_perch close` and reopen it with `perch_spot` toward where the camera looks (`left` when it's turned left).

**Offline mode and live mode (D57, 2026-11-29; boards 52–54; docs/PROGRESS.md D57).** The human: "I worry about Serp API requests and want to ensure I can still offer an offline experience", and "lets remember that it's part of the offline mode, there should be another mode where the live services can still work".
- **The human's choices:** a Live services switch in Settings, off on a fresh install (offline by default); the walk-through keeps its three steps, with "an offline version of "Plan your Days" with some premade plans of any suggestions chupy can provide"; boards first.
- **The switch:** Settings → Live services, the first group ("Live flight prices, travel guides, places and Plan my trip with AI. Uses the internet."), `AppSettings.liveServices` (prefs `live_services`, default false), `SettingsRepository.setLiveServices`. `AppContainer.live` (a StateFlow of the setting) drives the rest: `onLiveChanged` sets `NetworkGate.allowed`, closes the fares window going offline (`reason=offline`) and picks Plan my trip's source. Since D60 it turns on only with both API keys added (the D60 section).
- **No request while it's off** (Rules, project-specific):
  - `platform/NetworkGate` is checked right before every `openConnection`: SerpApiFareSource, LogoCache, DestinationHttp (Wikivoyage and SerpApi's places), PhotoCache, PlannerHttp (PromptLayer and Claude), ChupiGate and GateChatSource. Closed, the call fails as OFFLINE without connecting and logs `network_blocked kind host`.
  - The quiet paths keep the UI from getting that far: FareRepository's search and lookup return at once (`fares_skipped reason=offline`), DestinationRepository loads nothing and `placesOff()` is true, and LogoCache and PhotoCache serve memory and disk only, so cached logos, photos and destinations still show.
  - Book opens Google Flights in the browser, a link out.
  - On the emulator (2026-11-29), five offline launches logged no fare, destination, prompt, logo or photo request and no `network_blocked`.
- **Save plan** (boards 52 and 53):
  - **The dock:** offline, Search reads Save plan (`ic_gh_bookmark`), with the hint "Ready. Save plan keeps this trip in Trips." (`hint kind=ready_offline`). The dates button is 168 dp and the search 140 dp in both modes, so switching doesn't move the dock.
  - **Saving:** `SearchCoordinator.search` offline saves the trip as a plan (`savePlan`, source dock or chupi): a recent search, `SavedTripsRepository.savePlan(query)`, then as a saved fare. Trips opens on it (New) with "Plan saved to your trips" and Undo (it goes again); the same trip gets "Already in your trips"; past the maximum, the usual refusal.
  - **Chupi's Ready card** offline: "Save {from} → {to}, {dates} to your trips? You can book it from there." / Not now · Save plan / "Saving works offline. Booking opens Google Flights."
- **A plan** is a `SavedTrip` with no fare (`fare == null`, `isPlan`, `SavedTrip.plan`).
  - Its duplicate is another plan of the same trip (`SavedTrips.findPlan`); a plan and a fare of one trip can both be saved.
  - `SavedTripsCodec` writes it with `"plan": true` beside a placeholder fare (minutes 0, stops 0), so an older build shows it as a priceless fare instead of renaming the whole file as corrupt.
  - `PriceLine` gives it "Saved just now" or its save date.
- **In the Trips window:**
  - **A plan:** its card shows the Plan chip (the bookmark) in place of the price; its header ends "· Saved as a plan" and has no Book. Its Flights card (`TripsOffline`'s PlanFlightsCard) says "Not picked yet", Going and Coming back with "any flight that day", and Book on Google Flights (`FlightLinkBuilder`'s `q=` link, `saved_trip_booked link=search`).
  - **Offline, every trip** gets Overview | Plan my trip (no Things to do), and More has no Refresh price. The right column has Chupi's guide card when the destination is in the guide (the landmark picture, the pitch, Best time, the month bars with the trip's months lit, "From Chupi's built-in guide · works offline") in place of About. When you land has the guide's highs over the trip's months (°F with miles) and a peak inside the dates, the money and, for a fare saved earlier, the local time.
  - **Live,** a plan keeps its Flights card and the rest is today's.
- **Plan my trip offline** (board 54; the human's answer):
  - **The source:** `data/itinerary/GuideItinerarySource` (`guide = true`, `usesPlaces = false`) makes the plan at once from Chupi's ideas for the guide place at the trip's airport (`Guide.placeAt`), through `:core`'s `GuidePlanner`, in the plan schema's JSON. So ItineraryParser pins the trip home and caps the stops as it does Claude's (`plan_ready … model=chupi-guide source=guide`, about 10 ms). Each plan for a trip takes the next seed, so Plan again rearranges.
  - **A place without ideas:** "Chupi's guide doesn't cover {city} yet. Turn on Live services in Settings to plan it with AI." (`PlanFailure.NO_GUIDE`, `PlanStage.GUIDE`).
  - **The days** (`GuidePlanner.days`; D58 rebuilt them with meals, see "A fuller offline day"): Day 1 wants an afternoon and an evening idea, the trip home's day a morning one, the others a morning, an afternoon and an evening. A week wants more ideas than a place has, so `layout` spreads them in rounds: no day gets a second idea while a day that wants one has none. The trip home's morning and Day 1 choose first, and a day takes the part with the most ideas left for the days still wanting it. Seasonal ideas come first in their part, on days in their months; a part's ideas go to its days in order; a day left with nothing gets "Free day to explore {city}". A week comes out at about two ideas a day (Lisbon: 2, 2, 2, 2, 2, 1, 1, and a morning before the flight home), two weeks at one a day.
  - **The source follows the mode:** `ItineraryRepository.use(if (live) networkPlanner() ?: guidePlanner else guidePlanner)` on each change; `use` cancels a plan in progress, clears the plans in memory and bumps `revision`. Both sources save their plans, so stored plans show in either mode.
  - **The wording:** `ItineraryRepository.guide` (a StateFlow) tells the Plan tab. The ask card says "Chupi lays out your days from its built-in guide." with "Planned on this headset from Chupi's guide. Works offline.", and the board's footnote "From Chupi's built-in guide · works offline". A plan without flights says its dates instead of flights ("Your dates: …", "· from your dates", and the AI's copy).
  - **Add a stop** offline lists the guide's ideas, each marked with the day it's on, beside the field; a pick adds it as a text stop.
- **The ideas** were `assets/finder/ideas.json` version 1: 799 for the guide's 60 places, 12–16 each (D58's version 2 adds areas, meals and day trips).
  - **Each idea:** `title` (≤ 60 code points, one line, unique per place), `note` (≤ 40), `slot` (a time of day), `style` and, for a seasonal one, `months`.
  - **The rules** are `:core`'s `IdeasCodec`, checked against the guide (path-prefixed errors; FinderConfig's MIN_IDEAS 10 and MAX_IDEAS 20). `AssetFinderGuide` loads them with the guide (`ideas_loaded places ideas ms`); `ideas_failed reason errors` turns off only guide plans.
  - **The draft:** Claude wrote them for the human's review (`docs/evidence/d57-offline/01_ideas.md`, the unsure ones marked ⚑). BundledIdeasTest checks that a long weekend and a week to every place, in each season, get an idea every day.
- **The walk-through offline** (`TourCopy.offline`):
  - stage 2 is "Save your trip: Keep it in Trips, ready to book" and stage 3 "A day-by-day plan from Chupi's guide"; step 2's Ready says "Pinch Save plan to keep {city} in your trips.";
  - Save plan goes straight to the last card (`TourAction.PlanSaved`, `tour_done mode=plan`, `tour_saved`): "Your trip to {city} is saved! Pinch Plan my trip and I'll lay out your days from my guide. Book your flights from Trips when you're ready.", and Trips opens on Plan my trip. A duplicate plan moves it on too (`search.saved` fires for both);
  - the searching, fares and browser cards are live-only.
- **Privacy:** `about_privacy` starts "World Hop works offline unless Live services is on.", then what live mode sends.
- **`:core` additions.** `finder/`: Ideas (Idea, IdeasFile, IdeasCodec), GuidePlanner and GuideWeather; `Guide.ideas`, `placeAt`, `ideasFor` and `withIdeas`. `SavedTrip.plan` and `isPlan`, `SavedTrips.findPlan`; `PlanFailure.NO_GUIDE` and `PlanStage.GUIDE`; `TourMode.PLAN` and `TourAction.PlanSaved`; `AppSettings.liveServices`; FinderConfig's IDEAS_FILE, IDEAS_VERSION, MIN_IDEAS, MAX_IDEAS and GUIDE_MODEL.
- **EVT:**
  - `live_services on` (each change) and `settings_changed key=live_services`;
  - `network_blocked kind host`, kind `fares`, `logo`, `destination`, `photo`, `planner` or `chupi`; `fares_skipped reason=offline`;
  - `saved_plan_added id from to dep ret pax source=dock|chupi`, `saved_plan_duplicate id source` and `saved_plan_undone id`;
  - `ideas_loaded places ideas ms` and `ideas_failed reason errors`;
  - `plan_ready … source=guide`, `plan_failed … stage=guide reason=no_guide detail=loading|no_place|no_ideas`, and `plan_add_sheet … ideas`;
  - `tour_done mode=plan`, `hint kind=ready_offline` and `fares_window state=closed reason=offline`.
- **DBG:**
  - `live on|off`; offline, `search` is the dock's Save plan; `plan_saved_undo` is the toast's Undo on the selected plan; `dump_state` adds `live`.
  - **Before `live on`,** set `fares fake` and `destination fake` (it reloads the trip's destination at once); after it, `plan fake` (it picks the real planner when the keys are there). Then nothing reaches SerpApi, Wikivoyage or Claude.
- **Captures:** the Add a stop sheet takes more than 8 s to show on the emulator; wait about 20 s.

**A fuller offline day (D58, 2026-11-29; the human: "improve the offline planner, for example, breakfast, lunch, dinner entries").** D57's offline Plan my trip laid out only sights, about two a day.
- **The human's choices:**
  - meals are local picks per place, drafted by Claude for review, with plain lines when a long trip runs out;
  - five stops a day, as before: breakfast, a morning sight, lunch, an afternoon sight, dinner; sunset and night ideas go on lighter days;
  - check-in on Day 1 and check-out before the trip home; Day 1 starts after the landing for a trip saved with a flight;
  - meals near the day's sights, so every idea and meal has an area;
  - board 54 redrawn from a real plan.
- **The days** (`:core`'s GuidePlanner). The planner holds each day to MAX_STOPS_PER_DAY counting the flights the parser pins, so the parser drops nothing (GuidePlannerTest's property test, over 1–14 days, every landing and three seeds):

  | Day | Its stops |
  | --- | --- |
  | Full | breakfast, morning sight, lunch, afternoon sight, dinner; an evening sight only where those run out |
  | Day trip | breakfast, the trip, lunch in its town, dinner |
  | Day 1, from L (the landing's time of day, or DAY_ONE_FROM afternoon) | check-in, then by priority dinner, afternoon sight, lunch, evening sight, breakfast, morning sight: those that fit after L, at most DAY_ONE_STOPS. A night landing: check-in only |
  | Trip home | breakfast, morning sight, check-out (CHECK_OUT_AT) before the pinned flight |
  | Day 1 as the trip home | lunch and an afternoon sight that fit |

  - **Order:** each meal has one time (breakfast morning, lunch midday, dinner evening). Items are written check-in, breakfast, morning sight, lunch, afternoon sight, evening sight, dinner, check-out, then sorted by slot, stably: a sunrise before breakfast, a sunset before dinner, a night sight after it.
  - **Day trips:** from DAY_TRIP_FROM_FULL_DAYS full days, one per FULL_DAYS_PER_DAY_TRIP (rounded up), spread, rotated by seed and in season; never Day 1 or the trip home.
- **Choosing:**
  - **Sights:** D57's fair `layout`; a day's second sight prefers the first one's area (a seasonal idea still wins); Day 1's sights are at or after L; a full day with none gets "Free day to explore {city}".
  - **Meals:** breakfast follows the morning sight's area; lunch the morning's, else the afternoon's (a day trip's town on its day); dinner the evening's, else the afternoon's, else the morning's (not a day trip's). Each is a pick in that area, else a pick that works anywhere (not for a day trip's lunch), else a plain line: "A café near where you stay", "A bite in {area}" or "A bite nearby", "A table in {area}" or "A table in {city}". A meal's title never names the meal; the card does.
  - **Seeds** rotate every pool, so Plan again rearranges; one seed gives one plan.
- **A meal on a stop:**
  - `ItineraryStop.meal` (`Meal`: BREAKFAST, LUNCH, DINNER). The planner's JSON adds `meal` (`ItinerarySchema.MEAL`, outside Claude's schema); the parser reads it and ItineraryCodec stores it, an unknown code reading as none. Older builds ignore it.
  - Cards say "Breakfast", "Lunch" or "Dinner" in place of the time of day while the stop is in its meal's part of the day (`shownMeal`): a lunch dragged to the evening reads "Evening", and Undo brings the label back.
- **Add a stop, offline:** Chupi's ideas read "Lunch · Alfama · {note} · In your plan · Day 2". A pick lands at its own time of day (`NewStop.FromGuide`, `PlanEditor.onAddIdea`), and the column scrolls to the new card. Typed text and places keep D39's end of day.
- **The ideas, version 2** (`assets/finder/ideas.json`): `areas` per place, and ideas with `area`, `meal` and `dayTrip`: 869 sights (13–16 a place; 66 day trips in 48 places) and 1,007 meal picks (15–18 a place; 558 work anywhere) in 454 areas (5–10 a place). Three agents drafted them from v1 for the human's review (`docs/evidence/d57-offline/01_ideas.md`, 50 lines flagged ⚑); every v1 idea came back, reworded or turned into a meal.
  - **IdeasCodec's rules** (FinderConfig): MIN_AREAS–MAX_AREAS areas of at most MAX_AREA, each with a sight; MIN_SIGHTS–MAX_SIGHTS sights, each with an area, at most MAX_DAY_TRIPS day trips (each starting in the morning); MIN_MEALS–MAX_MEALS picks of each meal at its slot, at least MIN_ANYWHERE_MEALS of them year-round with no area.
  - **BundledIdeasTest** adds the part minimums (MIN_MORNING_SIGHTS, MIN_AFTERNOON_SIGHTS with MIN_AT_AFTERNOON, MIN_EVENING_SIGHTS), that no meal title names its meal, that a long weekend in any season has two sights (or a day trip) each full day and real picks for its meals, that a week has a sight every day, and that the parser keeps every stop at any landing.
- **The tool:** `tools/finder_ideas/build_ideas.py` (standard library; Commands, Tools) exports v1, checks drafted place files, merges them into `ideas.json`, writes the review page `docs/evidence/d57-offline/01_ideas.md` (⚑ first) and self-tests the committed file. Three agents drafted the place files in the git-ignored `tools/input/finder_ideas/`.
- **`:core` additions:** `Meal`, `ItineraryStop.meal` and `shownMeal`, `ItinerarySchema.MEAL`, `PlanFacts.landing`, `NewStop.FromGuide`; `Idea.area`, `meal` and `dayTrip`; GuidePlanner's `Kind`, `Item`, `Frame` and `frames`; FinderConfig's D58 numbers.
- **EVT:** `ideas_loaded places sights meals ms`; `plan_stop_added … kind=idea meal`; `plan_edit_refused … reason=no_idea`.
- **DBG:** `plan_add D idea:<n>` (the trip's nth idea in Chupi's guide, as Add a stop lists them).

**World Hop in Simplified Chinese (D59, 2026-11-29; the human: "Help me translate the app to Chinese").**
- **The human's choices:**
  - Simplified Chinese only (zh-Hans), with 你;
  - everything, airports too: every screen, Chupi's guide and its ideas, and Chinese airport and city names on the globe and in search;
  - the headset's language, plus Settings → Language (System · English · 简体中文);
  - World Hop and Chupi keep their names, and Taiwan, Hong Kong and Macau, named as places, are 中国台湾, 中国香港 and 中国澳门;
  - Things to do (live mode) stays English: its categories read Google's English place types;
  - a changed English text fails the tests until its Chinese is updated.
- **Defaults in the approved plan:** Google 航班, Google 地图 and 维基导游; Chinese airport names are searchable in the English app too, but shown only in Chinese; a system language change restarts World Hop.
- **What stays English or Traditional:**
  - a Traditional-Chinese headset (zh-TW, zh-HK) gets English;
  - the PICO keyboard, the window bars, system dialogs and SpatialUI's own few strings follow the headset;
  - a plan, and what a saved fare got from Google (its city, its airlines), keep the language they were made in;
  - text only sent to services (the Google Flights `q=` query, Claude's prompt) stays English.
- **Language and region apart** (`platform/AppLocale`, `LocalAppLocale`, read once per process):
  - **The UI's language** is the resources Android chose. `ui_language` reads `en`, or `zh-Hans` in `values-b+zh+Hans`, which matches zh-CN, zh-SG, a bare zh and a per-app zh-Hans (`res/xml/locales_config.xml` lists en and zh-Hans, through `android:localeConfig`).
  - **The region** is the headset's first system locale's country (`LocaleManager.systemLocales`), else its time zone's (android.icu).
  - **Formatting** uses `AppLocale.locale`, the UI's language in the headset's region ("zh-Hans-US"). Currencies, Google's `gl`, the km or mi default and the globe's first focus follow the region, so 简体中文 on a US headset keeps dollars and miles. UI code reads `LocalAppLocale.current.locale` (or `AppContainer.locale`), never `Locale.getDefault()`.
  - **`:core`'s `l10n/`:**
    - `UiLanguage` (EN, ZH_HANS): `resolve` walks a locale list as Android's resources do, so [ja, zh-Hans] is Chinese and zh-TW is English (L10nConfig.HANT_REGIONS);
    - `LanguageChoice` (SYSTEM, EN, ZH_HANS): `tags(region)` is LocaleManager's list with the region kept ("zh-Hans-US"), so code that reads `Locale.getDefault().country` (SpatialUI's date picker, `Currency`) still gets it.
  - **No prefs key:** LocaleManager's per-app locales hold the choice, so Settings and the system agree.
- **Settings → Language** (`SettingsWindow`'s LanguageGroup, after Live services; shown while `L10nConfig.ZH_ENABLED`):
  - a SegmentRow, System · English · 简体中文 (the two languages named in themselves);
  - another choice asks first: `LanguageDialog`, PICO's AlertDialog on `OnSystemGlass`, "Restart in 简体中文?" with Cancel and Restart.
- **The restart** (`platform/AppRestart`, `platform/RestartActivity`). PICO's shell, found on the emulator:
  - a launch started from the dying process is attached to it and removed with it ("Already Exists in BG", then "app died, no saved state");
  - an app's tasks go when its main process dies;
  - a window opened from an Activity closes when that Activity's process dies.

  So the restart runs in four steps:
  1. **The globe closes** (`closeGlobe(restart)`, which closes the other windows).
  2. **The stores flush,** RESTART_CLOSE_WAIT_MS later (`AppContainer.flushStores()`: trip.json's debounce, saved trips, recents and plans; each store has `flush()`), for at most RESTART_FLUSH_TIMEOUT_MS.
  3. **The locales are set and the helper starts,** in one main-thread step. `RestartActivity` runs in its own `:restart` process (Theme.NoDisplay, not exported, no history, not in recents); GlobeHopApp skips its startup there.
  4. **The helper relaunches.** It kills the old process and polls `runningAppProcesses` every RESTART_POLL_MS (at most RESTART_DEATH_WAIT_MS) until it's gone. Then it starts LaunchActivity from `applicationContext` (`Intent.makeRestartActivityTask`), finishes, and leaves its process for the system to reclaim. If the helper never runs, the old process kills itself RESTART_DEATH_WAIT_MS + RESTART_HELPER_WAIT_MS after starting it (`step=helper_missing`).

  `GlobeHopApp.onConfigurationChanged` restarts the same way (`reason=system`) when the language or region World Hop would show changes: a per-app language set from outside (`cmd locale set-app-locales`, or a system App languages page) or a new headset language. On the emulator, the new process started within a second each time (the helper waited about 50 ms), and the globe was ready about 7 s later, as at any launch.
- **English that was built into code is now parameters:**
  - **The offline planner:** GuidePlanner takes `GuideLines`, its eight fixed lines, which the app builds from the `guide_*` strings (English by default). Ideas keep their English title as `Idea.key` and their English `area` as the match key, and show `areaLabel` (`shownArea`).
  - **Months:** BestTime takes a `RangeStyle`: EN's " – " and ", ", ZH's "–" and "、" (3月–5月、10月–11月).
  - **Separators and distances:** `list_separator` (", ", in Chinese "、") and `dot_separator` (" · ") are strings, read through TripsParts' `listSeparator()` and `dotSeparator()`; IATA and flight-number lists keep ", ". Distances go through `distanceText()`.
  - **Dates:** the dock (PATTERN_SHORT_DAY), the date panel (PATTERN_DAY) and the recents (PATTERN_DATE) take the locale's own patterns from skeletons.
  - **Chupi's chirps:** TalkPhrases counts ChupiChatConfig.CJK_CHARS_PER_WORD (2) Han characters a word, and Chinese closing marks.
  - **Fares:** `FareQuery.of(draft, language, region)`; `L10nConfig.googleHl` turns zh into Google's zh-CN in SerpApiFlights and GoogleFlightsItinerary.
  - **The places search:** DestinationConfig's PLACES_QUERY ("Things to do") and PLACES_LANGUAGE ("en"), no longer a string.
- **Search keeps Chinese** (`:core`'s TextNorm and AirportSearch). PRD FR-02's normalization changed; the PRD itself stays unchanged, as with every decision since D1.
  - **TextNorm** is NFKD with marks and modifier letters dropped, a fold map (ø ł ı æ œ đ ð þ ß ħ), and every letter and digit kept, so Han survives and ＳＥＡ reads "sea". TextNormGoldenTest holds the 85 reviewed Latin names whose form changed (`core/src/test/resources/textnorm_changes.tsv`).
  - **A query with a Han character** (`TextColumns.hasHan`) searches the Chinese in either UI language, in this order:
    1. the city exactly;
    2. an alias exactly;
    3. a city or alias prefix;
    4. the name's prefix;
    5. the country's prefix;
    6. the query inside the name or city, from SearchConfig.MIN_HAN_SUBSTRING (2) characters.

    Ties go by tier, the city's length, then IATA. LandmarkShelf matches a Han query against the shelf's Chinese.
- **The airports' Chinese names** (`assets/data/airports.zh-Hans.tsv`):
  - **The file:** `iata city name aliases`, aliases separated by `|`; `:core`'s `airports/LocalName` and `AirportNamesCodec`; `Airport.local` with `cityIn`, `nameIn` and `countryIn(language)`.
  - **Built by** `tools/build_airports.py --zh-names` (`tools/airport_names_zh.py`), offline, from two committed sources:
    - the snapshot `tools/l10n/data/wikidata_airports_zh.jsonl`: Wikidata (CC0) labels, the places each airport serves (P931), ICAO and IATA, coordinates and Chinese Wikipedia sitelinks; Chinese Wikipedia's mainland titles (`varianttitles`); and each Traditional label's mainland form from Chinese Wikipedia's converter (parse, `variant=zh-cn`; 3,089 labels in 39 requests);
    - the reviewed overrides `tools/l10n/data/airport_names_overrides.zh-Hans.tsv` (NRT, TPE, SJD and IBR).
  - **The join:** an airport is joined through OurAirports' Wikipedia link (4,083), then ICAO (19), then IATA (9); 22 have none.
  - **The name** is the first that passes the script check (GB2312 plus `tools/l10n/data/rare_hans.txt`, and none of `mainland_names.tsv`'s Taiwan or Hong Kong forms), in this order: the zh-cn label, zh-hans, the mainland title, zh-sg or zh-my, a converted label, then the zh label (flagged). A bare place name gets 机场.
  - **The city** is the served place whose English matches OurAirports' town, else the first (flagged), with CITY_FIXES (东京都 is 东京). The other served places become aliases (at most MAX_ALIASES, 3).
  - **Counts:** 3,109 of 4,133 airports named, 1,128 of the 1,151 large ones.
  - **The review page** is `docs/evidence/d59-zh/02_airports.md`: the flagged rows by kind, the large airports first in each, then every T1 airport with Chinese Wikipedia's title where it isn't the name chosen. The meta is `airports.zh-Hans_meta.json`. About credits it (`credit_airport_names`).
  - **Countries:** ICU's zh-Hans names (`l10n/CountryNames`), with L10nConfig.COUNTRY_NAMES_ZH for TW, HK and MO.
  - **Shown when drawn:** a name that comes from an IATA code (the Trips header, the pinned flights, rows) is looked up when shown, so a saved trip reads Chinese too.
- **Chupi's content in Chinese** (`:core`'s `l10n/Overlays`, `Translation`, `OverlayReport`, `SourceHash`):
  - **The files:** `finder/places.zh-Hans.json` (name, country, pitch, what peaks), `finder/ideas.zh-Hans.json` (each idea's title and note by place and English title, and the areas' labels) and `landmarks/shelf.zh-Hans.json` (cities' names, place lines and airport labels, landmarks' names, facts).
  - **The format:** each is `{"version": 1, "language": "zh-Hans", …}` with every text as `{"zh", "src"}`, `src` being the first 8 hex digits of SHA-256 over the English.
  - **Laid over the English only in Chinese,** by AssetFinderGuide and AssetLandmarkRepository. A text an overlay lacks stays English, and a broken overlay leaves its content English (`l10n_failed`).
  - **The English stays the key** wherever code matches text: the planner's areas, HomeAirports, Wikivoyage titles, and Add a stop's "In your plan" (through `Idea.key`). The shelf's model carries `nameZh`, `placeZh` and `labelZh`, read through `shownName`, `shownPlace` and `shownLabel`.
- **Live mode in Chinese:**
  - **Fares** ask with `hl=zh-CN`; the currency and `gl` come from the region.
  - **Wikivoyage** tries zh.wikivoyage.org with `Accept-Language: zh-cn` (WIKIVOYAGE_VARIANTS), under the airport's Chinese city, Google's city and the Chinese aliases, then English Wikivoyage under the English city.
  - **Things to do** stays `hl=en`.
  - **Plan my trip's** `language` is the tag (zh-Hans-US), so Claude writes the plan in Chinese.
- **The looks** (`GlobeHopTheme`'s `Typography.forCjk()`, UiConfig.CJK_*):
  - **The fonts:** Inter stays for Latin, and Han falls back to the system's PICO Sans SC. No PICO font is bundled.
  - **In Chinese:**
    - every role up to CJK_MEDIUM_MAX_SP (17 sp) is Medium, so Han draws in PICO Sans SC Medium, not a heavy or faked bold;
    - larger SemiBold is Bold;
    - no role is under CJK_MIN_SP (12 sp);
    - bodyLarge and bodyMedium take their multiline line heights.
  - **The globe's labels** (`ecs/LabelTypeface`) are Inter Medium in Chinese, Bold otherwise; LabelAtlas and MarkerAtlas measure and draw with it, so a planned label's width is its drawn one.
- **The strings:**
  - **The file:** `values-b+zh+Hans/strings.xml` is written by `tools/l10n/build_l10n.py`: 531 strings and 18 plurals, `other` only.
  - **Not translated:** `app_name`, the languages' names and format-only strings are `translatable="false"`; the debug strings carry `tools:ignore="MissingTranslation"`.
  - **Hashes:** each string's English hash is in `tools/l10n/data/strings.zh-Hans.src.tsv`.
- **The translation tool** (`tools/l10n/build_l10n.py`, standard library; its README has the translator's rules; Commands, Tools):
  - **What it does:** it exports drafts, checks them and merges them over the committed Chinese. Seven agents drafted 3,919 entries, and the review page is `docs/evidence/d59-zh/03_review.md`, ⚑ first.
  - **Its rules:**
    - one entry per key, with a fresh hash;
    - the same placeholders and every digit run;
    - plurals in `other` only;
    - Simplified only: GB2312 or `rare_hans.txt`, no kana, no full-width Latin, none of `mainland_names.tsv`'s Taiwan or Hong Kong forms;
    - protected tokens kept (World Hop, Chupi, IATA codes, credits);
    - no leftover English in a string;
    - the overlays' column limits (a Han character is two columns);
    - unique idea titles per place, and no meal's name in a meal pick's title;
    - the glossary's `must` terms (`tools/l10n/glossary.zh-Hans.tsv`).
- **Tests:**
  - **The app's:**
    - BundledChineseTest checks, among other things:
      - every string complete and fresh, with its placeholders, digits, GB2312 characters and one plural form;
      - locales_config;
      - the overlays complete, fresh and within their limits;
      - the shelf agreeing with the guide;
      - an offline Chinese plan with Han on every stop for all 60 places;
      - T1 names at 90% or more, with HND 东京 and PEK 北京;
    - GuideLinesStringsTest;
    - `l10n/StringsXml` decodes strings.xml as the tool does.
  - **`:core`'s:** OverlaysTest, AirportNamesCodecTest, AirportSearchHanTest and TextNormGoldenTest, and additions to GuidePlannerTest, BestTimeTest, TalkPhrasesTest, FareQueryTest, GoogleFlightsItineraryTest and LandmarkShelfTest.
- **The landmark editor:** `add` takes `--name-zh` and `--fact-zh`, and for a new city `--city-zh`, `--place-zh` and `--label-zh`. It writes them to `shelf.zh-Hans.json` with their English's hashes and lists what's left untranslated. The `globehop-add-landmark` skill asks for the Chinese.
- **`:core` additions:**
  - `l10n/`: UiLanguage, LanguageChoice, TextColumns, SourceHash, CountryNames and Overlays;
  - `airports/LocalName` (AirportNamesCodec) and `config/L10nConfig`;
  - GuideLines, RangeStyle, `Idea.key` and `areaLabel`;
  - SearchConfig.MIN_HAN_SUBSTRING, AirportConfig.ZH_NAMES_ASSET, FinderConfig's and ShelfConfig's ZH files, and DestinationConfig's PLACES_QUERY, PLACES_LANGUAGE and WIKIVOYAGE_VARIANTS.

  This is an addition to §5.3's packages.
- **EVT:**
  - `app_locale ui region tag choice system` (each start) and `app_locale_changed ui region was_ui`;
  - `language_set from to tags source=settings|debug` (`result=unchanged` when it changes nothing);
  - `app_restart reason=language|system step=close|relaunch flushed`, `step=helper_missing`, and the helper's `app_restart step=launch waited_ms`;
  - `l10n_loaded file entries missing stale ms` and `l10n_failed file reason errors`;
  - `airports_loaded … zh` (the airports with a Chinese name), `airport_names_failed reason` and `airport_names_skipped count`.
- **DBG:**
  - `language system|en|zh` is Settings' choice without the dialog (`zh` is refused while ZH_ENABLED is false: `debug_cmd_refused reason=zh_off`);
  - `dump_state` adds `lang region app_locales system_locales`;
  - the system's `cmd locale set-app-locales com.uaybalam.worldhop --locales <tags>` is a change from outside.
- **Captures:** Chupi's box, the picks window and Trips open outside the emulator camera's view; D56's captures have the DBG spots that bring them in.

**Your own API keys, and Plan my trip's prompt in the app (D60, 2026-11-30; the human: "start removing the .env api keys … having the user be the one to provide it in the settings menu … keep the current system prompts we added locally in the app instead of relying on prompt layer").**
- **The human's choices:**
  - the keys are encrypted on the headset with an Android Keystore key, kept out of backups and never logged, and Settings shows only their last 4 characters;
  - each key gets a free check when it's saved;
  - only Plan my trip's prompt moves into the app. Chupi stays offline: its chat (off since D56) and its gate, which still reads PromptLayer server-side, are untouched.
- **No key in the APK.** `app/build.gradle.kts` reads only `CHUPI_GATE_URL` from `.env`, which isn't a key. ApiKeysOffTheApkTest fails if a `*_API_KEY` or `PROMPTLAYER*` BuildConfig field comes back. A developer's own `.env` keys are simply no longer read.
- **Plan my trip's prompt** is `:core`'s `itinerary/BundledPlanPrompt`.
  - **The text:** PromptLayer's live version 3 (fixture `promptlayer/template_live_v3.json`), with only "GlobeHop" made "World Hop".
  - **The settings:** none, so `prepare` applies DEFAULT_MODEL, DEFAULT_EFFORT and DEFAULT_MAX_TOKENS, as the live template got. The version, `ItineraryConfig.PLAN_PROMPT_VERSION` (4), is saved with each plan and logged as `plan_requested prompt`.
  - **The request:** `NetworkItinerarySource(template, claude)` prepares it and calls Claude. BundledPlanPromptTest checks that the request is the live one but for the name and the version.
  - **Gone:** PromptLayerSource, `PromptLayerTemplates.url`, `headers` and `body`, `PlanFailures.promptLayer`, `PlanCapture.onTemplate`, and ItineraryConfig's PromptLayer URL, name, label and cache. `parse`, `render`, `prepare` and PROMPTLAYER_PROVIDER stay for Chupi's gate contract (ChatTemplates, GateAskTest).
  - **The docs:** `docs/prompts/plan_my_trip_prompt.md` is the prompt's contract.
- **The keys** (`:core`'s `keys/`, `config/ApiKeyConfig`):
  - **`ApiKind`:** SERPAPI (fares and Things to do) and ANTHROPIC (Plan my trip).
  - **`ApiKeyText.normalize`:**
    - strips the whitespace around a key and one pair of quotes;
    - refuses it when empty, when any character left is outside ASCII 0x21–0x7E, or outside 20–200 characters. A CR, LF or non-ASCII character in an HTTP header makes HttpURLConnection throw with the key in its message;
    - an Anthropic key without `sk-ant-` gets a warning only.
  - **`KeyBlob`:** the stored form, `v1:<iv>:<ciphertext>` in Base64.
  - **`KeySlot`:** per service, what Settings shows (set, the last 4, the check, the searches left, unreadable), never the key. Its generation counts saves and removals, so a slow check of an old key can't overwrite a new one's state; its `toString` leaves out the last 4.
- **Storage** (`data/store/`):
  - **`KeystoreCipher`:**
    - AndroidKeyStore alias `worldhop_api_keys_v1`, AES-256-GCM;
    - no StrongBox and no user authentication;
    - the Keystore picks the IV, and the AAD is the service's code, so a blob opens only in its own slot;
    - the key is made on the first save, so an install with no keys never touches the Keystore.
  - **`PrefsApiKeyStore`:** its own prefs file, `globehop_keys`, holding the blobs and each check's result, time and searches left.
  - **Backups:** `res/xml/data_extraction_rules.xml` (cloud-backup and device-transfer) and `backup_rules.xml` exclude it.
  - **An unreadable blob** (after a restore or Clear data, or an invalidated key) is deleted, logs `api_key_unreadable`, and Settings says "Enter it again". A Keystore key that stops working at a save is made again, and the other service's key, still in memory, is stored again with it.
- **`domain/ApiKeysRepository`** (app-scoped):
  - It reads and decrypts the keys once at startup on IO, and holds them only in a private map. `secret(kind)` serves the services that send them.
  - Its `state` (KeysState) is what Settings shows. Keys never enter AppSettings or SettingsRepository, which log values.
  - **`save`:** with NetworkGate open it checks first, and a wrong key (401) isn't saved. Offline it saves unchecked.
  - **Rechecks:** a key saved offline, or whose check didn't answer, is checked once Live services turns on, once per process (`onLiveChanged`).
  - **`remove` and `check`.**
- **The free checks** (`data/fares/SerpApiAccountCheck`, `data/itinerary/ClaudeKeyCheck`, through `PlannerHttp.get` on `NetworkGate.KEY_CHECK`):
  - **SerpApi's `account.json`:** free, and it gives `total_searches_left`. Its answer also holds the key and the account's email, so only the counts are read.
  - **Anthropic's `GET /v1/models?limit=1`:** no tokens, with `anthropic-version` and no beta header.
  - **`:core`'s `KeyCheckResult`:**
    - VALID, or NO_SEARCHES_LEFT at 0;
    - REJECTED for a 401 or `authentication_error`; it isn't saved;
    - REFUSED_ACCESS for a 403;
    - BUSY for a 429, a 5xx, a 529 or a timeout;
    - OFFLINE when there's no connection or the gate is closed;
    - UNREADABLE for an answer it can't read.

    BUSY, OFFLINE and UNREADABLE are checked again later.
- **Wiring** (`platform/AppContainer`):
  - **Fares and places:** the fares start with no source. Each change of the SerpApi key's generation, once the keys are read, runs `fares.use(serpFareSource(), "key")` (`fares_cleared reason=key` closes the fares window) and `destinations.use(destinationSource())`. A first read without a key logs `fares_skipped reason=no_key`.
  - **`placesOff()`:** `NetworkDestinationSource(wikivoyage, serpApi: SerpApiPlacesSource?)` has `placesOn = serpApi != null`, and `DestinationRepository.placesOff()` is `source?.placesOn != true || !live()`, no longer the fares' source. TripsViewModel's `placesOff` is a StateFlow of live, the keys and the destinations' revision.
  - **The planner** follows `combine(live, the Anthropic key's generation)`: Claude with both, else Chupi's guide. A new key cancels a plan in progress.
  - **`onLiveChanged`** opens NetworkGate first, then calls `apiKeys.onLiveChanged`.
- **Settings → Your API keys** (KeysGroup, right under Live services):
  - **The rows:** SerpApi ("Flight prices and Things to do") and Anthropic ("Plan my trip with AI (Claude)"). Each shows "•••• 1a2b" over its check ("Works · 212 searches left", "Not checked yet", "Not accepted", "Couldn't check"), or "Not added", or "Enter it again".
  - **The footnote:** "Live services use your own keys. They stay on this headset, encrypted, and each goes only to its own service. Searches and plans count against your accounts."
  - **KeySheet** is PICO's `Sheet` in `OnSystemGlass`, like Add a stop (no input in an AlertDialog):
    - what the key is for;
    - a masked TextField (`PasswordVisualTransformation`, `KeyboardType.Password`, Done saves), with Show and Paste;
    - the line under it: a refusal, the `sk-ant-` warning, or "Live services is off, so World Hop checks the key when you turn it on";
    - Get a key, which opens `ApiKeyConfig`'s key page in the browser through `SearchCoordinator.openKeyPage` (a link out, so it works offline);
    - Remove, which arms on the first tap and removes on the second;
    - Save, which reads Checking… while it runs.
  - **The typed key** lives only in SettingsViewModel's `keyDraft`: not saveable, not in a data class, never prefilled, and wiped when the sheet or the window goes. Paste reads ClipboardManager and logs only whether there was text.
- **Live services needs both keys** (the human's choice, 2026-11-30):
  - **The rule:** `KeysState.liveReady` (`:core`'s `LiveGate`, `ApiKeyConfig.LIVE_NEEDS`) means both keys added, checked or not: a check can't run while Live services is off.
  - **`AppContainer.live`** is the setting and `liveReady` together, so nothing goes out while a key is missing, even before the keys are read.
  - **Switching off:** a collector in `start()` turns the setting off when it's on without both keys (an install from before D60, or a key removed; `live_services_off reason=no_keys`). The user turns it on again once both are added.
  - **Settings:** the switch is grayed out (`LocalDisableAlpha`, not clickable, `Switch(enabled = false)`) with `live_switch_needs_keys`, "Add your SerpApi and Anthropic keys below to turn this on.", until both are added.
  - **Refusals:** `onLiveServices(true)` refuses without both keys (`live_services_refused reason=no_keys`), and so does DBG `live on`.
- **Missing and wrong keys:**
  - **No SerpApi key:** Search opens the browser, as without fares; Things to do says "Add your SerpApi key in Settings to see places here." Since the gate above, this shows only when a debug build swaps sources.
  - **No Anthropic key:** Chupi's guide plans, and the Plan tab says to add the key (`plan_guide_note_key`, `plan_ask_body_guide_key`, `plan_no_guide_key`; `live && planGuide`).
  - **A wrong key:** "SerpApi didn't accept your key. Check it in Settings." and "Claude didn't accept your key. Check it in Settings."
  - **Reworded:** `about_privacy`, `credit_plans` and `live_switch_detail`.
  - **Chinese:** all of it through `build_l10n.py`; `sk-ant-` is a protected token.
- **On the emulator,** with made-up keys only (`docs/evidence/d60-keys/`):
  - the Keystore round trip across an app restart and an emulator restart;
  - SerpApi and Anthropic rejecting made-up keys (614 and 243 ms);
  - an OFFLINE check while the emulator's DNS was down;
  - no key in any log buffer.
- **Not yet seen:**
  - real keys in the app;
  - Paste and the password keyboard on the headset;
  - the Keystore on the headset.
- **EVT** (no key material, not even the last 4):
  - `api_keys_loaded serpapi anthropic ms` (set, none or unreadable), `api_key_unreadable kind reason` and `api_key_store_failed kind reason`;
  - `api_key_checked kind result ms searches_left`;
  - `api_key_saved kind checked warnings`, `api_key_refused kind reason` and `api_key_removed kind`;
  - `key_sheet state kind`, `key_paste result` and `key_page_opened kind ok handler reason`;
  - `fares_cleared reason=key`, `fares_skipped reason=no_key` (after the keys are read), `plan_requested … prompt`, and `network_blocked kind=key_check`;
  - `live_services_off reason=no_keys` and `live_services_refused reason=no_keys`.
- **DBG:**
  - **`api_key serpapi|anthropic <key>`:** only as a provider call from the shell or root (`adb shell content call --uri content://com.uaybalam.worldhop.debug --method api_key --arg 'serpapi <key>'`). It goes straight to ApiKeysRepository, and is logged `arg=<redacted>`. The broadcast receiver and the command flow refuse it, since both entry points are exported.
  - **`api_key_clear <kind>` and `api_key_check <kind>`.**
  - **`live on`** needs both keys, as Settings' switch does (`debug_cmd_refused cmd=live reason=no_keys`). To test live mode with fakes, add made-up keys with `api_key` (and `key_check fake`) first.
  - **`key_check fake|real`:** FakeKeyChecker answers without a request. A key containing "reject" is wrong, "busy" busy, and "none" a SerpApi account with no searches left; any other works, with 212 searches.
  - **While Settings is open:** `key_sheet serpapi|anthropic|close`, `key_draft "<text>"` (made-up keys only: the argument is logged), `key_save`, `key_remove` and `key_reveal`.
  - **`dump_state`** adds `key_serpapi`, `key_anthropic`, `key_check_serpapi`, `key_check_anthropic` and `key_check_source`.

**Phase 3 memory.**
- **Files.** `filesDir/trip.json` (DATA-03) and `filesDir/recents.json` (DATA-04) through `:core`'s TripCodec and RecentsCodec. Writes go to `*.tmp`, fsync, then an atomic move (`data/store/JsonFile`). A file that doesn't parse is renamed `*.corrupt-<epochMs>` and reads as empty.
- **Prefs.** `globehop_prefs` (DATA-05) holds `provider`, `auto_rotate`, `reduce_motion`, `label_scale` (float) and `units` (absent → D-22), plus `landmarks` (D37), the tour's `tour` (D44, its own PrefsTourStore) and `live_services` (D57, absent → off). Every store call runs on Dispatchers.IO, `getFilesDir` and `getSharedPreferences` included, so StrictMode stays quiet.
- **Startup** (`AppContainer.start()`, after the debug hooks install, so a debug-fixed date applies):
  - the trip is restored as soon as trip.json is read, through TripRules.sanitize;
  - once the airports load, `dropUnknownAirports` clears a code the data lacks, and the globe faces From or the D-19 default.
  - Restoring doesn't wait for the airports, because waiting put `trip_restored` 123–150 ms after `airports_loaded`, behind SearchWindow's first composition.
- **Saving.** trip.json is written 500 ms after the last change (`trip_saved`), never before the restore. Recents are written at once after each started search. Settings changes apply live, then persist.
- **`:core` additions.** `settings/` (AppSettings, LabelScale; an addition to §5.3's packages), and in `trip/` Decoded, TripCodec, Recents and RecentsCodec.

**EVT additions to §5.7 (Phase 3).**
- `store_corrupt file renamed reason` (DATA-06) and `store_write_failed file reason`.
- A recent search flies the globe to its From: `globe_focus reason=fly`.
- The catalog's `airport_selected source=restore|recent` now occur.
- `settings_changed value` is the enum name, `true`/`false`, or the label scale's code (`1.0`, `1.25`, `1.5`). It's logged on every set, even to the current value.
- Debug builds:
  - `state` adds `provider auto_rotate reduce_motion label_scale units recents`, and its `status` can be `DATES_PASSED`;
  - DBG additions: `recent menu` (opens the menu), `settings_scroll top|end`, `settings_clear` (taps Clear recent searches) and `settings_spot left|right|above|below|default` (Settings opens below the bar since D29).

**Phase 4 answers** (emulator, 2026-10-25; the headset confirms the pinches and the perf gate).
- **Opacity: `FADE_IN_PLACE = true`.** Changing `OpacityControllerComponent.opacity` in place renders the same as setting a fresh component (docs/evidence/phase-4/00_opacity*), so crossfades allocate nothing.
  - The SDK syncs a changed component after the frame's systems run. A component removed in the frame its opacity changed comes back: the Scene Inspector logs "add component" right after "remove component", and the next `set` logs "already exists".
  - So `ecs/LevelFade` sets the last values on one frame and removes the components on the next.
- **Cap collider: static.** `ShapeResource.createStaticMesh(capMesh)` is accepted off the main thread (`globe_level_ready … collider=static`); `createConvexMesh` stays the fallback. DBG `tap` converts lat/lon and skips the collider, so real pinches on a cap are a headset check.
- **Hidden groups.** `Entity.enabled = false` disables an entity's components and children, colliders and InteractableComponent included (knowledge base `spatial-sdk_resource-management_model.md`), so the hidden L0Group catches no pinches while a cap shows.
- **Components.** `ComponentSet.remove(Class)` removes a component; `set` on an existing one replaces it and logs "already exists" at error level.

**Level pipeline (Phase 4).** Since D48 a level change is only the growth, the markers' fade and the hit sphere; the CapGroup patches below are gone.
- **Reducer.** A level change or recenter sets the level and focus at once and emits `Rebuild(level, focus, instant)`. `transition` holds that target until a matching TransitionDone, and until then taps, zooms, scales and drag ends are ignored (FR-08 busy).
- **`ui/volumes/globe/LevelDirector`** runs the latest Rebuild:
  - L0Group stays built; it's turned and re-enabled.
  - Each cap is an `ecs/CapGroup`, built per level and focus. The region bitmap, mesh, texture and collider are made off Main; entities on Main.
  - The new group is attached under GlobeRoot, crossfaded with `ecs/LevelFade` over LEVEL_FADE_MS (at once with reduce motion), and the old cap is destroyed.
  - A target replaced while it builds is dropped unshown.
- **`globe_level_ready ms`** runs from the Rebuild (the director's request) to the attach, when the fade starts. PERF-03 is measured on it.
- **Markers.** Since D42 each level's markers sit under its marker root in the globe frame: its MarkerLayer (every dot and the IATA labels, one mesh with MarkerFade) and its `ecs/LevelMarkers` (pins, ring, trip labels). Updates run one at a time.
- **No volume.** With GlobeVolume closed, the session lands a Rebuild at once, and closing it mid-transition lands the transition.
- **Idle spin (FR-16).** It lives in the reducer: `spinStartMs` and the focus define what's drawn (`AutoSpin.focusAt`), so any action that carries a time settles the spin where it's drawn.
  - GlobeViewModel's idle timer sends Tick at `AutoSpin.startAtMs` while the volume is in the foreground.
  - FrameDriver draws the spin through `GlobeMath.orientationInto`.
  - Interactions, Pause (the volume closing or going to the background), the two settings and DBG `level` stop it.
- **Time.** `Clock.uptimeMs()` is the globe's time source, the same clock as FrameDriver's frames.

**EVT additions to §5.7 (Phase 4).**
- `globe_level_ready` adds `main_ms` (the cap entities' main-thread time, TECH-07) and `collider=static|convex|sphere`. Its `labels` counts From/To too, so it can reach 42.
- `cap_build level prep_ms resources_ms markers_ms` splits a cap's build time.
- `region_texture_composed level tiles=0 w h ms` for the placeholder regions (tiles arrive in Phase 5).
- `spin state=off reason=interaction` also when the volume closes or goes to the background.
- A number that rounds to zero prints without a sign (`lat=0.000`, not `-0.000`).
- Debug builds:
  - DBG `level 0–3` (`globe_level reason=debug`), and `zoom in|out`, `zoom_here` and `scale <f>`, which GlobeViewModel handles as UI intents;
  - DBG `probe_opacity <0..1>|"new <0..1>"|off` on L0Group;
  - `state … spin` reports the real spin.
- **On the emulator,** the globe toolbar and the candidate list sit under the volume, out of view. `candidate_list_shown` and `state … candidates` show the list.

**Phase 5 answers** (emulator, 2026-10-25; the headset confirms the imagery, the route's look and the perf gate). Since D48 the globe's imagery is the sharp KTX texture; the one 4096 × 2048 t0 texture below is its fallback.
- **Plane.** `Entity.load("asset://models/narrowbody_airliner.glb")` works on Dispatchers.IO (`plane_loaded ms thread=io`), so nothing is copied to filesDir (D21). `ecs/PlaneLoader` falls back to `Entity.loadSuspend` on Main.
  - **The airliner (D32, 2026-10-29)** is the human's model (three.js GLTFExporter r186, 7.9 MB) and replaced PH_plane.glb. Its nose points to +z and its fin to +y, as the placeholder's did. Its fuselage is 38 model units (`RouteConfig.PLANE_MODEL_LEN`), so RouteAssembler scales it by `PLANE_LEN_M / PLANE_MODEL_LEN`; `PLANE_MODEL_MIN/MAX` are its bounds at length 1 (BoundsTest).
  - Its PBR materials, with `KHR_materials_clearcoat` and `KHR_materials_emissive_strength` (both supported, knowledge base `spatial-sdk_resource-management_model.md`), render lit, light gray, in the volume without an IBL setup. That departs from D-14's unlit plane.
  - It has 295,972 triangles in 46 primitives: far over PERF-07's ≤ 40,000 triangles and ≤ 16 draw calls, and §6.2's ≤ 600 for the plane. The emulator held 60 FPS; the headset's perf gate decides (docs/evidence/airliner/).
- **A replaced mesh is released.** Setting `ModelComponent.mesh` releases the mesh it replaces, unless that mesh was made global with `toGlobal()` (knowledge base `spatial-sdk_resource-management_overview.md`).
  - Swapping prebuilt MeshResources through one ModelComponent crashed: "You can't set mesh for ModelComponent with a closed MeshResource".
  - So the arc keeps one MeshResource, writes each growth step into it with `replaceWithMeshModel(model, bounds)`, then reassigns `ModelComponent.mesh` (the knowledge base's update pattern; D22).
- **Large bitmaps live in the SDK's shared image memory** on PICO OS, not the app's native heap, even ones never given to the SDK (decoded tiles). `dumpsys meminfo` counts it as Ashmem; `/proc/<pid>/smaps` names it (Commands).
  - A 1024² ARGB bitmap (a decoded tile, a label atlas) takes an 8 MiB slot of a 128 MiB pool, `/dev/ashmem/spatial_image_shm`.
  - A larger one gets its own `single_image_shm` region: a 2048² hemisphere (16 MiB), the joined 4096×2048 globe texture (32 MiB) and the larger region textures.
  - The PRD's LRU of 12 decoded tiles therefore held 96 MiB of the pool, even after the globe closed, and put Area at 317 MB against PERF-08's 297.7 MB. TileBasemap now keeps no decoded tile past its region (D23; docs/evidence/phase-5/meminfo_pool.txt).
- **One globe texture.** Code-built materials have no sampler address mode: only the Spatial Editor's Shader Graph sets one.
  - With a texture per hemisphere, a line showed along 0° and 180° at minified mip levels: each texture's edge blended with its opposite edge. It was dark through the Sahara (the Pacific's color) and invisible where both edges are ocean, so the sampler repeats.
  - GlobeAssembler now joins FR-18's two hemisphere bitmaps into one 4096×2048 texture, and the sphere's u spans 360° (D26). 0° falls mid-texture, and the wrap at ±180° lands on the same meridian.
- **Locked Mac, slow emulator.** While the Mac's screen is locked, the emulator's compositor runs at 2–4 FPS (`PxrMetric: FPS=2/60`, "Faking VSYNC due to driver stall"), and each SDK resource call waits for a frame.
  - Globe and cap builds then take 4–6 s instead of Phase 4's 0.2–0.9 s.
  - A screenshot can lag the scene by a level, so the Phase 5 script waits 8 s before each capture.
  - Time builds with the screen unlocked (`pico-cli log -n 200 | grep PxrMetric` shows the FPS), or on the headset.

**EVT additions to §5.7 (Phase 5).**
- `plane_loaded ms thread=io|main` and `plane_load_failed reason`.
- A route stops the spin with `spin state=off reason=route`; from a cap it returns to the Globe level with `globe_level … reason=route`, and the fly-to lands as `globe_focus reason=route`.
- `route_shown` follows each return to the Globe level, and `route_hidden reason=level` each zoom-in from it.
- `route_shown km` is the haversine distance between the bundled coordinates: `km=3234.77` for TIJ → CUN (D25).
- `region_texture_composed tiles` counts the tiles composed (0 for the placeholder).
- `globe_ready textures=1`: the one 4096×2048 globe texture (D26).
- Debug builds: DBG `basemap placeholder|tiles` (`basemap_selected source`), which applies from the next build (reopen the globe or change level), and `state … route`.

**Zoom-3D prototype** (branch `zoom-3d`, 2026-10-25/26; the human decides on the headset whether it replaces the lenses). Iteration 2, the human's "Re-tune zoom to fit" (2026-10-26), replaced iteration 1's globe grown past a clipping volume.
- **The whole globe at every level, in a volume grown to fit.**
  - Spheres of 0.28, 0.45, 0.70 and 1.00 m (`LevelSpec.radiusM`) sat centered in volumes of 0.70, 1.02, 1.52 and 2.12 m (`LevelSpec.volumeM`); D41 re-spaced them for the 1.42 m Globe level (below). Each volume fits its sphere, the tallest route arc and the plane with SP-05's 2 cm margin (BoundsTest).
  - Each cap's sharp patch reaches θ_k = 30°, 20° and 14° from the focus (about 0.48 m across), so the focus latitude limits are 59°, 69° and 75°.
  - The trade-off: Close-up magnifies 3.6× instead of 17.5×, so the 2 cm pick radius covers 283, 182 and 127 km at L1–L3, and dense clusters pick from the candidate list.
- **Volume size.**
  - `AppContainer.globeVolumeM` drives `Modifier.windowConstraints` (min = max on all three axes, `ContainerResizeType.ContentSize`), and the volume resizes live, about its center.
  - LevelDirector asks for the larger level's size before a growth and the smaller one after a shrink (`onVolume`), so the sphere never meets the walls.
  - The globe container uses the `WindowContainer(id, form, properties = { … })` overload, which the SDK reads at each open. `AppContainer.globeVolumeAtOpen()` sizes it for the session's level, which can change while it's closed (route framing, DBG `level`).
  - **Emulator limits.** The maximum is 2,700 dp = 2.16 m on every axis: the system's `LifeCycle` log prints each container's `size`, `min size` and `max size` in px at density 320. Before D29, a volume reopened at a cap was placed with its top under SearchWindow (`Placement.bottom`), so it sat lower than one grown in place, and Close-up's globe dipped below the emulator room's floor (PROGRESS, zoom-3d known issues). Since D29 it opens left of the bar, at the bar's height (not yet checked at a cap).
- **Geometry.** `core/globe/ZoomGeometry` gives L0Group's scale per level and through the growth (ZOOM_GROW_MS; the radius moves in log space, eased); the center never moves. The level's CapGroup (region texture, patch mesh, dots, pins and labels, built in view coordinates on the R_k sphere centered at the content center) hangs under L0Group through `ZoomGeometry.patchTransform` (rotation Oᵀ, scale 1/s), so it rides the globe. At caps the base sphere sits BASE_SINK_M (3 mm) under the patch, so they don't z-fight.
- **Drags and fly-tos** turn the globe live at every level. When a cap's focus moved that way, the reducer emitted the non-blocking `GlobeEffect.RefreshDetail`, and LevelDirector built that patch alongside and swapped it in at once; D48 removed both (the whole globe is equally sharp).
- **Level changes:**
  - the outgoing markers hide at once (they'd balloon with the globe);
  - the globe grows while the new patch builds; at 60 FPS the build takes 225–350 ms, so `globe_level_ready` ≈ ZOOM_GROW_MS;
  - then the new patch crossfades in.
- **The route at every level.** `RouteArcBuilder.arc` and `tube` take `shrink` = 1 / the globe's scale, so the arc, tube and plane keep their world size on a grown globe. RouteAssembler rebuilds them when the scale changes, and they step aside during a growth.
- **Taps** land on an unscaled hit-sphere entity at the content center, radius R_k (`GlobeAssembler.setHitSphere`): the knowledge base doesn't say whether colliders scale with their entity. Patches carry no collider.
- **A porthole was tried and rejected** ("I need to see the entire globe"): a `PortalComponent` disc showing a `PortalWorldComponent` world. Plane meshes come from `MeshResource.createPlane(width, height, cornerRadius)`; the portal page's `createPanel` is outdated. An undocumented quirk: adding, then removing `PortalWorldComponent` makes the volume stop clipping that subtree. Never rely on it.
- **EVT:**
  - `globe_detail_ready level lat lon ms`, `globe_volume m` (a size request) and `globe_volume_size w_m h_m` (each resize after the first) are new;
  - `globe_level_ready … collider=sphere` logs at every level;
  - cap drags log `globe_focus reason=drag`; `reason=pan` is gone with FR-11's pan-on-release;
  - `route_hidden` now only means cleared;
  - debug builds: DBG `volume <m>` (`debug_volume m`) and DBG `base_panel none|default` (`debug_base_panel type`, read at the next open).
- **"Show globe" was a `Button`** in SearchWindow's row 3 while GlobeVolume was closed. D41 removed it with SearchWindow: the globe is the launch window.
- **Fixed on the branch, still needed on main:** since Phase 5, choosing one airport didn't fly the globe to it. The trip's SetRoute stopped the fly-to that the choice had just started. Now SetRoute interrupts a flight only when it brings a new route (`GlobeSession.interruptsFlight`).

Log tag: GlobeHop

## Scaffold
- **`pico-cli project create` options (0.6.1).**
  - Required: `--name`, `--package` and `--template`. Spatial templates are `planar`, `volumetric` and `stage`; Unity templates are `PICOSpatial`, `OpenXR` and `PICOXR`.
  - Optional:
    - `--dir`: defaults to the current directory.
    - `--sdk-type`: `spatial` or `unity`; defaults to the platform in `.pico-env.json`.
    - `--sdk`: overrides the SDK version.
    - `--force`: overwrites an existing Gradle project.
- **How this project was created.** `pico-cli project create --template planar --name GlobeHop --package com.uaybalam.globehop --sdk-type spatial --dir ../globehop-scaffold` (template 6.1, SDK 6.1.9). Its contents were moved into the repo root unchanged and the sibling folder removed.
- **The package (D61, 2026-12-18).** VibeLab refused `com.uaybalam.globehop` as taken (World Hop's earlier PICO submission holds it), so the applicationId, the namespace and every Kotlin package are `com.uaybalam.worldhop`, the sources under `com/uaybalam/worldhop/`. On a headset it's a new app beside the old one: nothing stored carries over (trips, settings, the keys, the tour's record). Class names, the log tag, `globehop_prefs`, the files' names and the User-Agent keep GlobeHop.
- **Entry chain** (since Phase 1):
  - `platform/GlobeHopApp.kt` is the Application. It emits `app_started`, builds `AppContainer`, installs `DebugHooks`, then calls `launch(::mainApp)`.
  - `platform/LaunchActivity.kt` (`SpatialLaunchActivity`) is the launcher.
  - `platform/RestartActivity.kt` (D59) runs in its own `:restart` process, only to open World Hop again after a language change.
  - `platform/MainApp.kt` holds `mainApp`: `DefaultWindowContainer`, the globe since D41 (`ui/volumes/globe/GlobeRoot`: GlobeVolume plus its Augments, the search dock, the panels above it and the controls column), plus the `settings`, `fares` (D28), `trips` (D30) and, in debug builds, `webprobe` WindowContainers, and the `landmarks` Stage (D37). `AppRoot` provides `LocalAppContainer` and `GlobeHopTheme`.
  - The template's `content/HomePage.kt` and its `hello` string are gone.
- **Launcher window meta-data** (the globe since D41):
  - id `globe` (D41; `search` from Phase 1, the template had `YourPlanarWindowContainer`)
  - style `2` (Volumetric; `1`, Planar, until D41)
  - `1.42x1.42x1.42` in `meters` (D41; `1280x272` dp from Phase 1, the template had `1080x640`)
  - resizetype `2` (Phase 1; the template had `1`, ContentMinSize)
  - resizerestriction `0`
  - worldscaletype `2` (Fixed, D41; `1`, Dynamic, until then)
  - volumealignment `0` (gravity) and volumebasepanel `0` (shown during interaction), D41
  - captionbar `0`
  - materialbackground `0` (D34)
- **Template sample asset:** `app/src/main/assets/box.usdz` (unused).
- **Modules:** `:app` (Android) and `:core` (pure Kotlin JVM through `org.jetbrains.kotlin.jvm` at the pinned Kotlin version, with JUnit from the version catalog). `server/chupi-gate/` (D53) isn't a Gradle module: it's the gate's Worker, with its own `npm test`.

## Commands
Run every command from the repo root. pico-cli 0.6.1 takes the space form (`group cmd`); each command below was checked with `--help`.

**Keys (D60).** The app holds no API key. Enter your SerpApi and Anthropic keys in Settings → Your API keys, on the headset or the emulator (`input text` types into the focused field). On a debug build the shell can set one, never logged: `adb shell content call --uri content://com.uaybalam.worldhop.debug --method api_key --arg "serpapi $(cat <file holding the key>)"`; DBG `key_check fake` answers the checks without a request. Live services turns on only with both keys, so add made-up ones that way before DBG `live on`. `.env` (copied from `.env.example`) holds only `CHUPI_GATE_URL`.

**Gradle.** Prefix each Gradle command with `JAVA_HOME="$HOME/.pico/primer-cli/jdk/jdk-21.0.12.1+1/Contents/Home"`.
- Build: `./gradlew :app:assembleDebug`
- Unit tests: `./gradlew testDebugUnitTest :core:test`
- Lint: `./gradlew :app:lintDebug`
- **On Windows** (D49), run `.\gradlew.bat` with `JAVA_HOME` set to a JDK 21 and `ANDROID_HOME` set to the Android SDK (the clone has no local.properties). The SDK's `platform-tools\adb.exe` installs on the headset: `adb install -r app\build\outputs\apk\debug\app-debug.apk`.
  - `.gitattributes` keeps the text files under `app/src/main/assets/` and `core/src/test/resources/` LF whatever `core.autocrlf` says. With CRLF, the app read airports.tsv's header as `region\r` (`airports_failed reason=BAD_HEADER`).
  - A clone made before D49 keeps its CRLF copies until they're checked out again: `git ls-files --eol app/src/main/assets core/src/test/resources | grep w/crlf` lists them; delete those files and `git checkout -- <them>`.

**Environment check.** `pico-cli doctor --format json --platform spatial --agent-tool claude-code`. pico-cli 0.6.1 has no `--project` flag, so run it from the repo root.

**Tools.** Python 3 is `python3`.
- Airport data: `python3 -I tools/build_airports.py --commit b529623d2a0b09a9be78d37fc7a7a5e1e16e3451 --out app/src/main/assets/data --self-test`. It downloads OurAirports' airports.csv and countries.csv into the git-ignored `tools/input/ourairports/<commit>/` (reused on later runs) and self-tests the output; `--self-test` alone checks the committed files. `-I` keeps Python from importing anything from the working directory next to the downloaded data.
  - **Their Chinese names (D59):** `python3 -I tools/build_airports.py --zh-names --out app/src/main/assets/data` rebuilds `airports.zh-Hans.tsv`, its meta and the review page `docs/evidence/d59-zh/02_airports.md` offline, from the snapshot and the overrides; `--self-test` checks them too.
    - `--zh-refresh` queries Wikidata and Chinese Wikipedia again into `tools/l10n/data/wikidata_airports_zh.jsonl` (with a generic User-Agent; it reads the Wikipedia links from the pinned commit's OurAirports download, fetched when missing), then converts.
    - `--zh-convert` only converts the snapshot's Traditional labels.
    - A fix goes in `tools/l10n/data/airport_names_overrides.zh-Hans.tsv`, with its reason.
- Basemap (Phase 5; the relief, D45): `tools/.venv/bin/python -I tools/build_basemap.py --src tools/input/basemap/world.200412.3x21600x10800.jpg --elevation tools/input/basemap/gebco_08_rev_elev_21600x10800.tif --depth tools/input/basemap/gebco_08_rev_bath_21600x10800.tif --ocean-from tools/input/basemap/world.topo.bathy.200412.3x21600x10800.jpg --out app/src/main/assets/basemap --self-test`.
  - It writes t0, `terrain/t0.png` and manifest.json (version 3, with the terrain and the ocean ramp, keeping the sharp section) in about 6 s; `--self-test` alone checks the committed files (the terrain's codes at Everest, Titicaca, Kansas, the mid-Pacific, the Challenger Deep and the Grand Banks, a water share of 69–73%, the sharp textures' headers, bytes and SHA-256, and the 130 MB total). D48 dropped t1, t2 and terrain/t1.
  - **The sharp globe (D48)**, three steps, about 30 s in all:
    1. `tools/.venv/bin/python -I tools/build_basemap.py --sharp tools/input/sharp --src tools/input/basemap/world.200412.3x21600x10800.jpg --elevation tools/input/basemap/gebco_08_rev_elev_21600x10800.tif --depth tools/input/basemap/gebco_08_rev_bath_21600x10800.tif` writes `earth.png` (16384 × 8192) and `codes.png` (8192 × 4096) into the git-ignored folder;
    2. `./gradlew :core:sharpRelief` writes `relief.png` through TerrainSlopes (`--args="<codes> <out> <slope max>"` for other files);
    3. `tools/.venv/bin/python -I tools/build_basemap.py --sharp-ktx tools/input/sharp --out app/src/main/assets/basemap` compresses both with TextureConverter into `sharp/`, runs the gates (the imagery's PSNR and its colours against t0, the relief's coast flips and slope error, the ±180° seam) and writes the manifest's `sharp` section.
  - The sources, in the git-ignored `tools/input/basemap/`, fetched with `curl -L --fail`:
    - D45's three, under `https://assets.science.nasa.gov/content/dam/science/esd/eo/images/bmng/`: `bmng-base/december/world.200412.3x21600x10800.jpg` (23,931,114 bytes, SHA-256 `b0ffc9d1…b53278`), `topography/gebco_08_rev_elev_21600x10800.tif` and `bathymetry/gebco_08_rev_bath_21600x10800.tif` (233,345,166 bytes each, `d74416ee…10dbcf` and `4a860410…6ed2`);
    - the ocean ramp's reference, today's imagery until D45, from the PRD's legacy URL (`https://eoimages.gsfc.nasa.gov/images/imagerecords/73000/73909/world.topo.bathy.200412.3x21600x10800.jpg`, 29,868,040 bytes, SHA-256 `3006c58b…f5d4d4`).
  - Set up the venv once: `python3 -m venv tools/.venv`, then `tools/.venv/bin/pip install "Pillow>=10"`.
- Placeholder models (Phase 5, standard library only): `python3 -I tools/gen_placeholder_models.py --out app/src/main/assets/models` writes PH_plane.glb and self-tests it; `--self-test` alone checks it. Since D32 the app flies `narrowbody_airliner.glb` and ships no PH_plane.glb, so only run it to bring the placeholder back.
- UI mockups: docs/ui/README.md (it also has the command that renders a board again with headless Chrome).
- Globe materials (D42, D45, D47): `python3 -I tools/globe_materials/ocean_branch.py` writes GlobeSurface's ocean branch (standard library only). `tools/globe_materials/README.md` has the graphs (`MarkerFade.usda`, `GlobeSurface.usda`) and how to apply them with the Spatial Editor MCP tools; then pack them with `pico-cli editor pack --project tools/globe_materials/GlobeMaterials/GlobeMaterials.spatialproject --output-path app/src/main/assets/globe_materials.bundle --bundle-name globe_materials --sidecar-dir tools/globe_materials --format json`.
- App icon (D40): `tools/.venv/bin/python -I tools/app_icon/build_app_icon.py` draws the layered icon (`icon_3d_layer_0/1`, `icon_3d_sdf_0/1`) and the flat `ic_spatial_launcher` from the SVGs beside it, with headless Chrome and Pillow, then self-tests them. `--self-test` alone checks the committed files.
- Chupi's model (D50, C2): `blender -b --factory-startup --python tools/companion_model/build_chupi.py -- --src tools/input/chupi/hummingbird_detailed.glb --out app/src/main/assets/models/chupi.glb` (about a minute, ends with its self-test).
  - `python3 -I tools/companion_model/build_chupi.py --self-test` checks the committed file with the standard library only.
  - `-- --render app/src/main/assets/models/chupi.glb --renders <dir> [--view q34|side|front|top] [--clips a,b]` draws a sheet of the clips' key poses.
  - On Windows, Blender is `"C:\Program Files\Blender Foundation\Blender 5.2\blender.exe"`. Copy the source from the human's model folder first (`tools/companion_model/README.md`).
- Chupi's perch (D50, C3): `blender -b --factory-startup --python tools/companion_model/build_perch.py -- --out app/src/main/assets/models/PH_chupi_perch.glb` (a few seconds, ends with its self-test).
  - `python3 -I tools/companion_model/build_perch.py --self-test` checks the committed file with the standard library only.
  - `-- --render app/src/main/assets/models/PH_chupi_perch.glb --renders <absolute dir> [--chupi app/src/main/assets/models/chupi.glb]` draws it from the front, three-quarters on and the side, with Chupi sitting on it. Give an absolute folder: Blender put a relative one under `C:\`.
- Chupi's sounds (D50, C2): `python3 -I tools/companion_audio/build_chirps.py` (standard library, about 7 s) rewrites `app/src/main/assets/audio/chupi/` and self-tests it.
  - `--audition build/chupi_audition.wav` adds one file of every sound in order, for listening.
  - `--self-test` alone checks the committed files.
- Chupi's gate (D53, D54): `npm test` in `server/chupi-gate/` (Node 20+, no install) runs its tests against `contract/`. Deploying is the human's, with their Cloudflare account, from that folder (its README):
  - `npx wrangler login`;
  - `npx wrangler secret put` for each of `HEADSET_ID_SECRET`, `ANTHROPIC_API_KEY` and `PROMPTLAYER_API_KEY`;
  - `npx wrangler deploy`.

  Then `.env`'s `CHUPI_GATE_URL` and a rebuild.
- Chupi's ideas (D57, D58): `python3 -I tools/finder_ideas/build_ideas.py --self-test` checks the committed `app/src/main/assets/finder/ideas.json` against every content rule and the tool's format.
  - Drafting new ones: `--export-v1 <dir>` writes a v1 file's places as line files; `--check <files> [--v1 <v1.json>]` checks drafted place files one at a time; `--merge <dir> [--v1 <v1.json>]` checks all 60, then writes `ideas.json` and the review page `docs/evidence/d57-offline/01_ideas.md`.
  - The line format and rules are in the tool's docstring; they mirror `:core`'s IdeasCodec and BundledIdeasTest, so change them together.
- Translations (D59): `python3 -I tools/l10n/build_l10n.py --self-test` checks the committed Chinese (the strings, the guide's, the ideas' and the shelf's) against the English and every rule.
  - Updating: `--export --stale` writes the missing and stale entries as drafts into the git-ignored `tools/input/l10n/zh-Hans/` (`--export` alone writes all of them, `--batches N` splits them). Fill each `zh:` line, run `--check <drafts>` until it's clean, then `--merge <drafts>`, which also writes the review page `docs/evidence/d59-zh/03_review.md`.
  - The draft format is in the tool's docstring and the translator's rules in `tools/l10n/README.md`; they mirror BundledChineseTest and `:core`'s Overlays, so change them together.
- UI boards 34–40 (D51, D53): `python -I tools/ui_boards/build_onboarding_boards.py --render [--only V2ChupiLimit]` (headless Edge on Windows).
- Landmark editor (D37): `python3 -I tools/landmark_editor/landmark_editor.py` serves http://127.0.0.1:8770.
  - Options: `--port`, and `--assets <folder>` for a copy of the assets.
  - `--self-test` runs its tests and checks the committed manifest: the rules, the models, scales within 1% and the editor's format.
  - Its rules mirror `:core`'s `LandmarkCodec`, so change both.
  - `add "<file>.glb" --iata CDG[,ORY]` adds a landmark the way the editor does. Its options: `--name`, `--id`, `--height`, `--position=x,y,z`, `--yaw`, `--model-name`, `--replace`, `--any-airport`, `--dry-run` and `--json`. It exits 1 with the problems when it adds nothing.
  - `find <code, city or airport>` lists GlobeHop's airports, with the shelf city each one is in.
  - `thumbs [--model <Model.glb>…] [--force] [--chrome <path>]` (D43) draws the shelf's pictures of the models whose picture is missing or stale (all of them with `--force`), with headless Chrome and WebGL in SwiftShader, and needs cdn.jsdelivr.net for three.js. Run it after adding or replacing a model.
  - Package the Cowork skill: `mkdir -p build/skills && (cd tools/landmark_editor/skill && zip -r -X ../../../build/skills/globehop-add-landmark.zip globehop-add-landmark -x '*.DS_Store')`. Then upload the zip in the Claude app (Settings → Capabilities → Skills → Upload skill) and start a new Cowork session. A file card here doesn't install a skill.
  - For captures, add `--use-angle=swiftshader --enable-unsafe-swiftshader` to docs/ui/README.md's headless Chrome command (and drop `--disable-gpu`), so WebGL draws.

**Emulator**
- Health: `pico-cli emulator doctor --format json` · `pico-cli emulator status --format json` · `pico-cli shell getprop sys.boot_completed --device emulator-5554` (returns `1` when booted)
- Start: `pico-cli emulator start --avd Pico_Emulator_6_1 --format json -y`. It waits for boot. Add `--watch` to restart the emulator if it exits or adb goes offline.
- Stop: `pico-cli emulator stop`

**App on the emulator or device.** Pass `-d <device>` to pick one; `pico-cli shell` takes `--device <id>`.
- Install: `pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace`
- Launch: `pico-cli app launch com.uaybalam.worldhop --activity .platform.LaunchActivity`
- Stop: `pico-cli app stop com.uaybalam.worldhop`
- **Logs.**
  - App log: `pico-cli app logcat -p com.uaybalam.worldhop -n 0`. Add `-l E` for errors and `-C` to clear the buffer first.
  - Events only: `pico-cli log -t GlobeHop -n 0`.
  - `-p` filters by the running app's PID, so after a crash use `pico-cli log -b crash -n 0`.
- Crash watch: `pico-cli app watch-crash com.uaybalam.worldhop --start --activity .platform.LaunchActivity`
- Screenshot: `pico-cli capture screenshot -o docs/evidence/phase-N/<name>.png`. `--spatial --size <WIDTHxHEIGHT>` (and `--layer-id`) capture the native spatial view on the headset only: the emulator's `screencap` rejects `--spatial`. The emulator has one display and a fixed camera, so a flat capture shows only what's in front of it.
- Recording: `pico-cli capture record -o docs/evidence/phase-N/<name>.mp4 -t <seconds>`
- Profiler: `pico-cli perf doctor` · `pico-cli perf session|trace|live|daemon` (options from `--help`). Its dependencies aren't installed yet; `pico-cli perf doctor install --all` installs them (ask the human first).
- Shell: `pico-cli shell <command ...>`. Never use `input tap` for spatial containers.
- Debug input (debug builds, from Phase 1): `pico-cli shell "am broadcast -a com.uaybalam.worldhop.DEBUG -p com.uaybalam.worldhop --es cmd <cmd> --es arg '<value>'"`. docs/PRD.md writes this as "DBG <cmd> [arg]".
  - **When the headset holds the broadcasts** ("DEFERRED URGENT for manifest" in `dumpsys activity broadcasts`, even with `--receiver-foreground`; 2026-11-27, D55), send the same command as a provider call: `adb shell content call --uri content://com.uaybalam.worldhop.debug --method <cmd> [--arg '<value>']` (`debug/DebugCommandProvider`, `debug_cmd … via=provider`).
- **Real typing.** DBG `type` sets the query without the keyboard. To type with key events:
  - Since D41 the fields are in the globe's dock, so there's no need to close the globe: DBG `field_focus from|to` focuses a field, as a pinch would. `mCurrentFocus` names the launch Activity's window even then, and the system keyboard's container (`com.bytedance.pico.inputmethod`) opens in front of you.
  - `pico-cli shell "input text <letters>"` types into it; `input keyevent KEYCODE_ENTER` is the keyboard's search action.
  - Each key logs `suggestions … query=…` after the debounce.
- Stored data (debug builds, Phase 3): `pico-cli shell "run-as com.uaybalam.worldhop ls -la files shared_prefs" --device emulator-5554`, and `cat files/trip.json` the same way. `pico-cli shell "pm clear com.uaybalam.worldhop" --device emulator-5554` starts from no saved trip, recents or prefs. It also clears `globehop_debug`.
- Logcat's ring buffer wraps during long runs, so a script that counts EVT lines should clear it first (`pico-cli shell "logcat -b all -c"`).
- Memory (PERF-08): `pico-cli shell "dumpsys meminfo com.uaybalam.worldhop" --device emulator-5554`. To see the SDK's image memory by name in debug builds, take the pid from `pico-cli shell "pidof com.uaybalam.worldhop"` and run `pico-cli shell "run-as com.uaybalam.worldhop cat /proc/<pid>/smaps" --device emulator-5554`, then sum `Rss` per `spatial_image_shm` / `single_image_shm` mapping.

## Rules
- Work one phase at a time. Stop at the end of each phase and wait for the human.
- The PICO Spatial SDK is pre-1.0.
  - Confirm every SDK API in the PICO knowledge base for the pinned version before using it. That's the `pico-dev-knowledge` MCP; the files are in ~/Library/PICO/sdk/6.1/agent-vault/spatial.
  - Stop and report if an API is missing.
  - Never use APIs from Meta's Spatial SDK, Android XR (Jetpack XR) or visionOS.
- Don't add dependencies, change toolchain or SDK versions, or add permissions unless the current phase says to.
- Domain logic lives in pure Kotlin with JVM unit tests. ViewModels expose StateFlow. Composables stay as stateless as possible.
- **UI components.**
  - Use Spatial UI components and PicoTheme tokens before writing custom composables.
  - No color or size literals outside the theme and config files.
  - All 2D UI is SpatialUI (`com.pico.spatial.ui.*`) inside `PicoTheme`; never Material or Material3.
  - **The mockups' look (D3, the human's decision 2026-10-25).** `ui/theme/GlobeHopTheme` wraps PicoTheme with Inter on every type role (DM Mono for IATA codes). The mockups' accents are app-owned tokens in `ui/theme/GlobeHopColors` (each annotated `// design-style: fixed-figma-color`), used directly where they apply. D3 kept the native ColorScheme and the system glass; D34 replaced both for the windows (below).
  - **Dark panels (D34, the human's decision 2026-10-29: "darken the panels", then "App dark theme").**
    - **Glass off.** Every planar window turns PICO's glass off and draws the mockups' dark panel with `Modifier.darkPanel()` (`ui/theme/GlobeHopTheme`), clipped to `UiConfig.WINDOW_CORNER`:
      - the globe, the launch window since D41, through the manifest's `materialbackground` `"0"`, and its Augments (the dock, its panels, the column), through `enableMaterialBackground = false`, each drawing its own dark panel;
      - Settings, fares and Trips, through `enableMaterialBackground = false`;
      - the date panel's Augment, through `enableMaterialBackground = false`, drawing `popupPanel`;
      - until D41, the globe's system `Toolbar`, through `ToolbarDefaults.contentConfiguration(enableMaterial = false, backgroundColor = popupPanel)`.
    - **The dark scheme.** `GlobeHopTheme(dark = true)` passes PicoTheme a dark ColorScheme: the native scheme's `copy(…)` with the mockups' light labels and translucent-white fills, each pinned with `withVibrant(Vibrant.None)`. It also provides `LocalContentColor` = its `labelPrimary`.
    - **PICO's own glass** can't be darkened for Menus and `AlertDialog`. Since D41 the suggestions, the recent searches and the candidate list are dark panels in an Augment above the dock, not SpatialPopups on that glass. Content there uses `OnSystemGlass { … }` (`GlobeHopTheme(dark = false)`). A new menu, popup or dialog must be wrapped the same way, or its text turns light on light glass.
    - **The verifier** reports exactly one error for this: R1b at `GlobeHopTheme.kt`, the scheme override, which is the human's exception. Any other finding is a real one.
  - **The brand colors (D33, 2026-10-29).** Since D33 those accents are the Uay Balam brand colors (docs/ui/14_brand_colors.png).
    - **The palette:** `jaguarCobalt` `#094BAB`, `eyeIndigo` `#1D3E8E`, `cobaltLight` `#5A98F2`, `bone` `#FFFFFF`, and `ink` `#000000` for the toast's text.
    - **The roles:** `action`, `activeField`, `selectedFill`, `dateRange`, `filterSelected`, `segmentSelected`/`onSegmentSelected`, `badge`/`onBadge` and `toast`/`onToast`/`toastAccent`. Each role's comment names its board. Text on `action` and `filterSelected` is PicoTheme's `labelPrimaryLight`.
    - **The toast:** every snack goes through `ui/theme/BrandSnack`'s `SnackbarHostState.showBrand(message, icon, action, duration)`, never `show(…)` directly.
    - **Exact values:** the human kept the boards' values. Since D34 the windows are dark like the boards, so they read as designed. Menus and popups stay on PICO's light glass.
    - **The panel palette (D34):** `panel` `#1A1C21` at 78%, `popupPanel` `#22242A` at 92%, `onPanel` `#F5F5F7` and `onPanelSecondary` `#EBEBF5` at 72%. There are also the fills `panelFill`, `panelCard`, `panelFillLight` and `panelFillStrong`, and `panelDivider` and `panelPressed`, all Bone at low alpha. D39 adds `draggedStop` `#30343D` at 98% (board 4b's lifted stop) and the drop fills `dropColumn` and `dropSlot` (Eye Indigo at 18% and 30%, under `onDropSlot`, Cobalt Light).
  - After any Compose change run the design-style verifier, passing the brand and panel tokens: `bash .claude/skills/spatial-ui-design-style/scripts/verify-design-style.sh app/src --design-color jaguarCobalt=#094BAB --design-color eyeIndigo=#1D3E8E --design-color cobaltLight=#5A98F2 --design-color bone=#FFFFFF --design-color ink=#000000 --design-color panel=#1A1C21 --design-color popupPanel=#22242A --design-color onPanel=#F5F5F7 --design-color onPanelSecondary=#EBEBF5 --design-color draggedStop=#30343D`. It reports the one R1b error D34 accepts.
  - `Modifier.windowConstraints` only exists inside a container's DSL scope (`WindowContainerScope`), so `MainApp` applies it and passes the modifier to each window's composable.
- Asset loading, I/O and ML run off the main thread. SDK calls that must run on the main thread stay there.
- Every `Entity` is created with a `TransformComponent`. Change it in place through `Entity.transform` (`ecs/Transforms.kt`), never with `components.set(TransformComponent(…))`: `set` replaces it, but the SDK's Scene Inspector logs every replacement at error level (knowledge base 6.1, "Mounting components to entities").
- Every tunable number lives in a config object.
- Every acceptance-relevant state change logs "GlobeHop EVT <event_name> key=value" through the Log wrapper: `log/GhLog.kt` over `:core`'s `EvtFormat`.
- Never hand-edit PICO Spatial Editor scene files unless the PICO docs mark the format as text-editable.
- Placeholder assets use the PH_ prefix.
- Secrets go in local.properties or environment variables, never in source. API keys are the user's (D60): entered in Settings, encrypted on the headset by ApiKeysRepository, and never in source, `.env`, BuildConfig, a log, an EVT or a logged URL.
- **Project-specific:**
  - **No request while Live services is off** (D57, the default on a fresh install): every connection the app opens goes through `platform/NetworkGate`, and a new one must too. Only the debug WebView probe (DBG `probe_webview`) is outside it.
  - **Every text on screen comes from strings or an overlay** (D59): no English in code that reaches the screen.
    - Separators (`list_separator`, `dot_separator`), units, distances, dates (skeletons) and the planner's lines (`GuideLines`) are strings.
    - Formatting reads `LocalAppLocale.current.locale` or `AppContainer.locale`, never `Locale.getDefault()`.
    - A new or changed English string, guide, idea or shelf text needs its Chinese (`build_l10n.py --export --stale`, then `--merge`), or the tests fail.
  - Network code lives only in `data/fares`, `data/destination` (D31), `data/itinerary` (D38) and `data/companion` (D50 C4), and the debug WebView probe. Hosts:
    - `serpapi.com` (D27, D31; D60's free key check, `account.json`);
    - `www.gstatic.com/flights/airline_logos/` (D28);
    - `<lang>.wikivoyage.org` (D31);
    - the photo hosts in `DestinationConfig.PHOTO_HOSTS` (D31);
    - `api.anthropic.com` (D38, Plan my trip; D60's free key check, `/v1/models`). The app asks `api.promptlayer.com` nothing since D60 (Chupi's chat used both from D50 C4 until D53);
    - World Hop's gate for Chupi, the host of `.env`'s `CHUPI_GATE_URL` (D53, D54; `data/companion/ChupiGate` and `GateChatSource`): the count and Chupi's questions, with HeadsetId. Never a Claude or PromptLayer request for Chupi from the app: Chupi's AI keys live on the gate. Since D56 the chat is off, so the app asks the gate nothing; Chupi's trip finder sends nothing.

    Settings → About's privacy text and credits say so. Flights, results and Things to do's places (D36) open in the browser through `LinkOpener`. No key (SerpApi, Anthropic) goes in source, a log, an EVT or a logged URL (`SerpApiFlights.redacted`, `SerpApiPlaces.redacted`; the Anthropic key travels only in headers, and `PlannerHttp` logs no URLs, headers or bodies). The user's keys live only in ApiKeysRepository (D60).
  - Never use Google Maps Platform, Google Earth or any other map-tile service (D-03). SerpApi's Google Maps engine (D31) is a search API, approved by the human on 2026-10-28. A place card's link to google.com/maps in the browser (D36, the human's request 2026-11-04) is a link out, like the Google Flights links: the app requests and draws nothing from Google Maps, and uses no key.
  - Airport data comes only from `tools/build_airports.py` at the pinned commit (their Chinese names only from its `--zh-names`, the committed snapshot and the reviewed overrides, D59), and imagery only from `tools/build_basemap.py`.
  - Globe meshes are generated in `:core` and stay inside the volume (`BoundsTest`).
  - Picking is lat/lon math in `:core`, never per-airport entities.
  - All globe meter values scale with `GlobeConfig.VOLUME_M`.
- UI references: docs/ui/README.md maps each mockup board to its PRD requirements. The mockups set layout, states and copy; the PRD's numbers and PicoTheme win where they differ (D-27).

Definition of done: the app builds, the unit tests pass, it installs and launches on the emulator without a crash or ANR, the evidence is saved, docs/PROGRESS.md is updated, and the human checklist is printed.
