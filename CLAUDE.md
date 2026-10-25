<!-- pico-cli:plugin-context:pico-spatial-agentic-tools:start -->
@./PICO-SPATIAL-AGENTIC-TOOLS.AGENTS.md
<!-- pico-cli:plugin-context:pico-spatial-agentic-tools:end -->

<!-- pico-cli:plugin-context:pico-general-agentic-tools:start -->
@./PICO-GENERAL-AGENTIC-TOOLS.AGENTS.md
<!-- pico-cli:plugin-context:pico-general-agentic-tools:end -->

# GlobeHop

GlobeHop is a flight-search launcher for PICO OS 6. You spin a 3D globe showing every airport with scheduled service, pick From and To on the globe or by typing, and Search opens the results in the browser.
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
| Emulator | AVD `Pico_Emulator_6_1`, bundle 6.1.0 (arm64-v8a, API 36), in ~/.pico/avd. The adb id is `emulator-5554` |
| Spatial Editor | 6.1.7 |
| Headset | PICO Space Pro, PICO OS 6. OS build and refresh rate: <recorded by the human> |
| Python | 3.14.6 (Homebrew, PEP 668-managed) as `python3` |
| Pillow | Not installed; deferred to Phase 5 (the human's decision, 2026-10-25) |
| Dev machine | Apple M5 Pro, 24 GB, macOS 26.5.2 |

**Window size unit: dp.** The generated manifest sets `pico.spatial.windowcontainer.defaultsize.unit` to `dp`; the only other value is `meters`.

**Volume size declaration.** From knowledge base 6.1 (`spatial-sdk_spatial-container_manage-windowcontainers_declare-a-windowcontainer.md` and the `com.pico.spatial.ui.foundation.dsl` API reference):
- In code there are two constructors:
  - `WindowContainerSize(width: Float, height: Float, depth: Float, unit: LengthUnit?)` with `com.pico.spatial.ui.platform.LengthUnit.Meters`.
  - `WindowContainerSize(width: Dp, height: Dp, depth: Dp)`.
- In the manifest, `pico.spatial.windowcontainer.defaultsize` is `"<width>x<height>x<depth>"`, with the unit from `pico.spatial.windowcontainer.defaultsize.unit`.
- Depth applies only to Volumetric containers. Planar depth is fixed at 640 dp; the Volumetric default is 1280x1280x1280 dp.
- So GlobeVolume (SP-02) can use `WindowContainerSize(0.70f, 0.70f, 0.70f, unit = LengthUnit.Meters)`. Phase 1 confirms this at runtime.

**Emulator capabilities.** From knowledge base 6.1 (`spatial-toolkit_pico-emulator_understand-the-differences-between-the-pico-emulator-and-the-actual-device.md`, `spatial-toolkit_pico-emulator_hand-tracking.md`) and Phase 0 checks:
- **Volumetric WindowContainers** aren't on the emulator's unsupported list. Phase 1 confirms they open and render.
- **Spatial gestures.**
  - Eye-hand mode works with the mouse, but the hand can't move along z; move the camera instead.
  - Settings → Labs → Hand Tracking uses the Mac's camera and supports every Spatial SDK gesture (tap, drag, scale). Near-field interaction is still preliminary.
- **Not supported:** body and object tracking, SpatialML, 8K/HEVC video, high-definition UI rendering and foveated rendering. The emulator renders at 2K, with a smaller FOV than the headset.
- **Browser.** `cmd package resolve-activity --brief -a android.intent.action.VIEW -d https://example.com` resolves to `com.picoxr.browser/com.google.android.apps.chrome.IntentDispatcher` (PICO Browser), with or without the BROWSABLE category. The system WebView (`com.android.webview`) is installed (2026-10-25).

**Recorded in Phase 1.** Each of these is `<recorded in Phase 1>` for now:
- Probe answers: VOLUME_M, FLIP_V, WINDING_CCW, TAP_SPACE, drag units, SUGGEST_MODE, TOOLBAR_MODE, GLOBE_HOVER, the date millis convention, intent flags and mesh threading.
- The PicoTheme type-role mapping.
- The memory baseline (TOTAL PSS).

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
- **Entry chain** (renamed in Phase 1):
  - `platform/SpatialApplication.kt` is the Application. It emits `app_started`, then calls `launch(::mainApp)`.
  - `platform/LaunchActivity.kt` (`SpatialLaunchActivity`) is the launcher.
  - `Main.kt` holds `mainApp`, which declares `DefaultWindowContainer { PicoTheme { HomePage() } }`.
  - `content/HomePage.kt` is empty.
- **Launcher window meta-data** (template values until Phase 1):
  - id `YourPlanarWindowContainer`
  - style `1` (Planar)
  - `1080x640` dp
  - resizetype `1` (ContentMinSize)
  - resizerestriction `0`
  - worldscaletype `1` (Dynamic)
  - captionbar `0`
  - materialbackground `1`
- **Template sample asset:** `app/src/main/assets/box.usdz` (unused).
- **Modules:** `:app` (Android) and `:core` (pure Kotlin JVM through `org.jetbrains.kotlin.jvm` at the pinned Kotlin version, with JUnit from the version catalog).

## Commands
Run every command from the repo root. pico-cli 0.6.1 takes the space form (`group cmd`); each command below was checked with `--help`.

**Gradle.** Prefix each Gradle command with `JAVA_HOME="$HOME/.pico/primer-cli/jdk/jdk-21.0.12.1+1/Contents/Home"`.
- Build: `./gradlew :app:assembleDebug`
- Unit tests: `./gradlew testDebugUnitTest :core:test`
- Lint: `./gradlew :app:lintDebug`

**Environment check.** `pico-cli doctor --format json --platform spatial --agent-tool claude-code`. pico-cli 0.6.1 has no `--project` flag, so run it from the repo root.

**Tools.** Python 3 is `python3`.
- Airport data: `python3 tools/build_airports.py --commit b529623d2a0b09a9be78d37fc7a7a5e1e16e3451 --out app/src/main/assets/data` · `python3 tools/build_airports.py --self-test`
- Basemap: `python3 tools/build_basemap.py --src tools/input/basemap/<file> --out app/src/main/assets/basemap` · `--self-test`
- Placeholder models: `python3 tools/gen_placeholder_models.py --out app/src/main/assets/models` · `--self-test`
- UI mockups: docs/ui/README.md (it also has the command that renders a board again with headless Chrome).

**Emulator**
- Health: `pico-cli emulator doctor --format json` · `pico-cli emulator status --format json` · `pico-cli shell getprop sys.boot_completed --device emulator-5554` (returns `1` when booted)
- Start: `pico-cli emulator start --avd Pico_Emulator_6_1 --format json -y`. It waits for boot. Add `--watch` to restart the emulator if it exits or adb goes offline.
- Stop: `pico-cli emulator stop`

**App on the emulator or device.** Pass `-d <device>` to pick one; `pico-cli shell` takes `--device <id>`.
- Install: `pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace`
- Launch: `pico-cli app launch com.uaybalam.globehop --activity .platform.LaunchActivity`
- Stop: `pico-cli app stop com.uaybalam.globehop`
- **Logs.**
  - App log: `pico-cli app logcat -p com.uaybalam.globehop -n 0`. Add `-l E` for errors and `-C` to clear the buffer first.
  - Events only: `pico-cli log -t GlobeHop -n 0`.
  - `-p` filters by the running app's PID, so after a crash use `pico-cli log -b crash -n 0`.
- Crash watch: `pico-cli app watch-crash com.uaybalam.globehop --start --activity .platform.LaunchActivity`
- Screenshot: `pico-cli capture screenshot -o docs/evidence/phase-N/<name>.png`. `--spatial --size <WIDTHxHEIGHT>` captures the native spatial view.
- Recording: `pico-cli capture record -o docs/evidence/phase-N/<name>.mp4 -t <seconds>`
- Profiler: `pico-cli perf doctor` · `pico-cli perf session|trace|live|daemon` (options from `--help`). Its dependencies aren't installed yet; `pico-cli perf doctor install --all` installs them (ask the human first).
- Shell: `pico-cli shell <command ...>`. Never use `input tap` for spatial containers.
- Debug input (debug builds, from Phase 1): `pico-cli shell "am broadcast -a com.uaybalam.globehop.DEBUG -p com.uaybalam.globehop --es cmd <cmd> --es arg '<value>'"`. docs/PRD.md writes this as "DBG <cmd> [arg]".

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
- Asset loading, I/O and ML run off the main thread. SDK calls that must run on the main thread stay there.
- Every tunable number lives in a config object.
- Every acceptance-relevant state change logs "GlobeHop EVT <event_name> key=value" through the Log wrapper: `log/GhLog.kt` over `:core`'s `EvtFormat`.
- Never hand-edit PICO Spatial Editor scene files unless the PICO docs mark the format as text-editable.
- Placeholder assets use the PH_ prefix.
- Secrets go in local.properties or environment variables, never in source.
- **Project-specific:**
  - The app has no network code (only the debug WebView probe). Results open in the browser through `LinkOpener`.
  - Never use Google Maps Platform, Google Earth or any other map-tile service (D-03).
  - Airport data comes only from `tools/build_airports.py` at the pinned commit, and imagery only from `tools/build_basemap.py`.
  - Globe meshes are generated in `:core` and stay inside the volume (`BoundsTest`).
  - Picking is lat/lon math in `:core`, never per-airport entities.
  - All globe meter values scale with `GlobeConfig.VOLUME_M`.
- UI references: docs/ui/README.md maps each mockup board to its PRD requirements. The mockups set layout, states and copy; the PRD's numbers and PicoTheme win where they differ (D-27).

Definition of done: the app builds, the unit tests pass, it installs and launches on the emulator without a crash or ANR, the evidence is saved, docs/PROGRESS.md is updated, and the human checklist is printed.
