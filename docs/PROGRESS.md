# GlobeHop — Progress

PRD: docs/PRD.md (v1.0, saved unchanged on 2026-10-25; same sha256 as the supplied file, `89b6bdaf…cefaf2`). Evidence: docs/evidence/phase-N/. UI references: docs/ui/ (see docs/ui/README.md).

| Phase | Status |
| --- | --- |
| 0 — Environment & scaffold | Done on the emulator (2026-10-25). Part A set up the PICO tooling at local scope. Part B added the planar scaffold, `:core`, EVT logging and the launch evidence. The human device steps are pending |
| 1 — Spatial shell & probes | Done on the emulator (2026-10-25). The tap/drag/scale, label orientation, popup, date, blend, hover, lifecycle and perf answers wait for the human's headset steps |
| 2 — Core vertical slice | Not started |
| 3 — Trip memory, settings & providers | Not started |
| 4 — Zoom levels, all airports & labels | Not started |
| 5 — Earth imagery & route | Not started |
| 6 — Polish, performance & accessibility | Not started |
| 7 — Store readiness | Not started |

## Phase 0 — Environment & scaffold

### Part A (2026-10-25)

#### Done
- **First session (PRD §0).**
  - Saved docs/PRD.md unchanged and created this file.
  - Ran doctor first with pico-cli 0.5.0: it reported FAILED. The setup-owned checks didn't pass: no setup environment, no project context, and no SDK knowledge for 6.1. So this session did Part A only.
- **A1, versions.** Node v26.5.0, npm 11.17.0, Git 2.50.1 and Python 3.14.6 (Homebrew). Node meets 0.6.x's 20+ requirement; Python meets ≥ 3.9.
- **A2, Pillow.** Not installed. The human chose to defer it to Phase 5 (2026-10-25). Homebrew's Python is PEP 668-managed, so the PRD's `python3 -m pip install --user "Pillow>=10"` fails here. In Phase 5, ask the human to choose `brew install pillow` (13.0.0, for Homebrew's python3) or a git-ignored venv.
- **A3, UI references.** docs/ui/01_concept_sketch.png wasn't supplied, and the human chose the claude.ai mockups instead (D1).
  - Imported the 11 boards into docs/ui/mockups/: the pages, canvas.json and 4 images.
  - Rendered them with headless Chrome to docs/ui/01_main.png … 11_settings_end.png.
  - docs/ui/README.md maps each board to its PRD requirements and phases and lists where the mockups differ from the PRD.
- **A4, PICO CLI.** Updated 0.5.0 → 0.6.1 with `pico-cli update --yes`, with the human's OK. It's the global npm package under /opt/homebrew.
- **A5–A6, setup.** The human confirmed the parameters: project = the repo root, scope local, platform spatial, agent tool claude-code, region us. 0.6.1 lists `--region` and requires it when setup runs non-interactively.
  - Command: `pico-cli setup --agent-tool claude-code --platform spatial --region us --scope local --project "/Users/sergionunez/myCodeStash/PicoXrProjects/PICOXR-WorldHop" --yes`. It exited 0.
  - Plugins for Claude Code (marketplace pico-xr): pico-spatial-agentic-tools 0.6.1 and pico-general-agentic-tools 0.1.1.
  - PICO development knowledge: agent-vault 6.1.2 in ~/Library/PICO/sdk/6.1/agent-vault, and graphify 0.6.0 (on uv 0.12.23 with uv Python ≥ 3.11.13).
  - Files it wrote in the repo:
    - CLAUDE.md, with only the plugin-context block.
    - PICO-SPATIAL-AGENTIC-TOOLS.AGENTS.md and PICO-GENERAL-AGENTIC-TOOLS.AGENTS.md.
    - .mcp.json, with the MCP servers `pico-dev-knowledge` and `pico-spatial-editor`, both started through `npx -y @picoxr/pico-cli`.
    - .pico-env.json and an empty .pico/.
    - .claude/settings.json (hooks), .claude/hooks/ (5 scripts) and .claude/skills/ (20 skills). Under .claude/ that's 625 files, 4.6 MB.
  - The hooks in .claude/settings.json run the plugin's node scripts:
    - `capture-context.mjs` before Bash and the Spatial Editor workflow tools.
    - `ingest.mjs` after Skill, Read and PICO MCP calls, after failed PICO MCP calls, and on prompt expansion.
- **A7, doctor.** `pico-cli doctor --agent-tool claude-code --platform spatial --format json` reports PARTIAL ("usable, with non-blocking warnings"); see the table below. `pico-cli knowledge doctor --format json` reports SUCCESS.
- **A8, progress.** This file. The PRD's §0 rule says to stop here until the human restarts Claude Code.

#### Doctor after setup
| Check | Result |
| --- | --- |
| node.version | pass: v26.5.0 (20+ required) |
| cli.version | pass: 0.6.1 is up to date |
| npm.version | pass: 11.17.0 |
| perf.doctor | warn: the performance tool's dependencies are missing (`pico-cli perf doctor install --all`). Only needed for `pico-cli perf` captures |
| emulator.doctor | pass: AVD `Pico_Emulator_6_1` |
| setup.doctor | pass |
| common.pico.home | pass: ~/Library/PICO/sdk |
| common.android.sdk | pass: platform 35 and its sources |
| knowledge.doctor | pass: SDK knowledge 6.1 |
| primer.doctor | pass |
| editor.doctor | pass: Spatial Editor 6.1.7 |
| plugin.doctor | pass: pico-spatial-agentic-tools 0.6.1 configured |
| project.context.doctor | pass |

#### Environment notes for Part B (this Mac)
- **JDK.** There's no system Java: `java -version` fails, and JAVA_HOME is unset in shells. primer-cli's JDK 21.0.12 is at `~/.pico/primer-cli/jdk/jdk-21.0.12.1+1/Contents/Home`. Prefix Gradle commands with `JAVA_HOME=<that path>` and record it in CLAUDE.md. Adventio and Conjure used JDK 21 the same way on Windows.
- **Android SDK.** `~/Library/Android/sdk`: android-35, build-tools 35.0.0 and 37.0.0, platform-tools 37.0.1. ANDROID_HOME is unset, so use the template's local.properties `sdk.dir`. Android Studio isn't installed, and doctor doesn't need it.
- **PICO emulator.**
  - AVD `Pico_Emulator_6_1` (bundle 6.1.0, arm64-v8a, API 36) in ~/.pico/avd.
  - The binary is ~/Library/PICO/sdk/6.1/emulator/emulator.
  - Spatial Editor is 6.1.7.
- **Machine.** Apple M5 Pro, 24 GB, macOS 26.5.2.
- **`.gitignore` (step 9).** Add to the PRD's list the files that setup manages, as Adventio does:
  - Ignore `.pico/`, `.pico-env.json`, `.claude/settings.json`, `.claude/settings.local.json`, `.claude/skills/` and `.claude/hooks/`. They hold machine-specific paths, or setup syncs them again.
  - Track `.mcp.json`, `CLAUDE.md` and the two `PICO-*.AGENTS.md` files.
- **Git.** Nothing is committed yet; the repo has no commits.

#### Deviations
- **D1. The mockups replace the concept sketch.** docs/ui/01_concept_sketch.png wasn't supplied. PRD §6.6, Part A step 3 and Part B step 0 all expect it. The human chose the claude.ai mockups instead (2026-10-25).
  - Every PRD instruction to open the concept sketch now means docs/ui/01_main.png plus the boards listed in docs/ui/README.md. They also meet Part B step 0's check.
  - The PRD's numbers still win over the mockups (D-27).
- **D2. The commands differ from the PRD's.**
  - The PRD's doctor command has `--project "$(pwd)"`. Neither pico-cli 0.5.0 nor 0.6.1 accepts it, so doctor runs from the repo root without it, as in Conjure.
  - Setup in 0.6.1 also needs `--region` when it runs non-interactively. This repo uses `us`, the same as Adventio.

#### Known issues
- **perf.doctor warns.** Install the performance tools with `pico-cli perf doctor install --all` before the first `pico-cli perf` capture, which is Phase 1's headset perf gate. Ask the human first.
- **The plugin loads only in a new session.** The plugin's skills, hooks and MCP servers load only when Claude Code starts a new session in this repo. On first open, Claude Code asks to approve the project's MCP servers (.mcp.json).
- **The MCP servers may use a different pico-cli.** They start through `npx -y @picoxr/pico-cli`, which can resolve a different pico-cli than the global 0.6.1 (a setup warning). Part B checks that the knowledge MCP answers for SDK 6.1 before using any SDK API.

#### Flags for Phase 1 (from the mockups)
- **Look.** The mockups use their own fonts (Inter, DM Mono) and colors; the PRD says PicoTheme tokens. Phase 1 maps the PicoTheme type roles. Agree with the human how closely to follow the mockups' look.
- **Field captions.** In the mockups, filled fields show "From"/"To" captions and the date buttons show "Departure"/"Return" above their values. UI-02 and UI-04 don't. Decide in Phase 1 or 2.

#### Next
1. Restart Claude Code in this repo and approve the PICO MCP servers when asked.
2. Say "Continue with the next phase in docs/PRD.md" to run Phase 0 Part B:
   - Scaffold from the `planar` template.
   - Create CLAUDE.md by merging Appendix A into the file the CLI wrote.
   - Add `:core`, EvtFormat, GhLog, `noCompress` and `.gitignore`.
   - Build, install and launch on the emulator, and save the evidence.

### Part B (2026-10-25)

#### Done
- **Environment check (new session).** Ran the `pico-env-doctor` skill:
  - `pico-cli update --check` reports that 0.6.1 is current.
  - Doctor reports PARTIAL (usable); only perf.doctor warns. The knowledge doctor reports SUCCESS.
  - The `pico-dev-knowledge` MCP answers inside Claude Code (7,549 nodes). This resolves Part A's known issue about the plugin loading only in a new session.
  - With the project in place, doctor's overview reads SDK 6.1.9 and knowledge 6.1. Both are on the 6.1 line.
- **Step 0, sketch check.** The mockups satisfy it (D1).
- **Step 1, scaffold.**
  - Ran `pico-cli project create --template planar --name GlobeHop --package com.uaybalam.globehop --sdk-type spatial --dir ../globehop-scaffold` (template 6.1, SDK 6.1.9).
  - Moved its contents into the repo root unchanged. No file collided with docs/, CLAUDE.md or the setup files, and the sibling folder is gone.
  - The `project create` options are in CLAUDE.md.
- **Step 2, stack.** Recorded in CLAUDE.md: Kotlin 2.1.20, AGP 8.13.2, Gradle 8.13, compileSdk/minSdk/targetSdk 35/35/35, arm64-v8a, JVM target 11, JUnit 4.13.2, pico-cli 0.6.1, Python 3.14.6, and Pillow not installed. The BOM is 6.1.9, the same version the PRD was researched against.
- **Step 3, emulator.**
  - `pico-cli emulator doctor --format json` reports SUCCESS.
  - `pico-cli emulator start --avd Pico_Emulator_6_1 --format json -y` reports SUCCESS: `emulator-5554`, bundle 6.1.0, boot completed.
  - The knowledge base doesn't list Volumetric containers as unsupported on the emulator. Gestures work through eye-hand mode (mouse, no z movement) or Labs → Hand Tracking (camera, all gestures).
  - Browser: `cmd package resolve-activity` resolves https VIEW intents to PICO Browser (`com.picoxr.browser/com.google.android.apps.chrome.IntentDispatcher`), with or without the BROWSABLE category. `com.android.webview` is installed.
- **Step 4, size units.** Window sizes are in dp. A Volumetric size is declared with `WindowContainerSize(…, unit = LengthUnit.Meters)` or with the manifest's `WxHxD` plus a unit. Both are in CLAUDE.md with their knowledge-base sources.
- **Step 5, CLAUDE.md.** Appendix A is merged below the plugin-context block that setup wrote, which is kept unchanged. It adds the stack, the knowledge-base facts, the scaffold, and every pico-cli command form, each checked with 0.6.1's `--help`.
- **Step 6, `:core`.**
  - A Kotlin JVM module. `org.jetbrains.kotlin.jvm` 2.1.20 was added to the version catalog. JVM target 11, JUnit 4.13.2 from the catalog.
  - Included in `settings.gradle.kts`, and `:app` depends on it.
  - `CoreInfo.kt` sets `CORE_VERSION = 1`.
- **Step 7, logging.**
  - `core/.../log/EvtFormat.kt`, with a `LatLonValue` wrapper that renders lat/lon with 3 decimals.
  - `app/.../log/GhLog.kt`, tag `GlobeHop`.
  - `platform/SpatialApplication.onCreate` emits `app_started` before `launch(::mainApp)`.
- **Step 8, `noCompress`.** `androidResources { noCompress += listOf("jpg", "glb") }`, in AGP 8.13's DSL.
- **Step 9, `.gitignore`.** It has:
  - The template's list plus the PRD's: `*/build/`, `tools/input/`, `tools/__pycache__/`.
  - `.kotlin/`.
  - The files that `pico-cli setup` manages: `.pico/`, `.pico-env.json`, `.claude/settings*.json`, `.claude/skills/` and `.claude/hooks/`.
  - `!docs/evidence/**`, so evidence stays tracked.
- **Version.** versionName is "1.0.0" per §5.2; the template wrote "1.0". versionCode is 1.
- **SpatialUI self-check.** `Main.kt` wraps the root in `PicoTheme`. There are no Material/Material3 imports or dependencies.
- **Step 10, build and tests.** `./gradlew :app:assembleDebug testDebugUnitTest :core:test` reports BUILD SUCCESSFUL.
  - The debug APK is 32.8 MB, versionName 1.0.0.
  - Tests: CoreSmokeTest 1/1, EvtFormatTest 4/4, and the template's ExampleUnitTest 1/1.

#### Emulator verification
Run on `emulator-5554` (`Pico_Emulator_6_1`, bundle 6.1.0), with the final APK (versionName 1.0.0) installed and launched again:
- **Install and launch.** Install returned `Success`. `.platform.LaunchActivity` launched, and `dumpsys window` lists `com.uaybalam.globehop/.platform.LaunchActivity`.
- **`logcat.txt`.** Contains `I GlobeHop: EVT app_started`, about 1 s after the launch.
- **`launch.png`.** 2160×2158. It shows the empty planar template window in the emulator room, not a black image. The capture is flat, because `ro.kernel.qemu=1` classifies the target as an emulator.
- **`errors.txt`.**
  - The 55 error-level lines from the app's process are SDK and system noise: SPC IPC "cb is null", a missing Qualcomm BoostFramework class, and the MESA render node.
  - The crash buffer is empty, and there are no FATAL or ANR lines.

#### Recorded values
- BOM 6.1.9 matches the version the PRD was researched against.
- **Permissions.** The template's manifest declares none. The merged manifest adds `com.uaybalam.globehop.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, which androidx.core adds: an app-private signature permission for non-exported dynamic receivers. It's kept for now; Phase 7's release check (PRIV-01, no permissions) must account for it.

#### Deviations
- **D2, extended.** The PRD writes pico-cli commands in the `group:cmd` form (`adb:shell`, `app:install`, `capture:screenshot`). pico-cli 0.6.1 takes `group cmd`, so CLAUDE.md records the forms its `--help` lists; for example, `adb:shell` is now `pico-cli shell`.

#### Known issues
- **perf.doctor still warns.** Ask the human before running `pico-cli perf doctor install --all`.
- **Template leftovers.** These stay, per §5.2's "keep every other value the template generates":
  - the window id `YourPlanarWindowContainer` and its 1080×640 dp size, which Phase 1 replaces with SearchWindow's;
  - `box.usdz` and the 3D launcher icon drawables;
  - the `hello` string.
- **JDK.** Gradle needs `JAVA_HOME` pointing at primer-cli's JDK 21, because this Mac has no system Java.

#### Human device steps (PICO Space Pro)
- [ ] Record the headset's PICO OS build and display refresh rate in CLAUDE.md.
- [ ] Record whether controllers are available for testing.
- [ ] Install the debug APK on the headset with `pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace -d <headset id>`. Launch it with `pico-cli app launch com.uaybalam.globehop --activity .platform.LaunchActivity -d <headset id>`; the template window should appear.

## Phase 1 — Spatial shell & probes (2026-10-25)

#### Done
- **Start.** Committed Phase 0 first as `f27ad8e` (the human's choice). Loaded the `spatial-sdk-guideline`, `spatial-ui-design-style` and `spatial-ui-ability` skills. Every SDK API below was confirmed in knowledge base 6.1 (the `pico-dev-knowledge` MCP and the agent-vault files) before use; exact signatures came from the 6.1.9 artifacts through `javap`.
- **Task 1, platform.**
  - `SpatialApplication` became `platform/GlobeHopApp` and `Main.kt` became `platform/MainApp.kt` (`git mv`). The template's `content/HomePage.kt` and `hello` string are gone.
  - `MainApp` declares:
    - the default container, SearchWindow, fixed at 1280×272 dp with `windowConstraints`;
    - `globe`: Volumetric, `WindowContainerSize(0.70f, 0.70f, 0.70f, unit = LengthUnit.Meters)`, `VolumeAlignment.Gravity`, no material background, `Placement.bottom(search)`. Its content is pinned to 875 dp per side from `LocalPhysicalLengthConverter.lengthToDp(0.70, Meters)`;
    - `settings`: Planar, 720×760 dp, `Placement.right(search)`;
    - in debug builds, `webprobe`: 1024×768 dp.
  - Launcher meta-data: id `search`, `1280x272` dp, resizetype `2`. The manifest also gets a `<queries>` entry for https VIEW intents (D6).
  - `AppContainer` (manual DI, `LocalAppContainer`), `ContainerController`, `ActivityTracker`, `SystemClock`, `ContainerIds`, the `DebugHooks` interface, and `domain/GlobeSession` (open state, focus).
  - Each container logs `probe_container id size unit w_m h_m` on its first layout.
- **Task 2, config and math.**
  - `:core`: `config/{GlobeConfig,LevelSpec}` with every PRD constant, the PANEL set and `GlobeGeometry` (`scale = VOLUME_M / 0.70`); `math/{Vec3,Quat,LatLon,GlobeMath,Easing}`; `mesh/{MeshData,SphereMeshBuilder,BoundsCheck}`.
  - `:app`: `config/{UiConfig,GlobeVisualConfig}`.
- **Task 3, ECS.**
  - `ecs/MeshFactory` and `ecs/GlobeAssembler`: GlobeRoot → L0Group → the west and east hemispheres.
    - L0Group carries the rotation O(focus), a sphere collider of radius R0, and `InteractableComponent`.
    - Each hemisphere is an OPAQUE `UnlitMaterial` with its basemap texture.
  - Threading: bitmaps, mesh models, meshes and textures are made on `Dispatchers.Default`, with a fallback to Main that never triggered. Entities, components and materials are made on Main. `probe_mesh_thread` reports the split.
  - `ecs/Transforms.kt` changes each entity's built-in `TransformComponent` in place. Parts A–C had replaced it, and the SDK's Scene Inspector logged 8 error-level lines per globe build.
- **Task 4, basemap.** `data/basemap/PlaceholderBasemap` draws two 2048² hemispheres on `Dispatchers.Default` and logs `basemap_ready source=placeholder ms`. Each has:
  - the ocean in `#0E3B5A`;
  - a 15° graticule, with heavier lines for the equator, the prime meridian and ±180°;
  - "30N 60W"-style labels every 30°.
- **Task 5, SearchWindow and SettingsWindow.**
  - SearchWindow follows docs/ui/02_search_start.png:
    - row 1: the trip-type and passenger chips, the debug slot, then Recent and Settings;
    - row 2: From, swap, To, Departure, Return, Search flights;
    - row 3: the status line "Probe build", plus a "Show globe" link while the globe is closed (`globe_open_requested reason=button`).
  - Every search control is disabled. The gear opens SettingsWindow.
  - The first composition logs `launch_window_shown elapsed_ms` and opens the globe once (`reason=launch`).
  - SettingsWindow is the placeholder: the "Settings" title and `settings_placeholder`.
  - The D3 look:
    - `ui/theme/GlobeHopTheme`: PicoTheme with Inter on all 18 type roles;
    - `GlobeHopColors`: four annotated tokens;
    - 12 vector icons transcribed from the mockups' SVG paths;
    - Inter (400, 500, 600, 700) and DM Mono (400, 500) under the SIL OFL 1.1, with the license texts in `app/src/main/assets/licenses/`.
  - The PicoTheme type-role mapping is in CLAUDE.md.
- **Task 6, GlobeVolume.**
  - A SpatialView hosts GlobeAssembler at focus (20, 0) and logs `globe_opened ms`, `globe_ready level ms tris textures` and `globe_closed reason`.
  - GlobeToolbar is the system `Toolbar`, so TOOLBAR_MODE = TOOLBAR (emitted in `state`). It holds UI-07's static controls and the debug slot (D5).
- **Task 7, FrameDriver.** An ECS `System` registered with `registerSystem<FrameDriver>()` while GlobeVolume is open. DBG `frame_probe on` turns λ0 at 4°/s, computed from absolute time (D4).
- **Task 8, gestures.**
  - `ecs/GlobeGestures` registers `detectSpatialTapGesture`, `detectSpatialDragGesture` and `detectSpatialScaleGesture`, one per `pointerInput`. They're targeted at L0Group and its children and forward the raw values to a `GestureSink`.
  - The debug `TapProbe` adds the six markers and logs:
    - `probe_tap`: raw px, the converted meters, lat/lon, the nearest marker and the error;
    - `probe_drag`: per-event deltas, then totals in px and meters;
    - `probe_scale`: per-event ratios and their running product.
  - The tap conversion is in CLAUDE.md (TAP_SPACE).
- **Task 9, UI and platform probes.** SearchWindow's debug slot holds Popup, Dates, Browser and WebView; the toolbar's holds Blend and Hover. Each probe can also run by DBG.
  - **Popup:** a `SpatialPopup` under the From field with 6 two-line `ListItem`s, 420 dp wide.
  - **Dates:** `DatePickerDialog` with `DateRangePicker`. OK logs `probe_dates` with the raw millis, the UTC and local dates, and the zone.
  - **Browser:** `ExternalLinkOpener` in `main`. It adds no flags from an Activity context, and NEW_TASK otherwise.
  - **WebView:** `WebProbeWindow`, debug only.
  - **Blend:** `BlendProbe`, a 0.10 × 0.03 m quad with `BlendingMode.TRANSPARENT`.
  - **Hover:** adds or removes `HoverEffectComponent` on L0Group.
- **Task 10, lifecycle.** Each container logs `lifecycle container state=foreground|background` from its `LocalLifecycleOwner` (ON_START / ON_STOP).
- **Task 11, debug source set.**
  - `app/src/debug` holds:
    - the manifest, with the receiver and INTERNET (D-29);
    - `DebugCommandReceiver`;
    - `DebugSettings` (`globehop_debug`);
    - `DebugHooksImpl`, which turns on TECH-09 StrictMode: the thread policy catches disk reads and writes, the VM policy leaked closables, and both use `penaltyLog`.
  - The commands are §5.7's Phase 1 rows; any other command logs `debug_cmd_ignored`.
  - The release `DebugHooksImpl` does nothing.
  - The memory baseline is in CLAUDE.md.
- **Strings.** §6.5's Phase 1 entries plus `status_probe_build`. The probe labels live only in `app/src/debug/res`.
- **Build and tests.** `./gradlew :app:assembleDebug :app:compileReleaseKotlin :app:testDebugUnitTest :core:test` reports BUILD SUCCESSFUL. The debug APK is 34.0 MB. All 24 tests pass:

  | Test | Passed |
  | --- | --- |
  | GlobeMathTest | 5/5 |
  | SphereMeshBuilderTest | 5/5 |
  | BoundsTest | 4/4 |
  | LevelSpecTest | 4/4 |
  | EvtFormatTest | 4/4 |
  | CoreSmokeTest | 1/1 |
  | ExampleUnitTest | 1/1 |
- **Checks.**
  - The design-style verifier, run with the four D3 tokens: 0 errors, 0 warnings.
  - No Material or Material3 imports or dependencies.
  - INTERNET appears only in the debug manifest, and `main` has no network or WebView code.

#### Emulator verification
Four runs on `emulator-5554` (`Pico_Emulator_6_1`, bundle 6.1.0):
- **Parts A–C** ran the APK from before `ecs/Transforms.kt`.
- **Part D** ran the final APK on a freshly booted emulator. It repeated every step that builds or moves globe entities, plus the popup and "Show globe" captures.

On the first launch after a boot, SearchWindow sits mid-view, so row 3, the area under the From field and the top of the globe are in frame. On later launches the bar sits at the bottom edge.

| PRD check | Result | Evidence (docs/evidence/phase-1/) |
| --- | --- | --- |
| Launch (D) | In order: `launch_window_shown elapsed_ms=2578`, `globe_open_requested reason=launch`, `globe_opened ms=327`, `basemap_ready source=placeholder ms=44`, `globe_ready level=0 ms=12415 tris=16384 textures=2`, `probe_markers count=6`. Also `probe_container` for search (1280×272 dp) and globe (875×875 dp). This was the first launch after a cold boot | 01_launch.txt, 01_search.png, 01_globe.png (a crop of the globe's top cap) |
| Focus (D) | `globe_focus lat=32.540 lon=-116.970 reason=debug`. The globe visibly turns, and the markers sit where GlobeMath puts them (CLAUDE.md, "Globe orientation") | 02_focus.txt, 02_focus.png |
| Frame probe (D) | Between the two `state` lines, λ0 goes from −116.970 to −95.802: 21.2° in 5.33 s, inside 20° ± 3° | 03_frame.txt, 03_frame.png |
| Browser (A) | `probe_browser ok=true handler=com.picoxr.browser activity_context=true`. PICO Browser opened Google Flights showing TIJ → CUN, Dec 10–17, round trip, 1 passenger | 04_browser.txt, 04_browser.png |
| WebView (A) | `probe_webview ok=true load_ms=5048 host=www.google.com`, in the 1024×768 dp `webprobe` window | 05_webview.txt, 05_webview.png |
| Dates (A), popup and blend (D) | **Dates:** the range dialog opens; choosing a range is a headset step. **Popup:** `probe_popup rows=6 width_dp=420.00`. The list extends below SearchWindow's bottom edge but stops at about 280 dp, showing 3.7 of its 6 rows. **Blend:** `probe_blend state=on blending=TRANSPARENT z_m=0.30`, then `state=off`. The quad is outside the emulator's view | 06_probes.txt, 06_dates.png, 06_popup.png |
| Close and reopen (D) | `lifecycle container=globe state=background`, then `globe_closed reason=debug`, and "Show globe" appears in row 3. `open_globe` logs `globe_ready ms=2256`. A crop of the reopened globe was byte-identical to 01_globe.png (same focus) | 07_close_reopen.txt, 07_show_globe.png |
| Settings (A) | `settings_opened`, `probe_container id=settings size=720x760`, then `settings_closed` | 08_settings.txt, 08_settings.png |
| Background (B) | KEYCODE_HOME logs no lifecycle events. KEYCODE_SLEEP, as the last step, sends `globe` and `search` to background. Foreground is a human step | 09_lifecycle.txt |
| Process death (D) | Force-stop (`pico-cli app stop`), then relaunch: `app_started`, `launch_window_shown elapsed_ms=459`, `globe_open_requested reason=launch`, `globe_ready ms=487`. No crash | 10_process_death.txt |
| Errors (D) | Across every buffer: no FATAL EXCEPTION, ANR or am_crash lines, and the crash buffer is empty. 0 StrictMode violations and 0 Scene Inspector transform errors. The app's error-level lines are SDK and system noise | 99_errors.txt |
| Memory (B) | TOTAL PSS is 144,073 KB with SearchWindow only and 176,615 KB 10 s after `globe_ready` | meminfo_search.txt, meminfo_globe.txt |

all_events.txt has every EVT line from part D.

#### Recorded values
- **CLAUDE.md** has the probe answers, the memory baseline and the type-role mapping. It also gets two new notes: entity transforms change in place, and `--spatial` capture works only on the headset.
- **PRD task 10:**
  - **Closing GlobeVolume:** SearchWindow stays and shows "Show globe", which reopens the globe.
  - **Closing SearchWindow while the globe is open:** this needs the system close control, so it's a headset step.
  - **Process death:** after a force-stop the system restores no container. The relaunch shows SearchWindow, which opens the globe once.
  - **Reopening the default container:** the knowledge base documents no API for it, so there's no "Search bar" button (SP-09).
- **Calls that stay on Main (TECH-07):** `Entity` and component calls, `UnlitMaterial.create`, `setBaseColorTexture` and `content.addEntity`. `MeshResource.createWithMeshModel` and `TextureResource.create` run on `Dispatchers.Default`.
- **Emulator timings.** The perf gate is measured on the headset.

  | Measure | Emulator |
  | --- | --- |
  | `launch_window_shown` | 438–462 ms on a warm launch; 2,292–2,578 ms after a fresh install |
  | `globe_ready` after the request | 487–504 ms after a force-stop relaunch; 2,132–2,460 ms on a reopen or after an install; 12,415 ms on the first launch after a cold boot |
  | Main-thread part of a build | 8.5–48.6 ms |

#### Deviations
- **D3. The mockups' look under PicoTheme** (the human's decision, 2026-10-25).
  - §4 UI asks for PicoTheme tokens and no custom palette; the human chose to match the mockups closely.
  - The design-style rules forbid overriding PicoTheme's ColorScheme and painting over the window glass. So:
    - the mockups' fonts come through PicoTheme's typography: Inter on every role, with PICO's sizes and weights;
    - the four mockup accents are annotated app tokens, used directly where they apply;
    - windows keep the system glass, and the mockups' dark tint isn't painted.
  - The rule and the verifier command are in CLAUDE.md.
- **D4. Per-frame allocations (TECH-08).**
  - Task 7 asks for "a preallocated quaternion". The SDK's `Quat` is immutable and `setQuaternion` takes a new one, so every rotated frame allocates one SDK `Quat`, as in Conjure.
  - The frame probe also allocates the `:core` `LatLon` and the three `Quat`s the rotation is computed from.
  - Phase 6's TECH-08 audit can remove the `:core` allocations, for example by computing the four components of `aboutX(φ)·aboutY(−λ)` directly. The SDK one stays.
- **D5. The toolbar shows UI-07's static controls.**
  - Task 6 has the toolbar's slot show only the probe buttons.
  - The toolbar also shows UI-07's disabled controls, laid out as in 07_globe_pick: zoom out, level name, zoom in | Pick From/To | Reset.
  - The 3D probes (Blend, Hover) sit in the toolbar's slot. The 2D ones (Popup, Dates, Browser, WebView) are in SearchWindow's row 1.
- **D6. `<queries>` in the manifest.**
  - It isn't in §5.2's list.
  - Android 11+ package visibility needs it so `resolveActivity` can name the browser that `probe_browser handler=` reports.
  - It declares an intent filter only, with no permission.
- **The PRD's emulator steps.**
  - **Taps and drags.** Computer use can't drive the emulator, because macOS reports `qemu-system-aarch64` as not installed. The tap and drag probes are headset steps.
  - **Background.** KEYCODE_HOME has no effect. Background used KEYCODE_SLEEP as the run's last step, then the emulator was restarted. Foreground is a human step.
  - **Process death.** The app was force-stopped without backgrounding it first.
  - **Screenshots.** The emulator's camera is fixed, and `--spatial` capture works only on the headset. The toolbar, the blend quad and most of the globe are out of view. 01_globe.png, 02_focus.png and 03_frame.png are full-resolution crops of the globe's top cap. 09_lifecycle.txt holds both the HOME and the SLEEP results.

#### Known issues
- **Popup height.** On the emulator, SpatialPopup stops at about 280 dp and clips the rest of a 6-row list. The knowledge base documents no maximum. If the headset agrees, Phase 2's POPUP suggestion list (LIST_MAX 5) has to fit in about 280 dp or scroll.
- **Main-thread build time.** It's 47–49 ms on a fresh launch, more than one 16 ms frame, and 8.5–11 ms on a reopen or relaunch. It goes to Phase 6's audit.
- **Cold start.** On the first launch after a cold emulator boot, creating the meshes off Main took 9.7 s, against 0.1–0.4 s otherwise. The headset's numbers decide the perf gate.
- **Basemap bitmaps.** GlobeAssembler keeps the two 2048² bitmaps until the globe closes. With the globe open, PSS grows by 32.5 MB of ashmem. `TextureResource.create`'s documentation only says not to modify the bitmap while the texture is being created, so recycling the bitmaps right after creation might save about 32 MB. Phase 6's memory audit (PERF-08) tests that on the headset.
- **perf.doctor still warns.** The headset perf gate needs `pico-cli perf doctor install --all` first. Ask the human.
- **SDK log noise.** Each launch logs error-level lines from the SDK: SPC IPC "cb is null", SpatialPack "There is no change of SpatialContainerInfo!", the SPPackGlue type check, `JobSystem::initInMainThread() can only call one time!`, and others. None come from GlobeHop's code.
- **Template leftovers.** `box.usdz` and the 3D launcher icon drawables remain. HomePage and `hello` are gone.

#### Human device steps (PICO Space Pro)
Install and launch the debug APK on the headset:
```bash
pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace -d <headset id>
pico-cli app launch com.uaybalam.globehop --activity .platform.LaunchActivity -d <headset id>
```
- [ ] **Layout.** SearchWindow is readable at its default distance. Record:
  - the apparent widths of SearchWindow and GlobeVolume;
  - where the volume appears relative to the bar (below, beside, elsewhere);
  - whether the toolbar shows under the volume (TOOLBAR_MODE).
- [ ] **Ball and labels.** The globe looks like a ball (not inside-out), and the graticule labels read correctly with north up (not mirrored, not upside down). If not, Claude Code sets `WINDING_CCW` or `FLIP_V`, and this step is repeated.
- [ ] **Size.** If the globe feels too small or too large, choose a `VOLUME_M` between 0.50 and 1.00 (Phase 2's starting value).
- [ ] **Tap probe.** Pinch each of the six white markers. Claude Code reads `probe_tap`, checks that each lat/lon is within 3° of its marker (R-01), and records TAP_SPACE (DBG `probe_result "tap=ok"`, or the conversion needed).
- [ ] **Drag and scale probes.** A slow 10 cm drag to the right should log `probe_drag phase=end dx_m≈0.10`; record the units and whether the values are cumulative. A two-hand pinch-out should log a total above 1.
- [ ] **Popup probe** (the Popup chip in row 1). Does the list extend below SearchWindow's bottom edge, fully visible? Yes → POPUP, no → INLINE. On the emulator it stops after 3.7 of its 6 rows; note how many show.
- [ ] **Date probe** (the Dates chip). The range picker opens, a range can be chosen, and the logged dates match the ones picked. Claude Code records the millis convention from `probe_dates`.
- [ ] **Browser probe** (the Browser chip). PICO Browser opens a window with Google Flights for TIJ → CUN, Dec 10–17. Record what it shows: airports, dates, passengers.
- [ ] **WebView probe** (the WebView chip). The window shows the same page. Record whether it scrolls and accepts taps (input for OQ-02).
- [ ] **Blend probe** (Blend on the globe toolbar). The "FROM · TIJ" plate is see-through around the text, and the text reads upright.
- [ ] **Hover probe** (Hover on the globe toolbar). Is the globe's hover highlight subtle and pleasant? Yes → `GLOBE_HOVER = true`.
- [ ] **Closing.** Close the globe with its system control (`globe_closed reason=user`); "Show globe" brings it back (`reason=button`). Close SearchWindow while the globe is open, and record what happens.
- [ ] **Lifecycle.** Background the app and bring it back. Each container should log `lifecycle … state=background`, then `state=foreground`.
- [ ] **Memory.** With Claude Code, record the headset memory baseline in CLAUDE.md: `dumpsys meminfo` with SearchWindow only, then 10 s after `globe_ready`.
- [ ] **Perf gate.** Run `pico-cli perf doctor install --all` first, with the human's OK. Then check:
  - `launch_window_shown elapsed_ms` ≤ 2000;
  - `globe_ready` ≤ 1500 ms after `globe_open_requested`;
  - no dropped frames with `frame_probe on`.
- [ ] **Still open from Phase 0.** Record the headset's PICO OS build and refresh rate, and whether controllers are available.

#### Next
Run the headset steps above, with Claude Code reading the logs. Then say "Continue with the next phase" to start Phase 2 (core vertical slice). Phase 2 starts from the recorded VOLUME_M, TAP_SPACE, SUGGEST_MODE, date convention and GLOBE_HOVER.
