# GlobeHop — Progress

PRD: docs/PRD.md (v1.0, saved unchanged on 2026-10-25; same sha256 as the supplied file, `89b6bdaf…cefaf2`). Evidence: docs/evidence/phase-N/. UI references: docs/ui/ (see docs/ui/README.md).

| Phase | Status |
| --- | --- |
| 0 — Environment & scaffold | Done on the emulator (2026-10-25). Part A set up the PICO tooling at local scope. Part B added the planar scaffold, `:core`, EVT logging and the launch evidence. The human device steps are pending |
| 1 — Spatial shell & probes | Done on the emulator (2026-10-25). The tap/drag/scale, label orientation, popup, date, blend, hover, lifecycle and perf answers wait for the human's headset steps |
| 2 — Core vertical slice | Done on the emulator (2026-10-25). Typing, globe picks, the candidate list, trip rules and Google Flights links pass every DBG check; the headset checks feel, readability and the perf gate |
| 3 — Trip memory, settings & providers | Done on the emulator (2026-10-25). The trip and recents survive kills and an emulator restart; Kayak, Skyscanner and every Settings switch pass the DBG checks. The headset checks each provider's links and the perf gate |
| 4 — Zoom levels, all airports & labels | Done on the emulator (2026-10-25). Every level, tap-to-zoom, "Zoom in here", pans, scales, the busy rule and the idle spin pass the DBG checks with no crash; cap builds take 177–937 ms on the emulator against PERF-03's 300 ms, whose gate is the headset's. The headset checks pinches, readability and the perf gate |
| 5 — Earth imagery & route | Done on the emulator (2026-10-25). Blue Marble tiles at every level, the TIJ → CUN arc, plane and label, the route rules and reduce motion pass the DBG checks with no crash. Two fixes came from the emulator: no decoded-tile cache (D23) and one globe texture (D26). Memory peaks at baseline + 82.5 MiB. Timings await an unlocked Mac and the headset, which also checks the imagery, the route's look and the perf gate |
| Zoom-3D prototype (branch `zoom-3d`) | Merged into `main` by the human (PR #1, 2026-10-26). Iteration 2: every level shows the whole globe in a volume grown to fit it (0.70 → 2.12 m), the plane flies at every level, and drags and fly-tos turn the globe live |
| Search bar fidelity pass (branch `search-ui-fidelity`) | Merged into `main` by the human (PR #2, 2026-10-26): rounded date buttons and Search flights, a date panel that fits (an Augment, as in mockup 04), and no probe chips. The headset checks the panel's look and placement |
| Fares from SerpApi (branch `fares-serpapi`) | Merged into `main` by the human (PR #3, 2026-10-26): fares for the human's trip in the status line, a side panel and a label on the globe, checked with fake and live fares (3 searches) |
| Fares window (branch `fares-window`) | Merged into `main` by the human (PR #4, 2026-10-27): fares only after Search flights, in their own window right of the bar; airline logos cached on the device; a flight opens on Google Flights (D28). The headset checks the window's place and look and the links |
| Globe left of the bar (branch `globe-left`) | Merged into `main` by the human (PR #5, 2026-10-28): GlobeVolume opens left of the bar instead of below it, and Settings opens below the bar (D29). The headset checks the spots, the globe's distance and Settings over the date panel |
| Saved trips, Parts 1 and 2 (branch `saved-trips`) | Built on the emulator (2026-10-28). Part 1: each fare row saves the flight, and the Trips window (board 3) takes the fares window's place with the saved trips, their prices and notes (D30), on fake fares. Part 2: About, "From the airport" and Things to do (board 4, D31), checked with fake and live details; 2 SerpApi searches. The headset checks the window, the photos and the places |
| Globe relief (branch `sergio/feature/relief`) | Merged into `main` by the human (PR #14). Built on the emulator (2026-11-19): relief shading at every level and the ocean coloured by depth (D45); the whole globe risen ×40 at every level as a 1° terrain mesh, the detail patch draped on it, the markers standing on it and picking aimed at them (D46). The headset checks the look, the height in stereo and the frame rate |
| Living oceans (branch `sergio/feature/livingwater`) | Built on the emulator (2026-11-20): the Water Lab's "Today" look, the human's pick: eight wave trains moving with the trade winds and the westerlies, shading the water and breaking up a soft sun glint, on water only and still with Reduce motion (D47). The headset checks the waves' smoothness, the glint and the frame rate |
| One sharp globe (branch `sergio/feature/sharp-globe`) | Built on the emulator (2026-11-20): the whole globe at full detail at every level, one 16384 × 8192 imagery and one 8192 × 4096 relief texture in ASTC, with no detail patch, so nothing changes as the globe turns; the waves stay on while it turns (D48). The app's memory went down; the APK went up 93 MB. The headset checks the sharpness, the colours and the frame rate |
| Chupi, the hummingbird companion (branch `chupi-companion`) | Merged into `main` by the human (PR #17, 2026-11-23). C0–C2 done on the headset (2026-11-21). C3 (2026-11-22–23): Chupi flies in the room Stage it shares with the landmarks, reacts to the app without AI, and rests in a perch window of its own left of the globe, tuned over six rounds on the headset (D50) |
| Chupi's daily questions (branch `d53-chupi-daily-limit`) | Built on the Windows PC (2026-11-26–27): at most 3 questions to Chupi in any 24 hours per headset, counted only by World Hop's gate (`server/chupi-gate/`) on its own clock (D53). Since D54 the gate also answers: it asks Claude with its own keys, so the app holds no key for Chupi, and a first visit can ask at once. Written and tested here; the gate isn't deployed yet, so builds can't chat until it is (board 40) |
| Chupi, C4: a simple trip-planning chat (branch `sergio/feature/chupi-chat`) | Built on the emulator (2026-11-23), with fake answers: pinch Chupi and a chat box opens above its perch; you type, it thinks, chirps and replies, with Claude (Sonnet 5.5) and its prompt in PromptLayer, only today's date sent. Builds, tests and lint pass. Live (the human's OK): the template created in PromptLayer, then five questions answered by Claude on the emulator. The headset checks remain |
| V2 round 5 (branch `v2-round5-boards`) | Planned (2026-11-27): a No Internet page and popup, and a welcome that says what World Hop is (D55). Step 0 done on the headset: how PICO OS reports the connection. Nearer windows and a ring that shows only on look were tried and undone; the route label now clears the From and To labels. Talk to Chupi joined the controls column (2026-11-28); the app now tracks whether Chupi is on the scene, and that button brings a missing Chupi back (2026-11-29). Boards next |
| Chupi offline: a multiple-choice trip finder (branch `sergio/chupi-offline`) | Built (2026-11-28, D56 step 2): Chupi works with no internet and no AI. Four steps of multiple-choice questions lead to three picks from a built-in guide of 60 places, and Set up fills the trip. The picks window is as tall as what it shows (2026-11-29). The AI chat is switched off. Checked on the emulator; the guide's draft and the headset checks wait for the human, and step 3 (the Convex sign-in gate) waits for a decision |
| Offline mode and live mode (D57, branch `sergio/chupi-offline`) | Built and checked on the emulator (2026-11-29, step 2): Settings' Live services switch, off on a fresh install, with no network request while it's off. Offline, Save plan (the dock, Chupi's box) saves the trip as a plan with Book on Google Flights, Plan my trip lays out the days from Chupi's ideas (799, for the human's review), and the walk-through runs. Boards 52–54. The headset checks are open |
| A fuller offline day (D58, branch `sergio/chupi-offline`) | Built and checked on the emulator (2026-11-29): offline Plan my trip lays out breakfast, a morning sight, lunch, an afternoon sight and dinner, with check-in and check-out, Day 1 after the landing, and meals near the day's sights. 869 sights and 1,007 meal picks in 454 areas, drafted for the human's review. Board 54 redrawn. The headset checks are open |
| World Hop in Simplified Chinese (D59, branch `sergio/chupi-offline`) | Built and checked on the emulator (2026-11-29): every screen, Chupi's guide, its 1,876 ideas and meals, the shelf and 3,109 airports' names in Simplified Chinese, with Settings → Language (System · English · 简体中文) and a restart to switch. Chinese search finds airports (东京 lists Haneda and Narita). Drafted for the human's review; the headset checks are open |
| Your own API keys, and Plan my trip's prompt in the app (D60, branch `sergio/chupi-offline`) | Built and checked on the emulator with made-up keys (2026-11-30): no key in the APK; Settings → Your API keys takes the user's SerpApi and Anthropic keys, encrypted on the headset and checked for free when saved; Plan my trip's prompt is in the app, and World Hop asks PromptLayer for nothing. Real keys and the headset are the human's checks |
| A new package for VibeLab (D61, `main`) | Built (2026-12-18): VibeLab refused `com.uaybalam.globehop` as taken, so the applicationId, the namespace and every Kotlin package are `com.uaybalam.worldhop`. 934 unit tests pass and debug and release compile, keyless; not built as an APK or run yet |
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

## Phase 2 — Core vertical slice (2026-10-25)

#### Done
- **Start.** Phase 1 was committed as `fd5df28`. The Phase 1 headset answers weren't recorded yet, so the human decided (task 1):
  - **The emulator values** for VOLUME_M (0.70), FLIP_V (false), WINDING_CCW (true), TOOLBAR_MODE (TOOLBAR), GLOBE_HOVER (false) and TAP_SPACE (`convertPosition` to volume meters). Each stays one config value the headset results can change.
  - **SUGGEST_MODE = POPUP**, with a scrolling list. SearchWindow stays 1280×272 dp.
- **Task 2, airport data.** `tools/build_airports.py` (stdlib only, §6.3) downloaded the pinned OurAirports snapshot into the git-ignored `tools/input/ourairports/b529623d…/` (airports.csv 12.7 MB, countries.csv 24.6 KB), then wrote `app/src/main/assets/data/airports.tsv` (360 KB) and `airports_meta.json`.
  - The output has 4,133 airports in tiers 1,151 / 2,093 / 889, with T3 = 764 small, 71 seaplane and 54 heliport. No duplicate IATA codes were dropped.
  - `--self-test` passes, including the TIJ row.
  - `core/build.gradle.kts` passes `dataDir` to the tests and declares the data as a test input.
- **Task 3, `:core` airports.**
  - `Airport`, `AirportKind`, `Tier`, `AirportCodec` (FR-01's validation; invalid rows are skipped and counted), `AirportIndex` (sorted, by IATA, per tier, unit-vector floats), `AirportsState`, `AirportSearch` (FR-02's scores and order), `TextNorm` and `DefaultFocus` (FR-21).
  - `math/Geo` (FR-22, with `DistanceUnit` per D-22), and `config/{AirportConfig, SearchConfig}`.
- **Task 4, `:core` trip and links.** `Field`, `TripType`, `TripDraft`, `TripAction` (with `SelectSource`), `TripReducer` (FR-03, which returns its EVTs as data), `TripRules` (FR-04, plus `sanitize` for Phase 3) with `BlockReason`, `SearchThrottle` (FR-07), `FlightProvider`, `LinkQuery` and `FlightLinkBuilder` (Google Flights only), and `config/{TripConfig, LinkConfig}`.
- **Task 5, `:core` globe and mesh.**
  - `GlobeViewState`, `GlobeAction`, `GlobeEffect`, `GlobeReducer` (FR-08 at L0), `GlobePicker` (FR-10 by chord distance on the unit vectors), `PickResolver` (the Phase 2 subset), `CandidateList`, `VisibleSet`, `GlobeEvents` and `OrientationAnimator` (FR-11).
  - `DotMeshBuilder` (FR-13), `LabelPlanner` and `LabelQuadBuilder` (FR-14's From/To rules), and `config/LabelConfig`.
  - `GlobeMath.orientationInto` writes O(focus) without allocating, and `Quat.fromTo` stands the pins on their normals.
- **Task 6, domain.**
  - `data/airports/AssetAirportRepository` loads on Dispatchers.IO at startup, builds the search's normalized strings in the same pass, and logs `airports_loaded`.
  - `domain/TripRepository` and `domain/GlobeSession` hold the app-scoped state behind the reducers. GlobeSession runs fly-tos through a `FlightRunner` (GlobeViewModel) and settles the drawn focus before any interaction.
  - `domain/SearchCoordinator` and `domain/SearchStatus` (UI-05's priority).
  - `AppClock` has DBG `today`. The link opener is swappable, with the debug `FakeLinkOpener` logging `link_captured`.
- **Task 7, ECS.**
  - `DotsAssembler`: one T1 mesh, rebuilt off Main without From/To.
  - `PinAssembler`: SDK cylinder and sphere primitives on the airport's normal.
  - `LabelAtlas` (Inter Bold at 40 px, shelf-packed into 1024²) and `LabelAssembler` (one TRANSPARENT mesh).
  - All three hang off L0Group. Meshes swap through `ModelComponent.mesh` and pins hide with `Entity.enabled`, so no component is replaced.
  - `GlobeViewModel` is the gesture sink (taps → `GlobePicker.latLonAt` → `TapAt`; L0 drags rotate live) and runs fly-tos through FrameDriver. TapProbe and its markers are no longer installed.
- **Task 8, SearchWindow.**
  - `AirportField` (D7) with `SuggestionList`: a 120 ms debounce, the search on Default, and a scrolling popup.
  - The trip-type and passenger `Menu`s, swap, and `DatesButtonRow` with `DatePickerDialog` (a range or a single date; UTC-midnight conversions in `DateMillis`).
  - `StatusLine`, Search flights in the primary accent when Ready, `BrowserFailureDialog` (Copy link → clipboard, a "Link copied" snack, `link_copied`), and the globe's "No airports here" snack (4 s).
  - Choosing an airport by text flies the globe to it.
- **Task 9, GlobeToolbar.** The Pick segment is bound to the active field, and Reset flies to From or the default focus. The zoom buttons stay disabled. `CandidateListPopup` is a SpatialPopup above the Pick segment: "Which airport?", up to 5 rows, and Cancel.
- **Task 10, debug commands.** §5.7's Phase 2 rows: `today` and `link_opener` (persisted in `globehop_debug`) in DebugHooksImpl, and the search and globe commands in the ViewModels (TECH-03). `dump_state` adds the trip, the status reason, the candidate count, SUGGEST_MODE and today.
- **Strings.** §6.5's Phase 2 entries, plus three it doesn't list: `clear_field`, `select_dates` and `ok`. The Phase 1 `status_probe_build` is gone.
- **Build and tests.** `./gradlew :app:assembleDebug :app:compileReleaseKotlin :app:testDebugUnitTest :core:test` reports BUILD SUCCESSFUL. The debug APK is 34.6 MB. All 106 tests in 23 classes pass:
  - the PRD's 14 new classes;
  - GlobeReducerTest (7);
  - two new BoundsTest cases for the dots and the labels;
  - GlobeMathTest's `fromTo` and `orientationInto`;
  - `:app`'s DateMillisTest (2).
- **Checks.**
  - The design-style verifier, with the four D3 tokens: 0 errors, 0 warnings.
  - No Material or Material3.
  - The release build's merged manifest declares only androidx's `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (Phase 0), with no INTERNET.

#### Emulator verification
`emulator-5554` (`Pico_Emulator_6_1`, bundle 6.1.0), freshly booted, so the search bar sits mid-view with the globe's top cap in frame. A script drives each DBG step and waits for the EVT line that confirms it. Every line below comes from the final APK (FLIP_V true); an earlier run with FLIP_V false logged the same EVT lines.

| PRD check | Result | Evidence (docs/evidence/phase-2/) |
| --- | --- | --- |
| Launch | `airports_loaded count=4133 t1=1151 t2=2093 t3=889 skipped=0`; `globe_focus lat=38.113 lon=-95.946 reason=default` (the US mean, D-19); `globe_ready level=0 tris=23290` (16,384 + the 6,906 dot triangles) | 01_load.txt, 01_search.png, 01_globe.png (the cap: amber T1 dots) |
| From by typing | `today`, `link_opener fake`, `type tij` → `suggestions field=FROM query=tij count=2 first=TIJ`; `suggest 1` → `airport_selected field=FROM iata=TIJ source=search`, `field_active field=TO reason=auto`, then `globe_focus lat=32.541 lon=-116.970 reason=search` once the fly-to lands | 02_from.txt, 02_from.png |
| Globe pick | `tap "61.179 -149.993"` → `globe_pick … candidates=1 result=select`, `airport_selected field=TO iata=ANC source=globe` | 03_globe_pick.txt, 03_globe.png |
| Candidate list | `field to`, `tap "40.639 -73.779"` → `globe_pick … candidates=14 result=list`, `candidate_list_shown count=5`; `pick_list 1` → `candidate_chosen index=1 iata=JFK`, `airport_selected field=TO iata=JFK source=list`. The list opens above the toolbar, out of the emulator's view | 04_list.txt, 04_list.png |
| Search | `search_blocked reason=NO_DEPARTURE`; `dates_set dep=2026-12-10 ret=2026-12-17`; `search_started provider=GOOGLE_FLIGHTS from=TIJ to=JFK type=ROUND_TRIP pax=1 dep=2026-12-10 ret=2026-12-17`; `link_captured url=https://www.google.com/travel/flights?q=Flights+from+TIJ+to+JFK+on+2026-12-10+returning+2026-12-17` | 05_search.txt, 05_ready.png |
| One way | `trip oneway`, `pax 2`, `search` → `link_captured url=…+on+2026-12-10+one+way+2+adults` | 06_oneway.txt |
| Blocked | `dates "2026-10-20"` → `search_blocked reason=DEPARTURE_PAST`; TIJ typed into To → `search_blocked reason=SAME_AIRPORT` | 07_blocked.txt, 07_status.png |
| Drag | `swapped from=TIJ to=TIJ`; `drag "0.05 0"` → `globe_focus lat=32.541 lon=-127.201 reason=drag`: λ0 −10.231°, inside 10.2° ± 0.1 | 08_drag.txt, 08_globe.png |
| Real hand-off | To = CUN, `dates "2026-12-10"` → `state … status=READY` (one way TIJ → CUN, 2 passengers); `link_opener real`, `search` → `search_started … to=CUN type=ONE_WAY pax=2`, `link_opened ok=true handler=com.picoxr.browser`. The emulator has PICO Browser, so no failure dialog | 09_real_link.txt, 09_ready.png, 09_dialog.png |
| Pins and labels | DBG `focus "-20 -105"` and `"-35 -100"` turn TIJ and CUN high onto the visible cap. The blue and coral pin heads show, with "FROM · TIJ" and "TO · CUN" on their plates just north of them, and the basemap's labels read "30N 120W" upright beside Tijuana. With FLIP_V false the same view showed upside-down labels at the opposite latitude and no pin labels (D9) | 09_labels_20_105.png, 09_labels_35_100.png |
| Errors | No FATAL EXCEPTION, ANR or am_crash lines; empty crash buffer; 0 StrictMode violations; 0 Scene Inspector replacement lines. The app's error-level lines are SDK and system noise | 99_errors.txt |

all_events.txt has every EVT line of the run. Screenshots are at half resolution (1080 px); the globe crops are full resolution.

#### Recorded values
- **CLAUDE.md** has:
  - the adopted probe values and FLIP_V true;
  - SUGGEST_MODE POPUP;
  - the UTC rule for picker millis;
  - the SpatialUI notes from this phase (SearchField and TextField, pickers, snacks, menus, dialogs, ListItem, popup placement, in-place mesh swaps);
  - the EVT additions;
  - the airport-data command.
- **Emulator timings.** The perf gate is measured on the headset.

  | Measure | Emulator |
  | --- | --- |
  | `airports_loaded` | 484–929 ms |
  | `launch_window_shown` | 659–1,925 ms |
  | `globe_ready` after the request | 1,950 ms on the final run; 11,288 ms on the first launch after a cold boot (mesh creation took 7.7 s off Main) |
  | Main-thread part of a build (`probe_mesh_thread`) | 13.4–50.8 ms |
  | `suggestions` | 12–63 ms |
  | Fly-tos | land on schedule: 0.4–0.6 s for the short hops in the run |

#### Deviations
- **D7. The airport fields are SearchFields with an overlaid clear icon.**
  - 6.1.9's SearchField has no trailing slot. TextField has one, but it top-aligns its text in the 88 dp field (seen in the first run). So the clear icon is an IconButton over the field's end.
  - SearchField takes a String, so focusing a field starts a fresh query; leaving it with nothing typed shows the airport again.
  - The active field is marked by the accent globe icon, because no outline API exists for a field that isn't focused.
- **D8. The date pickers can't bound their selectable dates.** 6.1.9 has no selectable-dates or year-range option, so out-of-range picks are blocked by TripRules, with the UI-05 messages.
- **D9. FLIP_V is true.**
  - The human adopted the emulator values, which included the FLIP_V false default. The emulator then showed the runtime sampling `uv0` from the bottom-left, which the knowledge base doesn't document: the basemap labels were upside down at the opposite latitude, and the pin labels sampled the atlas's empty rows.
  - Phase 2 set FLIP_V true, as Phase 1's human step prescribes. BlendProbe follows it too.
- **D10. Fly-to slerps the focus along the great circle.** FR-11 says "slerps from the current to the target orientation".
  - Each frame's orientation is O(focus(t)), so north stays up the whole flight and an interrupted flight rests exactly where it's drawn.
  - The duration uses the great-circle angle: 1,200 ms for 180° and 400 ms for 30° (OrientationAnimatorTest).
- **Smaller notes.**
  - **Pins and labels at any tier.** At L0, pins and labels show for From and To whatever the tier. FR-15's "when the airport is shown at the level" is read as visibility, so a T2/T3 airport chosen by text still gets its pin.
  - **§6.5 additions:** `clear_field`, `select_dates` and `ok`.
  - **EVT additions:** `globe_focus reason=default`, `airports_failed reason ms`, and the debug-only `debug_settings`.
  - **`field_active`.** `SetActive` logs `field_active reason=user` even when that field was already active (FR-03), and DBG `field` relies on it.
  - **Debug builds** keep the Phase 1 probe chips, because the Phase 1 headset checklist needs them. TapProbe isn't installed.
  - **Field captions.** The mockups' captions ("From"/"To" above the value, "Departure"/"Return" above the dates) aren't drawn: UI-02 and UI-04 show only the value (the PRD wins, docs/ui/README.md), and SearchField has no caption slot.

#### Known issues
- **Long names under the clear icon.** A long "{city} ({IATA})" can run under the overlaid clear icon (D7).
- **The suggestion popup is height-capped** on the emulator (about 280 dp, Phase 1). The list scrolls; the headset may show all six rows.
- **Out of the emulator's view:** the candidate list and the toolbar, which open below the bar. `candidate_list_shown count=5` is the emulator evidence; the headset checks the popup above the toolbar.
- **The pins' stems** assume `createCylinder` lies along +y (undocumented). The emulator shows only the heads from above; the headset checks the pins stand on the globe.
- **Cold-start timings on the emulator** exceed the headset gates (`airports_loaded` up to 929 ms against 300; `globe_ready` 11.3 s against 1.5). The fast run shows 484 ms and 1.95 s, and the headset decides.
- **perf.doctor still warns.** The headset perf gate needs `pico-cli perf doctor install --all` first; ask the human.
- **State after the run.** The final run leaves the debug clock on the device's date (`today off`) and the real link opener on. PICO Browser keeps the tabs the runs opened.

#### Human device steps (PICO Space Pro, debug build)
Install and launch the debug APK on the headset:
```bash
pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace -d <headset id>
pico-cli app launch com.uaybalam.globehop --activity .platform.LaunchActivity -d <headset id>
```
- [ ] **Search by typing.** Type "cancun", "sao paulo" and "new york". The suggestions are the right airports, and choosing one turns the globe to it with a labeled pin.
- [ ] **Picking on the globe.** Pinch an isolated dot (Anchorage, Auckland or Papeete): it's selected directly. Pinch on Tijuana or in Western Europe: the "Which airport?" list appears above the toolbar with the nearest airports first, and choosing a row selects it.
- [ ] **Drag.** Dragging spins the globe smoothly in the direction of the hand, and north stays up.
- [ ] **Active field.** The toolbar's From | To segment and tapping a field both move the "on globe" icon, and the next pick fills that field.
- [ ] **Dates.** In the dialog, pick a range; the buttons show the dates. One way disables Return.
- [ ] **Search flights** opens the browser on Google Flights with the right airports, dates and passengers, for both a round trip with 1 passenger and a one-way trip with 2 passengers. Record anything Google Flights ignores (R-03, OQ-01).
- [ ] **Readability.** The FROM / TO labels and pins are readable at the default distance; the pins stand straight out of the globe.
- [ ] **Perf gate.** Run `pico-cli perf doctor install --all` first, with the human's OK. Then check:
  - `airports_loaded ms` ≤ 300;
  - `suggestions ms` ≤ 50 at p95 over 20 queries;
  - no dropped frames while dragging the globe.
- [ ] **Still open from Phase 1.**
  - Layout and size (VOLUME_M).
  - The globe looks like a ball, and the graticule labels read upright with north up (FLIP_V is now true).
  - Whether the suggestion popup shows all six rows.
  - The WebView probe.
  - The blend and hover probes (GLOBE_HOVER).
  - Closing the globe, and closing SearchWindow while the globe is open.
  - Background and foreground.
  - The memory baseline.
  - The Phase 1 perf gate.
  - From Phase 0: the OS build, the refresh rate, and whether controllers are available.

#### Next
Run the headset steps above with Claude Code reading the logs, then say "Continue with the next phase" to start Phase 3 (trip memory, settings and providers).

## Phase 3 — Trip memory, settings & providers (2026-10-25)

#### Done
- **Start.** Phase 2 was committed and pushed as `8af581c`. The human chose the mockups' "Units" label for the Distance row (2026-10-25).
- **Task 1, serialization and `:core` memory.**
  - `kotlinx-serialization-json` 1.8.1 and the serialization plugin 2.1.20 in `:core` (CLAUDE.md records why 1.8.1).
  - `trip/TripCodec` (DATA-03) and `trip/RecentsCodec` (DATA-04) share one JSON configuration (`trip/Decoded`): unknown fields are ignored; bad JSON, a wrong type, an unknown enum value or a bad date is the corrupt signal; passengers clamp to 1–9.
  - `trip/Recents`: newest first, at most 8, de-duplicated by from, to, type, dates and passengers.
  - `TripAction.Restore(draft, source)` logs `airport_selected source=restore|recent`, and `TripConfig.SAVE_DELAY_MS` is 500.
  - A new `settings/` package: `AppSettings` (DATA-05's defaults, the provider fallback, the D-22 units) and `LabelScale`.
- **Task 2, stores and repositories.**
  - `data/store/JsonFile`: a `*.tmp` write, fsync, an atomic move, and corrupt files renamed `*.corrupt-<epochMs>` (DATA-06).
  - `FileTripStore`, `FileRecentsStore` and `PrefsSettingsStore` (`globehop_prefs`, DATA-05). Every call runs on Dispatchers.IO.
  - `TripRepository`:
    - restores the trip at launch through `TripRules.sanitize` (`trip_restored`);
    - saves 500 ms after the last change (`trip_saved`);
    - applies recents the same way (`recent_applied`).
  - `RecentsRepository` records each started search (`recents_saved count`) and clears them (`recents_cleared`).
  - `SettingsRepository` applies changes live and logs `settings_changed`.
  - `AppContainer.start()` sequences the startup (D13).
- **Task 3, providers.**
  - `FlightLinkBuilder` builds Kayak and Skyscanner links (FR-06), and `LinkConfig.ENABLED` has all three set to true.
  - `SearchCoordinator` uses the Settings provider, falling back to Google Flights when it's disabled.
  - The status line names the provider, and `SearchStatus.DatesPassed` shows FR-19's "Those dates have passed."
- **Task 4, `RecentMenu`** (UI-10) on the clock icon:
  - up to 8 items, titled "TIJ → CUN" in DM Mono;
  - subtitles "Dec 10–17 · 2 passengers", "Dec 10 · One way · …" or "Dec 23 – Jan 3";
  - "No recent searches" when empty.
  - Choosing one restores it and flies the globe to its From.
- **Task 5, Settings.**
  - `SettingsWindow` and `SettingsViewModel` (UI-09), laid out as in docs/ui/10–11: a fixed title, then a scrolling column with a ScrollIndicator.
  - **Rows:**
    - the provider rows (D12);
    - the Auto-rotate and Reduce motion switches;
    - the Label size and Units segments;
    - Clear recent searches (two taps within 3 s);
    - About, with the version, the credits, the snapshot date from airports_meta.json ("Oct 22, 2026"), the privacy line and the trademarks (PRIV-03).
  - **Reduce motion** lives in the pure GlobeReducer: fly-tos and Reset land at once, and turning it on mid-flight lands the flight.
  - **Label size** rebuilds only the From/To labels (UI-13).
- **Task 6, debug commands.**
  - §5.7's Phase 3 rows: `provider`, `recent`, `clear_recents`, `reduce_motion`, `auto_rotate`, `label_scale`, `units` and `kill_now`.
  - Additions for the evidence: `recent menu`, `settings_scroll top|end`, `settings_clear` and `settings_spot right|above|default`.
  - `dump_state` adds the settings and the recents count.
- **Strings.**
  - §6.5's Phase 3 entries, except `km`/`mi`, which wait for Phase 5's route label.
  - Additions: `units`, `units_km`, `units_mi`, `label_scale_percent`, `about_version` and `recent_subtitle`.
  - `settings_placeholder` is gone.
- **Build and tests.**
  - `./gradlew :app:assembleDebug :app:compileReleaseKotlin :app:testDebugUnitTest :core:test` reports BUILD SUCCESSFUL. The debug APK is 35.6 MB.
  - All 143 tests in 31 classes pass:
    - the PRD's 5 new classes: TripCodecTest, RecentsTest, SanitizeTest, KayakLinkTest and SkyscannerLinkTest. TripRulesTest's sanitize case moved into SanitizeTest;
    - AppSettingsTest;
    - two GlobeReducerTest cases for reduce motion, and two TripReducerTest cases for Restore;
    - `:app`'s FileStoresTest (4) and RecentDatesTest (4).
- **Checks.**
  - The design-style verifier, with the four D3 tokens: 0 errors, 0 warnings.
  - No Material or Material3, and no network code in the main source set.
  - The release build's merged manifest still declares only androidx's `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.

#### Emulator verification
`emulator-5554` (`Pico_Emulator_6_1`, bundle 6.1.0), from cleared app data (`pm clear`). Two scripts drive the DBG steps and wait for each step's EVT line:
- part A covers 01 and 02;
- then the emulator restarts;
- part B covers the rest.

| PRD check | Result | Evidence (docs/evidence/phase-3/) |
| --- | --- | --- |
| Restore after `kill_now` | TIJ → CUN, 2 passengers, Dec 10–17, then `search`: `recents_saved count=1`, then `trip_saved`. After `kill_now` and a relaunch: `airport_selected … source=restore` for both fields, `trip_restored from=TIJ to=CUN dep=2026-12-10 ret=2026-12-17 cleared=false` 17 ms after `app_started`, then `globe_focus lat=32.541 lon=-116.970 reason=default` once the airports load. The fields show the trip | 01_restore.txt, 01_restored.png |
| Sanitize | `today "2026-12-11"`, kill, relaunch → `trip_restored from=TIJ to=CUN dep=- ret=- cleared=true`, `state … status=NO_DEPARTURE`, and "Choose your dates." The sanitized trip is saved again | 02_sanitize.txt, 02_sanitize.png |
| Device restart (an addition) | After an emulator restart: `trip_restored from=TIJ to=CUN dep=- ret=- cleared=false` and `state … recents=1` | 02_reboot.txt, 02_reboot.png |
| Recents | `today "2026-10-22"`, `clear_recents` → `recents_cleared`. Three searches, Dec 10–17 with 2 passengers, TIJ → CUN, TIJ → MEX, MEX → CUN → `recents_saved count=1`, `2`, `3`. `recent menu` shows them newest first. `recent 2` → `airport_selected … source=recent` ×2, `recent_applied index=2`, `state from=TIJ to=MEX`, and the globe flies to TIJ (`reason=fly`) | 03_recents.txt, 03_menu.png, 03_applied.png |
| Providers | `provider kayak`, `search` → `link_captured url=https://www.kayak.com/flights/TIJ-MEX/2026-12-10/2026-12-17/2adults`. `provider skyscanner`, `search` → `link_captured url=https://www.skyscanner.com/transport/flights/tij/mex/261210/261217/?adultsv2=2`. The status line reads "Ready. Search opens Skyscanner in your browser." | 04_providers.txt, 04_status.png |
| Settings | Every group, from `settings_spot default` (top) and `settings_spot above` (middle and end), because the real spot right of the bar is out of the emulator's view: the provider rows with Google Flights checked, the switches, the Label size and Units segments, Clear recent searches, About. `settings_clear` once → "Tap again to clear", which disarms after 3 s; two taps within 3 s → `recents_cleared` | 05_settings_top.png, 05_settings_middle.png, 05_settings_end.png, 05_settings_armed.png, 05_clear_recents.txt |
| Reduce motion | `reduce_motion on` → `settings_changed key=reduce_motion value=true`. `field to`, `type lhr`, `suggest 1` → `airport_selected field=TO iata=LHR` and `globe_focus lat=51.471 lon=-0.460 reason=search` in the same millisecond, then `state … anim=false` | 05_settings.txt |
| Label size | `label_scale 1.5` → `settings_changed key=label_scale value=1.5`, then `labels_planned`. With LHR turned onto the visible cap, "TO · LHR" is a small tag at 100% and clearly larger and readable at 150% | 05_settings.txt, 05_labels_100.png, 05_labels_150.png |
| Corrupt trip.json | `{broken` written with `run-as`, then a relaunch → `store_corrupt file=trip.json renamed=trip.json.corrupt-1792973645250 reason=json`. No crash, `state from=- to=-`, and `ls files` shows `trip.json.corrupt-1792973645250` beside recents.json | 06_corrupt.txt |
| Reset | `reduce_motion off`, `label_scale 1.0`, `provider google`, `auto_rotate on` → four `settings_changed`; `today off` → `debug_cmd cmd=today arg=off`; `link_opener real` | 07_reset.txt |
| Errors | No FATAL EXCEPTION, ANR or am_crash lines; empty crash buffer; 0 StrictMode violations; 0 Scene Inspector replacement lines. A second scan after the Settings re-runs is clean too. The error-level lines are PICO SDK session noise | 99_errors.txt |

all_events_part_a.txt and all_events.txt hold the EVT lines from before and after the restart. Screenshots are at half resolution (1080 px); the globe crops are full resolution.

#### Recorded values
- **CLAUDE.md** has:
  - the serialization versions;
  - the Phase 3 SpatialUI notes (Switch, Option, SegmentControl width, MenuItem's subtitle, ScrollIndicator, ListItem colors, no borders);
  - the memory design and startup order;
  - the EVT and DBG additions;
  - the commands for inspecting the stored files.
- **Emulator timings.** The perf gate is the headset's.

  | Measure | Emulator |
  | --- | --- |
  | `trip_restored` after `app_started` | 17–51 ms |
  | `trip_restored` vs `airports_loaded` | −207, −306 and −829 ms: the trip is restored before the airports finish loading (gate: ≤ +100 ms) |
  | `airports_loaded` | 216–314 ms on relaunches; 859 ms after a cold boot |
  | `launch_window_shown` | 442–502 ms; 1,846 ms on the first launch after the restart |
  | `globe_ready` | 568–728 ms; 13,296 ms on the first launch after the restart |
  | `recents_saved` after `search_started` | 13–22 ms |

#### Deviations
- **D11. Settings surfaces.**
  - Each group's rows sit on one rounded surface in `fillTertiary`, without the mockups' hairline border: the design-style verifier forbids app-authored borders (R10).
  - The armed "Tap again to clear" row is the mockups' faint accent fill with an accent icon, without the outline, because SpatialUI's Button and ListItem have no border.
  - The rows are native `ListItem`s, which draw their own rounded fill, so a group reads as rows inside a card rather than the mockups' flush rows.
- **D12. The provider rows use Checkbox, not Option.** 6.1.9's `Option` renders as a filled 48 dp chip and centers its content in a full-width row (seen on the emulator). The rows are `ListItem`s led by the round `Checkbox`, PICO's own single-choice pattern (sample_material_light), with `selectable(role = RadioButton)` on the row. The check mark replaces the mockups' radio dot.
- **D13. The launch restore doesn't wait for the airports.**
  - The first build restored after `airports_loaded`. It measured 123 and 150 ms, over the 100 ms gate, because the step queued behind SearchWindow's first composition on Main.
  - Now `AppContainer.start()` restores as soon as trip.json is read: sanitizing needs only today's date. Once the airports load, `dropUnknownAirports` clears any code the data lacks (`field_cleared`), and the globe faces From.
  - `start()` runs after the debug hooks install, so a debug-fixed date applies.
- **Smaller notes.**
  - **Choosing a recent** keeps the active field and the provider setting (the stored `provider` is only kept for the record), and flies the globe to its From (`globe_focus reason=fly`).
  - **"Those dates have passed."** shows only after a recent whose dates were cleared (FR-19). A launch restore with cleared dates shows "Choose your dates.", as the PRD's 02 step expects.
  - **`settings_changed`** is logged on every set, even to the current value, so 07_reset shows all four settings.
  - **The PRD's Modify list.** FrameDriver and DebugCommandReceiver didn't change: reduce motion is in the reducer, and `kill_now` is handled in DebugHooksImpl.
  - **Additions:**
    - the EVTs `store_corrupt`, `store_write_failed` and `globe_focus reason=fly`;
    - the `state` keys and the DBG commands listed in CLAUDE.md;
    - six strings;
    - `:core/settings`, `domain/RecentsRepository`, `domain/SettingsRepository` and `ui/common/ProviderNames`;
    - three test classes beyond the PRD's five.
  - **About's version line** is `about_version` "· Version %1$s", so the name and version can be styled as in the mockup.

#### Known issues
- **Settings is out of the emulator's view.** At its real spot, right of the bar, the emulator's camera can't see it. The screenshots used `settings_spot`, and the window drawn above the bar is tilted, so About's right half looks slanted there. The headset checks the real placement.
- **Not checked on the emulator:**
  - eight recents in the Menu (the run showed three; the knowledge base says a Menu scrolls past its maximum height);
  - the Units choice is only stored until Phase 5's route label;
  - Auto-rotate is only stored until Phase 4.
- **Backup.** The template's `allowBackup` and backup rules are unchanged. Phase 7 decides whether trip.json and recents.json are excluded, so they stay on the headset (PRIV-02).
- **Cold-start timings on the emulator** exceed the headset gates (`globe_ready` 13.3 s after the restart). On later launches it's 0.57–0.73 s.
- **perf.doctor still warns.** The headset perf gate needs `pico-cli perf doctor install --all` first; ask the human.
- **State after the run:**
  - the device's date (`today off`) and the real link opener;
  - the default settings and no recents;
  - the trip TIJ → CUN, Dec 10–17, 1 passenger.

#### Human device steps (PICO Space Pro, debug build)
Install and launch the debug APK on the headset:
```bash
pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace -d <headset id>
pico-cli app launch com.uaybalam.globehop --activity .platform.LaunchActivity -d <headset id>
```
- [ ] **Restart the headset.** The last trip and the recent searches are still there.
- [ ] **Providers.** Each one opens with the right airports, dates and passengers, for a round trip with 2 passengers and a one-way trip with 1:
  - Google Flights, Kayak and Skyscanner.
  - Record the result per provider. Claude Code sets `LinkConfig.ENABLED` to false for any that gets airports or dates wrong.
- [ ] **Settings** opens beside the search bar and scrolls, and its rows are easy to target.
  - Changes apply at once.
  - Label size visibly changes the FROM/TO labels.
  - Reduce motion makes choosing an airport jump the globe instead of flying.
  - Clear recent searches needs two taps.
- [ ] **Recent searches.** The clock menu lists them newest first, and choosing one fills the fields and turns the globe to its From.
- [ ] **Perf gate.** Run `pico-cli perf doctor install --all` first, with the human's OK. Then check:
  - `trip_restored` ≤ 100 ms after `airports_loaded` (the emulator restores before it);
  - no dropped frames while saving.
- [ ] **Still open from Phase 2:**
  - search by typing;
  - picking on the globe and the candidate list;
  - drag;
  - the active field;
  - dates;
  - the Google Flights hand-off;
  - FROM/TO readability and the pins;
  - Phase 2's perf gate.
- [ ] **Still open from Phase 1:**
  - layout and size (VOLUME_M);
  - the globe and graticule labels (FLIP_V);
  - the suggestion popup's height;
  - the WebView, blend and hover probes;
  - closing the globe and SearchWindow;
  - background and foreground;
  - the memory baseline;
  - Phase 1's perf gate;
  - from Phase 0: the OS build, the refresh rate and controllers.

#### Next
Run the headset steps above with Claude Code reading the logs, then say "Continue with the next phase" to start Phase 4 (zoom levels, all airports and labels).

## Phase 4 — Zoom levels, all airports & labels (2026-10-25)

#### Done
- **Start.** Phase 3 was committed and pushed as `ce292e2`. The plan needed no questions: the PRD settles every fallback.
- **Opacity probe first.** DBG `probe_opacity` changes an `OpacityControllerComponent` on L0Group in place. At 0.3 the globe turned see-through exactly as with a fresh component, so `GlobeConfig.FADE_IN_PLACE` is true and crossfades animate (CLAUDE.md, Phase 4 answers).
- **Task 1, `:core` geometry.**
  - `basemap/RegionBox` (FR-18) and `config/BasemapConfig` (margin, px per degree, 2048 px cap, the graticule's 10°/5°/1° steps).
  - `mesh/CapMeshBuilder` (FR-09): 1,537 vertices and 3,008 triangles in view coordinates, UVs from the RegionBox.
  - `VisibleSet` for caps: tiers per level, drawn within θ_k − 0.3°, pickable within θ_k.
  - `GlobePicker` measures from the cap's center at L1–L3.
  - `DotMeshBuilder.cap`: one mesh per tier.
- **Task 2, the reducer for every level** (FR-08 to FR-12):
  - zoom by button, pinch on an empty spot, "Zoom in here" and the two-hand scale (≥ 1.30 in, ≤ 0.77 out);
  - cap drags pan on release, clamped to 0.27 m;
  - Reset returns to the Globe level facing From;
  - fly-tos and DBG `focus` recenter a cap;
  - focus latitudes clamp per level, and a level change dismisses an open list;
  - the busy rule holds until the matching TransitionDone.
  - `PickResolver` returns Zoom below L3 and the snack at L3; `CandidateList.zoomable` is false at L3.
  - `globe/AutoSpin` (FR-16) and the `LevelReason` and `SpinReason` codes.
- **Task 3, labels.** `LabelPlanner.planCap` (FR-14: From/To first, then IATA labels by tier and angle, ≤ 40, no overlaps, inside 0.32 m) and `iataRequests`. `LabelQuadBuilder` takes normals from right × up.
- **Task 4, placeholder regions.** `BasemapSource.region(box, level)`; `PlaceholderBasemap` draws FR-18's region graticule at the RegionBox size.
- **Task 5, the cap group and crossfade.**
  - `ecs/CapGroup` (SP-06): the lens mesh with the region texture, InteractableComponent and a static-mesh collider (convex fallback), and the level's markers.
  - `ecs/LevelFade`: the crossfade.
  - `ecs/LevelMarkers` and `MarkerFrame`: the dots, pins and labels assemblers now serve L0Group and caps alike, with UI-11's T2 and T3 colors.
- **Task 6, the level pipeline.**
  - `ui/volumes/globe/LevelDirector` runs the latest Rebuild.
  - `GlobeSession` gets a `LevelRunner`, follows the Auto-rotate setting, and passes times from `Clock.uptimeMs()`.
  - `GlobeViewModel` targets the cap entity too, sums cap drags into DragEnd, multiplies scale ratios into ScaleEnd, draws the spin, sends Tick from its idle timer, and pauses the spin when the volume closes or goes to the background.
- **Task 7, UI** (docs/ui/07–08).
  - The toolbar's − and + step a level; each is disabled at its end and while a transition runs.
  - The candidate list's footer has "Zoom in here" (the mockups' magnifier-plus icon, `ic_gh_zoom_in_here`) below L3, with Cancel, over a divider.
  - String `zoom_in_here`.
- **Task 8, BoundsTest** covers caps, dots of every tier and labels at every level, for foci at each level's latitude limits and on both sides of the date line, in three geometries.
- **Task 9, debug commands** (§5.7's Phase 4 rows): `level 0–3`, `zoom in|out`, `zoom_here`, `scale <f>`, plus `probe_opacity`. `state … spin` is now the real spin.
- **Build and tests.**
  - `./gradlew :app:assembleDebug :app:compileReleaseKotlin :app:testDebugUnitTest :core:test` reports BUILD SUCCESSFUL. The debug APK is 35.6 MB.
  - All 209 tests in 37 classes pass. New: the PRD's six classes (CapMeshBuilderTest, RegionBoxTest, VisibleSetTest, GlobeReducerZoomTest, PanTest, AutoSpinTest), plus additions to PickResolverTest, LabelPlannerTest, BoundsTest and EvtFormatTest. GlobeReducerTest follows the new signatures, and its empty pinch now runs at Close-up.
- **Checks.**
  - The design-style verifier, with the four D3 tokens: 0 errors, 0 warnings.
  - No Material or Material3, and no network code in the main source set.
  - The release build's merged manifest still declares only androidx's `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
  - `:app:lintDebug` has 0 errors: GlobeVolume read `StateFlow.value` in composition since Phase 2, and the active field is now a StateFlow. The 46 warnings are older (template leftovers, newer-version notices).

#### Emulator verification
`emulator-5554` (`Pico_Emulator_6_1`, bundle 6.1.0). A script drives the DBG steps with Auto-rotate off except in step 06 and waits for each step's EVT line. The probe (00) ran first on its own.

| PRD check | Result | Evidence (docs/evidence/phase-4/) |
| --- | --- | --- |
| Opacity probe | `probe_opacity mode=added_then_in_place opacity=0.30`: the globe is see-through, as with `mode=new`; 1.0 and `off` restore it | 00_opacity.txt, 00_opacity_*.png |
| Levels | `focus "51.47 -0.46"`, `level 1`, `2`, `3`, `0`: four `globe_level … reason=debug` lines, each followed by `globe_level_ready … collider=static` with `labels=40`, `40`, `28` (≤ 40) and `dots=612`, `210`, `32`. The crops show each lens's graticule, gold T1, white T2 and grey T3 dots, and IATA labels. `zoom in` / `zoom out` repeat L1 with `reason=button`, recorded on video | 01_levels.txt, 01_L0.png–01_L3.png, 01_zoom.mp4 |
| Drill-down at JFK | `tap` on JFK → `candidates=14 result=list`; `zoom_here` → `globe_level from=0 to=1 … reason=list` and `candidate_list_dismissed reason=level`; again at L1 (16) and L2 (9); at L3 `candidates=5 result=list`; `pick_list 1` → `airport_selected field=TO iata=JFK source=list` | 02_drilldown.txt, 02_L3.png, 02_L3_list.png |
| Tap to zoom | `reset_view` → `globe_focus lat=32.541 lon=-116.970 reason=reset`; `tap "0 -150"` → `globe_pick … candidates=0 result=zoom` and `globe_level from=0 to=1 lat=0.000 lon=-150.000 reason=tap`. At L3 the same tap → `result=none` and the snack "No airports here. Zoom out or type a city." | 03_zoom_tap.txt, 03_snack.png |
| Pan | `level 1`, `focus "0 0"` → `globe_focus lat=0.000 lon=0.000 reason=debug`; `drag "0.10 0"` → `globe_focus lat=0.000 lon=-9.594 reason=pan` once the recenter lands | 04_pan.txt, 04_pan.png |
| Scale | `scale 1.4` → `globe_level from=1 to=2 … reason=gesture`; `scale 0.7` → `from=2 to=1`; `scale 1.1` → no `globe_level` | 05_scale.txt |
| Spin | `level 0`, `auto_rotate on` → `spin state=on reason=idle` 8.1 s after the last interaction (07's zoom); the two crops 3 s apart show the globe turned east; `tap "0 0"` → `spin state=off reason=interaction`, then the empty pinch zooms in | 06_spin.txt, 06_spin_a.png, 06_spin_b.png |
| Busy | Two `zoom in` broadcasts 54 ms apart: both `debug_cmd` lines, one `globe_level from=1 to=2`, one `globe_level_ready` | 07_busy.txt |
| Errors | No FATAL EXCEPTION, ANR or am_crash lines; empty crash buffer; 0 StrictMode violations; 0 Scene Inspector replacement lines. The error-level lines are PICO SDK session noise | 99_errors.txt |

all_events.txt holds every EVT line of the run. Afterwards the script restored TIJ → CUN, the Globe level and Auto-rotate. Screenshots are at half resolution (1080 px); the globe crops are full resolution.

#### Recorded values
- **CLAUDE.md** has the Phase 4 answers (opacity in place, the static collider, hidden groups, the fade's remove-a-frame-later rule), the level pipeline, the idle spin and the EVT and DBG additions.
- **Level changes on the emulator** (`globe_level_ready ms`, final run). PERF-03's gate (≤ 300 ms p95 with the placeholder) is the headset's.

  | Level | Builds | Median | p95 | Range |
  | --- | --- | --- | --- | --- |
  | L1 Region | 9 | 539 ms | 937 ms | 488–937 ms |
  | L2 Area | 4 | 474 ms | 633 ms | 384–633 ms |
  | L3 Close-up | 3 | 306 ms | 350 ms | 177–350 ms |
  | L0 Globe | 5 | 1 ms | 2 ms | 1–2 ms |

  - `cap_build` splits a cap's time: `prep_ms` 39–92 (region bitmap and mesh data), `resources_ms` 106–463 (mesh, texture and collider, mostly the 2048-px region texture at L1 and L2), `markers_ms` 22–362 (dots, pins, labels and their atlas texture).
  - `main_ms` was 2.5–10.5 ms in 14 of 16 cap builds, and 19.1 and 45.3 ms in two (TECH-07's 16 ms; Phase 6 audits it).

#### Deviations
- **D14. The From/To labels at caps stay inside the label box.** FR-14 applies the 0.32 m box only to IATA labels, but a From/To label near the lens edge could cross SP-05's bounds. `planCap` shifts it back inside, and BoundsTest checks it.
- **D15. Thinned graticule labels on regions.** FR-18 labels every intersection at the line spacing. Close-up's 1° lines are 60 px apart, so the 36 px labels piled into an unreadable band (seen on the emulator). Labels now go on every line where they fit, otherwise on every second, third … line; the lines are unchanged.
- **D16. The idle spin's state lives in the reducer.** FR-16 runs AutoSpin in FrameDriver. Here the reducer starts and stops the spin (`spinStartMs`) and settles it from the action's time, and FrameDriver only draws it. Any interaction then starts from the drawn focus without a separate settle step.
- **D17. More actions carry a time.** Beyond FR-08's signatures: `DismissCandidates`, `SetLevel`, `SetReduceMotion` and `SetAutoRotate` carry `nowMs`, and `Pause(nowMs)` is new (the volume closing or going to the background).
- **D18. Busy-rule details.**
  - DragUpdate is ignored while a transition runs, and a busy DragEnd still ends the drag.
  - FlyTo, Reset, DBG `focus` and DBG `level` are never busy: the latest target wins, and a build it replaces is dropped unshown.
  - A recenter keeps an open list (FR-10 dismisses it only on a selection or a level change), and a recenter to the view's own focus starts nothing.
- **D19. "Zoom in here"** uses SpatialUI's default Button fill, like Cancel, without the mockups' brighter fill and glow.
- **D20. The crossfade removes its opacity components a frame late.** Removing one in the frame its value changed brings it back (the SDK syncs after the frame's systems), which logged Scene Inspector errors on the next fade. The fade now ends a frame after its last values.
- **Smaller notes.**
  - **`globe_level_ready labels`** counts From/To too, so it reads 41 at L1 around JFK with CUN in view.
  - **`wrap180`** returns a longitude already in range unchanged, so focus comparisons (TransitionDone, the tests) are exact.
  - **The PRD's Modify list.** FrameDriver, GlobeGestures, GlobeAssembler and DebugCommandReceiver didn't change: the spin and fade run in GlobeViewModel's ticker, the gesture target was already a predicate, and caps are their own `CapGroup`. New beyond the PRD's list: `LevelDirector`, `LevelFade`, `LevelMarkers`, `MarkerFrame`, `LevelReason`/`SpinReason` and `Clock.uptimeMs()`.
  - **Additions:** the EVTs and DBG commands listed in CLAUDE.md, and the string `zoom_in_here`.

#### Known issues
- **PERF-03 on the emulator.** Cap builds take 177–937 ms (p95 937 ms) against 300 ms. The region texture is the largest share. If the headset misses too, the options are building the markers alongside the cap texture and sizing the label atlas to its labels.
- **Not checked on the emulator:**
  - real pinches, drags and two-hand scales on a cap: DBG `tap`, `drag` and `scale` run the same reducer paths but skip the collider and the gesture detectors;
  - the zoom buttons and the list's "Zoom in here": the toolbar and the popup are under the volume, out of view (02_L3_list.png shows the bar only);
  - the crossfade's look beyond the one recording;
  - memory with a cap open (PERF-08).
- **Partial crops.** The emulator sees only the top of the globe and the lenses.
- **Two label atlases at a cap.** L0's atlas stays alive with its hidden group, beyond PERF-07's one 1024² atlas.
- **Close-up's graticule text** is about 5 cm tall (36 px at 60 px per degree on a 4.9 m sphere). The tiles replace the placeholder in Phase 5.
- **perf.doctor still warns.** The headset perf gate needs `pico-cli perf doctor install --all` first; ask the human.
- **State after the run:** the trip TIJ → CUN, Dec 10–17; the Globe level; Auto-rotate on; the device's date.

#### Human device steps (PICO Space Pro, debug build)
Install and launch the debug APK on the headset:
```bash
pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace -d <headset id>
pico-cli app launch com.uaybalam.globehop --activity .platform.LaunchActivity -d <headset id>
```
- [ ] **Zoom** with + / −, with a two-hand pinch, and by pinching an empty ocean spot: each step is a quick crossfade, never a jump or a frozen frame.
- [ ] **Levels.** Region shows medium airports, Area and Close-up show small ones, and labels are readable and don't overlap.
- [ ] **Pan.** A drag at Region and below recenters where you expect when you let go.
- [ ] **Drill-down.** From the Globe level, reach JFK through "Zoom in here" in 4 pinches or fewer; reach Monaco's heliport (MCM).
- [ ] **Bounds.** Nothing ever extends outside the volume, at any level, including near the poles (Svalbard, LYR) and across the date line (Fiji, NAN).
- [ ] **Spin.** The idle spin starts after about 8 seconds, is calm, and stops the moment you interact.
- [ ] **Controller only:** zoom, pick, list and pan all work.
- [ ] **Perf gate.** Run `pico-cli perf doctor install --all` first, with the human's OK. Then check:
  - `globe_level_ready ms` ≤ 300 p95 over 20 level changes (`cap_build` shows where the time goes);
  - no dropped frames during crossfades or the spin;
  - GlobeVolume memory ≤ baseline + 150 MB.
- [ ] **Record** which collider the cap used (`globe_level_ready … collider=`) and whether pinches land on the airport under them at each level.
- [ ] **Still open from Phase 3:** the restart, the three providers' links, Settings beside the bar, recent searches, and Phase 3's perf gate.
- [ ] **Still open from Phase 2:**
  - search by typing;
  - picking on the globe and the candidate list;
  - drag;
  - the active field;
  - dates;
  - the Google Flights hand-off;
  - FROM/TO readability and the pins;
  - Phase 2's perf gate.
- [ ] **Still open from Phase 1:**
  - layout and size (VOLUME_M);
  - the globe and graticule labels (FLIP_V);
  - the suggestion popup's height;
  - the WebView, blend and hover probes;
  - closing the globe and SearchWindow;
  - background and foreground;
  - the memory baseline;
  - Phase 1's perf gate;
  - from Phase 0: the OS build, the refresh rate and controllers.

#### Next
Run the headset steps above with Claude Code reading the logs, then say "Continue with the next phase" to start Phase 5 (Earth imagery and route).

## Phase 5 — Earth imagery & route (2026-10-25)

#### Done
- **Start.** Phase 4 was committed and pushed as `ec19dc7`. The human chose a project venv for Pillow and approved downloading NASA's source (2026-10-25).
- **Task 1, imagery and model tooling.**
  - Pillow 13.0.0 is in the git-ignored `tools/.venv`; the tools run as `tools/.venv/bin/python -I …`.
  - The source, `world.topo.bathy.200412.3x21600x10800.jpg` (29,868,040 bytes, SHA-256 `3006c58b…f5d4d4`), came from the PRD's legacy URL with `curl -L --fail` into the git-ignored `tools/input/basemap/`. The size and the JPEG magic were checked before use.
  - `tools/build_basemap.py` (§6.4: LANCZOS, 64 wrapped columns of padding, JPEG quality 82, optimized, 4:2:0) wrote t0 (2 × 2048²), t1 (4 × 8 × 1024²), t2 (12 × 24 × 1024²) and manifest.json in 7.4 s. `--self-test` passes.
  - `tools/gen_placeholder_models.py` (§6.2, standard library only) wrote `models/PH_plane.glb`: 8,532 bytes, 100 triangles, 1.0 m along +z, three KHR_materials_unlit colors. `--self-test` passes.
- **Task 2, `:core` basemap.** `basemap/BasemapManifest` (kotlinx-serialization) and `basemap/TileMath`: the tiles a RegionBox needs, t1 for Region and t2 for Area and Close-up (t1 when there's no t2), with unwrapped longitudes across ±180°. `BasemapConfig` gains the asset paths.
- **Task 3, `:core` route** (FR-17, FR-22).
  - `config/RouteConfig`, `math/GreatCircle` (slerp with the antipodal detour, the midpoint) and `globe/Route`.
  - `mesh/RouteArcBuilder`: 97 samples at R0 + h·sin(πt), the height rule and the 6-sided tube, whole or its first k segments.
  - `mesh/PlaneTrack`: the pose (forward = tangent, up = radial) and the 5,000 ms loop with the 800 ms dwell.
  - **Reducer route mode.**
    - `SetRoute` comes from the trip once the airports load.
    - At L0 it flies to the midpoint, latitude clamped to ±60°; from a cap it changes the level with `globe_level … reason=route`.
    - `route_shown` and `route_hidden reason=level|cleared`.
    - A route stops the spin (`spin state=off reason=route`), and AutoSpin isn't eligible while one exists.
  - `LabelPlanner.planL0` places the route label above the arc's apex, in the tangent plane, and never drops it.
- **Task 4, tests.**
  - New: TileMathTest (6), BasemapManifestTest (4, on the real asset), RouteArcTest (8), PlaneTrackTest (3) and GlobeReducerRouteTest (10).
  - Additions: AutoSpinTest (no spin with a route), LabelPlannerTest (the route label comes last, above the apex) and BoundsTest (h = 0.030 tubes, the plane at the apex, the route labels, in TOOLBAR and PANEL).
- **Task 5, app basemap.**
  - `data/basemap/TileBasemap`: the t0 hemispheres, and regions composed from tiles with a filtered Canvas. Since the memory fix below, each tile decodes once into one reused bitmap (D23).
  - `SelectedBasemap` picks the tiles when `basemap/manifest.json` is bundled, else the placeholder.
  - `RegionImage.tiles` feeds `region_texture_composed tiles`.
- **Task 6, app route.**
  - `ecs/PlaneLoader` loads `asset://models/PH_plane.glb` on Dispatchers.IO (D21).
  - `ecs/RouteAssembler` sits under L0Group, so the globe's rotation turns it and caps hide it:
    - the arc is a white tube at 85% that grows From → To in 24 steps over 600 ms (D22);
    - then the 3.5 cm plane flies its loop (`plane_started`);
    - reduce motion shows the arc whole and parks the plane at t = 0.5 (`plane_parked`).
  - L0's labels add "TIJ → CUN · 3,235 km" (`route_label` with `km`/`mi`, in Settings' units).
  - GlobeSession dispatches SetRoute from the trip. SearchViewModel skips its fly-to when a selection completes the pair (FR-11). GlobeViewModel follows the route and ticks its animation.
- **Task 7, debug.** DBG `basemap placeholder|tiles` and `state … route`.
- **Memory fix (found while verifying).** The PRD's LRU of 12 decoded tiles held 96 MiB of the SDK's shared image pool and put Area at 317 MB against PERF-08's 297.7 MB. TileBasemap now keeps no decoded tile past its region (D23).
- **Seam fix (found while verifying).** The L0 globe showed a line along 0° and 180°, where the two hemisphere textures met. Both hemispheres now sample one 4096×2048 texture joined from FR-18's two bitmaps (D26).
- **First emulator run's crash, fixed.** Swapping 24 prebuilt MeshResources through the arc's ModelComponent crashed in `RouteAssembler.showStep` with "You can't set mesh for ModelComponent with a closed MeshResource": the SDK releases a mesh once it's replaced. The arc now writes its steps into one mesh (D22).
- **Build and tests.**
  - `./gradlew :app:assembleDebug :app:compileReleaseKotlin :app:testDebugUnitTest :core:test :app:lintDebug` reports BUILD SUCCESSFUL. The debug APK is 64.7 MB (35.6 MB in Phase 4; the basemap is 29.4 MB of it).
  - All 245 tests in 42 classes pass.
- **Checks.**
  - The design-style verifier, with the four D3 tokens: 0 errors, 0 warnings.
  - No Material or Material3, and no network code in the main source set.
  - The release build's merged manifest still declares only androidx's `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
  - `:app:lintDebug` has 0 errors. Its 48 warnings add two to Phase 4's: `UseKtx` hints on `Bitmap.createBitmap` in TileBasemap and GlobeAssembler, as PlaceholderBasemap already has.

#### Emulator verification
`emulator-5554` (`Pico_Emulator_6_1`, bundle 6.1.0), with the final APK. A script drives the DBG steps with Auto-rotate off and waits for each step's EVT line. The Mac's screen was locked throughout, so the emulator rendered at 2–4 FPS (CLAUDE.md, Phase 5 answers): every check below passed, but the timings aren't representative, and each crop waits 8 s for the view to catch up.

| PRD check | Result | Evidence (docs/evidence/phase-5/) |
| --- | --- | --- |
| Tiles | Launch → `basemap_ready source=tiles ms=122`, `globe_ready level=0 … textures=1`; the crop shows Blue Marble imagery under the dots, and 01_full.png shows the bar above the globe | 01_tiles.txt, 01_L0.png, 01_full.png |
| Regions | `focus "51.47 -0.46"`, levels 1–3 → `region_texture_composed level=1 tiles=8 w=2048 h=1389 ms=83`, `level=2 tiles=12 w=2048 h=1260 ms=101` and `level=3 tiles=2 w=832 h=480 ms=23`. The crops show the Region lens over Europe, the British Isles at Area and London's airports at Close-up, each dot on its coast | 02_region.txt, 02_L1.png–02_L3.png |
| Route | `clear to`, `field to`, `type cun`, `suggest 1` → `airport_selected field=TO iata=CUN source=search`, `route_shown from=TIJ to=CUN km=3234.77`, `globe_focus lat=27.601 lon=-101.139 reason=route`, `plane_loaded ms=962 thread=io` and `plane_started`; no `globe_focus … reason=search` after the CUN selection (FR-11). With `focus "-10 -101"` the crop shows the arc, both pins, "TIJ → CUN · 3,235 km" above the arc and the plane near CUN | 03_route.txt, 03_route.png, 03_route_zoom.png (3×), 03_route.mp4, 08_route_view.txt |
| Route rules | `level 1` → `route_hidden reason=level`; `level 0` → `route_shown` and `plane_started`; `clear to` → `route_hidden reason=cleared`; CUN again → `route_shown` and `globe_focus … reason=route` | 04_route_rules.txt |
| Reduce motion | `reduce_motion on` → `plane_parked`, the plane mid-route over northern Mexico; `off` → `plane_started` | 05_reduce_motion.txt, 05_parked.png, 05_parked_zoom.png (3×) |
| Basemap switch | `basemap placeholder`, reopen → `basemap_ready source=placeholder ms=76` and the graticule; `basemap tiles`, reopen → `source=tiles ms=109` | 06_basemap.txt, 06_placeholder.png |
| Seams | Facing 0° and 180° at L0: no line. Before D26 a dark line ran down 0° through the Sahara | 07_seam_0.png, 07_seam_0_zoom.png (3×), 07_seam_180.png; before: 07_seam_0_before.png, 07_seam_0_before_zoom.png |
| Memory (PERF-08) | 207,544 KB at L0 with the route and 228,590 KB at L2 over LHR: baseline + 62.0 MiB and + 82.5 MiB, under + 150 MB (297,673 KB) | meminfo_L0.txt, meminfo_L2.txt, meminfo_pool.txt |
| Errors | No FATAL EXCEPTION, ANR or am_crash lines; empty crash buffer; 0 StrictMode violations; 0 Scene Inspector replacement lines. The error-level lines are PICO SDK session noise, as in Phases 2–4 | 99_errors.txt |

all_events.txt holds every EVT line of the run, and 08_route_view.txt those of the route re-shoot after it. Afterwards the trip was TIJ → CUN again, with the tiles, the Globe level and Auto-rotate on. Screenshots are at half resolution (1080 px); the globe crops are full resolution.

#### Recorded values
- **CLAUDE.md** has the Phase 5 answers (the plane from assets, released meshes, bitmaps in the SDK's shared image memory, one globe texture, the locked-Mac slowdown), the memory command, and the EVT and DBG additions.
- **Sizes.** `assets/basemap/` is 29,413,427 bytes (t0 1.1 MB, t1 3.7 MB, t2 24 MB), under PERF-09's 60 MB at quality 82. PH_plane.glb is 8,532 bytes. The debug APK is 64.7 MB.
- **Memory (PERF-08, emulator TOTAL PSS in KB).** Phase 1's baseline is 144,073 KB, so the limit is 297,673 KB. Fresh-process runs (meminfo_pool.txt):

  | State | Before D23 | After D23 |
  | --- | --- | --- |
  | Fresh launch, L0 with the route | 205,815 | 205,321 |
  | L1 / L2 / L3 at LHR | 275,537 / 316,635 / 309,871 | 213,675 / 216,952 / 209,284 |
  | L2 at JFK / HND / SYD | 316,679 / 316,995 / 317,412 | 216,354 / 217,379 / 217,171 |
  | L0 after those caps | 295,677–296,890 | 195,119–197,600 |
  | Globe closed | 256,430 | 157,049 |

  - With the placeholder basemap, the same visits peak at 221,172 KB; the SDK's image pool stays at 8–24 MiB.
  - The final run, with D26 too: 207,544 KB at L0 with the route and 228,590 KB at L2 over LHR.
- **Timings on the emulator, Mac locked (2–4 FPS).** These aren't comparable with Phase 4; PERF-03's gate (≤ 450 ms p95 with tiles) is the headset's.
  - Region composition from tiles: 23–101 ms in the final run (2–12 tiles), 39–96 ms in the memory runs.
  - `globe_level_ready`: 4,343–5,928 ms for caps; 2 ms back to L0, once 1,397 ms.
  - `cap_build`: `prep_ms` 39–117, `resources_ms` 1,095–1,813, `markers_ms` 2,984–3,999. The whole-second steps are SDK calls waiting for frames.
  - `basemap_ready`: 109–122 ms with tiles (two 2048² JPEGs, joined) and 76 ms for the placeholder. `globe_ready`: 6.5–7.3 s. `probe_mesh_thread`: meshes 1.6–1.8 s, the texture about 1.0 s.
  - `plane_loaded`: 954–1,010 ms on a route's first build, 19–23 ms after the globe reopens.

#### Deviations
- **D21. The plane loads straight from assets.** Task 3 copies the GLB to `filesDir/models/<versionCode>/` first. The 6.1 knowledge base documents `Entity.load("asset://…")` for `.glb`, run in `withContext(Dispatchers.IO)`, and it works on the emulator (`plane_loaded thread=io`), so nothing is copied. `PlaneLoader` falls back to `Entity.loadSuspend` on Main.
- **D22. The arc grows in 24 steps.**
  - FR-17 grows the arc continuously over 600 ms. RouteAssembler builds 24 partial tubes (4, 8, … 96 segments) as MeshModels off the main thread.
  - The ticker writes each step into the arc's one MeshResource with `replaceWithMeshModel` and reassigns `ModelComponent.mesh` (the knowledge base's update pattern), so a frame builds no geometry.
  - A ModelComponent releases the mesh it replaces, so 24 MeshResources swapped in turn crashed (Done).
- **D23. No decoded-tile cache.**
  - Task 2's LRU of `TILE_CACHE = 12` decoded tiles is gone, and so is the constant.
  - On PICO OS a decoded 1024² tile takes an 8 MiB slot of the SDK's shared image pool (CLAUDE.md, Phase 5 answers). The 12 tiles held 96 MiB there, even after the globe closed, and put Area at 317 MB against PERF-08's 297.7 MB (meminfo_pool.txt, run A).
  - Each region now decodes its tiles one at a time into one reused bitmap (`inBitmap`). Composing got faster too: 39–96 ms instead of 88–149 ms, since no new pool slots are allocated.
  - If PERF-03 misses on the headset with tiles, a small cache can return within PERF-08's headroom, at 8 MiB per tile.
- **D24. BoundsTest checks the plane as its modeled box.** The PRD checks the plane's bounding sphere at the arc's apex. In PANEL geometry, a 0.0175 m sphere at the highest apex would reach 0.3375 m against the 0.33 m limit. The plane's actual box (`PLANE_MODEL_MIN/MAX`, scaled and posed at the apex) reaches about 0.327 m.
- **D25. `route_shown` prints 3234.77 for TIJ → CUN.** FR-17's example reads `km=3234.80`: its 3,234.8 km reference printed with two decimals. The haversine distance of the bundled coordinates is 3,234.77 km, within RouteArcTest's 3,234.8 ± 0.5. The label shows "3,235 km" either way.
- **D26. One 4096×2048 globe texture.**
  - The Phase 1 design gave each L0 hemisphere its own 2048² texture (FR-18, PERF-07's "2 × 2048² hemispheres").
  - With tiles, the emulator showed a line along 0° and 180° (07_seam_0_before.png and its 3× zoom; CLAUDE.md, Phase 5 answers). It was dark through the Sahara, the Pacific's color from the texture's other edge, and invisible where both edges are ocean. Code-built materials can't set a sampler address mode to clamp.
  - GlobeAssembler now joins the two bitmaps from `BasemapSource.hemisphere` (unchanged) into one 4096×2048 bitmap and texture, and both hemisphere meshes sample it with u = (λ + 180) / 360. 0° falls mid-texture, and the wrap at ±180° lands on the same meridian.
  - Same pixels and memory (32 MiB); `globe_ready textures=1`. The join briefly holds the two halves too (+32 MiB while the globe builds).
- **Smaller notes.**
  - **A changed route counts as an interaction** for the idle spin, like a selection.
  - **FR-11's skip** also covers a recent search: its From fly-to is skipped when the recent completes a pair, and the route's fly-to runs instead.
  - **The plane allocates** an SDK `Vector3` and `Quat` per frame, as the spin and fly-to do (D4: the SDK's types are immutable). The arc's growth allocates nothing per frame.
  - **The PRD's Modify list.**
    - FrameDriver and DebugCommandReceiver didn't change: the route ticks in GlobeViewModel's ticker like the fade and the spin, and DBG `basemap` is in DebugHooksImpl.
    - GlobeAssembler changed for D26, not for the route, which hangs under L0Group through `GlobeHandle`. PlaceholderBasemap didn't change.
    - New beyond the list: `SelectedBasemap`, `GreatCircle` and `Route`, plus SphereMeshBuilder's UVs (D26).

#### Known issues
- **PERF-03 and frame pacing weren't measurable.** The Mac's screen was locked for this run, so the emulator rendered at 2–4 FPS. Re-time on the emulator with the screen unlocked, and on the headset (the gate).
- **The recording** (03_route.mp4) shows the plane at the compositor's 2–4 FPS, so the arc's 600 ms growth and the flight's smoothness are checked only by their events.
- **Emulator view.** The emulator looks down at the globe from about 37° above, so the route crops use DBG `focus "-10 -101"`. The toolbar and the candidate list stay under the volume, out of view.
- **The poles** pinch the equirectangular imagery into a radial pattern (the North Pole in 01_L0.png). That's FR-18's projection; the headset judges it.
- **Two label atlases at a cap** (Phase 4) take two 8 MiB pool slots on PICO OS. Sizing the atlas to its labels (Phase 6) would cut that.
- **Not checked on the emulator:** the plane's nose direction and its look at 3.5 cm, the arc and label at headset scale, and OQ-04's Close-up sharpness.
- **perf.doctor still warns.** The headset perf gate needs `pico-cli perf doctor install --all` first; ask the human.
- **State after the run:** the trip TIJ → CUN, Dec 10–17; the Globe level; Auto-rotate on; reduce motion off; the tiles basemap; the device's date.

#### Human device steps (PICO Space Pro, debug build)
Install and launch the debug APK on the headset:
```bash
pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace -d <headset id>
pico-cli app launch com.uaybalam.globehop --activity .platform.LaunchActivity -d <headset id>
```
- [ ] **Imagery lines up with the dots:** HNL sits on Oahu, LHR just west of London, TIJ at the US–Mexico border on the Pacific coast, and CUN on the northeast tip of the Yucatán Peninsula.
- [ ] **No visible seam** at the 0° and 180° meridians or between the hemispheres.
- [ ] **Sharpness.** Region, Area and Close-up are sharp enough to recognize coastlines. Record whether Close-up is too blurry (OQ-04).
- [ ] **Route.**
  - The arc grows smoothly from TIJ to CUN.
  - The plane flies nose-first along it.
  - "TIJ → CUN · 3,235 km" is readable at the arc's top.
  - The route hides when you zoom in and returns at the Globe level; clearing To removes it.
- [ ] **Reduce motion** (Settings): the plane is parked mid-route and nothing animates.
- [ ] **Record** `plane_loaded … thread=` (io expected).
- [ ] **Perf gate.** Run `pico-cli perf doctor install --all` first, with the human's OK. Then check:
  - `globe_level_ready ms` ≤ 450 p95 with tiles over 20 level changes (`cap_build` and `region_texture_composed ms` show where the time goes);
  - no dropped frames while the plane flies or the arc grows;
  - memory ≤ baseline + 150 MB at every level: record `dumpsys meminfo` with SearchWindow only (the headset's baseline), then at L0 with the route and at L2 over LHR;
  - `assets/basemap/` ≤ 60 MB (29.4 MB).
- [ ] **Still open from Phase 4:**
  - zoom by + / −, pinch and an empty-spot pinch;
  - readable levels;
  - pans;
  - the JFK and MCM drill-downs;
  - bounds near the poles and the date line;
  - the idle spin;
  - controller-only use;
  - the collider and pinch accuracy;
  - Phase 4's perf gate.
- [ ] **Still open from Phase 3:** the restart, the three providers' links, Settings beside the bar, recent searches, and Phase 3's perf gate.
- [ ] **Still open from Phase 2:**
  - search by typing;
  - picking on the globe and the candidate list;
  - drag;
  - the active field;
  - dates;
  - the Google Flights hand-off;
  - FROM/TO readability and the pins;
  - Phase 2's perf gate.
- [ ] **Still open from Phase 1:**
  - layout and size (VOLUME_M);
  - the globe and graticule labels (FLIP_V);
  - the suggestion popup's height;
  - the WebView, blend and hover probes;
  - closing the globe and SearchWindow;
  - background and foreground;
  - the memory baseline;
  - Phase 1's perf gate;
  - from Phase 0: the OS build, the refresh rate and controllers.

#### Next
Run the headset steps above with Claude Code reading the logs, then say "Continue with the next phase" to start Phase 6 (Polish, performance & accessibility).

## Zoom-3D prototype — the globe grows when you zoom (branch `zoom-3d`, 2026-10-25)

Iteration 1 grew the globe past the 0.70 m volume, which clipped it. Iteration 2 (2026-10-26, below it) replaced that with the whole globe in a volume that grows with each level; its device steps replace iteration 1's.

### Iteration 1 — the globe grows past the volume (2026-10-25)

#### Why
Before Phase 6 the human asked for a globe that stays 3D at every zoom level and grows as you zoom. Today a zoom swaps the sphere for a flat-looking lens (a 30°, 10° or 3.5° slice of a bigger sphere). A drag at a lens doesn't move anything until release, when the lens is rebuilt.

The human's decisions (2026-10-25):
- the globe grows past the 0.70 m volume, which clips it;
- the change is a branch prototype, so main keeps the lenses;
- the imagery is sharp from the start.

The plan is in CLAUDE.md ("Zoom-3D prototype").

#### Done
- **Branch** `zoom-3d`, from main at `d9199aa`.
- **`:core`.**
  - `globe/ZoomGeometry`: each level's sphere is the one its lens was cut from: R_k = 0.60, 1.73 and 4.92 m, centered at the 0.20 m apex − R_k. It also gives the eased growth between levels and `patchTransform`, the transform that hangs a view-built patch on the turning globe. Config adds `ZOOM_GROW_MS` (600) and `BASE_SINK_M` (0.003).
  - **GlobeReducer.**
    - Drags turn the globe live at every level, on the level's sphere.
    - Fly-tos animate at caps too.
    - When a cap's focus moves without a transition (a drag end, a landed fly-to, DBG `focus`), the reducer emits the non-blocking `GlobeEffect.RefreshDetail`.
    - The pan-on-release, `PAN_MAX_FRAC` and `FocusReason.PAN` are gone.
  - `GlobeEvents.detailReady`.
  - **Tests:**
    - ZoomGeometryTest (6, new);
    - CapDragTest (8, replacing PanTest's 7);
    - three cap tests in GlobeReducerZoomTest rewritten.
- **`:app`.**
  - **GlobeAssembler:** `applyZoom` sets L0Group's scale and center in place. Taps land on an unscaled hit sphere rebuilt per level. L0's markers sit in their own group.
  - **LevelDirector.**
    - A level change hides the outgoing markers, then grows the globe while the new patch builds.
    - Then it crossfades the patch in.
    - Refreshes build alongside and swap in at once, only while no level change runs.
  - **CapGroup:** the patch carries no collider, and its markers sit in a group that hides during a growth.
  - **GlobeViewModel and GlobeSession:**
    - the focus is applied live at every level;
    - RefreshDetail is routed to the director;
    - the fly-to fix (below).
- **Fly-to fix (a Phase 5 bug, on main too).**
  - Choosing one airport sends its fly-to; then the trip's SetRoute stopped that flight at its start, so the globe never flew to a single airport (FR-11).
  - Phase 5's checks always completed a pair, so they never caught it.
  - `GlobeSession.interruptsFlight` now lets only a new route interrupt a flight.
- **Build and checks.**
  - BUILD SUCCESSFUL, and all 252 tests in 43 classes pass.
  - `:app:lintDebug` has 0 errors, with its 48 warnings unchanged.
  - The design-style verifier passes, 0/0.
  - The debug APK is 65.0 MB.

#### Emulator verification
`emulator-5554`, with the final APK. The Mac's screen locked during the runs, so part of the final run went at 2–4 FPS and the rest at 60 FPS. Partway through, the emulator's camera was moved (the human's own use), so later frames are cropped around the globe's new place and enlarged 2×.

| Check | Result | Evidence (docs/evidence/zoom-3d/) |
| --- | --- | --- |
| Levels | `zoom in` ×3 and `zoom out` ×3, then DBG `level 1–3`, at LHR: each `globe_level` is followed by `globe_level_ready … collider=sphere`. Each crop shows the grown globe clipped to the volume with the level's sharp patch: Europe at Region, the British Isles at Area, southern England at Close-up | 01_levels.txt, 01_L0*.png, 01_L1.png–01_L3.png, 01_zoom.mp4 |
| Drags at Area | DBG `drag "0.10 0"` → `globe_focus lat=51.470 lon=-3.776 reason=drag` → `globe_detail_ready level=2 … ms=194`; `drag "0 0.08"` → `lat=48.817` → `ms=199`. No `globe_level` for either | 02_drag.txt, 02_before.png, 02_turned.png, 02_refreshed.png |
| Fly-to at Area | Both fields cleared, From = JFK → `globe_focus lat=40.639 lon=-73.779 reason=search` → `globe_detail_ready level=2 lat=40.639 lon=-73.779 ms=209`; the crop shows the US Northeast with its dots and labels | 03_fly.txt, 03_jfk.png |
| Tap at Area | DBG `tap "40.64 -73.78"` → `globe_pick … level=2 candidates=9 result=list` | 04_tap.txt |
| One airport at L0 | From = NRT alone → `globe_focus lat=35.769 lon=140.389 reason=search` (the fly-to fix) | 05_fly_L0.txt |
| Route | TIJ, then CUN → `route_shown from=TIJ to=CUN km=3234.77`, `globe_focus … reason=route`, `plane_started`; the crop shows the L0 globe with the arc | 06_route.txt, 06_L0_route.png |
| Memory (PERF-08) | 220,330 KB at L0 with the route, 221,352 KB at L2, 217,510 KB at L3: at most baseline + 75 MiB | meminfo_L0.txt, meminfo_L2.txt, meminfo_L3.txt |
| Errors | No FATAL EXCEPTION, ANR or am_crash lines; empty crash buffer; 0 StrictMode violations; 0 Scene Inspector replacement lines. The error-level lines are PICO SDK session noise | 99_errors.txt |

all_events.txt holds every EVT line of the final run. The first run's 60 FPS timings are in 00_first_run_60fps.txt. Afterwards the trip was TIJ → CUN at the Globe level again, with Auto-rotate on.

#### Recorded values (60 FPS)
- **Growth.** `globe_level_ready` is 602–614 ms: the 600 ms growth, with the patch attaching as it ends.
- **Patch build.** It finishes inside the growth: `prep_ms` 19–43, `resources_ms` 45–116, `markers_ms` 65–106, so 130–270 ms in all. That's well under Phase 4's lens builds on this emulator.
- **Refreshes** after a drag or a fly-to take 189–211 ms. The globe turns at once; only the patch's sharpness and markers wait.
- **Launch:** `globe_ready` 739 ms; meshes 110 ms, the texture 183 ms.

#### Departures from the PRD, if it's merged
- **FR-08/FR-09:** caps become the grown sphere plus a detail patch.
- **FR-11:**
  - cap drags turn live, with no pan-on-release and no 0.27 m clamp, and log `globe_focus reason=drag`;
  - cap fly-tos animate;
  - DBG `focus` at a cap turns at once.
- **FR-12:** the growth replaces the crossfade between groups.
- **PERF-03:** it measures `globe_level_ready`, which now includes the 600 ms growth by design. If it's merged, PERF-03 should measure the build, or ZOOM_GROW_MS should shrink.
- **SP-05:** the grown base sphere crosses the volume at L1–L3, and the volume clips it.
- **SP-06:** the hit sphere replaces the cap's static-mesh collider.
- **§5.7:** `globe_detail_ready` is new, and `globe_level_ready … collider=sphere` shows at every level.

#### Known issues
- **Clipping.** The knowledge base warns that objects straddling a volume's edge in steady state trigger costly clipping. The grown globe always does at caps; the headset's perf capture decides. The fallback is a section of the sphere instead of the whole one.
- **The window's corners** beyond the patch show the coarser base imagery.
- **Markers.** They're hidden during the 600 ms growth, and a refreshed patch pops in rather than fading.
- **Per-frame allocations.** The growth allocates a `Pose` and two SDK vectors per frame (Phase 6's audit).
- **The emulator** can't send real pinches or live drags: DBG `drag` is one step, so smoothness and feel are headset checks.

Iteration 1's device steps and next step are replaced by iteration 2's.

### Iteration 2 — the whole globe in a growing volume (2026-10-26)

#### Why
After iteration 1 the human asked for two more things: fix the clipping, and show the airplane at every zoom level. A porthole came first and was rejected: "I need to see the entire globe… Couldn't we also just increase the volume of the window that holds our globe?" The human then chose "Re-tune zoom to fit":
- the volume grows with each zoom step, and the globe grows inside it, always whole and round;
- the accepted trade-off: Close-up is less magnified, and dense airport clusters are picked from the candidate list.

#### First: the route on iteration 1's clipped globe
The route and plane were turned on at every level before the clipping was fixed. On iteration 1's globe, the volume cut the arc square at Region and Area (20_clip_test.txt, 20_L1_clipped.png, 21_L2_clipped_route.png). With the porthole below, `plane_started` logged at every level (10_porthole_route.txt, 13_L2_plane.mp4).

#### Tried and rejected: a porthole
- A round portal disc at the volume's front showed the grown globe through a circle. It used `PortalComponent` and `PortalMaterial` on the disc and `PortalWorldComponent` on a world entity. The disc's mesh came from `MeshResource.createPlane(width, height, cornerRadius)`; the portal page's `createPanel` is outdated.
- From the emulator's high camera, the flat disc showed black at Region (22_L1_porthole.png, 23_L2_porthole.png).
- **An undocumented quirk:** adding `PortalWorldComponent`, then removing it, made the volume stop clipping that subtree (24_L2_unclipped_quirk.png). Never rely on it.
- All of it is gone: the PORTHOLE_* constants, the world entity, `GlobeHandle.allowPorthole` and DBG `porthole`.

#### The volume can grow (probe)
- `Modifier.windowConstraints` with min = max on all three axes (`ContainerResizeType.ContentSize`) resizes GlobeVolume live, about its center (30_volume_probe.txt, 30_L1_volume_1.4m.png, 31_L2_volume_2.16m.png).
- The emulator's maximum is 2,700 dp = 2.16 m on every axis. The system's container log shows `max size(5400, 5400, 5400)` px at density 320; DBG `volume 2.2` gives 2.16 m, and `volume 4.0` changes nothing.

#### Done
- **Levels** (`LevelSpec`). Each level is a whole sphere, centered in its own volume.

  | Level | Sphere radius | Volume | Patch half-angle θ_k | Patch across | Focus latitude limit | Pick radius on the ground |
  | --- | --- | --- | --- | --- | --- | --- |
  | Globe | 0.28 m | 0.70 m | — | — | 70° | 455 km |
  | Region | 0.45 m | 1.02 m | 30° | 0.45 m | 59° | 283 km |
  | Area | 0.70 m | 1.52 m | 20° | 0.48 m | 69° | 182 km |
  | Close-up | 1.00 m | 2.12 m | 14° | 0.48 m | 75° | 127 km |

  - Region and Area take 1.02 m and 1.52 m, not 1.0 m and 1.5 m. On the tallest arc (SFO → SIN), the plane at the apex reached 3 mm into SP-05's 2 cm margin.
  - Close-up grows the globe 3.6×; the lenses magnified 17.5×.
- **`:core`.**
  - `LevelSpec` gains `radiusM`, `volumeM`, and per geometry `volumeM`, `boundsHalfM` and `patchHalfWidthM`.
  - **`ZoomGeometry`:** `Pose(scale)` only. The radius moves in log space, eased; the center never moves. `patchTransform` is rotation Oᵀ and scale 1/s.
  - CapMeshBuilder, DotMeshBuilder, LabelPlanner and GlobePicker build and pick on the R_k sphere centered at the content center. `CapMeshBuilder.center` is gone.
  - **Config.** GlobeConfig loses DISPLAY_HALF_W_M, PANEL_DISPLAY_HALF_W_M, CAP_APEX_Z_M and the PORTHOLE_* constants; GlobeGeometry loses `displayHalfWM` and `capApexZM`.
  - `BoundsCheck.isInside` takes the level, so each level's meshes are checked against its own volume.
  - **The route at every level** (the human's ask). `RouteArcBuilder.arc` and `tube` take `shrink`, 1 / the globe's scale, so the arc, tube and plane keep their world size on a grown globe. `routeShown` is true whenever there's a route, and `route_hidden` now only means cleared.
- **`:app`.**
  - **Volume size.** `AppContainer.globeVolumeM` drives the globe's `windowConstraints` on all three axes.
    - LevelDirector's new `onVolume` asks for the larger level's size before a growth and the smaller one after a shrink, so the sphere never meets the walls. GlobeViewModel logs each request (`globe_volume m`).
    - The globe container uses the `WindowContainer(id, form, properties = { … })` overload, which the SDK reads at each open. `AppContainer.globeVolumeAtOpen()` sizes it for the session's level, which can change while it's closed (route framing, DBG `level`).
  - **GlobeAssembler.** `applyZoom` sets L0Group's scale only. The hit sphere sits at the content center with radius R_k. The world entity and the porthole are gone.
  - **The route.** RouteAssembler rebuilds the arc and plane when the globe's scale changes. The route steps aside during a growth (`onGrowing`) and comes back sized for the new scale.
  - `tapAt` picks from where the globe is drawn now (`AutoSpin.focusAt`).
  - **Debug.** DBG `volume <m>` (`debug_volume m`), and DBG `base_panel none|default` (`debug_base_panel type`, read at the next open). `globe_volume_size w_m h_m` logs each resize after the first.
  - **"Show globe" is a button** (the human's ask, 2026-10-26: a clear way back to a closed globe). While GlobeVolume is closed, SearchWindow's row 3 shows a neutral `Button` with the globe icon and "Show globe", as SP-09 and UI-01's tertiary Button ask. It was a small text `Link` before. DBG `show_globe` runs the button's handler (`globe_open_requested reason=button`).
- **Tests.**
  - New: LevelSpecTest +2, BoundsTest +2 (the grown globe and the route on it, per level), RouteArcTest +1.
  - Rewritten: ZoomGeometryTest (7 tests).
  - Updated for the new sizes: CapMeshBuilderTest, CapDragTest, VisibleSetTest, PickResolverTest, RegionBoxTest and TileMathTest. GlobeReducerRouteTest covers the route at every level.
- **Build and checks.**
  - BUILD SUCCESSFUL, and all 258 tests in 43 classes pass.
  - `:app:lintDebug` has 0 errors, with its 48 warnings unchanged.
  - The design-style verifier passes, 0/0.
  - The debug APK is 62.0 MB.

#### Emulator verification
`emulator-5554`, Mac unlocked. Most runs went at 2–4 FPS because the emulator's window was hidden; the 60 FPS run is labeled. The trip is TIJ → CUN at the Globe level again, with Auto-rotate on.

| Check | Result | Evidence (docs/evidence/zoom-3d/) |
| --- | --- | --- |
| Levels | `zoom in` ×3 and `zoom out` ×3 around the TIJ → CUN midpoint. `globe_volume m=1.02`, `1.52` and `2.12` follow each `globe_level` on the way in; `1.52`, `1.02` and `0.70` come as each shrink ends. `plane_started` logs at every level. Region and Area show the whole round globe with its patch, dots, labels and the arc; Close-up, see Known issues | 40_levels.txt, 40_L0.png, 41_L1.png, 42_L2.png, 43_L3.png |
| Container size | The system's container log reads 1750, 3800 and 5300 px at density 320 on all three axes: 0.70, 1.52 and 2.12 m | — |
| Drag at Area | DBG `drag "0.10 0"` → `globe_focus lat=27.601 lon=-109.324 reason=drag` (0.10 / 0.70 rad = 8.185°) → `globe_detail_ready level=2` | 45_interactions.txt, 45_L2_dragged.png, 60_levels_60fps.txt |
| Fly-to at Area | To cleared, From = JFK → `globe_focus lat=40.639 lon=-73.779 reason=search` → `globe_detail_ready level=2 lat=40.639` | 46_fly_reopen.txt, 46_L2_jfk.png |
| Tap at Area | DBG `tap "40.640 -73.779"` → `globe_pick … level=2 candidates=18 result=list`, `candidate_list_shown count=5`: the trade-off | 46_fly_reopen.txt |
| Reopen at a cap | Close and open at Area → `probe_container id=globe size=1900x1900 unit=dp w_m=1.52`; at Close-up, 2650 × 2650. No resize after the open | 50_reopen_panel.txt |
| Level change while closed | Route framed while closed at Area (`globe_level from=2 to=0 … reason=route`) → it opens at 875 × 875. DBG `level 3` while closed → it opens at 2650 × 2650 | 53_closed_level_change.txt |
| "Show globe" | DBG `close_globe` → `globe_closed`, and row 3 shows the button. DBG `show_globe` → `globe_open_requested reason=button` → `globe_opened` → `globe_ready`, and the button is gone | 55_show_globe.txt, 55_show_globe_closed.png, 55_show_globe_reopened.png |
| Memory (PERF-08) | 224,151 KB at Area and 233,902 KB at Close-up: at most baseline + 87.7 MiB, within + 150 MB | 49_meminfo_L2.txt, 49_meminfo_L3.txt |
| Errors | Empty crash buffer; no GlobeHop and no Scene Inspector replacement lines. The error-level lines are PICO SDK session noise | 99_errors.txt |

#### Recorded values (60 FPS)
- **Growth.** `globe_level_ready` is 602–624 ms: the 600 ms growth, with the patch attaching as it ends.
- **Patch build.** It finishes inside the growth: `prep_ms` 28–56, `resources_ms` 90–147 and `markers_ms` 101–150, so 225–350 ms in all. The main thread spends 0.88–1.54 ms per patch.
- **Region textures.**
  - Region: 1614 × 1389 from 9 tiles in 23–31 ms.
  - Area: 2048 × 2048 from 16 tiles in 40–42 ms.
  - Close-up: 2030 × 1740 from 9 tiles in 24 ms.
- **A refresh** after a drag at Area takes 284 ms.
- **Recording.** 60_zoom_fit.mp4 (1080 px, 30 fps). That launch placed the globe at the frame's bottom edge.

#### Departures from the PRD, if it's merged
- **FR-08/FR-09:** each level is a whole sphere in a volume grown to fit, with a detail patch of θ_k = 30°, 20° and 14° (the table above). The lens table (R_k = DISPLAY_HALF_W_M / sin θ_k, apex at 0.20 m) goes.
- **SP-02:** GlobeVolume's size follows the level; it was a fixed 0.70 m cube.
- **SP-05:** each level's meshes stay inside that level's volume.
- **FR-10:** the pick radius covers more ground at caps (283, 182 and 127 km), so candidate lists come up more often.
- **FR-17:** the route shows at every level.
- **§5.7:** `globe_volume m` and `globe_volume_size w_m h_m` are new; debug builds add `debug_volume m` and `debug_base_panel type`.
- FR-11, FR-12, PERF-03 and SP-06 as in iteration 1.

#### Known issues
- **Close-up meets the emulator's floor.**
  - GlobeVolume opens under SearchWindow (`Placement.bottom`), with its center about 0.85 m above the emulator room's floor, and it grows about its center.
  - Area's 0.70 m globe clears the floor. Close-up's 1.0 m globe reaches about 15 cm below it, and the emulator draws that part dark and translucent (43_L3.png).
  - The band isn't the volume's base panel: DBG `base_panel none` changes nothing (50_L3_panel_default.png, 51_L3_panel_none.png). Nothing in our scene draws it either.
  - The system places a volume reopened at a cap with its top under SearchWindow, so it sits lower still.
  - Options: lift the volume as it grows, cap Close-up's radius, or leave it to where the user puts the volume.
- **The volume grows up behind SearchWindow** at Area and Close-up, so from some angles the bar covers the globe's top.
- **The headset's maximum volume** may differ from the emulator's 2.16 m. Close-up needs 2.12 m; a smaller maximum clamps the volume, and the volume then clips the globe.
- **Caps show markers only on the patch.** L0's dots stay hidden at caps. A tap outside the patch finds no candidates, so it zooms in there, or shows the empty message at Close-up.
- **The route at caps.** Its label shows at L0 only. Its ends sit on the base sphere, 3 mm under the patch, so the arc's first and last few millimeters near each airport may hide under the patch (expected from the geometry; check on the headset).
- **Per-frame allocations.** The growth allocates a `Pose` and an SDK vector per frame (Phase 6's audit).

#### Human device steps (PICO Space Pro, debug build from `zoom-3d`)
- [ ] **Zoom through every level** with + / −, a pinch and a two-hand scale. Zooming in, the volume grows first and the globe grows inside it, whole and round. Zooming out, the globe shrinks before the volume does.
- [ ] **Height and the bar.** At Close-up, does the globe clear the floor and SearchWindow? Note where the volume sits, and try moving it.
- [ ] **The headset's maximum.** Run `pico-cli app logcat -p com.uaybalam.globehop -n 0 | grep "name=globe"` and read `max size(…)`: Close-up needs 5300 px at density 320.
- [ ] **The plane** flies TIJ → CUN at every level, and its arc stays on the globe as it grows.
- [ ] **Drag at each level:** the globe follows your hand live, and the patch refreshes about a quarter second after you let go.
- [ ] **Search or choose a recent at a cap:** the globe turns to the airport. At the Globe level, choosing one airport flies there.
- [ ] **Taps** at each level pick the airport under your finger. At Close-up, judge whether New York's candidate list is acceptable.
- [ ] **Show globe.** Close the globe with its system control. The search bar shows the "Show globe" button; tap it, and the globe comes back at the same level and focus, at that level's size.
- [ ] **Perf.** Run `pico-cli perf doctor install --all` first, with your OK. Then capture `pico-cli perf` at L0 and at Close-up, and check for dropped frames during a growth and a drag.
- [ ] **Decide:** merge `zoom-3d` into main (the departures become D27+), or drop it. The fly-to fix belongs on main either way.

#### Next
Try the prototype on the headset, then say "merge zoom-3d" or "drop zoom-3d". Phase 6 follows.

## Search bar fidelity pass (branch `search-ui-fidelity`, 2026-10-26)

#### Why
After merging `zoom-3d`, the human compared the search bar with the mockups and found three problems:
1. the date buttons and Search flights had square corners;
2. the date dialog was cut off, so its OK couldn't be reached;
3. debug builds showed Phase 1's probe chips (Popup, Dates, Browser, WebView) at the top right.

The human's decisions (2026-10-26):
- dates open in a floating panel like mockup 04;
- the probe chips go, and their DBG commands stay;
- captions stay out for now.

#### Causes
- **Corners.** The buttons set a custom `ButtonDefaults.buttonSize` and no `shape`, so they took the size-derived default, which is square. Only the airport fields set `cornerRadius`.
- **Dates.**
  - PICO caps a dialog at the main window's height minus 64 dp (knowledge base, `spatial-design_foundation_component_presentation_dialog-alert.md`). SearchWindow is 272 dp tall, so `DatePickerDialog` had 208 dp.
  - Phase 1's `docs/evidence/phase-1/06_dates.png` already showed the cut.
  - A Subwindow is no way out: it's 360 dp wide and as tall as its window.

#### Done
- **Corners.** The date buttons, Search flights and Show globe pass `shape = RoundedCornerShape(UiConfig.FIELD_CORNER)`: the mockups' 22 dp, as on the fields.
- **The date panel** (`ui/windows/search/DatesPanel.kt`) replaces the dialog.
  - **What it is.** An `Augment` (`com.pico.spatial.ui.foundation.window`): its own system window, sized to its content, on the system glass, with 32 dp corners.
  - **Placement.** Anchor `NormalizedPoint3D.TopFront`, alignment `TopCenter`, and an offset of 80 dp down and 16 dp forward (UiConfig `DATES_PANEL_*`).
  - **Content:**
    - "Select dates" ("Departure" on a one-way trip) over the live range, e.g. "Thu, Dec 10 – Thu, Dec 17" (`rangeLabel`);
    - a divider;
    - `DateRangePicker` or `DatePicker`, with `HeaderStyle.Navigation(yearSwitchable = false)`;
    - Cancel and OK.
  - **Colors.** `DatePickerDefaults.datePikerColors(selectedDateBackgroundColor = searchPrimary, rangeBackgroundColor = dateRange)`. The new `GlobeHopColors.dateRange` is `searchPrimary` at 30%: mockup 04's `rgba(37,99,235,0.30)`.
  - **State.** `SearchViewModel` owns `datesOpen`.
    - While the panel is open, every control in the bar is disabled and dimmed.
    - The panel logs `dates_panel state=open|closed reason=ok|cancel`, and OK goes on to `dates_set` as before.
  - **Debug.** DBG `dates_panel open|cancel|ok|pick "YYYY-MM-DD[ YYYY-MM-DD]"`. `pick` goes through `DateRangePickerState.setSelection`.
- **Probe chips removed** from the search bar and the globe toolbar.
  - The toolbar's `ToolbarProbes` slot went with them, and `SearchProbes` now hosts only the date probe's dialog. The six chip-label strings are deleted.
  - The probes run by DBG command: `probe_popup`, `probe_dates`, `probe_browser`, `probe_webview`, `probe_blend` and `probe_hover on|off`.
- **Tests.** DatesPanelTest (3 tests, for `rangeLabel`).
- **Build and checks.**
  - BUILD SUCCESSFUL, and all 261 tests in 44 classes pass.
  - `:app:lintDebug` has 0 errors, with its 48 warnings unchanged.
  - The design-style verifier passes, 0/0.
  - The debug APK is 62.3 MB.

#### Emulator verification
`emulator-5554`, at 2–4 FPS because the emulator's window was hidden, so there are no timings.

| Check | Result | Evidence (docs/evidence/search-ui/) |
| --- | --- | --- |
| The bar | Rounded date buttons and Search flights; only the clock and the gear at the top right | 02_bar_ready.png |
| Round trip | DBG `dates_panel open` → `state=open`. The whole panel shows (header, range, full month grid, Cancel and OK), with the bar dimmed behind it. `pick "2026-12-10 2026-12-17"` highlights the range: blue ends with white numbers, and a 30% band between. `ok` → `dates_set dep=2026-12-10 ret=2026-12-17` → `state=closed reason=ok` | 01_dates_panel.txt, 03_panel_round_trip.png |
| Cancel | `open`, then `cancel` → `state=closed reason=cancel`, and no `dates_set` | 01_dates_panel.txt |
| One way | `trip oneway`: one month grid under "Departure / Thu, Dec 10", and Return reads "One way". `pick "2026-12-12"`, then `ok` → `dates_set dep=2026-12-12 ret=-` | 01_dates_panel.txt, 04_panel_one_way.png |
| Probes | DBG `probe_popup` → `probe_popup rows=6 width_dp=420.00` | 01_dates_panel.txt |
| Errors | Empty crash buffer; no GlobeHop and no Scene Inspector lines. The error-level lines are PICO SDK session noise | 99_errors.txt |

Afterwards the human's trip (TIJ → MAD, Dec 10, no return) was restored exactly.

#### Deviations
- **UI-02/UI-04:** captions are still left out, by the human's decision.
- **FR-05/UI-04:** the PRD's date dialog is now a panel, for the dialog height cap above.
  - It isn't a system modal: the bar's controls are disabled while it's open, but nothing dims the rest of the space, and only Cancel or OK closes it.
  - Cancel uses SpatialUI's default Button fill; 04's is plain text.

#### Known issues
- **Depth.** The panel sits 16 dp in front of the bar. On the emulator it clears the globe below, but the system places the globe differently from launch to launch. If the globe's front covers the panel's lower part on the headset, raise `DATES_PANEL_LIFT`.
- **Phase 1's device steps** that say "chip" now run the matching DBG command (§ Commands in CLAUDE.md).

#### Human device steps (PICO Space Pro, debug build from `search-ui-fidelity`)
- [ ] **Corners.** The fields, date buttons and Search flights look like mockup 05.
- [ ] **Round trip.** Open the dates from either button: the panel looks like 04 and sits in front of the bar. Pick a range by hand, then OK: the bar shows both dates. Open it again, then Cancel: nothing changes.
- [ ] **One way.** Return reads "One way", and the panel picks one date.
- [ ] **Placement.** The panel stays clear of the globe and is easy to reach. Say if it should sit higher or nearer.
- [ ] **Probes.** The Phase 1 probes run by DBG command, e.g. `pico-cli shell "am broadcast -a com.uaybalam.globehop.DEBUG -p com.uaybalam.globehop --es cmd probe_dates"`.

#### Next
Say "commit" to commit this on `search-ui-fidelity`. Phase 6 follows.

## Fares from SerpApi (branch `fares-serpapi`, 2026-10-26)

#### Why
The human asked whether GlobeHop could use information from the flight search.
- PICO Browser can't give anything back to another app. On the emulator, PICO Browser 5.0.0 offers no Custom Tabs service ("No services found"), and Android keeps its pages private to it.
- Scraping a results page in our own WebView would break the providers' terms.

So the human chose SerpApi's Google Flights API. Their decisions:
- show the trip's fares first;
- in all builds;
- fetched once the trip is ready;
- with the key in an env file for now.

#### D27. Fares from SerpApi (the human's decision, 2026-10-26)
- **GlobeHop shows fares for a ready trip:**
  - the cheapest fare and Google's price level in the status line;
  - the best itineraries in a panel beside the bar;
  - "from $…" across the arc from the route label.

  Search flights still opens the browser to book.
- **It overrides parts of the PRD** (the PRD file stays unchanged, as with D1–D26):
  - principle 3 and D-06: GlobeHop now fetches and shows fares;
  - D-23 and DATA-07: network code now lives in `data/fares`;
  - D-29 and PRIV-01: release builds now request INTERNET, the only permission they ask for;
  - PRIV-02/03: a ready trip's airports, dates and passengers go to SerpApi, as the About text now says, with a fares credit line;
  - §5.6's network budget ("0 requests from app code"): one request per new ready trip.
- **The key** comes from the git-ignored `.env` (`SERPAPI_API_KEY=…`), or else the environment, into `BuildConfig.SERPAPI_API_KEY`.
  - An empty key turns the fares off.
  - The key is compiled into the APK. A build that leaves the human's machine needs a small server in front of SerpApi first.
- **Budget.** The free plan has 250 searches a month (50 an hour). GlobeHop spends one search per new ready trip: airports, dates, passengers, trip type and locale. It waits FETCH_DEBOUNCE_MS (1 s) first, then serves repeats from a 1-hour cache. SerpApi's own 1-hour cache is free too.

#### Done
- **`:core/fares`:**
  - **`FareQuery`:** a ready trip plus the locale's currency (USD fallback), `hl` and `gl`, and a cache key.
  - **`SerpApiFlights`:**
    - the URL;
    - `redacted` for logs;
    - `parse`: best flights first, then the others, at most 8, plus `price_insights`. Missing fields read as absent, SerpApi's `error` is kept, and an unreadable body throws.
  - **`FareCache`:** time-to-live and a size limit.
  - **`FareFormat.money`:** whole units in the query's currency.
  - **`config/FareConfig`.**
  - No new dependency: `:core`'s kotlinx-serialization-json and the JDK's `HttpURLConnection`.
- **`:app`:**
  - **`data/fares`:** `FareSource`, `FareResponse`, `FareFailure` and `SerpApiFareSource`. The source maps 401, 429, other HTTP codes, timeouts, offline, unreadable bodies and API errors to failures, and the key is never logged.
  - **`domain/FareRepository`:** follows the trip, debounces, caches and fetches on `Dispatchers.IO`. A trip change drops the search in flight. Its `StateFlow<FareState>` is Off, Idle, Loading, Ready or Failed.
  - **The status line** reads "Finding fares…", then "From $142, a low price. Search opens Google Flights in your browser.". When fares are off or failed, it keeps the plain Ready line.
  - **`FaresPanel`:** a SpatialUI `Subwindow` on the left of the bar.
    - A header shows "Round-trip prices" or "One-way prices" and "From $142", with a progress indicator while loading.
    - Each row is a `ListItem`: "Volaris · Nonstop", "8:05 AM – 2:40 PM · 3 h 35 m" ("+1" for an arrival the next day), then the price.
  - **The globe:** `RouteMarker.price` becomes a second label, "from $142", which `LabelPlanner` mirrors across the arc from the route label.
  - **The manifests:** INTERNET moved from the debug manifest into the main one. `.env` is git-ignored, and `buildFeatures.buildConfig` is on.
  - **Debug:** `FakeFareSource` returns three made-up itineraries. DBG `fares fake|real|refresh`, and `state` adds `fares fare_lowest`.
- **Tests:**
  - SerpApiFlightsTest (10) reads a hand-made fixture with the documented fields (`core/src/test/resources/serpapi/google_flights_tij_cun.json`) and a trimmed live response (`google_flights_lax_kul_live.json`, from the live check);
  - FareQueryTest (4), FareCacheTest (3), FareFormatTest (2);
  - LabelPlannerTest gained the fare label's placement, and BoundsTest the fare label with the longest routes at 150%.
- **Build and checks:**
  - BUILD SUCCESSFUL, debug and release, and all 281 tests in 48 classes pass.
  - `:app:lintDebug` has 0 errors, with its 48 warnings unchanged.
  - The design-style verifier passes, 0/0.
  - The debug APK is 62.5 MB.
  - The release manifest requests INTERNET. It also declares AndroidX's signature permission for its own non-exported receivers, which isn't a request to the user.

#### Emulator verification: fake fares
`emulator-5554`, at 2 FPS. The test used the human's own trip, unchanged: LAX → KUL, Dec 16–25, 2 passengers. There was no `.env` yet.

| Check | Result | Evidence (docs/evidence/fares/) |
| --- | --- | --- |
| No key | `fares_skipped reason=no_key`; the bar shows the plain Ready line | 01_fake_fares.txt |
| Fake fares | DBG `fares fake` → `fares_requested from=LAX to=KUL dep=2026-12-16 ret=2026-12-25 pax=2 type=ROUND_TRIP currency=USD` → `fares_ready count=3 lowest=142 level=low`; `state … fares=ready fare_lowest=142` | 01_fake_fares.txt |
| Status line | "From $142, a low price. Search opens Google Flights in your browser." | 02_bar_fake.png |
| Panel | Header and rows render ("Round-trip prices", "From $142", "Volaris · Nonstop", times and prices). The emulator's camera shows the left side only in part | 02_bar_fake.png, 03_panel_rows.png |
| Globe | "LAX → KUL · 8,500 mi" north of the arc, "from $142" south of it | 04_route_fare_label.png |
| Refresh and off | `fares refresh` searches again past the cache; `fares real` with no key → `fares=off` | 01_fake_fares.txt |
| Errors | Empty crash buffer; no GlobeHop, StrictMode or network-on-main lines | 99_errors.txt |

#### Emulator verification: live fares (2026-10-26)
The human put their key in `.env`, and the debug APK was rebuilt with it and installed. It was the same trip: LAX → KUL, round trip, Dec 16–25, 2 passengers.
- **Searches spent: 3.** Two later re-reads with curl, for the fixture and the passenger check below, came from SerpApi's cache and cost nothing: each response's `created_at` was minutes old.

| Check | Result | Evidence (docs/evidence/fares/) |
| --- | --- | --- |
| Live search | At launch: `fares_requested from=LAX to=KUL dep=2026-12-16 ret=2026-12-25 pax=2 type=ROUND_TRIP currency=USD` → `fares_ready ms=6732 count=8 lowest=2963 level=- currency=USD cached=false` | 05_live_fares.txt |
| Status line and panel | The status line reads "From $2,963. Search opens Google Flights in your browser.", with no price level: this route came without `price_insights`. The panel's rows (only part is in view) start with China Eastern and Shanghai Airlines at $2,963, then $4,553 and $4,604 | 06_bar_live.png |
| A new search | DBG `pax 1` → `fares_ready ms=4211 count=8 lowest=1661 cached=false` | 05_live_fares.txt |
| The cache | DBG `pax 2` → `fares_ready ms=0 count=8 lowest=2963 cached=true`, with no request | 05_live_fares.txt |
| One way | DBG `trip oneway` → `fares_requested … ret=- pax=2 type=ONE_WAY` → `fares_ready ms=1613 count=8 lowest=2466 cached=false` | 05_live_fares.txt |
| Back to the trip | Switching to one way clears the return date (TripReducer). So after DBG `trip round` the trip wasn't ready until DBG `dates "2026-12-16 2026-12-25"` → `cached=true`. The human's trip is as it was | 05_live_fares.txt |
| Wrong key | A curl request with a wrong key gets HTTP 401 and `{"error": "Invalid API key…"}`. From the code, `SerpApiFareSource` maps that to `fares_failed reason=http_401`; the app wasn't rebuilt with a wrong key to show it | — |
| The key stays private | No line of the app log (650 lines) holds the key or names serpapi.com. No tracked or unignored file holds the key, and git ignores `.env` (`.gitignore:13`) | 07_live_errors.txt |
| Errors | Empty crash buffer; no GlobeHop, StrictMode, NetworkOnMainThread or ANR lines | 07_live_errors.txt |

#### Deviations and findings
- **Panel side.** The emulator placed a `Subwindow` with the default placement on the bar's right, though the knowledge base says the default is left for left-to-right layouts. Settings opens on the right, so the panel asks for `SubwindowPlacement.Left`.
- **Fare label.** Stacked above the route label, the fare label left the PANEL-mode volume (BoundsTest: the antipodal route at focus (−70, −45)). Mirrored across the arc, every case fits.
- **Rows don't respond to taps.** Booking a specific itinerary would need SerpApi's `booking_token` calls (more searches). Search flights opens the whole search in the browser instead.
- **One price list.** A round trip shows outbound flights priced for the whole trip. The return legs would need `departure_token` calls.
- **Live answers** (the two LAX → KUL responses, for 2 adults and for 1):
  - **A fare is for the whole party.** SerpApi passes on Google's price for all passengers.
    - 13 itineraries had a price in both responses. 8 cost exactly twice as much for 2 adults; the rest cost 1.78–2.12 times as much.
    - So "From $2,963" for 2 travelers is the total for both, $1,481.50 each. The same China Eastern flights cost $1,661 for one traveler.
  - **No price insights for this route,** in either response. That gives `level=-`, and the status line has no "a low price".
  - **Round-trip itineraries carry `departure_token`,** not `booking_token`, as the one-price-list note expects.
  - **Order.** Both responses list 3–4 best flights, then the other flights by price, cheapest first. So the 8 rows kept included the cheapest fare, and "From" matched the lowest of all the response's itineraries (15 and 14).
  - **Search time:** 1.6–6.7 s, well inside READ_TIMEOUT_MS (30 s).

#### Known issues
- **The key is in the APK.** That's fine while nothing is distributed. A server must hide it before any release.
- **Fixtures.** `google_flights_lax_kul_live.json` is a trimmed live response: 3 best and 2 other itineraries, tokens trimmed, no key or endpoint URLs. The hand-made fixture stays for `price_insights` and a missing price.
- **The total isn't labeled.** A fare for 2 or more travelers is the total for all of them, and neither the status line, the panel nor the globe label says so.
- **"From" without price insights** is the cheapest of the 8 rows kept. In the live responses the cheapest was among them, but a response in another order could hide a cheaper fare past row 8.
- **Fake times aren't real:** the fake source's arrival times ignore time zones.

#### Human steps
- [x] **Add the key.** The human added `.env` on 2026-10-26, and the debug build was rebuilt with it.
- [x] **Live check on the emulator** (2026-10-26, 3 searches; see Emulator verification: live fares):
  - a ready trip → `fares_ready`;
  - the same trip again → `cached=true`;
  - another passenger count → a new search;
  - one way → `type=ONE_WAY` (`type=2` in the request).
- [ ] **On the headset:**
  - the fares match Google Flights in the browser for the same trip;
  - the panel reads well beside the bar;
  - "from $…" is readable on the globe.
- [ ] **The SerpApi dashboard:** it shows the live check's 3 searches (cached re-reads are free), plus any trips you've made ready since.

#### Next
The live check passed, and the human merged the branch (PR #3, 2026-10-26). They kept the wording as it is: a fare for 2 or more travelers isn't labeled as a total.

## Fares window (branch `fares-window`, 2026-10-27)

#### Why
The human asked for these changes (2026-10-27):
- fares only after Search flights, in a fares window to the right of the bar, instead of the browser;
- airline logos, loaded and cached on the device;
- clicking a flight opens that flight where possible, otherwise Google Flights.

Their choices:
- **The window:** its own window of about 560×640 dp, with Settings moving to the bar's left.
- **Round trips:** a click opens Google Flights' return list for that outbound, with no extra SerpApi searches.

#### D28. Search flights shows the fares window (the human's decision, 2026-10-27)
- **Search flights with fares on** searches them and opens the fares window instead of the browser. Without a key it opens the browser as before.
- **No fares before Search.** The fares no longer load when the trip becomes ready (D27's trigger). The status line and the globe's label show them only after Search, until the trip changes.
- **A row opens its itinerary on Google Flights:**
  - a round trip opens the return flights for that outbound;
  - a one-way trip opens the booking page;
  - when the link can't be built, the trip's `q=` search opens instead.

  The Settings provider now applies only to the browser fallbacks: no key, no fares, or a failure.
- **Airline logos** load from Google's servers (gstatic.com) and stay in the app's cache directory. The About text says so.
- **Settings** opens on the bar's left. SP-03 says beside the bar, and the right now belongs to the fares.
- **What it overrides:**
  - FR-07 (Search hands the link to the browser), while fares are on;
  - D27's network use, which now includes gstatic.com.

#### Research behind the links (2026-10-26/27)
- **Google Flights keeps its state in `tfs`,** a base64url protobuf it doesn't document.
  - An encoder written for it rebuilt SerpApi's `google_flights_url` for LAX → KUL byte for byte.
  - Adding chosen flights to a leg (field 4: from, date, to, carrier, number) matched the URL Google makes after a click in its own UI. The same layout sits inside SerpApi's `departure_token`.
- **In a browser:**
  - **Round trip:** ANA NH 5 + NH 815 opened "Choose return to Los Angeles" with round-trip prices ($4,598 for 2).
  - **One way:** the same flights opened the booking page: "Book with ANA $4,635", "Book with United $4,604", and agencies.
  - **Sold out:** the 70-minute-old China Eastern fare showed "Price unavailable".
  - **The fare token:** Google's own link also carries `tfu`, which holds a fare token. The links work without it.
- **SerpApi's booking options aren't used.** `booking_token` costs a search per click, and its `booking_request` needs a POST (`url` + `post_data`), which a browser intent can't send.
- **A Subwindow is fixed** at 360 dp × its window's height (knowledge base 6.1), so the fares window is a WindowContainer.

#### Done
- **`:core`:**
  - **`FareSegment` and new `FareOption` fields.** A segment holds the airports, the local departure, the carrier and the number. `FareOption` gains `segments` and `logoUrl`, and its `flightNumbers` now comes from the segments. `SerpApiFlights` reads them.
  - **`links/GoogleFlightsItinerary`:** the itinerary link, from a small protobuf writer with no new dependency.
  - **`fares/LogoUrls`:** only Google's logo images pass, under safe file names.
  - **`FareConfig`:** the logo limits. `FETCH_DEBOUNCE_MS` is gone.
- **`:app`:**
  - **`data/fares/LogoCache`:** memory and disk caches, one fetch per logo at a time, no redirects, at most 64 KB.
  - **`FareRepository`:** searches on demand and clears when the trip changes.
  - **`SearchCoordinator`:** fares or the browser, plus `openFare` and `openInBrowser`.
  - **`ContainerController`:** the fares window's open, close and EVTs.
  - **`MainApp`:** the `fares` container at `Placement.right(search)`, and Settings at `Placement.left(search)` (`WindowSpot`).
  - **`ui/windows/fares/FaresWindow` and `FaresViewModel`,** with a shared `PriceLevel.nameRes()`.
  - **The search bar:** the status line copy, and Search's arrow shows only when it opens the browser.
  - **About:** the privacy text and the credits now cover the logos.
  - **Debug:**
    - DBG `fares off`, `fare_open <n>`, `fares_close` and `fares_spot`;
    - `settings_spot` takes `left`;
    - `state` adds `fares_window`;
    - `FakeFareSource` now has segments and logo URLs.
  - `FaresPanel` is removed.
- **Tests:**
  - `GoogleFlightsItineraryTest` (6):
    - Google's own `tfs`, rebuilt byte for byte;
    - the round-trip and one-way links that were opened in a browser;
    - the live fixture's first itinerary;
    - no link without a flight number;
    - no `gl` without a country.
  - `LogoUrlsTest` (3).
  - `SerpApiFlightsTest` now checks the segments and logos of both fixtures.
- **Build and checks:**
  - BUILD SUCCESSFUL, debug and release.
  - All 290 tests in 50 classes pass.
  - `:app:lintDebug` has 0 errors, with its 48 warnings unchanged.
  - The design-style verifier passes, 0/0.
  - The debug APK is 62.2 MiB.

#### Emulator verification: fake fares (no searches spent)
- **Setup:** `emulator-5554`, with the human's trip as the app restored it: TIJ → EDI, round trip, Dec 16–25, 2 passengers.
- **Placement:** the right of the bar is out of the emulator camera's view, so DBG `fares_spot default` opened the window at the system's default spot for the screenshots.

| Check | Result | Evidence (docs/evidence/fares-window/) |
| --- | --- | --- |
| Before Search | `state … fares=idle fares_window=closed`. The status line reads "Ready. Search shows fares from Google Flights.", and Search flights has no arrow | 01_ready_no_price.png |
| Search | `search_started mode=fares` → `fares_ready ms=40 count=3 lowest=142 level=low` → `fares_window state=open reason=search` → `probe_container id=fares size=560x640 unit=dp w_m=0.45 h_m=0.51` | 01_fake_run.txt |
| The window | "TIJ → EDI · Round-trip prices" and "From $142, a low price", then 3 rows with the Volaris, Viva and Aeromexico logos, times and prices. The status line reads "From $142, a low price. Choose a flight to open it." | 02_fares_window.png |
| Logos | First load from the network: 261–275 ms, 1,209–2,101 bytes each. After a restart, Y4 and AM came from disk in 1–2 ms (`logo_loaded source=disk`) | 01_fake_run.txt, 05_logo_files.txt |
| A click | DBG `fare_open 1` → `fare_opened index=1 link=flight ok=true handler=com.picoxr.browser`, and PICO Browser opens in front | 03_fare_open.png |
| Trip change | DBG `pax 1` → `fares_cleared reason=trip_changed` → `fares_window state=closed reason=trip_changed`. Back at 2 passengers, the line reads "Ready. Search shows fares…" again | 04_after_trip_change.png |
| Fares off | DBG `fares off` closes the window (`reason=debug`). Search → `search_started mode=browser` → `link_opened provider=GOOGLE_FLIGHTS ok=true`. The line names Google Flights, and Search shows its arrow | 06_settings_left.png |
| Settings | `settings_opened`; it shows at the bar's left edge | 06_settings_left.png |
| Memory | Before Search: TOTAL PSS 198,712 KB, the SDK's image pool 8,192 KB resident, one `single_image_shm` region. With the window and 3 logos: 197,972 KB, the pool 8,288 KB (+96 KB), no new region. A 1024² bitmap made a whole 8 MiB slot resident in Phase 5, so small logos don't take one each | 01_fake_run.txt |
| Errors | Empty crash buffer; no GlobeHop, StrictMode or NetworkOnMainThread lines | 99_errors.txt |

**Fixed during the run.** The first run logged `logo_failed code=VB reason=save`, and VB's file was missing (05_logo_files.txt).
- The three logos load at once, and two fetches raced to create the cache folder. The loser's `mkdirs()` returned false and counted as a failure.
- `LogoCache.save` now fails only when the folder is still missing after `mkdirs()`. The live run re-checks it.

#### Emulator verification: live fares (2 searches)
- **Setup:** the human's trip, TIJ → EDI, Dec 16–25, 2 passengers, with the logo cache emptied first.
- **A re-read:** an identical request with curl, a few minutes later, came from SerpApi's cache, which is free.

| Check | Result | Evidence (docs/evidence/fares-window/) |
| --- | --- | --- |
| Round trip | `search_started mode=fares … type=ROUND_TRIP pax=2` → `fares_ready ms=3906 count=8 lowest=4356 level=-`. The window lists Aeromexico with Air France or KLM, 2 stops, from $4,356 | 07_live_round_trip.png, 07_live_run.txt |
| Its first flight | `fare_opened index=1 link=flight ok=true handler=com.picoxr.browser`. PICO Browser opens Google Flights from the `tfs` link with the trip filled in: round trip, 2, Economy, TIJ → EDI, Dec 16–25. The tab reads "Edinburgh t…", the return leg's title. The results sit below the emulator camera's view | 08_live_round_trip_flight.png |
| One way | `fares_ready ms=3651 count=8 lowest=2323 level=typical` | 09_live_one_way.png |
| Its first flight | Google Flights' booking page for that itinerary: "Tijuana → Edinburgh", one way, Economy, 2 passengers, "$2,323 Lowest total price". Under Selected flights: Wed, Dec 16, 12:46 PM – 10:15 PM +1, Aeromexico and Air France, 2 stops (MEX, CDG) | 10_live_one_way_flight.png |
| Logos | HU and multi came from the network in 120–139 ms, and both were saved. No `logo_failed`, so the folder fix holds | 07_live_run.txt, 11_logo_files_live.txt |
| Trip restored | Back to round trip, Dec 16–25: `fares_cleared reason=trip_changed`, the window closed, and `state … fares=idle` | 07_live_run.txt |
| The key | None of the app's 831 log lines holds the key or names serpapi.com. No tracked or unignored file holds it | 99_errors.txt |

#### Flight numbers on the rows (the human's request, 2026-10-27)
- **The rows.** Each row shows its flight numbers in DM Mono under its times, for example "AM 179, AF 175, AF 1886", from `FareOption.flightNumbers`. Look-alike itineraries, which differ only in a connecting flight, can now be told apart.
- **The fake fares.** `FakeFareSource` now has four itineraries, including a look-alike pair: AM 151 + AM 503, and AM 151 + AM 507.
- **Build and checks:** BUILD SUCCESSFUL. All 290 tests pass. Lint shows 0 errors and 48 warnings, as before. The design-style verifier passes, 0/0.

| Check | Result | Evidence (docs/evidence/fares-window/) |
| --- | --- | --- |
| Fake fares | `fares_ready count=4 lowest=142`. The rows read "Y4 940", "AM 151, AM 503", "AM 151, AM 507" and "VB 1520" | 12_rows_fake.png, 12_rows_fake_crop.png |
| Live, TIJ → EDI | `fares_ready count=8 lowest=4359`. Rows 1 and 2 read "AM 179, AF 175, AF 1886" and "AM 179, AF 179, AF 1886", both at $4,359. Then "AM 179, KL 686, KL 933" at $4,365 and "AM 179, AM 25, KL 929" at $4,854 | 13_rows_live.png, 13_rows_live_crop.png, 12_rows_run.txt |

The live search took 185 ms. SerpApi served it from its cache: the result came from an identical search made at 21:50 UTC, before this run, so the re-check cost nothing.

#### Prices with their currency (the human's request, 2026-10-27)
- **The change.** `FareFormat.money` now writes the currency's code after the amount, so a bare "$" can't be taken for another dollar or the Mexican peso:
  - "$142 USD", "MX$2,345 MXN", and "$2,345 MXN" in Spanish (Mexico), where the peso is a bare "$";
  - a locale that already writes the code doesn't get it twice: "CHF99", and "USD4,359" in Spanish (Mexico).

  A no-break space keeps the code with the number.
- **Where it shows:** the status line, the fares window's header and rows, and the globe's "from $…" label. All of them format through `FareFormat.money`.
- **Tests and checks:**
  - `FareFormatTest` now has 4 tests.
  - BoundsTest's fare label grew from 9 to 12 em ("from MX$123,456 MXN"), and it still stays inside the volume.
  - BUILD SUCCESSFUL. All 292 tests pass. Lint shows 0 errors and 48 warnings, as before. The design-style verifier passes, 0/0.

| Check | Result | Evidence (docs/evidence/fares-window/) |
| --- | --- | --- |
| Fake fares | The status line reads "From $142 USD, a low price. Choose a flight to open it.". The window's header reads "From $142 USD, a low price", and its rows "$142 USD", "$231 USD", "$231 USD" and "$158 USD" | 14_currency.png, 14_currency_run.txt |
| The globe | With the window closed and the fares kept, the route label reads "TIJ → EDI · 5,197 mi" over "from $142 USD". It's blurry at the emulator camera's distance | 15_currency_globe_label.png |
| Errors | Empty crash buffer; no GlobeHop, StrictMode or NetworkOnMainThread lines | — |

#### Deviations and findings
- **Name.** The link builder is `GoogleFlightsItinerary`, not the plan's `GoogleFlightsLink`, because Phase 2's `GoogleFlightsLinkTest` already tests the `q=` links.
- **The emulator's view.** The right of the bar is out of the emulator camera's view, so the captures used DBG `fares_spot default`. The headset checks the real spot.
- **Twin rows.** On TIJ → EDI, rows 1 and 2 show the same airlines, times and $4,356.
  - They're different itineraries: AM 179 + AF 175 + AF 1886, and AM 179 + AF 179 + AF 1886.
  - Each row opens its own flights. The rows now show their flight numbers, which tell them apart (above).
- **The emulator's trip** was TIJ → EDI, which the human had set since the last check (LAX → KUL).

#### Known issues
- **`tfs` is Google's undocumented format.** It was checked on 2026-10-26/27 against Google's own links and in PICO Browser.
  - If Google changes it, a row may open a different page.
  - The `q=` fallback only covers itineraries with missing data.
- **A fare that sold out** after the search shows "Price unavailable" on Google Flights. Search again for fresh fares.
- **The logo cache never expires.** Android clears the app's cache directory when storage runs low.
- **Not checked:** whether the fares window and a grown globe (L2–L3, 1.52–2.12 m) overlap beside the bar. The emulator can't show that spot.

#### Human steps
- [ ] **On the headset:**
  - the fares window opens right of the bar, at a size that reads well;
  - Settings opens on the left (D29 has since moved it below the bar);
  - the logos look right.
- [ ] **A round-trip row** opens Google Flights' return list for that outbound, and choosing a return leads to booking.
- [ ] **A one-way row** opens the booking page.
- [x] **Flight numbers on the rows:** the human chose to add them (2026-10-27).
- [ ] **On the headset,** the flight numbers read well under the times.
- [ ] **The SerpApi dashboard** shows this check's 2 searches.

#### Next
The human merged the branch (PR #4, 2026-10-27).

## Globe left of the bar (branch `globe-left`, 2026-10-27)

#### Why
The human asked for GlobeVolume to open left of the search bar instead of below it (2026-10-27). Their sketch shows the globe beside the bar's left end, at about its height, with a bar under the globe (read as the globe's toolbar).

#### D29. The globe opens left of the bar; Settings opens below it (2026-10-27)
- **GlobeVolume** opens at `Placement.left(search)`, at launch and from "Show globe". This replaces SP-02's "below SearchWindow".
- **Settings** moves below the bar (`Placement.bottom(search)`), the spot the globe left. The globe now takes the left, where D28 put Settings, and the fares window keeps the right. The human kept Settings there (2026-10-28), after seeing that it covers the bar's date panel while both are open (Known issues).
- **The globe's toolbar** stays under the globe (TOOLBAR_MODE unchanged).

#### Done
- **`platform/DebugHooks`:** `WindowSpot` gains BELOW, and a new `globeSpot` (always LEFT in release builds); `settingsSpot` is now always BELOW there.
- **`platform/MainApp`:** the globe's placement goes through `beside(globeSpot)`, like Settings and the fares window; `beside` maps BELOW to `Placement.bottom`.
- **Debug builds:** DBG `globe_spot left|right|above|below|default`, read when the globe next opens. `settings_spot` and `fares_spot` take `below`.
- **Build and checks:** BUILD SUCCESSFUL (debug, and release compiled). All 292 tests pass. Lint shows 0 errors and 48 warnings, as before. The design-style verifier passes, 0/0.

#### Emulator verification
The globe's new spot is out of the emulator camera's view: it opens about 51° left of center, and the camera shows about ±40°. So the evidence is the system's own log. `WorldSpaceNative`'s `ContainerTransformSolverComponent` logs each container's solved position and rotation (`pico-cli log -n 0 | grep onCreateSolveTransform`; placement 1 top, 2 bottom, 3 left, 4 right). Below, positions are in the bar's frame: x right, z toward the user, in meters.

| Container | Placement | Solved position | Seen from the user | Evidence (docs/evidence/globe-left/) |
| --- | --- | --- | --- | --- |
| SearchWindow | System default | 1.75 m in front of the user, with dynamic world scale 2.21: 2.26 × 0.48 m in the world | Its edges at 32.9° left and right | 02_placement.txt |
| GlobeVolume (D29) | Left (3) | x −2.33 m, at the bar's height, 0.16 m behind its plane, turned 50.8° toward the user | 3.01 m away, 50.8° left. The 0.70 m volume spans ±6.6°, so it starts about 11° past the bar's edge; the Globe level's 0.56 m sphere spans 10.6° | 01_launch.png, 02_placement.txt |
| GlobeVolume before D29 (DBG `globe_spot below`) | Bottom (2) | 1.56 m under the bar's center | 2.58 m away, 38.9° down; the sphere spans 12.4° | 02_placement.txt |
| Settings (D29) | Bottom (2) | 1.03 m under the bar's center, 0.50 m in front of its plane, tilted up toward the user | 1.66 m away, 41.2° down | 03_settings_below.png |
| Settings above (DBG `settings_spot above`) | Top (1) | 1.06 m over the bar's center | 1.62 m away, 37.7° up | 06_settings_above_dates.png |
| The fares window | Right (4) | x +1.58 m, 0.35 m in front of the bar's plane | 2.11 m away, 48.4° right | 02_placement.txt |
| The Trips window (D30, added 2026-10-28) | Right (4) | x +1.96 m, 1.04 m in front of the bar's plane, turned toward the user | 2.08 m away, 70° right; at the bar's scale its 1440 dp span about 63°, from 38° to 102° right | saved-trips/12_placement.txt |

- **Launch.** Nothing opens under the bar any more (01_launch.png).
- **Scale.** The bar has dynamic world scale (`scaleType=1`). The globe has `scaleType=0` and keeps its real 0.70 m: its width in zoom-3d's captures matches that size.
- **The date panel and the suggestions.** With Settings open below the bar, the date panel opens behind Settings, which hides its lower rows and Cancel/OK (04_settings_below_covers_dates.png). The To field's suggestion list shows 3 rows; the 4th slips behind Settings (05_settings_below_suggestions.png). With Settings above the bar nothing is covered, but its top runs out of the emulator's view (06_settings_above_dates.png).
- **Reopening.** "Show globe" opened it again on the left (`globe_open_requested reason=button` → `globe_ready`).
- **The trip** was left as the human set it: TIJ → EDI, Dec 16–25, 2 passengers, From active (03_events.txt).
- **Errors:** an empty crash buffer, and no GlobeHop exceptions, StrictMode or ANR lines (99_errors.txt).

#### Findings
- **The globe sits farther out than its size needs.** It starts about 0.7 m (11°) past the bar's edge, 3.0 m from the user, against 2.6 m under the bar before, so it looks about 15% smaller. The gap is consistent with the solver spacing the volume as if it had the bar's 2.2× scale.
  - `Placement.left(anchor, offset)` takes an offset from the system's default spot (the log shows `placementOffset:112`). Whether a smaller or negative offset brings the globe closer isn't tested.
- **The emulator ran slowly** in this run: the globe was ready in 5–8 s, not about 2 s. The date panel took more than 6 s to appear once, so the captures wait 12 s.

#### Known issues
- **Settings covers the bar's popups** while both are open. The date panel and the suggestion list hang below the bar, and Settings opens there, 0.5 m in front. Closing or moving Settings uncovers them.
  - Above the bar it covers nothing, but its center sits 38° up, and its top rows (the provider list) are the farthest above eye level. Below, they're the rows closest to it.
  - The human kept Settings below the bar (2026-10-28).
- **The globe's spot can't be seen on the emulator.** The headset checks it.
- **Zoom growth.** The volume grows about its center, now toward the bar's left end.
  - By the solver's numbers, Close-up's 1.0 m sphere stays about 0.2 m clear of the bar's edge. From the user's seat, the bar may cover a thin sliver of it.
  - This replaces zoom-3d's "grows up behind SearchWindow".
  - Zoom-3d's "Close-up meets the emulator's floor" came from opening under the bar. The globe now opens 1.56 m higher, at the bar's height (not checked at Close-up).
  - The fares window and a grown globe no longer share a side.

#### Human steps
- [ ] **On the headset:**
  - the globe opens left of the bar, at its height, facing you;
  - its toolbar shows under it;
  - "Show globe" reopens it there.
- [ ] **The globe's distance:** keep the system's default gap, or ask for the globe closer to the bar.
- [x] **Settings below the bar:** the human kept it there (2026-10-28).
- [ ] **Zoom to Close-up:** the globe grows without meeting the bar.

#### Next
The human merged the branch (PR #5, 2026-10-28).

## Saved trips, Part 1 (branch `saved-trips`, 2026-10-28)

#### Why
The human asked to save trips and see more about the destination: boards 3 and 4 of the mockups canvas's "Trip planner" page (2026-10-28). Their prompt, saved unchanged as `docs/prompts/saved_trips_v2.md`, is the spec. It splits the work in two:
- **Part 1** builds board 3 without its About card and tabs.
- **Part 2** (About, Things to do, board 4; D31) waits for the human's word and their OK on its sources.

#### D30. Saved trips (the human's prompt, 2026-10-28)
- **A saved trip is a snapshot of one fare row:** its search, the row with its segments, local times, price and logo, its price checks and a note. Prices compare only within the saved currency.
- **Save** is a bookmark on each fare row; the row itself still opens the flight (D28).
  - Board 2's in-app return choice isn't built: listing return flights costs a search per outbound, and D28 chose no extra searches.
  - Book opens the same link the row opens.
- **Saving swaps the windows:** the fares window closes and the Trips window opens in its place, with the new trip selected. The two windows share that spot, and the search bar's Trips pill opens the Trips window directly.
- **Prices are checked only on request** (More → Refresh price), through FareRepository's cache and source.
- **Storage:** `filesDir/saved_trips.json`.
- **Not built:** the globe's saved trips (board 6), Compare (board 5), "Change flights" and Find dates (board 1). Saving never changes the search bar's trip.
- **Decided here:**
  - **No message after Save** (the human's decision, 2026-10-28, asked while planning). The New badge and "Saved just now" mark the save.
    - FR-32's "Trip saved at {money}" and its Undo are dropped, with their two strings.
    - These messages stay: "Trip deleted" with Undo, the price-check results, and "Already in your trips", which only DBG can reach, since a saved row's filled bookmark just opens its trip.
  - **UI-36:** 6.1.9's snackbar takes an action (`SnackbarHostState.show(…, action, …)` returns `SnackbarResult.ActionPerformed`), so Undo uses it, with `ic_gh_check`.

#### Done
- **`:core`.**
  - The new package `core/saved`:
    - `SavedTrip`, `PricePoint` and `PriceCheck` (FR-30);
    - `SavedTrips`: `sameFare`, `find`, `add` → Added, Duplicate or Full, `remove`/`restore`, `withNote` and `withCheck` (FR-31);
    - `PriceLine` (FR-34);
    - `ArrivalFacts.kt`: `ArrivalClock`, `CountryCurrency` and `TripNights` (FR-35);
    - `SavedTripsCodec` over `StoreJson` (DATA-20).
  - `core/config/SavedTripsConfig`.
  - Tests: SavedTripsCodecTest, SavedTripsTest, PriceLineTest, ArrivalClockTest, CountryCurrencyTest and TripNightsTest, 28 in all, on a fixture with the three seeds and a one-way trip.
- **Data and domain.**
  - `data/store/FileSavedTripsStore`, tested in FileStoresTest.
  - `domain/SavedTripsRepository`, shaped like RecentsRepository: an async first load, one write at a time on IO under NonCancellable, and the last delete kept for UNDO_MS.
  - `domain/TripsSession`: the selection, the New badge, delete and undo with FR-37's selection rule, and the window's messages.
  - `FareRepository.lookup`.
  - `SearchCoordinator`: `saveFare`, `openSaved`, `checkSaved` and `bookSaved`.
- **Containers.**
  - `ContainerIds.TRIPS`.
  - `ContainerController`'s Trips calls: `openTrips` closes the fares window and `openFares` closes Trips, and a close already on its way keeps its reason.
  - `DebugHooks.tripsSpot`.
  - The `trips` container in `MainApp`.
- **UI.**
  - `ui/windows/trips/TripsWindow` and `TripsViewModel`.
  - The fare rows' Save or Saved button, and the "full" message.
  - The search bar's Trips pill, a `ButtonChip` with the count badge.
  - `ic_gh_bookmark`, `ic_gh_bookmark_filled`, `ic_gh_more` and `ic_gh_check`.
  - The TRIPS_* sizes, `GlobeHopColors.selectedTripFill` and the §3.7 strings.
  - FaresWindow's `FareLogo` and `flightNumbers` are now `internal`, so the Flights card reuses them.
- **Debug.**
  - DBG commands: `save_fare`, `trips`, `trip_select`, `trip_note`, `trip_refresh`, `trip_delete`, `trip_undo`, `trip_book`, `trips_close`, `trips_spot`, `trips_seed`, `trips_clear` and `fake_fare_shift`.
  - `debug/TripSeeds`, and FakeFareSource's `shift`.
  - `state` adds `saved_trips trips_window trip_selected trip_new`.
- **Mockups.**
  - Four canvas pages and seven images go in `docs/ui/mockups/`.
  - `docs/ui/12_trips_saved.png` and `13_trips_things.png` are rendered at 1560×980.
  - docs/ui/README.md gets the rows and Part 1's differences.
- **Build and checks.**
  - BUILD SUCCESSFUL, debug and release; the debug APK is 63.3 MiB.
  - All 321 tests in 56 classes pass.
  - `:app:lintDebug` has 0 errors and the 48 warnings as before. The 4 that appeared were fixed:
    - `LocalContextResourcesRead` (×2): resources now come from `LocalResources.current`;
    - `PluralsCandidate` (×2): `trips_count` and `trips_full` are plurals.
  - The design-style verifier passes, 0/0.

#### Emulator verification
- **Setup:** `emulator-5554`, fake fares, so no SerpApi searches were spent.
- **Before the run:** DBG `today 2026-10-28`, `link_opener fake`, `fares_spot default` and `trips_clear`, then TIJ → SJD, Dec 9–16, round trip, 1 passenger.
- **Placement:** the Trips window's own spot is out of the emulator camera's view, so the captures use DBG `trips_spot below`, which shows most of it.
- **The log:** one stream of the whole run, with times, in `00_run.txt`.

| # | Check | Result | Evidence (docs/evidence/saved-trips/) |
| --- | --- | --- | --- |
| 1 | Fares | `fares_ready ms=37 count=4 lowest=142`. Each row has the outline bookmark | 01_fares_save.png |
| 2 | Save | `saved_trip_added … price=142 currency=USD flights="Y4 940"` → `saved_trip_selected index=1 source=save` → `trips_window state=open reason=save` 914 ms later (emulator, informative) → `fares_window state=closed reason=save`. The card is tagged New and reads "Saved just now", and no message shows. The bar's Trips pill reads 1 | 02_saved.png, 02_run.txt |
| 3 | Duplicate | Search again → `trips_window state=closed reason=search`; `save_fare 1` → `saved_trip_duplicate` → `source=saved` → `trips_window state=open reason=saved` (362 ms) → `fares_window state=closed reason=saved` | 00_run.txt |
| 4 | Seeds | `state … saved_trips=4`. Newest first: the new SJD trip, CUN "Same since Oct 22", SJD in January "↓ $16 USD since Oct 20" and PVR "↑ $22 USD since Oct 18". January's SJD shows "1 hour ahead of Tijuana" and "Mexican Peso (MXN)" | 04_sidebar.png, 10_note.png |
| 5 | A note | `saved_trip_note id=seed-sjd chars=19` | 00_run.txt |
| 6 | Refresh | `fake_fare_shift -16`, `trip_refresh force` → `saved_trip_checked … listed=true price=126 cheapest=126 cached=false`. The card reads $126 USD, "↓ $16 USD since Oct 28" | 06_refresh.png, 10_note.png |
| 7 | Delete and undo | `saved_trip_deleted id=seed-cun index=2` → `saved_trip_selected … index=2 source=delete` → `saved_trip_restored … index=2` → `source=restore`, and `saved_trips=4` | 00_run.txt |
| 8 | Book | `link_captured url=https://www.google.com/travel/flights/search?tfs=…` → `saved_trip_booked id=seed-cun link=flight ok=true handler=fake` | 00_run.txt |
| 9 | The windows swap | Search → `fares_window state=open reason=search`, `trips_window state=closed reason=search`. Then `trips` → `trips_window state=open reason=button`, `fares_window state=closed reason=trips` | 00_run.txt |
| 10 | Restart | `kill_now`, relaunch: `saved_trips_loaded count=4 ms=117`, and the newest trip is selected (`source=default`). January's SJD keeps "Whale tour Thursday" (Edited Oct 28), and the new trip keeps its points [142, 126] | 10_restored.png, 10_note.png, 10_run.txt |
| 11 | A corrupt file | `x` in saved_trips.json → `store_corrupt file=saved_trips.json renamed=saved_trips.json.corrupt-1793227818894 reason=json` → `saved_trips_loaded count=0`. Both empty states show | 11_corrupt.png, 11_run.txt |
| 12 | Placement | Right of the bar (`trips_spot right`): 2.08 m away and 70° right, turned toward the user. At the bar's scale the window is about 2.5 m wide, spanning roughly 38° to 102° right (D29's table) | 12_placement.txt, 12_trips_right.png |
| 13 | Memory | With the Trips window open (4 trips, 4 logos): TOTAL PSS 207,977 KB, the SDK's image pool 8,288 KB and one 32 MiB `single_image_shm` region (the globe). The fares window with 3 logos measured 197,972 KB and the same pool | 13_meminfo.txt |
| — | Errors | An empty crash buffer, and no GlobeHop exception, StrictMode, NetworkOnMainThread or ANR lines | 99_errors.txt |
| — | The human's trip | Restored afterwards (TIJ → EDI, Dec 16–25, 2 passengers), with `today off` and `link_opener real` | 00_run.txt |

#### Deviations and findings
- **The kit wasn't supplied.** The prompt's `GlobeHop_SavedTrips_Kit_v2.zip` wasn't in the repo or Downloads, so the four pages and their images came from the canvas the human linked (version 1793226009-1226). Part 2's PH_ photos can come from board 4's six place images.
- **`FareRepository.lookup` returns `FareLookup(response, cached)`** rather than `FareResponse?`, because `saved_trip_checked` logs whether the cache answered.
- **A refresh also feeds the search cache.** After the forced check, a Search within the hour showed the shifted fares (`fares_ready … lowest=126 cached=true`). That follows from the shared cache the prompt chose.
- **Seeds use country `us`,** as `FareQuery.of` writes it, not `US`.
- **Event order:** `trips_window state=open` lands before `fares_window state=closed`, because the fares window's content leaves composition a moment after the Trips window shows.
- **"Mexican Peso".** Android's currency names capitalize it.
- **Notes:** typed text not saved yet is kept with its own trip and saved before the selection changes. A delete that moved the selection could otherwise have saved the text under the next trip.
- **The first run's log was cut.** The script cleared logcat at step 12, so the rerun streamed the whole log. Both runs passed every step.
- **Snack captures:** "Price checked" and "Trip deleted" show at the Trips window's bottom edge, below the camera's view, so the EVTs are the evidence.

#### Known issues
- **The Trips window is big, and its spot is far to the side.** 1440×860 dp at the bar's dynamic scale is about 2.5 × 1.5 m. Right of the bar it centers 70° off the user's view of the bar. The headset decides whether to shrink it or move it, for example above or below the bar (§3.12).
- **Only one of the fares and Trips windows shows at a time;** they share the spot right of the bar (D30).
- **Prices compare only within the saved currency.** A trip saved in USD keeps checking in USD.

#### Human steps (PICO Space Pro, debug build from `saved-trips`)
- [ ] **Save swaps the windows:** each fare row shows a Save button, and Save swaps the fares window for the Trips window in the same spot.
- [ ] **The window's size and spot:** the 1440 × 860 dp Trips window sits comfortably right of the bar. If it doesn't, say whether to shrink it or move it, for example above the bar.
- [ ] **Controls:** sidebar cards, Book, More, the armed Delete and Undo respond to gaze and pinch, with hover states.
- [ ] **Notes:** pinching Notes opens the keyboard, and the note is still there after relaunching.
- [ ] **Book:** opens Google Flights' return list for the saved outbound (round trip).
- [ ] **Live fares** (`fares real`, one search): Save, then Refresh price within the hour, reports `cached=true` and costs nothing.

#### Next
Committed on `saved-trips` (2026-10-28), not pushed. Part 2 followed (below).

## Saved trips, Part 2 (branch `saved-trips`, 2026-10-28)

#### Why
The human said "Continue with Part 2 of docs/prompts/saved_trips_v2.md" (2026-10-28): board 4, with About, "From the airport" and Things to do (D31). They approved both of D31's sources when asked at the start ("Approve both", 2026-10-28): SerpApi's Google Maps engine and Wikivoyage.

#### D31. Destination details (approved by the human, 2026-10-28)
- **The city photo** is the fares search's `airports[0].arrival[0]`, saved with the trip at Save. It costs no extra search.
- **About and "From the airport"** come from Wikivoyage's page summary: free, no key, CC BY-SA 4.0, credited on the card.
- **Things to do** comes from SerpApi's Google Maps engine around the To airport: 1 search per destination per 30 days, cached on the device. Photos come only from the hosts the live answers used.
- **No Weather row.** None of these sources gives climate normals.
- **The rule change:** network code lives only in `data/fares` and `data/destination`. CLAUDE.md lists the hosts, and Settings → About's privacy text and credits name the new requests (PRIV-10).

#### Live answers (§4.2, 2026-10-28)
- **Places** (`engine=google_maps`, `type=search`, `q=Things to do`, `ll=@23.1519,-109.7207,11z`, `hl=en`; 16:47 PDT, 1 search):
  - 20 `local_results`.
  - Photos: `serpapi_thumbnail` is on `serpapi.com` and `thumbnail` on `lh3.googleusercontent.com`. Both load without the key, and both serve 1000×1000 JPEGs of 125 KB to 2.3 MB.
  - `type_ids` came on 1 result in 20; `types` (display names such as "Boat tour agency") came on all 20.
  - Results within 60 km kept the API's order; two of the 20 were farther (Houston's arboretum, at 29.77, −95.45, and a turtle camp about 65 km out).
- **Wikivoyage:** the REST summary `https://en.wikivoyage.org/api/rest_v1/page/summary/San_Jos%C3%A9_del_Cabo` answered 200, type `standard`, with an extract and coordinates (23.0614, −109.7081). So the Action API isn't used.
- **Flights** (TIJ → SJD, Dec 9–16, round trip, 1 adult, USD, `hl=en`, `gl=us`; 17:17 PDT, 1 search):
  - `airports` is there: the arrival is San José del Cabo, Mexico, MX, with `image` and `thumbnail` on `encrypted-tbn0.gstatic.com`.
  - This route came without `price_insights`.
  - Trimmed to `core/src/test/resources/serpapi/google_flights_tij_sjd_airports.json`.
- **The FR-43 rules,** set to these ids:
  - Food matches `restaurant`, `cafe`, `coffee`, `bakery`, `brewery`, `brewpub`, `winery`, `food` and `market`, plus `bar` as a whole word.
  - Tour matches only `tour_agency` and `tour_operator` (as substrings, so `boat_tour_agency` counts). The prompt's bare "tour" would have made `tourist_attraction` a tour.

#### Done
- **`:core`.**
  - `FareResult.destination` (`FareDestination`), read by `SerpApiFlights.parse` (FR-40). `SavedTrip.destination` and its optional codec field; Part 1's files still decode.
  - The new package `core/destination`:
    - `SerpApiPlaces` (url, `redacted`, parse, `nearby`), `WikivoyageSummary` (language, url, parse) and `PhotoUrls`;
    - `Place`, `PlaceCategory` and `PlaceFilter` (which gained a `code`);
    - `Destination`, `DestinationFreshness` and `FromAirport`;
    - `DestinationCodec`.
  - `core/config/DestinationConfig`.
  - Tests: SerpApiPlacesTest, WikivoyageSummaryTest, PlaceCategoryTest, PlaceFilterTest, FromAirportTest, DestinationCodecTest and DestinationFreshnessTest, plus new cases in SerpApiFlightsTest and SavedTripsCodecTest. They run on the live fixtures and the fake's six places.
- **Data and domain.**
  - `data/destination`:
    - `WikivoyageSource` and `SerpApiPlacesSource` over a shared `DestinationHttp`, composed by `NetworkDestinationSource` behind `DestinationSource`;
    - `PhotoCache` behind `PhotoLoader`.
  - `data/store/FileDestinationStore`, tested in FileStoresTest.
  - `domain/DestinationRepository` (FR-44).
  - `TripsSession.tab`.
  - Save passes the search's destination to `SavedTripsRepository.save`.
  - AppContainer wires `destinations` and `photos`.
- **UI.**
  - The tab row (UI-37).
  - The About card above When you land (UI-38) and "From the airport" (UI-39).
  - Things to do's grid, filters, credit line and states (UI-40).
  - Settings → About's two credits and the new privacy text (PRIV-10).
  - The UiConfig sizes and the strings.
- **Debug.**
  - `debug/FakeDestinationSource` and `debug/AssetPhotoLoader`, with board 4's six images as `app/src/debug/assets/fake_destination/PH_place_*.jpg`.
  - DBG commands: `destination fake|real|off|refresh`, `trip_tab` and `places_filter`.
  - `state` adds `trip_tab destination`.
- **Docs.**
  - CLAUDE.md: the network rule, the D-03 note, a stack row and the "Destination details (D31)" notes.
  - docs/ui/README.md: board 4's differences.
- **Build and checks.**
  - BUILD SUCCESSFUL, debug and release; the debug APK is 62.9 MiB.
  - All 349 tests in 63 classes pass.
  - `:app:lintDebug` has 0 errors and the same 48 warnings; none is new.
  - The design-style verifier passes, 0/0.

#### SerpApi searches
2 in Part 2: the places capture (16:47 PDT) and the flights capture (17:17 PDT).
- The app's own flights search (17:22) and places search (17:22) came within the hour of those, so SerpApi served them from its cache.
- **SerpApi's account endpoint** (free; checked at 17:31) agrees: 10 searches used this month, 240 left. It shows 1 search in the current hour (the flights capture) and 1 in the hour before (the places capture), so the app's two searches weren't counted.
- The human may want to check the dashboard.

#### Emulator verification
- **Setup:** `emulator-5554`. The live steps came first, to stay inside the hour of the places capture; then the fake steps.
- **Before the run:** the human's trip.json and both preference files were kept, and put back afterwards.
- **Captures:** after this session's emulator restart, the search bar sits mid-view. Each state is captured with the Trips window below the bar (its header, tabs and top) and, as `*_above.png`, above it (its lower part).
- **The logs:** `00_run_live.txt` and `00_run_fake.txt`, with times.

| # | Check | Result | Evidence (docs/evidence/trip-destination/) |
| --- | --- | --- | --- |
| 1 | Overview, fake | `destination fake`, then `trips` → `destination_loaded iata=SJD lang=en about=true places=0 source=fake ms=213`. It loads when the window opens: the newest trip is also SJD, so selecting the January SJD seed reuses it. About reads "Los Cabos", Mexico, the sample summary and "Sample text (debug build)". When you land reads "1 hour ahead of Tijuana", "Los Cabos 10 km" and "Mexican Peso (MXN)" | 01_overview_fake.png, 01_overview_fake_above.png, 01_run.txt |
| 2 | Things to do, fake | `trip_tab things` → `saved_trip_tab tab=things` → `destination_requested parts=places` → `destination_loaded … places=6 source=fake ms=4`, and six `photo_loaded host=asset`. Six cards with photos, kinds, km and ratings | 02_things_fake.png, 02_things_fake_above.png, 02_run.txt |
| 3 | A filter | `places_filter value=beaches count=2`: Playa del Amor and Playa Chileno, with Beaches selected | 03_beaches.png, 03_04_run.txt |
| 4 | Miles | `units mi`: the cards read 22, 22, 15, 22, 6 and 6 mi, and "From the airport" reads "Los Cabos 6 mi". Then `units km` | 04_things_mi.png, 04_things_mi_above.png, 04_overview_mi_above.png |
| 5 | Memory | The six fake photos: TOTAL PSS 214,325 → 210,463 KB, and the SDK's image pool grows 1,536 KB (10,784 → 12,320 KB), far under §4.8's 16 MiB. So photos stay ARGB. On the live grid, the 250 px photos left the pool unchanged at 2,080 KB | 05_meminfo.txt |
| 6 | Live flights and Save | `fares real`, `destination real`, TIJ → SJD, Dec 9–16, 1 passenger: `fares_ready ms=283 count=8 lowest=171 level=- cached=false`. SerpApi's cache answered: the capture took 4.2 s. `save_fare 1` → `saved_trip_added … price=171 flights="Y4 3100"` → `trips_window state=open reason=save` → `destination_requested parts=about` → `photo_loaded host=encrypted-tbn0.gstatic.com source=network bytes=77595` → `destination_loaded … about=true places=0 source=network ms=551`. The banner shows SerpApi's city photo; the name is San José del Cabo; "From the airport" reads "San José del Cabo 6 mi" (the emulator's en-US default) | 06_live_overview.png, 06_live_overview_above.png, 06_run.txt |
| 7 | Live places | `trip_tab things` → `destination_requested parts=places` → `destination_loaded … places=12 source=network ms=269` → `photo_loaded host=serpapi.com source=network …`. Two photos failed `too_big` at the prompt's 256 KB; with 512 KB the recheck loaded both (266 and 334 KB). The grid loads the photos of the cards in view (9 of 12) | 07_live_things.png, 07_live_things_above.png, 07_run.txt, 07_photos.txt |
| 8 | The disk cache | `kill_now`, relaunch, `trips` → `destination_loaded … about=true places=12 source=disk ms=224`, and the photos load `source=disk` in 4–12 ms. There was no `destination_requested` after the restart. `SJD_en.json` is 7,409 bytes | 08_disk.png, 08_run.txt |
| 9 | The key | 0 occurrences in the streamed logs, the full device log, the app's files and the evidence; no unredacted `api_key=` and no places URL in any log | 99_errors.txt |
| — | Errors | An empty crash buffer; no GlobeHop exception, StrictMode, NetworkOnMainThread or ANR lines | 99_errors.txt |
| — | The human's files | trip.json (TIJ → EDI, Dec 16–25, 2 passengers), both preference files (units unset again; `link_opener real`, no fixed date) and no saved_trips.json, as before. They were checked equal to the copies | — |

#### Deviations and findings
- **The live photos are 1000×1000 JPEGs, not thumbnails.** Both photo fields serve the same size, 125 KB to 2.3 MB.
  - The prompt's 256 KB cap (`PHOTO_MAX_BYTES`) fit 8 of SJD's 12 places, so it's 512 KB now, which fits 11. The 2.3 MB one shows the blank fill.
  - A photo that's too big, answers an HTTP error or isn't an image isn't asked for again while the app runs.
  - Each new destination downloads about 3 MB of photos once, into `cacheDir/place_photos`.
- **A 1000 px photo decodes at `inSampleSize` 4, to 250 px.** 2 would leave 500 px, over `PHOTO_MAX_PX` (480). The headset judges whether that's sharp enough; `PHOTO_MAX_PX = 500` would give 500 px.
- **Live SJD has no beaches or restaurants.** Google's "Things to do" near SJD are sights and tours: 6 tours and 6 sights by FR-43's rules. So Beaches and Food show "Nothing in this list for that filter." A search per filter would cost more searches (§4.9 asks the human).
- **One interface for both sources.** `WikivoyageSource` and `SerpApiPlacesSource` (FR-41, FR-43) sit behind one `DestinationSource`, so DBG `destination` swaps both. It takes the IATA code, so the fake answers for SJD only.
- **`destination_loaded` logs when a load read the file or got an answer,** not on every tab switch, so `source=disk` lands when the window opens.
- **`saved_trip_tab` logs on every choice,** even of the current tab, like `settings_changed`.
- **The fake source is never mixed with stored destinations,** and its answers aren't stored.
- **Strings not in the prompt:** `from_airport_value` ("{title} {distance}"), `place_rating_only` (a rating without a review count) and `places_none` ("No places found near {IATA}.").
- **Filter segments are 96 dp each,** so the control fits "Beaches"; board 4's is narrower.
- **Each card line is one line,** ellipsized, so a row's cards line up.
- **The emulator's DNS went stale.** The first live attempt failed with `fares_failed reason=offline detail=UnknownHostException` before any request left the emulator, so no search was spent: the emulator's network dated from 2026-10-27, before the Mac's DNS changed. Restarting the emulator fixed it.

#### Known issues
- **Beaches and Food can be empty** for a live destination (above).
- **Photos load as the grid scrolls:** a `LazyVerticalGrid` composes only the cards in view.
- **Part 1's window size and spot** still wait for the headset (1440 × 860 dp right of the bar).
- **The destinations and photos cached during the run stay on the emulator** (`files/destinations`, `cache/place_photos`), as any user's would.

#### Human steps (PICO Space Pro, debug build from `saved-trips`)
- [ ] **About** (Overview): the banner, summary and credit read well, and "From the airport" makes sense for the destination.
- [ ] **Things to do:** the photos look sharp (250 px from SerpApi's 1000 px photos), the grid scrolls without stutter, and the filters respond with hover states.
- [ ] **The places feel useful for SJD.** Live SJD has no beaches or restaurants, so two filters are empty. If the list isn't useful, say whether to change `q`, the zoom or `PLACES_MAX_KM`.
- [ ] **D31's sources for release:** Settings → About's privacy text and credits are right.

#### Next
Committed on `saved-trips` (2026-10-28), not pushed. Both parts of the saved-trips prompt are done.

## The airliner model (branch `saved-trips`, 2026-10-29)

The human asked to "Replace the current airplane model with the attached GLB": `~/Downloads/narrowbody_airliner.glb`.

#### D32. The route's plane is the human's airliner (2026-10-29)
- **The asset.** `app/src/main/assets/models/narrowbody_airliner.glb` (7,861,968 bytes, three.js GLTFExporter r186) replaces `PH_plane.glb`, which is removed. It isn't a placeholder, so it has no PH_ prefix. `.glb` was already in `noCompress`.
- **The model.**
  - It has no textures, animations or skins.
  - It has 49 nodes: the airframe, two engines with fan blades, and the lights.
  - It has 18 PBR materials, with clearcoat on the paint and glass, and emissive nav lights.
  - Its nose points to +z and its fin to +y, as the placeholder's did.
  - Its bounds are x ±17.57, y −3.13…8.45 and z −19.12…19.00; the fuselage runs z −19…19.
- **Code.**
  - `PlaneLoader.URI` now names the airliner.
  - `RouteConfig.PLANE_MODEL_LEN` is 38.0, the fuselage length in model units, and RouteAssembler divides its scale by it, so the fuselage stays PLANE_LEN_M (35 mm) long.
  - `PLANE_MODEL_MIN/MAX` are now the airliner's bounds at length 1, rounded outward: (−0.463, −0.083, −0.504) to (0.463, 0.223, 0.5). The fin rises 0.223 instead of 0.16, and BoundsTest still passes at every level.
- **Departures, for the headset to judge.**
  - **D-14's unlit plane:** the airliner is PBR. On the emulator it renders lit, light gray, with no IBL setup.
  - **Triangle budgets:** it has 295,972 triangles in 46 primitives, against PERF-07's ≤ 40,000 visible triangles and ≤ 16 draw calls, and §6.2's ≤ 600 for the plane.
  - **APK size:** the debug APK grew from 66 to 74 MB.
  - **If the headset drops frames,** the way out is a lighter export of the same model, not a code change. That export would merge the meshes by material, decimate, and drop the parts invisible at 35 mm: the engine interiors, inlet liners, seams, antennas and pitot probes.

### Evidence (emulator, `docs/evidence/airliner/`)
- **Screenshots** (the globe with DBG `globe_spot default`, the human's TIJ → EDI trip):
  - `01_route.png`: the route;
  - `02_parked.png` and `02_parked_zoom.png`: reduce motion parks the plane under the route label;
  - `03_flying.png` and `03_flying_zoom.png`: four frames in flight, where the airliner shows as a light silhouette along the arc.
- **`events.txt`:** `plane_loaded ms=760 thread=io` and `ms=773` after a reopen (the placeholder took 962 ms in Phase 5), then `plane_started` and `plane_parked`.
- **`fps.txt`:** the emulator's compositor held FPS=60–68/60 with FrmLate=0 while the plane flew.
- **`meminfo.txt`:** TOTAL PSS 250,301 KB with SearchWindow, the globe and the route open.
- **Checks:**
  - `:app:assembleDebug :app:assembleRelease testDebugUnitTest :core:test :app:lintDebug` passed: 349 tests, 0 lint errors and the same 48 warnings.
  - No Compose code changed, so the design-style verifier wasn't needed.

### Human checklist
- [ ] On the headset, the airliner reads as a plane at 35 mm. It flies nose first along the arc with its fin up.
- [ ] Its paint and lights look right under the headset's lighting: it's PBR, not unlit.
- [ ] Frame rate while the plane flies, with `pico-cli perf`: no dropped frames (PERF-05). If frames drop, ask for a lighter export.
- [ ] If the plane should be bigger or smaller, change PLANE_LEN_M (35 mm).

## Brand colors (branch `dark-panels`, 2026-10-29)

The human asked to "update the color scheme. Use the color scheme from the mockups", linking the "GlobeHop Mockups" canvas.

#### D33. The mockups' brand colors (2026-10-29)
- **The source.** The canvas (version 1793304199-022a) gained a "Brand colors — from the Uay Balam logo" board, and every board moved to its colors. Diffing each board against `docs/ui/mockups/` showed that only color values changed: no layout, copy or globe image.
- **The colors:**
  - Jaguar Cobalt `#094BAB` for actions;
  - Eye Indigo `#1D3E8E` at 55–85% for selected cards, rows, filters and the date range;
  - Cobalt Light `#5A98F2` for accents on the glass;
  - Bone `#FFFFFF` with Jaguar Cobalt text for selected segments, chosen dates, badges and the toast.

  As the board says, "Text and window glass stay PicoTheme-native", which is D3's rule.
- **The human's decisions** (asked at planning):
  - **"Exact mockup values" on any glass.** The boards are drawn on dark glass; the emulator's system glass is light.
  - **"All snacks"** become the white brand toast.
- **The app.** `ui/theme/GlobeHopColors` holds the palette, plus `ink` `#000000` for the toast's text, and roles over it:

  | Role | Value | Used by |
  | --- | --- | --- |
  | `action` | Jaguar Cobalt | <ul><li>Search flights when ready</li><li>The date panel's OK and chosen days</li><li>Copy link</li><li>Switches that are on</li></ul> |
  | `activeField` | Cobalt Light | <ul><li>The active field's globe icon</li><li>A saved fare's bookmark</li><li>The armed Delete icon</li><li>The chosen provider's checkbox</li></ul> |
  | `selectedFill` | Eye Indigo at 55% | The selected trip card and the armed Clear row, whose icon is no longer the accent |
  | `dateRange` | Eye Indigo at 85% | The days between the chosen dates |
  | `filterSelected` | Eye Indigo at 80%, under PicoTheme's `labelPrimaryLight` | The chosen Things to do filter |
  | `segmentSelected` / `onSegmentSelected` | Bone / Jaguar Cobalt | The Pick control, the Settings segments and the Trips tabs |
  | `badge` / `onBadge` | Bone / Jaguar Cobalt | The Trips count and New |
  | `toast` / `onToast` / `toastAccent` | Bone / ink / Jaguar Cobalt | Every snack, through `ui/theme/BrandSnack.showBrand` |

  `showBrand` uses the composable `show` overload with `enableBackgroundMaterial = false` and `backgroundColor`. Its action is a transparent `Button` that calls `performAction()`. The callers are Trip deleted with Undo, the price checks, "Already in your trips", the full-list refusal, "No airports here" and "Link copied".
- **Unchanged:** the native ColorScheme (verifier R1b), the window glass, and the globe's 3D colors (UI-11), since the boards' globe images didn't change.

### Known differences and the light glass
- **The chosen dates** stay Jaguar Cobalt circles. Board 04 draws them white with cobalt numbers, but `DatePickerColors` has no color for those numbers. Its seven colors are listed in CLAUDE.md.
- **No outlines or glow rings.** The verifier forbids app-authored borders (R10). This covers the Cobalt Light outlines of the selected cards and armed row, and the glow on Search flights and OK.
- **The provider rows** keep PICO's round `Checkbox`, now Cobalt Light with a white check when chosen, instead of 10's ring and dot.
- **On the emulator's light glass** (measured on the captures):
  - **The date panel is the weak spot.** PICO draws the numbers near-black on the chosen days (Jaguar Cobalt) and the range (Eye Indigo at 85%), about 2:1. This wasn't among the contrast caveats given to the human at planning.
  - **The selected trip card** measured `#657096` behind near-black text, about 4.3:1.
  - **Cobalt Light icons** are about 2.3:1.
- **Mockups.**
  - The 15 boards in `docs/ui/mockups/` were refreshed from the canvas, `BrandColors.dc.html` and its logo were added, and `canvas.json` follows the canvas's layout for the 16 boards kept.
  - All 13 PNGs were rendered again, and `14_brand_colors.png` is new.
  - TripsSpace, TripCompare and TripsGlobe aren't built and stay out.

### Evidence (emulator, `docs/evidence/brand-colors/`)
- **Setup:** the human's `files/` and `shared_prefs/` were backed up, then checked byte for byte after the restore. The run used fake fares and the fake destination, so it spent no SerpApi searches.
- **Captures:**
  - `01_search_ready.png`: Search flights in Jaguar Cobalt, the Trips count in Bone and Cobalt, and the active field's globe icon in Cobalt Light.
  - `02_dates.png`: the date panel with Dec 16–25.
  - `03_settings.png`: the Label size and Units segments, and the armed "Tap again to clear" row. `04_settings_top.png`: the chosen provider's checkbox, and Auto-rotate turned on.
  - `05_fares.png` then `09_fares_saved.png`: the fares window before and after a save, with the saved row's bookmark in Cobalt Light.
  - `06_trips_saved.png`: the selected card, New, and the Overview tab. `07_trips_things.png`: Things to do with Tours chosen.
  - `08_toast_undo.png`: the white "Trip deleted · Undo" toast. DBG `trips_spot above` puts the Trips window's bottom, where snacks show, in view.
- **Logs:**
  - `events.txt` holds the run's EVTs.
  - `99_errors.txt` has 65 lines. All are system noise: SpatialPack, SYS_DEFAULT_LOG and SurfaceComposerClient. There was no crash.
- **Checks:**
  - `:app:assembleDebug :app:assembleRelease testDebugUnitTest :core:test :app:lintDebug` passed: 349 tests, 0 lint errors and the same 48 warnings.
  - The verifier passed with the brand tokens (`verifier.txt`).
- **Not captured:**
  - The globe toolbar's Pick control: the toolbar sits under the volume, out of the emulator's view.
  - "No airports here": a tap on open ocean at the Globe level zooms in rather than showing it.

### Human checklist
- [ ] On the headset, the brand colors read as on `docs/ui/14_brand_colors.png`. The windows there may be dark glass rather than the emulator's light glass.
- [ ] **The date panel's numbers** on the chosen days and the range are readable. On the emulator they're about 2:1; if they're too faint, ask for the date panel's fills to be lightened.
- [ ] The white toast with Undo works: Delete a trip, then Undo.
- [ ] The Pick control in the globe toolbar shows the selected segment in Bone with Cobalt text.

## Dark panels (branch `dark-panels`, 2026-10-29)

After the brand colors, the human sent board 3 beside a capture of the light Trips window: "The current UIs color scheme is not following the mockups at all. I need you do actually darken the panels". Asked how to get light text on dark panels, they chose "App dark theme".

#### D34. The windows are dark, like the boards (2026-10-29)
- **Why a theme override.** PICO 6.1.9 has no dark palette:
  - `systemColorScheme` ignores its context and returns the vibrant scheme. Its `ColorTokens` have only `Default`, and there's no `values-night`.
  - Its vibrant labels stay dark on an app-painted dark background. A test Settings window on `#1A1C21` at 78% had near-black text.

  So GlobeHopTheme passes PicoTheme a dark scheme: the native scheme's `copy(…)` with the boards' light labels and translucent-white fills, pinned with `withVibrant(Vibrant.None)`. The status colors stay native. This overrides the native ColorScheme, which D3 and the design-style verifier's R1b forbid; the human accepted it, and the verifier reports that one error.
- **The windows.**
  - SearchWindow (manifest `materialbackground` `"0"`), Settings, fares and Trips (`enableMaterialBackground = false`) turn PICO's glass off.
  - They draw `Modifier.darkPanel()`: `panel`, `#1A1C21` at 78%, clipped to 32 dp.
  - The date panel's Augment does the same with `popupPanel`, `#22242A` at 92%.
- **PICO's own glass.** Menus and `AlertDialog` have no glass switch, so they stay light. Their content uses `OnSystemGlass` (the native colors). The `SpatialPopup` lists stay light too. That was thought to be forced, but SpatialPopup has `disableMaterialBackground` (found later the same day, "Typing and fare prices").
- **The globe toolbar** (the human's follow-up, "fix the color scheme of the globe UI"). The system `Toolbar` does have a switch: `ToolbarDefaults.contentConfiguration(enableMaterial = false, backgroundColor = popupPanel)` gives it the dark tint in its own pill. A first try painted a dark pill over the glass and left a light rim. The globe volume now uses the dark theme, and its candidate list stays on PICO's glass through `OnSystemGlass`.
- **Saved trips' prices** are `labelPrimary`, white, like the boards. In the card's trailing slot they had ListItem's dimmer trailing color.
- **Default text color.** PicoTheme leaves `LocalContentColor` black, which only components' slots replace. A plain `Text`, such as the "Trips" header, the trip title and the fares header, drew black on the dark panels. GlobeHopTheme now provides its `labelPrimary`.
- **D33's light-glass caveats** (Cobalt Light icons at about 2.3:1, the date panel's numbers at about 2:1) no longer apply to the windows. The accents now sit on the dark panels they were drawn for.

### Evidence (emulator, `docs/evidence/dark-panels/`)
- **Setup:** the human's `files/` and `shared_prefs/` were backed up and restored, then checked: TIJ → EDI and 1 saved trip. Fares and the destination were fake, so no SerpApi searches were spent.
- **Captures:**
  - `01_search.png`: the search bar, dark with light text and translucent fields, with Search flights in Jaguar Cobalt and the Trips count in Bone.
  - `02_settings.png`: Settings, with the chosen provider in Cobalt Light.
  - `04_recent_menu.png`: the Recent menu on PICO's light glass with dark text.
  - `10_globe_toolbar.png`: the dark globe toolbar. `11_trip_prices.png`: white prices on the saved trips.
  - `06_fares.png`: the fares window. `07_trips.png`: the Trips window, with the selected card in Eye Indigo, New, the Bone tab, the cards and When you land. `08_things.png`: Things to do with its filter row.
- **Logs:** `events.txt` holds the run's EVTs. `99_errors.txt` holds only system startup noise. There was no crash.
- **Not seen on the emulator.** Partway through, the emulator's camera moved to a new spot, where the date panel (`03_dates.png`) and snacks no longer showed. That held with the glass on and with the previous, light date panel too, so it isn't D34; the date panel had shown before the camera moved. `05_suggestions.png` shows "can" typed but no popup.
- **Checks:**
  - `:app:assembleDebug :app:assembleRelease testDebugUnitTest :core:test :app:lintDebug` passed: 349 tests, 0 lint errors and the same 48 warnings.
  - The verifier, with the brand and panel tokens, reports 1 error, R1b at `GlobeHopTheme.kt`: D34's accepted override (`verifier.txt`).

### Human checklist
- [ ] On the headset, the windows read like the boards: dark panels with light text. Say if 78% is too see-through; the panels have no blur.
- [ ] The date panel is dark with white numbers. The chosen days are Jaguar Cobalt and the range is Eye Indigo.
- [ ] The white toast shows after a Delete, with Undo.
- [ ] Menus, the suggestion list and the candidate list are on PICO's light glass with dark text. They're readable, but they don't match the boards' dark popups.
- [ ] The globe toolbar under the volume is dark, with the Pick segment in Bone and Cobalt.

## Typing and fare prices (branch `dark-panels`, 2026-10-29)

After `dark-panels` was pushed, the human sent the fares window's prices, small and gray, and asked to "fix the font on the flight results". They also reported a bug: "when trying to type an airline, I can type a single key and then it gets blocked".

- **The typing bug** (in the airport fields since Phase 2).
  - **Cause.** SpatialPopup is focusable by default: `javap` of 6.1.9's `SpatialPopupDefaults` gives `PopupProperties(focusable = true, dismissOnBackPress = true, dismissOnClickOutside = true, clippingEnabled = false)`. So once the first letter's suggestions showed, the popup's window took the key focus from the field, and the keyboard's later keys went to the popup.
  - **Why the emulator runs missed it.** DBG `type` sets the query without the keyboard.
  - **The fix.**
    - The suggestion list passes `PopupProperties(focusable = false, clippingEnabled = false)`. A tap outside it still closes it.
    - The popup's own dismissal (`onSuggestionsDismissed`) now only hides the list while the field keeps the focus, and the typed text stays. That covers the headset keyboard, which sits outside the popup. Otherwise the field would show its airport again, and the next key would land after "Tijuana (TIJ)".
    - A field that loses the focus with no list showing shows its airport again. A showing list stays, so a pinch on one of its rows still chooses it.
- **Reproduced and checked on the emulator** with real key events. The new debug-only DBG `field_focus from|to` focuses a field, with the globe closed: while the globe is open, its toolbar's window has the key focus (CLAUDE.md, Commands).
  - **Before:** after `input text t`, the focus moved to the popup's window (`dumpsys window`), and "i" and "j" logged nothing.
  - **After:** `t`, `ti` and `tij` each logged `suggestions`, and the focus stayed on SearchWindow. Enter then chose TIJ (`airport_selected source=search`).
- **The fare prices.** Each row's price is `titleSmall` in `labelPrimary`, white and SemiBold, like the PickFlights board (Inter 600 20/26) and the saved trips' cards. In the ListItem's trailing slot it had the slot's smaller, dimmer text.
- **Found in passing.** SpatialPopup has `disableMaterialBackground` (knowledge base `spatial-ui_spatial-window-related_spatialpopup.md`), so the suggestion and candidate lists could be dark like the boards. They're unchanged. CLAUDE.md said SpatialPopup had no glass switch; it's corrected.

### Evidence (emulator, `docs/evidence/dark-panels/`)
- `12_typing.png`: "tij" typed in From with real key events, and the list (TIJ, RTI) open under it.
- `13_fare_prices.png`: the fares window (fake fares, DBG `fares_spot below`) with white SemiBold prices.
- **Setup:** the human's `files/` and `shared_prefs/` were backed up first, restored after, and compared byte for byte. No SerpApi searches were spent.
- **Checks:** `:app:assembleDebug :app:assembleRelease testDebugUnitTest :core:test :app:lintDebug` passed: 349 tests, 0 lint errors and the same 48 warnings. The verifier still reports only D34's R1b at `GlobeHopTheme.kt`.

### Human checklist
- [ ] On the headset, type a whole airport name in From and in To. Every letter lands, and the list updates as you type.
- [ ] Pinching a key on the keyboard doesn't close the list for good: the next letter brings it back, with your text kept.
- [ ] Pinching a row in the list chooses that airport.
- [ ] The fares window's prices read white and bold, like the saved trips' prices.

## About's summary scrolls (branch `about-scroll`, 2026-11-03)

The human asked to "allow scrolling on the wikivoyage text", then to use the spare space under When you land, then for a fade that shows there's more.
- **Scroll.** About's summary sits in a box about six lines tall (`UiConfig.ABOUT_SUMMARY_MAX_HEIGHT`, 168 dp) with a vertical scroll and a `ScrollIndicator`. It was cut at 4 lines with an ellipsis; `DestinationConfig.ABOUT_MAX_LINES` is gone. The right column still scrolls, and a drag on the summary scrolls the summary first.
- **Fade.** `ui/theme/fadingEdges` fades the top edge while the text can scroll back and the bottom while it can scroll on, over `ABOUT_SUMMARY_FADE` (28 dp). It's an alpha mask (`BlendMode.DstIn` over an offscreen layer), so it fades the text itself, not a painted band. A summary that fits has no fade.
- **Evidence** (`docs/evidence/dark-panels/`): `15_about_scroll.png` (six lines beside the Flights card and Notes) and `16_about_fade.png` (the last line fading). The emulator can't drag, so the scroll and the top fade are headset checks.
- **Checks:** builds, unit tests, 0 lint errors (the same 48 warnings), and the verifier's only error is D34's R1b.

### Human checklist
- [ ] On the headset, a drag on a long summary scrolls it, and the top edge fades once it's scrolled.

## Dynamic place categories (branch `place-categories`, 2026-11-04)

The human: "Beaches and Tours almost never show any results. So the categories need to be dynamic and we should only support a set list of categories. If the list of things to do doesn't have a category we don't show it." Asked about the set and the look, they chose:
- **the broad set** (Food, Museums, Landmarks, Parks, Beaches, Tours, Shopping, Nightlife, Entertainment, Hotels, Transit);
- **"Keep the segment control"**: text segments, All first, at the end of the tab row.

#### D35. Things to do offers only the categories its places are in (2026-11-04)
- **The catalog** is `core/destination/PlaceCategory`, in that order, each with a `CategoryRule` in `DestinationConfig`.
  - Ids match as substrings, tokens as a whole `_`-separated word, and excludes veto an id.
  - Where a substring caught the wrong ids, the word became a token: "convent" is in "convention_center", "market" in "marketing_agency" and "mall" in "small_engine_repair".
- **A place is in each category it matches,** with two refinements found on the cached live answers:
  - **Amenities.** Food, Shopping and Nightlife count only for a place in no other category. Edinburgh's Dynamic Earth lists a cafe and a gift shop beside "science_museum", and Tuxtla's jade museum a jewelry store; both are only Museums. A brewery with live music stays Food and Nightlife.
  - **Excludes.** Landmarks exclude museums ("archaeological_museum"), and Entertainment excludes suppliers (a shark dive's "amusement_ride_supplier").
- **Ranking.** `PlaceCategory.ranked(places)` drops empty categories and puts the most places first; ties keep the catalog order.
- **The filter** (`ui/windows/trips/PlaceFilters`) shows All, then as many ranked categories as fit beside the tabs; the ones left out have the fewest places. With no category there's no filter.
  - A chosen category the trip doesn't offer shows as All. So the "Nothing in this list for that filter." notice is gone.
  - The filter still starts at All each time the window opens.
- **Still one search per destination,** with no change to the stored files. Categories come from the stored type ids, so cached destinations get them without loading again.
- **New EVT** `places_categories iata ranked shown`. DBG `places_filter` takes `all` and the 11 codes.

#### Findings
- **SegmentControl shares its width equally** among its items, whatever their own widths (CLAUDE.md said "share", but not that it ignores the item widths).
  - The first build sized each segment to its label, and TGZ's "Museums" was clipped to "Muse" while "All" had room to spare.
  - Every filter segment now takes the widest shown label's width plus 18 dp a side, and the fitting counts with that width.
- **A photo bug from Part 2.** TripsWindow's `Photo` used `produceState(cached(url), url)` and loaded only while its value was empty. `produceState` keeps one state across url changes, so a grid cell that got another place kept the last photo: Edinburgh's castle stayed on LAX's cards after switching trips. A filter moves places between cells all the time. The state is now keyed by the url (`remember(url)` and `LaunchedEffect(url)`); About's banner uses the same composable.
- **What the cached live destinations offer now:**
  - **TGZ:** Parks 6, Museums 5. It had no beaches, food or tours, and Part 2's filter showed none.
  - **SJD:** Tours 6, Landmarks 2, Parks 2, Museums 1.
  - **EDI:** Museums 5, Parks 4, Landmarks 2.
  - **LAX:** Entertainment 5, Parks 4, Museums 2, Food 1, Shopping 1. Shopping doesn't fit beside the tabs at Entertainment's width.

  `LiveCategoriesTest` keeps all four.

#### Done
- **`:core`.**
  - `PlaceCategory` (11 entries, `of`, `fromCode`, `ranked`), `CategoryRule`, `RankedCategory`, `PlaceFilter` (now a class over a category) and `Place.categories`.
  - DestinationConfig's 11 rules replace BEACH_IDS, FOOD_IDS, FOOD_TOKENS and TOUR_IDS.
- **App.**
  - `PlaceFilters.kt`: `rememberPlaceFilterRow`, which measures the labels in `SegmentControlDefaults.Small.textStyle()`; `fittingCount`; and the labels.
  - **TripsWindow:**
    - `BoxWithConstraints` around the tab row and the body;
    - the tab row's dynamic filter;
    - `Segments` takes the segments' widths;
    - `Segment` takes a content padding and a text style;
    - the empty-filter notice removed;
    - the `Photo` fix.
  - `TripsViewModel.onCategoriesShown`.
  - The 8 new strings, without `places_empty_filter`.
  - UiConfig: `PLACE_FILTER_PADDING_H` and `TRIPS_FILTER_GAP` replace `PLACE_FILTER_WIDTH`.
- **The fake and the fixtures.** Flora Farms is a farm restaurant and a gift shop, so the fake ranks Beaches 2, then Food, Museums, Landmarks, Tours and Shopping.
- **Tests.**
  - New:
    - PlaceCategoryTest: one type per category, the traps, places in several categories, amenities and codes;
    - PlaceFilterTest: the fake's ranking and codes;
    - LiveCategoriesTest: TGZ, EDI, LAX and SJD;
    - PlaceFiltersTest: `fittingCount`.
  - Changed: SerpApiPlacesTest checks the live answer's categories and its ranking.
- **Docs.**
  - CLAUDE.md: the tab row, Categories, the EVT, DBG, the SegmentControl note and the photo note.
  - docs/ui/README.md: board 13.

### Evidence (emulator, `docs/evidence/place-categories/`)
- **Setup.**
  - The human's `files/` (trip, recents, saved trips, the four cached destinations) and both preference files were backed up. They were put back after the run and compared byte for byte.
  - No SerpApi search was spent: the live destinations came from the disk cache, and the seeds' CUN and PVR weren't opened.
- **Captures** (DBG `trips_spot default` turns the window's right side toward the camera; each `*_filter.png` is a zoom on the filter row):
  - `01_tgz.png`, `01_tgz_filter.png`: All | Parks | Museums.
  - `02_lax.png`, `02_lax_filter.png`: All | Entertainment | Parks | Museums | Food.
  - `03_edi.png`, `03_edi_filter.png`: All | Museums | Parks | Landmarks.
  - `04_lax_parks.png`: Parks chosen, with the parks' cards and their own photos.
  - `05_lax_shopping_not_shown.png`: `places_filter shopping`, which LAX doesn't show, keeps All and every card.
  - `06_sjd_live.png`, `06_sjd_live_filter.png`: SJD's cached live places, All | Tours | Landmarks | Parks | Museums.
  - `07_sjd_fake.png`, `07_sjd_fake_filter.png`: the fake, All | Beaches | Food | Museums | Landmarks | Tours, with Shopping left out.
  - `08_fake_museums.png`: Museums chosen, `count=1`.
- **Logs:**
  - `01_05_run.txt`: the live destinations' and filters' EVTs.
  - `events.txt`: the seeded and fake steps.
  - `99_errors.txt`: no app error and an empty crash buffer. The key appears in no log.
- **Checks:**
  - `:app:assembleDebug :app:assembleRelease testDebugUnitTest :core:test` passed: 363 tests in 65 classes.
  - A fresh `:app:lintDebug` had 0 errors and the same 48 warnings, none in the changed files.
  - The verifier, with the brand and panel tokens, reports only D34's R1b at `GlobeHopTheme.kt`.

### Human checklist
- [ ] **On the headset,** the filter beside the tabs reads well: All, then the trip's categories, all at one width.
- [ ] **Pinching a category** filters the grid; pinching All shows everything again.
- [ ] **The categories make sense** for your trips (TGZ: Parks and Museums). Say if a category is missing, or if a place lands in the wrong one.
- [ ] **Each card shows its own photo** after switching trips and filters.

## Things to do opens Google Maps (branch `place-categories`, 2026-11-04)

The human: "In the same place-categories branch I want the things to do elements to be clickable. Once they're clicked they'll open a browser window with google maps."

#### D36. A place card opens the place on Google Maps (2026-11-04)
- **The whole card is a button.** It has PICO's hover highlight (`spatialHoverEffect()`, since the card is the app's own composable) and the link-out arrow at the end of its name, as on Book.
- **The link** (`core/links/GoogleMapsPlace`) is Google's Maps URLs search action, which needs no key: `https://www.google.com/maps/search/?api=1&query=<name>&query_place_id=<place id>`.
  - Every live place has Google's `place_id`; all 48 cached for TGZ, SJD, EDI and LAX do.
  - Without an id (the debug fake's places) it opens at `<lat>,<lon>`, else searches for the name.
  - `place_opened link` says which: `place`, `location` or `name`.
- **Opening** goes through `SearchCoordinator.openPlace` and `opener()`, as Book does. When no app takes the link, the bar's Copy link dialog shows.
- **D-03 still holds.** The link opens google.com/maps in the browser, like the Google Flights links. The app requests and draws nothing from Google Maps.
- **The privacy text** now reads "Flights, booking and places open on third-party websites".
- **New EVT** `place_opened iata index link ok handler reason`, and DBG `place_open <n>`.

#### Done
- **`:core`:** `GoogleMapsPlace` and `MapsLink`, `LinkConfig.GOOGLE_MAPS_SEARCH_BASE`, and GoogleMapsPlaceTest (4 tests: a live place by id, a fake by coordinates, by name, encoding).
- **App:**
  - `SearchCoordinator.openPlace`;
  - `TripsViewModel.onOpenPlace` and DBG `place_open`, which is in DebugHooksImpl's command list;
  - `PlaceCard`, clickable with the hover effect and the arrow, with `ThingsToDo` taking `onOpen`;
  - the strings `place_open` ("Open on Google Maps") and `about_privacy`.
- **Docs:** CLAUDE.md (Things to do, the EVT, DBG, the network rule, the D-03 note) and docs/ui/README.md (board 4's cards).

### Evidence (emulator, `docs/evidence/place-maps/`)
- **Setup.** The human's `files/` and both preference files were backed up, then restored and compared byte for byte; `link_opener` is back to `real`. No SerpApi search was spent: TGZ came from the disk cache.
- **The exact links** (DBG `link_opener fake`, TGZ):
  - `place_open 1` → `link_captured url=https://www.google.com/maps/search/?api=1&query=Museo+del+%C3%81mbar&query_place_id=ChIJO5YoIRRF7YURN-jBXKjXR34`, then `place_opened iata=TGZ index=1 link=place ok=true handler=fake`.
  - `place_open 5` → El Arcotete with its place id.
- **The browser** (`link_opener real`):
  - `place_open 2` → `place_opened iata=TGZ index=2 link=place ok=true handler=com.picoxr.browser`, with PICO Browser's window in focus.
  - `02_browser.png` and `02_browser_address.png` show its address bar with the `…place_id=ChIJCVZucPHY7IU…` link. The rest of the window was out of the camera's view. The browser was closed afterwards.
- **The cards:** `01_cards.png` and `01_cards_arrow.png`, with the arrow at the end of each card's name.
- **Logs:**
  - `events.txt`: the run's EVTs.
  - `99_errors.txt`: only the system's startup lines, no GlobeHop exception, and an empty crash buffer. The key appears in no log.
- **Checks:**
  - `:app:assembleDebug :app:assembleRelease testDebugUnitTest :core:test` passed: 367 tests in 66 classes.
  - A fresh `:app:lintDebug` had 0 errors and the same 48 warnings, none in the changed files.
  - The verifier reports only D34's R1b.

### Human checklist
- [ ] **On the headset,** a pinch on a place card opens that place on Google Maps in PICO Browser.
- [ ] **The card highlights on hover,** and the arrow reads as "opens outside".
- [ ] **Google Maps loads the place** (its name, photos and reviews) in PICO Browser, not just a search.

## Trip landmarks in your room (branch `sergio/3dLandmarks`, 2026-11-05)

The human: "I want to start adding props whenever we open a saved trip. For example, if I open a trip to the Seattle airport destination I want the space needle and potentially other iconic landmarks of the destination to render in the room in full space XR. I also want this to be accompanies by a content editor that can open in web locally. This content editor tool should allow me to add one or multiple landmarks for the destination I pick." They supplied two Blender exports, SpaceNeedle.glb and TijuanaArch.glb. Asked, they chose:
- **auto, with an off switch:** the landmarks show by themselves, and Settings can turn them off;
- **repo only:** the editor saves into the app's assets, and a rebuild shows the change;
- **miniatures around you:** about 2 m tall, on the floor a few meters away.

#### D37. A saved trip's landmarks stand in your room (2026-11-05)
- **When.**
  - **Showing.** GlobeHop opens the `landmarks` Stage in the Mixed style while three things hold:
    - the Trips window shows a trip;
    - the trip's destination (`query.link.to`) has landmarks;
    - Settings → Trips → "Landmarks in your room" is on (the default).
  - **Changing and closing.** Picking another trip swaps the props. The Stage closes 1.5 s (`CLOSE_DELAY_MS`) after they stop showing, so clicking through trips doesn't flicker in and out of Full Space.
  - **The system.** A Stage the system refused or closed itself isn't asked for again until other landmarks show.
- **PRD D-07** ("No Stage or Full Space") no longer holds for this feature.
  - **Full Space.** While the Stage is open the app is in Full Space: other apps go to the background, and GlobeHop's windows stay.
  - **Lighting.** Mixed keeps passthrough on and lights the props from the room, so there's no skybox or IBL.
- **Where.** Each landmark stands where the manifest puts it: meters on the floor around the spot you stood on when the Stage opened, with a turn about the vertical and a uniform scale. The two committed ones stand 2 m tall at (0.9, 0, −3): 3 m ahead and a little to the right.
- **Content.**
  - **The manifest.** `app/src/main/assets/landmarks/landmarks.json`, with the models beside it in `models/`. SEA has the Space Needle, and TIJ has the Tijuana Arch, for return trips. The models carry no PH_ prefix, because they're the human's.
  - **The rules** are in `:core`'s `LandmarkCodec`, mirrored by the editor:
    - IATA keys;
    - at most 6 landmarks per destination;
    - unique slug ids and non-blank names;
    - `models/<name>.glb`;
    - finite numbers: scale above 0, heightM within 0.05–500, and each coordinate within ±300 m.
  - **A broken manifest** turns the feature off (`landmarks_failed`), and a model that won't load is skipped (`landmark_load_failed`).
- **The editor** (`tools/landmark_editor/`) is a local page at http://127.0.0.1:8770, on Python's standard library.
  - **Destinations.** Pick one by city, airport or code, then add, remove or reorder its landmarks (up to 6).
  - **Models.** Upload GLBs, or drop them on the page. Each model's facts and warnings show, and an unused model can be deleted.
  - **Placing.** Set each landmark's name, model, height, position and turn by typing, or with a move or turn gizmo in a three.js preview of the Stage's floor frame. The preview shows you at the origin and a box where the windows open.
  - **Saving.** Every change is checked by the server. Save writes the manifest in the repo's format.

#### Findings
- **The emulator opened the Mixed Stage** (`result=allowed`). The knowledge base doesn't list a Stage among the emulator's limits.
  - The needle loaded on IO in 74 ms, and the arch in 269–271 ms.
- **The needle drew over the search bar on the emulator.** The knowledge base says a window's content always draws in front of the Stage. This goes on the headset checklist.
- **Unsupported glTF extension.** The Space Needle uses `KHR_materials_specular`, which isn't in the SDK's supported list, so the headset ignores it. That may change the look of its glass (one material at 20% alpha).
- **The default spot sits behind the windows.** The editor's "Your eyes" view shows that from where you stand, (0.9, 0, −3) is behind where the windows open (the search bar about 1.75 m ahead). The window box is approximate (D29's placement); the human may want to move the landmarks to the side.
- **The editor's own run found two bugs,** both fixed:
  - a save left the manifest at mode 0600 (mkstemp's); writes now keep the file's mode;
  - a name of spaces showed as an empty label.
- **The trip-driven path ran on 2026-11-05,** after the Cowork skill added Griffith Observatory to LAX, BUR, LGB, ONT and SNA (`03_trip_path.txt`, `03_lax_griffith_trip.png`).
  - **The trips:** the human's saved TIJ → SEA and TIJ → LAX trips.
  - **SEA:** opening the Trips window selected the SEA trip (`landmarks_shown iata=SEA source=trip`), and the Stage opened (`allowed`).
  - **LAX:** selecting the LAX trip swapped in the observatory (`landmark_loaded iata=LAX id=griffith-observatory ms=288 thread=io`).
  - **Draw order:** the search bar drew in front of it, as the knowledge base says. The needle had drawn over the bar in the first run.
- **Griffith Observatory is wide, not tall.** It's 37.5 units tall but about 114 × 122 across, and it includes its grounds (lawns, trees, lamp posts).
  - At the standard 2 m height it's about 6.1 × 6.5 m across.
  - Centered at (0.9, 0, −3), its plaza reaches under where the user stands.
  - Its 83,346 triangles and 33 draw calls are under the 100,000-triangle warning.
  - **Resized** at the human's request ("Shrink it to fit within 3m") at all five airports: heightM 0.92 and scale 0.0245532. It's now 2.80 × 3.00 m across and stays 1.5 m clear of the user (`04_lax_griffith_fit3.png`).
  - **The skill's default** is still 2 m tall, which suits tall landmarks but not wide ones.
- **Not exercised:** a Stage the system refuses or closes.

#### Done
- **`:core`.**
  - `landmarks/`:
    - `Landmark` and `LandmarkCatalog`;
    - `LandmarkCodec` and `LandmarkManifest`;
    - `LandmarkPlan` (`ShownLandmarks`, `LandmarksHidden`, `LandmarkDecision`).
  - `config/LandmarkConfig` and `AppSettings.landmarks`.
  - Tests: LandmarkCodecTest (7) and LandmarkPlanTest (3).
- **App.**
  - **Assets:** the manifest and the two GLBs, adding 2.77 MB to the APK.
  - **Loading and the switch:**
    - `data/landmarks/AssetLandmarkRepository`;
    - the `landmarks` pref in PrefsSettingsStore, and `SettingsRepository.setLandmarks`;
    - Settings' Trips group with "Landmarks in your room" (`settings_trips`, `landmarks_in_room`).
  - **The Stage:**
    - `ContainerIds.LANDMARKS`;
    - `ContainerController.openLandmarks`, `closeLandmarks`, `onLandmarksGone` and `landmarksOpen`;
    - the `landmarks` Stage in MainApp.
  - **Deciding and drawing:**
    - `domain/LandmarkDirector`, started by AppContainer;
    - `ui/stage/LandmarksStage`;
    - `ecs/LandmarkProps` and `ecs/LandmarkLoader`.
  - **Debug builds:** DBG `landmarks on|off` and `landmarks_show <IATA>|auto`. `state` reports `landmarks landmarks_stage landmarks_shown`.
  - **Test:** BundledLandmarksTest decodes the committed manifest and checks each GLB.
- **The editor.**
  - `landmark_editor.py`: the server, the API, the rules, the GLB reader and a self-test of 15 tests.
  - `web/`: index.html, editor.css, editor.js and preview.js.
  - README.md.
- **Docs:** CLAUDE.md's "Trip landmarks (D37)" section, the entry chain, and Commands → Tools.

### Evidence (`docs/evidence/trip-landmarks/`)
- **The app, on emulator-5554, in a debug build.**
  - **Setup.** The human's data was backed up and put back byte for byte, and no SerpApi search was spent.
  - **Logs and captures:**
    - `01_04_run.txt`: the catalog, SEA through DBG `landmarks_show SEA`, the swap to TIJ, the switch off and on, and `trips_close`.
    - `01_sea_needle.png` and `02_tij_arch.png`: the Space Needle and the Tijuana Arch standing in the emulator's room.
    - `events.txt`: the run's EVTs.
    - `99_errors.txt`: no app error, and an empty crash buffer.
- **The editor** (`editor_run.txt`).
  - **The browser run,** on a scratch copy of the assets:
    - search, a new height, a drag and typed values, then Save (a 4-line diff);
    - an upload, Add landmark, a blank name blocking Save, then Remove;
    - deleting a model (the in-use one refused with 409), and Revert;
    - a forged Host refused with 403.
  - **Captures:**
    - `editor_01_sea.png` and `editor_02_tij.png`: the repo's own manifest;
    - `editor_03_two_landmarks.png`: two landmarks on the scratch copy.
  - **The repo's manifest** was never written: its SHA-1 was the same before and after.
- **Checks:**
  - `:app:assembleDebug :app:assembleRelease testDebugUnitTest :core:test` passed: 378 tests in 69 classes.
  - A fresh `:app:lintDebug` had 0 errors and the same 48 warnings.
  - The verifier reports only D34's R1b.
  - The editor's `--self-test`: 15 tests OK.

### Human checklist
- [ ] **Run the editor** (`python3 -I tools/landmark_editor/landmark_editor.py`), pick spots and heights you like for SEA and TIJ, and save. Then rebuild and reinstall.
- [ ] **On the headset,** open a saved trip to SEA or TIJ. Saving one costs a SerpApi search; in a debug build, DBG `landmarks_show SEA` with the Trips window open also works.
  - The landmark stands on your floor at its height, lit by your room, with passthrough on.
- [ ] **Full Space** starts when the landmarks show and ends about 1.5 s after you close the Trips window or pick a trip without landmarks. Switching between two trips with landmarks swaps them without leaving it.
- [ ] **Settings → Trips → "Landmarks in your room"** off removes them, and on brings them back.
- [ ] **Your windows draw in front of the landmarks.** On the emulator, the needle drew over the search bar.
- [ ] **Book, or a Things to do card,** opens the browser while the landmarks show. Say what happens: does the browser come up, and does the Stage close?
- [ ] **The Space Needle's glass** still looks right without `KHR_materials_specular`.
- [ ] **It stays smooth** with the needle (35,108 triangles) or the arch (43,396). If not, run `pico-cli perf`.

## A Cowork skill that adds landmarks (branch `sergio/3dLandmarks`, 2026-11-05)

The human: "Create a skill I can run from Claude Cowork that takes a GLB and adds it to the project with the same configuration you used for the current landmarks."

#### Done
- **`add` and `find` in the landmark tool** (`landmark_editor.py`), so the rules and the file's format stay in one place.
  - **`add "<file>.glb" --iata CDG[,ORY]`** is the editor's Add landmark, from the command line:
    - the model is copied in under a safe name, or reused when the identical file is there;
    - the landmark is named from the file, 2 m tall with its scale from the model's height, at the first free floor spot, and unturned;
    - every rule is checked before anything is written.

    Options change the name, id, height, position, turn or model file name. `--replace` swaps in a different model with the same name; its landmarks keep their heights.
  - **`find`** lists GlobeHop's airports by code, city or airport name, with each one's landmark count.
  - **The defaults** moved into `landmark_editor.py` (`DEFAULT_HEIGHT_M`, `SLOTS`, `SLOT_GAP_M`). The page reads them from `/api/info`, so the editor and `add` place a new landmark the same way.
  - **File modes.** Setting a written file's mode is now best effort, so a shared folder that ignores modes (a Cowork session's) doesn't fail a save.
  - **11 new tests:**
    - the naming the editor and `add` share, and the numbers;
    - `add`: its defaults, the next spot, one model for several airports, options, refusals that write nothing, a full destination, a flat model, replacing a model, a dry run, and the command line.

    The self-test now runs 26.
- **The skill** `globehop-add-landmark`, in `tools/landmark_editor/skill/globehop-add-landmark/SKILL.md`. `.claude/skills/` is git-ignored in this repo, so the skill lives with the tool. It:
  1. finds the repo among the folders Claude can access, and asks for access when it can't;
  2. takes the attached GLB, and asks for a GLB export of other formats;
  3. picks the airport: the user's code, or one it chooses and checks with `find`. For a city with several big airports, it asks which ones (`--iata CDG,ORY`);
  4. runs `add` with the standard setup, using options only when asked;
  5. runs the self-test;
  6. reports what was added, the model's warnings in plain words, the rebuild, and the editor for fine-tuning.
- **The package:** `build/skills/globehop-add-landmark.zip`, git-ignored. The same file is also there as `.skill`.
- **Docs:** CLAUDE.md (the editor's command line, the skill, Commands → Tools) and the tool's README.

#### Findings
- **Installing in Cowork.** The Desktop app's local skill folder is a cache of the account's skills that the app downloads again, so a copied folder doesn't last. Uploading the zip is the only durable path.
  - **No install button.** A file card in the Claude Code desktop app has no Save skill button.
  - **Seen on 2026-11-05.** After the `.skill` file was sent, the human couldn't find the skill in Cowork. The cache's manifest listed their seven own skills, without this one.
- **A landmark belongs to an airport,** not a city, so Paris needs both CDG and ORY. The skill asks which ones.
- **Packaging.** The skill-creator's packager needs PyYAML, which no local Python has. The frontmatter was checked against the same rules, and the package zipped with the standard library.

### Evidence (`docs/evidence/landmark-skill/`)
- **`add_run.txt`,** on a throwaway copy: `find`, a dry run, an add to two airports, the next spot, options and a refusal, then the self-test and the manifest's diff.
- **`skill_runs.txt`:** two independent agents, each given only the skill and a request, on their own copies:
  - "Add this Eiffel Tower model as a landmark for my Paris trips";
  - "put big_ben.glb in the London Heathrow trips, make it 3 meters tall and turn it 45 degrees".

  Both produced exactly the expected entries, left SEA and TIJ alone, and ran the self-test.
- **Checks:** the self-test passes (26 tests). The repo's manifest and models are unchanged.

### Human checklist
- [ ] **Install the skill:** upload `build/skills/globehop-add-landmark.zip` in the Claude app under Settings → Capabilities → Skills → Upload skill, check that it's switched on, then start a new Cowork session.
- [ ] **In Cowork,** give Claude access to the PICOXR-WorldHop folder, attach a GLB, and ask something like "add this as a landmark for Paris".
- [ ] **Check the result** in the editor, then rebuild and reinstall the app to see it in the room.

## Plan my trip (branch `sergio/ai-planner`, 2026-11-05)

The human: "I need you to reference the artifact and plan out the 4b · Trips window — Plan my trip. We'll need an env file to integrate PromptLayer: This will hold the system prompt to generate the itinerary. Claude Platform: This is the AI provider. Once the ai prover returns the results we'll need to use that, and parse the data to create the itinerary in a way we can separate each object by cards as represented in the mocks. The plan should include a UML diagram of the implementation." Asked, they chose:
- **raw HTTPS** to Claude, like the SerpApi and Wikivoyage code (no new dependency);
- **plan, then edit later:** this build plans and shows; moving stops and Add a stop come in step 2;
- **prompt only:** PromptLayer holds the prompt; no request logging, and no trip data sent to it;
- **the PromptLayer template's model settings,** with `claude-opus-5-5` at medium effort as the fallback.

They approved the plan, with its UML class and sequence diagrams. The diagrams under "Design" follow the code as built.

#### D38. Plan my trip writes a saved trip's day-by-day plan with Claude (2026-11-05)
- **Where.** A third tab in the Trips window, **Plan my trip** (board 4b, `docs/ui/15_trips_plan.png`).
  - **Ask:** "How many days are you staying?", a stepper that starts at the days from the landing through the return date (8 for Dec 9–16; 3 for one way), and Plan my trip.
  - **The plan:** the stepper with Plan again, "Your plan · 8 days · 20 stops" with ‹ › three days at a time, 300 dp day columns of stop cards, and the AI footnote.
  - **Stop cards:** the time of day, a title, a detail line (the note, else the place's kind, with its distance from the airport) and, for one of Things to do's places, its photo. A place stop opens Google Maps (D36).
  - **The flights stay put:** the landing ("9:50 AM · Your flight / Land at SJD / Volaris from Tijuana · stays put") on Day 1, and the trip home ("Fly home from SJD") on the return date's day when it's in the plan, each with a plane and a lock.
- **How.**
  - **Places first.** The plan waits for Things to do's places (45 s at most): free when they're cached, else Things to do's one SerpApi search.
  - **The prompt** comes from PromptLayer (`globehop-itinerary`, label `prod`), kept 10 minutes, and is filled in on the device. Its contract and a starter prompt are in `docs/prompts/plan_my_trip_prompt.md`.
  - **Claude** answers one streamed request, held to the plan's JSON schema by structured outputs, with Anthropic's default fallback for a declined request. One retry for an overload before any text.
  - **The app checks the answer:** exactly the requested days with the app's dates, the flights pinned, at most 5 stops a day, short titles and notes, and only the places it sent.
  - **Kept** in `filesDir/itineraries/<tripId>.json`, and pruned when the trip is gone. The fake's plans stay in memory.
  - **It keeps going** when the window closes or another trip is picked; Cancel stops it.
- **Keys.** `.env` gains `ANTHROPIC_API_KEY` and `PROMPTLAYER_API_KEY` (and the template's name and label); `.env.example` lists them. Without both, the tab says it's off. Like D27's SerpApi key, they're compiled into the APK, so a build that leaves this machine needs a server in front, and the PromptLayer key should belong to a GlobeHop-only workspace.
- **Privacy.** Anthropic receives the destination, dates, travellers, landing time and Things to do's places; PromptLayer receives the template's name and label only. Settings → About says so, with a new credit (`credit_plans`).
- **Left for step 2:** pinch-and-hold to move a stop (board 4b's "Drop here" and live status), Add a stop, and saving edits, with Plan again asking first once a plan is edited.

#### Design
```mermaid
classDiagram
  direction LR
  class TripsWindow { PlanTab: PlanAsk, PlanProgress, PlanBoard, DayColumn, StopCard, PinnedStopCard }
  class TripsViewModel { plans ; planOff ; planDays ; planPages ; onPlan(trip, days) ; onPlanDays() ; onCancelPlan() ; onOpenStop() }
  class TripsSession { tab: OVERVIEW | THINGS | PLAN }
  class ItineraryRepository { off ; states ; revision ; load(trip) ; plan(trip, from, to, days) ; cancel(id) ; prune(ids) }
  class DestinationRepository { load(trip, airport, withPlaces) Job }
  class ItinerarySource { <<interface>> name ; saved ; plan(facts) ItineraryResponse }
  class NetworkItinerarySource
  class FakeItinerarySource { slow ; failNext }
  class PromptLayerSource { template() TemplateFetch ; forget() ; 10 min cache }
  class ClaudePlanner { stream(prompt) ClaudeOutcome }
  class PlannerHttp { post(url, headers, body, onLine) ; disconnects on cancel }
  class FileItineraryStore { load(id) ; save(it) ; delete(id) ; prune(keep) }
  class PlanFacts { variables() ; factsJson() ; placeIds ; departureDay }
  class PromptLayerTemplates { url() ; body() ; parse() PromptTemplate ; prepare(template, facts) PlanPrompt ; render() }
  class ClaudeMessages { headers(key) ; body(prompt) ; errorType(body) }
  class ClaudeStream { onLine(line) ; textSeen ; result() StreamResult }
  class PlanFailures { claude(status, type) ; promptLayer(status) ; ofStream(result) ; detail(result) }
  class PlanRetry { shouldRetry(failure, attempt, textSeen) }
  class ItinerarySchema { schema ; write(days) }
  class ItineraryParser { parse(text, facts, model, version, now) Itinerary }
  class ItineraryCodec { encode ; decode ; fileName ; tripId }
  class Itinerary { tripId ; language ; model ; promptVersion ; days }
  class ItineraryDay { number ; date ; stops }
  class ItineraryStop { kind ; timeOfDay ; title ; note ; place ; flight }
  class PlaceSnapshot { title ; type ; placeId ; photoUrl ; lat ; lon }
  class PlanState { <<sealed>> Loading | Empty | Planning | Ready | Failed }

  TripsWindow --> TripsViewModel
  TripsViewModel --> TripsSession
  TripsViewModel --> ItineraryRepository
  ItineraryRepository --> DestinationRepository : places first
  ItineraryRepository --> ItinerarySource
  ItineraryRepository --> FileItineraryStore
  ItineraryRepository --> PlanState
  ItinerarySource <|.. NetworkItinerarySource
  ItinerarySource <|.. FakeItinerarySource
  NetworkItinerarySource --> PromptLayerSource
  NetworkItinerarySource --> ClaudePlanner
  PromptLayerSource --> PlannerHttp
  ClaudePlanner --> PlannerHttp
  PromptLayerSource ..> PromptLayerTemplates
  NetworkItinerarySource ..> PromptLayerTemplates : prepare
  ClaudePlanner ..> ClaudeMessages
  ClaudePlanner ..> ClaudeStream
  NetworkItinerarySource ..> PlanFailures
  NetworkItinerarySource ..> PlanRetry
  ClaudeMessages ..> ItinerarySchema
  FakeItinerarySource ..> ItinerarySchema : write
  ItineraryRepository ..> PlanFacts
  ItineraryRepository ..> ItineraryParser
  FileItineraryStore ..> ItineraryCodec
  ItineraryParser --> Itinerary
  Itinerary *-- ItineraryDay
  ItineraryDay *-- ItineraryStop
  ItineraryStop o-- PlaceSnapshot
```

```mermaid
sequenceDiagram
  actor U as You
  participant UI as PlanTab / TripsViewModel
  participant R as ItineraryRepository
  participant D as DestinationRepository
  participant P as PromptLayerSource
  participant C as ClaudePlanner
  participant X as ItineraryParser
  participant S as FileItineraryStore
  U->>UI: Plan my trip (days)
  UI->>R: plan(trip, from, to, days)
  R-->>UI: Planning(days, previous)
  R->>D: load(trip, to, withPlaces = true)
  D-->>R: Job (joined for at most 45 s), then the kept places
  R->>R: PlanFacts.of(trip, from, to, places, days, language)
  R->>P: template()
  P-->>R: PromptTemplate (fetched, or kept 10 min)
  R->>R: PromptLayerTemplates.prepare: variables filled, rules checked
  R->>C: stream(prompt): POST /v1/messages (json_schema, fallbacks)
  C-->>R: text deltas … message_delta(stop_reason) … message_stop
  alt end_turn
    R->>X: parse(text, facts)
    X-->>R: Itinerary, flights pinned
    R-->>UI: Ready(itinerary)
    R->>S: save (network plans only)
  else overload before any text
    R->>C: one retry after 2 s
  else refusal, max_tokens, an error or a bad answer
    R-->>UI: Failed(days, reason), or Ready(previous, reason)
  else Cancel
    UI->>R: cancel(trip): the job stops, PlannerHttp disconnects
    R-->>UI: Ready(previous), or Empty
  end
```

#### Done
- **`:core`** (`itinerary/`, `config/ItineraryConfig`):
  - the model: `Itinerary`, `ItineraryDay`, `ItineraryStop` (kinds ARRIVAL, DEPARTURE and SUGGESTED), `TimeOfDay`, `FlightFacts` and `PlaceSnapshot`;
  - the inputs: `PlanDays` and `PlanFacts` (the ten variables, the facts JSON and the place ids);
  - the requests: `PromptLayerTemplates` (the fetch, the parse, the rules and the local filling), `ClaudeMessages` and `ItinerarySchema` (with `write`, for the fake and the tests);
  - the answers: `ClaudeStream` (server-sent events, fallbacks and in-band errors), `PlanFailures`, `PlanRetry`, `ItineraryParser` and `ItineraryCodec`;
  - 54 tests in 9 classes, with hand-made PromptLayer and Claude fixtures in the APIs' documented shapes (`core/src/test/resources/promptlayer`, `claude`).
- **App.**
  - **Keys:** `.env.example` (new), `envValue` in app/build.gradle.kts and four new `BuildConfig` fields.
  - **The network:** `data/itinerary/` with `PlannerHttp` (a POST read whole or line by line, which disconnects when cancelled), `PromptLayerSource`, `ClaudePlanner` and `NetworkItinerarySource`.
  - **Keeping plans:** `data/store/FileItineraryStore` and `domain/ItineraryRepository`; `DestinationRepository.load` returns its Job; `SavedTripsRepository.readCleanly()` gates the prune.
  - **The tab:** `TripsTab.PLAN`, `ui/windows/trips/PlanTab.kt`, and `TripsParts.kt` with the parts the tabs share; TripsViewModel's plan state, intents and DBG commands.
  - **Resources:** board 4b's strings, the failure lines, `credit_plans` and a new `about_privacy`; the icons `ic_gh_plane`, `ic_gh_lock`, `ic_gh_map`, `ic_gh_refresh`, `ic_gh_chevron_left` and `ic_gh_chevron_right`; UiConfig's `PLAN_*`; and GlobeHopColors' `pinnedStop`, `pinnedStopIconFill`, `planAccent` and `planIconFill`.
  - **Debug builds:** `debug/FakeItinerarySource`, DBG `plan` and `plan_fail`, and `dump_state`'s `plan plan_state plan_days`.
  - **Test:** FileItineraryStoreTest (3).
- **Docs:** `docs/prompts/plan_my_trip_prompt.md` (the template's contract and a starter prompt), board 4b in `docs/ui/mockups/TripPlan.dc.html` with `docs/ui/15_trips_plan.png` and its README row, and CLAUDE.md's "Plan my trip (D38)" section, Stack row and network rule.

#### Findings
- **NumberField at 72 dp drew no value** between its buttons on the emulator (`NumberFieldDefaults.size(72.dp)`, the board's ask stepper), while 56 dp showed it. Both steppers are 56 dp (`MIN_TARGET`); the knowledge base's NumberField page doesn't document sizing.
- **NumberField reports the value it already shows** (when a plan arrives or the trip changes): the first run logged a `plan_days` after almost every step. `onPlanDays` now ignores a value that changes nothing, and the second run logged one per change.
- **The Trips window is taller than the emulator's view** at the bar's dynamic scale. Placed above the bar (DBG `trips_spot above`) the camera shows its lower half: the stop cards and the footnote. Placed below the bar it shows the upper half: the header, the tabs, the stepper and the day headers. So the captures come in pairs.
- **Distances follow Settings' units:** the emulator's en-US locale shows "Plaza Mijares · 6 mi" where board 4b has "10 km".
- **The chosen days live in the window's ViewModel,** so they reset when the window closes: after a reopen, Plan again planned the plan's 8 days, not the 5 chosen before. On a plan the stepper shows the plan's days, so nothing looks wrong.
- **DBG `trips_seed` adds the seeds to the saved trips;** it doesn't replace them. The first attempt planned on the human's TIJ → LAX trip (the fakes only; nothing left the device). The run now clears the trips first, and the human's data was put back afterwards.
- **The pinned landing's detail is cut** ("Volaris from Tijuana · st…") in a 300 dp column, as board 4b's own render cuts it ("· stay…").
- **No network:** destination, fares and planner were all fakes, and `.env` has neither new key, so `plan real` came up off (`debug_plan action=real source=off`). No SerpApi search, PromptLayer request or Claude request was made.
- **Not exercised:** a live PromptLayer fetch and Claude stream (they need the keys and the human's OK), the 45 s places wait timing out, a one-way trip's Ask card (no seed is one way), and pinches on a headset.

#### The first live run (2026-11-06)
The human set `ANTHROPIC_API_KEY` and `PROMPTLAYER_API_KEY` in `.env`, made the template in PromptLayer, and asked for a live plan on their TIJ → SEA trip (6 days, Jan 21–26, 2 passengers, landing at 19:55 via Mexico City).
- **The template came back** (`plan_prompt_loaded … version=2 ms=361 cached=false`), and the 12 places were read from the saved SEA file (`plan_places count=12`, no SerpApi search).
- **The app refused it before calling Claude** (`plan_failed … stage=prompt reason=prompt detail=model ms=362`), so nothing was billed. The tab showed "GlobeHop's planning prompt isn't ready. Check it in PromptLayer." with Try again (`20_live_sea_prompt_refused.png`).
- **PromptLayer's defaults** caused it. A new chat template has:
  - the model `claude-sonnet-4-6`, which isn't among the models the docs list for structured outputs, so the app's allowlist refused it;
  - "You are a helpful assistant." in front of the pasted starter prompt;
  - an empty user message, which the app would have refused next (`empty_message`);
  - the jinja2 format, which works with the starter prompt.
- **Fixed:** the app now skips a user or assistant message that's empty once filled in. The prompt contract describes PromptLayer's defaults.
- **To capture without a second request,** debug builds gained DBG `plan_capture on|off` (`debug/FilePlanCapture`, through `AppContainer.planCapture`): it copies PromptLayer's and Claude's answers, bodies only, to `cacheDir/plan_capture/`. The live template, ids nulled, is now `core/src/test/resources/promptlayer/template_live_v2.json`, with `theLiveTemplate` and `anEmptyUserMessageIsSkipped` in PromptLayerTemplatesTest (413 `:core` tests).
- **The human's model choice:** "I set prompt layer to use claude-sonnet-5-5 and that's what we'll use." Sonnet 5.5 is on the allowlist, and its docs confirm what the request needs: structured outputs, effort `medium` (its levels are `low` to `max`), and `fallbacks: "default"`, which retries its `cyber` and `frontier_llm` declines on Claude Sonnet 5. `ItineraryConfig.DEFAULT_MODEL`, for a template with no model, follows: `claude-sonnet-5-5` (it was `claude-opus-5-5`).
- **The second attempt** (`live2_steps.txt`) fetched version 3, with "You are a helpful assistant." gone, but PromptLayer still served `claude-sonnet-4-6` in both `metadata.model` and `llm_kwargs`, so it was refused the same way. Its model list may not offer Sonnet 5.5, or the change didn't reach that version.
- **The model rule changed:** a template model outside the allowlist now gets `DEFAULT_MODEL`, the human's Sonnet 5.5, instead of failing, logged as `plan_model_substituted from to` (`PlanPrompt.substitutedFrom`). Before, a stand-in would have billed a model nobody chose; now it's the one the human chose.
- **The third attempt worked** (`live3_steps.txt`, `22_live_sea_plan_top.png`, `23_live_sea_plan.png`):
  - `plan_prompt_loaded … version=3 ms=293`, `plan_model_substituted from=claude-sonnet-4-6 to=claude-sonnet-5-5`, then `plan_ready … days=6 stops=21 model=claude-sonnet-5-5 ms=6742 tokens_in=2223 tokens_out=849 source=network`;
  - the stream's first byte came after 2.0 s and its last line at 6.4 s; the longest silence between lines was 295 ms, far under `READ_TIMEOUT_MS` (120 s); it had one text block, no thinking block, and ended with `end_turn`;
  - the plan: Day 1 after the 19:55 landing ("Light rail into the city", note "Arrive 19:55; allow time for bags"; "Check in and easy dinner nearby"), then Pike Place, Waterfront Park and the Space Needle ("Book ahead for timed entry"), the Pacific Science Center and Capitol Hill, a Ballard day around the Nordic Museum, the Museum of Flight and iFLY, and a slow last morning. It used 6 of the 12 places, and every title and note fit;
  - the plan is saved in the human's `files/itineraries/` for their SEA trip, so it stays.
- **Prompt tuning for the human:** Day 6 has "Head to SEA with time to spare" beside the pinned "Fly home from SEA". The prompt's "Don't add stops for the flights" didn't cover getting to the airport.
- **The emulator's screenshots lagged the state** in this run: one taken 4 s after `plan_ready` still showed "Planning 6 days", and a paged one showed days 1–3. Paging was verified with the fake (`03_days_4_6.png`, `04_days_7_8.png`).
- **The live fixtures:** `core/src/test/resources/claude/stream_live_sea.txt` (message id and signatures replaced), `promptlayer/template_live_v3.json` (ids nulled), and `destination/SEA_en.json`, the 12 places the app sent. `LivePlanTest` checks the facts the app sent and parses the stream into the plan above; PromptLayerTemplatesTest's `theLiveTemplate` checks the substitution (416 `:core` tests).

### Evidence (`docs/evidence/plan-my-trip/`)
- **`live_steps.txt`, `live2_steps.txt` and `20_live_sea_prompt_refused.png`:** the two refused live attempts (above).
- **`live3_steps.txt`, `22_live_sea_plan_top.png` and `23_live_sea_plan.png`:** the live plan for the SEA trip, with the Space Needle standing in the room.
- **The app, on emulator-5554, in a debug build,** with the fake planner, places and fares. The human's GlobeHop files and prefs were backed up first and put back afterwards, byte for byte (`diff -r`).
- **`run_steps.txt` and `events.txt`:** the DBG sequence with times, and its 200 EVTs:
  - SJD (board 4b's trip): `plan_places count=6`, `plan_ready days=8 stops=20`;
  - `plan_open 1:3` and `3:1` opened the Art District and the marina on Google Maps (`place_opened … link=location`); `plan_open 1:2`, a stop with no place, opened nothing;
  - a Plan again that failed (`overloaded`) kept the plan; a first plan that was declined, and one that answered text, failed (`stage=parse … detail="not a JSON object"`);
  - Cancel (`plan_cancelled`); a slow plan finished with the window closed (`plan_ready ms=20008` between `trips_window closed` and `open`), another while the CUN trip showed, and another across Delete and Undo;
  - the overnight CUN trip planned 7 days from Dec 11 (`stops=23`, both flights pinned);
  - `plan real` without keys: `source=off`; `dump_state` shows `plan plan_state plan_days`;
  - after a relaunch, `files/` has no `itineraries/`: the fake's plans aren't kept.
- **`run_steps_tops.txt` and `events_tops.txt`:** the second set, with the stepper fix, taken below the bar for the upper halves. It logged no `plan_days` without a change.
- **Captures** (above the bar unless named `b`, which are below it):
  - `01_ask.png` and `01b_ask_top.png`: "How many days are you staying?" under the three tabs, with the 56 dp stepper at 8;
  - `02_plan.png` and `02b_plan_top.png`: board 4b's plan, the pinned landing, the stop cards with their photos and the footnote;
  - `03_days_4_6.png` and `04_days_7_8.png`: paging, and "Fly home from SJD" pinned on Day 8;
  - `05_plan_again_failed.png`, `06_first_plan_failed.png` (the 72 dp stepper's missing value, before the fix), `07_planning.png` and `08_cancelled.png`;
  - `09_after_window_closed.png` and `11_sjd_after_switch.png`: plans that finished out of view;
  - `10_cun_ask.png`, `12_cun_plan.png` and `12b_cun_plan_top.png`: the overnight trip, landing at 6:50 AM on Dec 11;
  - `13_off.png`: the planner off;
  - `14_things_filter_room.png`: Things to do's filter beside three tabs, showing 3 of the fake SJD places' 6 categories (`places_categories … shown=beaches,food,museums`).
- **`99_errors.txt`:** an empty crash buffer, and no app exception, StrictMode line or ANR.
- **Checks:**
  - `:app:assembleDebug :app:assembleRelease testDebugUnitTest :core:test` passed: 416 `:core` tests (with the live ones) and 24 app tests.
  - A fresh `:app:lintDebug` had 0 errors and the same 48 warnings.
  - The verifier reports only D34's R1b.

### Human checklist
- [ ] **Add the keys:** copy `.env.example` to `.env` (git-ignored) and fill in `ANTHROPIC_API_KEY` and `PROMPTLAYER_API_KEY`, the latter from a PromptLayer workspace that holds only GlobeHop's prompt.
- [ ] **Optional, in PromptLayer:** PromptLayer still serves `claude-sonnet-4-6` for `prod`; the app runs Sonnet 5.5 in its place (`plan_model_substituted`). If its model list offers `claude-sonnet-5-5`, setting it there removes the substitution.
- [ ] **Prompt tuning:** consider "Don't add stops for the flights or for getting to and from the airport", since Day 6 of the live plan had "Head to SEA with time to spare".
- [ ] **On the headset:** pinch the stepper, Plan my trip, Plan again, Cancel and ‹ ›. Say whether the 300 dp columns read well, how long planning takes, and whether a place stop opens Google Maps.
- [ ] **Things to do's filter** has about 160 dp less room beside three tabs: the fake SJD places now show 3 of their 6 categories. Check that the categories you care about still show.

## Edit my plan (branch `sergio/ai-planner`, 2026-11-06)

The human: "Now lets allow dragging the cards so we can make modifications to the itinerary." Asked, they chose:
- **the drop rule:** a stop lands exactly where it's dropped, and its time of day changes only as much as its new neighbors need;
- **edits:** moving, removing (an area to drop on) and adding (board 4b's "Add a stop");
- **Plan again after edits asks first** (a second tap);
- **an Undo toast** after a move or a removal.

They approved the plan. One change from the design pass: an app-drawn drag instead of Android's drag-and-drop (below).

#### D39. A plan's stops move, go and come by hand (2026-11-06)
- **Move.** Pinch and hold one of the AI's stops (the system's long-press time) and it lifts on board 4b's opaque card, tilted −3° with a shadow, under the hand, with PICO's drag-begin sound; its column closes up.
  - The day it's over tints Eye Indigo, an 84 dp "Drop here" slot opens where it would land, and the day counts show the move.
  - **Where it can go:** any position of any day, but never before the landing or after the trip home; the pinned flights don't move.
  - **The time of day follows the drop:** `clamp(own, slot before, slot after)`, where no stop before means early morning and no stop after (or only the trip home) means night. Whale-watching moved from the afternoon to the top of Day 2, before a late-morning brunch, becomes late morning. Every day stays in `ItineraryStop.ORDER`.
  - Near the row's sides the days scroll, and near a column's top or bottom its stops scroll. A release over nothing fades the card in 150 ms, as PICO's own drags do; dropping it where it was changes nothing.
  - A tap on a place stop still opens Google Maps (D36); a hold let go without moving opens nothing.
- **Remove.** While a stop is lifted, the footnote's strip becomes "Drop here to remove" (the trash icon), which fills as the stop goes over it.
- **Undo.** "Moved to Day 2" and "Stop removed" are the brand toast with Undo for `UNDO_MS`. A newer edit's toast replaces the older one, and only the latest edit comes back; an add, a Plan again, or a toast that's gone ends that.
- **Add a stop.** Under each day's stops, 56 dp. It opens PICO's Sheet, "Add a stop to Day 2": a text field (60 characters) with Add, and Things to do's places with their photos, those already in the plan marked "In your plan · Day 3". The stop goes at the end of the day, before the trip home, one slot after the day's last stop (night at most; morning on a day with none), and the column scrolls to it. No toast: it's a deliberate step.
- **Plan again** on an edited plan arms first: "Tap again to replace your changes" (`CONFIRM_ARM_MS`), as Delete trip does.
- **Saving.** Each edit is saved at once with `editedAtEpochMs`; the fake planner's plans stay in memory. The AI's 5 stops a day don't bind the human, and columns scroll.
- **Board 4b's copy comes back:** "You can move anything around afterwards." on the ask card, "Pinch and hold a stop to move it" with the grip, the grips on movable cards, and each card's spoken label ("Check in and settle, afternoon. Pinch and hold to move."). The board's "Moving … from Day 3 to Day 2" is the hint's polite live region.

#### Design
- **Why not Android's drag-and-drop**, which the knowledge base's OS 6 page documents (checked with `javap` on the 6.1.9 fork):
  - `dragAndDropSource` starts on its own `detectTapGestures(onLongPress)`, which needs a down nobody consumed, and a place card's `clickable` consumes it: tap-to-open and dragging can't share a card, short of a deprecated overload or a hand-made click;
  - its lifted card is the OS's snapshot, the card's size, translucent unless flagged and untilted, and it can't appear in DBG captures;
  - a target attached after the drag starts gets no events, one that leaves composition gets no `onEnded`, and a failed `startDragAndDrop` can't be seen.
- **The app's drag** (`ui/windows/trips/PlanDrag.kt`) is one gesture on the board:
  - `awaitFirstDown(requireUnconsumed = false)`, the stop under it from the cards' recorded bounds, then `awaitLongPressOrCancellation`: a tap goes to the card as before, and a scroll, which consumes the moves, ends the hold;
  - once lifted, every event is read in the **Initial** pass and consumed, so the card's click and the scrolls below see consumed events and cancel;
  - a release is an unconsumed up; Compose's synthetic cancel is an up that's already consumed (`SuspendingPointerInputModifierNodeImpl.onCancelPointerInput`, `javap`), and changes nothing; so does the board leaving composition.
  - The drop spot is `:core`'s `DropTargets` over the board's `LayoutCoordinates`: the remove area wins, then the column (with half the gap), then the count of card midpoints above the hand at their rest positions (the slot's push taken out, so the slot can't flip-flop), kept between the flights.
  - The day row is a `Row` with `horizontalScroll` (14 columns at most), so every day is composed mid-drag; the pager pages its `ScrollState` by a column's stride.
- **`:core`:** `ItineraryEdits` (move, remove, add, the insert range and the slot rule), `DropTargets` and `PlanUndo`, and `Itinerary.editedAtEpochMs` in the file (old files read as null; the codec doesn't count stops).
- **`ItineraryRepository`:** `move`, `remove`, `add` and `undo`, each only while the plan that shows is the one the caller saw. A save race is fixed: `JsonFile` writes every save through the same `<name>.tmp`, so two quick edits could leave the older plan on disk; writes now go one at a time behind a `Mutex`, each with the trip's plan as it is then.
- **`PlanEditor`** (owned by `TripsViewModel`): the drag, the sheet, Plan again's arm and the toasts; a drag ends without an edit when its plan, trip or tab changes, or the window goes.
- **The sheet is PICO's `Sheet`, not an `AlertDialog`:** the knowledge base's Dialog Alert guideline says its content "must not be of the input data type, such as a text input box". Its glass has no switch, so it's light, inside `OnSystemGlass` (D34).
- **No controller haptic at the lift:** the knowledge base's `change.interactionKindExtra` isn't in 6.1.9, only an undocumented `readInteractionKindExtra()`, so only the sounds play.
- **Colors:** `dropColumn` (Eye Indigo 18%), `dropSlot` (30%) under `onDropSlot` (Cobalt Light), `draggedStop` (#30343D at 98%, a new fixed color for the verifier) and `planGrip`.

### Evidence (`docs/evidence/plan-edits/`)
- **The app, on emulator-5554, in a debug build.** The human's GlobeHop files and prefs were backed up first and put back afterwards, byte for byte (`diff -r`, 15 files). No Claude request and no SerpApi search: the human's SEA places came from the disk cache (`destination_loaded … source=disk`).
- **`save_steps.txt` and `save_events.txt`:** the save path on the human's SEA plan, loaded from disk (`plan_loaded days=6 stops=21 edited=false`):
  - `plan_move 2:3 3:1` moved Space Needle views to the top of Day 3 and the file showed it with `editedAtEpochMs`; the afternoon became morning before the Pacific Science Center;
  - the `plan_undo` after it came 6 s later, behind a screenshot, and was refused (`reason=expired`): the toast's Undo would have been gone;
  - `plan_add 1 place:2` put The Museum of Flight at the end of Day 1 at night (`stops=22`), and a relaunch read it back (`plan_loaded … stops=22 edited=true`).
- **`run_steps.txt` and `events.txt`:** the main run:
  - **the SEA save path's Undo:** a move, then Undo at once, put the file back exactly (`sea undo: moved_differs=True restored_equal=True`);
  - **board 4b's drag** on the fake SJD plan: `plan_drag 3:2` (Water taxi to El Arco), over Day 2's top, then the remove area, then dropped on Day 2 (`plan_stop_moved … slot_from=midday slot_to=late_morning`, `plan_drag_ended result=moved`), and Undo (`plan_edit_undone kind=move`);
  - **the rules:** late morning and evening clamps; refusals `before_landing`, `pinned` (three ways), `no_stop`, `no_place` and `blank`; a same-place drop (`result=same`); adds at night, before the trip home (`day=8 index=2 slot=late_morning`), and in the morning on an emptied day;
  - **ends without an edit:** a drag when the plan changed (`reason=plan_changed`) and when the window closed (`reason=window`);
  - **Plan again:** armed, then disarmed after `CONFIRM_ARM_MS` with no request; armed and planned on a second tap; Undo after it refused (`reason=none`).
- **`drag_steps.txt` and `drag_events.txt`:** the frozen drag again after a fix: DBG's lifted card first drew at the board's corner, because it read the slot's place in the same layout pass that placed it. The anchor is now Compose state, set as the slot (or the remove area) is placed.
- **Captures** (above the bar unless named `b` or `_top`, which are below it):
  - `30_board.png` and `30b_board_top.png`: the board with the grips, "+ Add a stop" and the hint;
  - `31_drag_day2.png` and `31b_drag_top.png`: board 4b's drag state, with Day 2 tinted, the slot, the lifted card beside it, Day 3 closed up and the counts showing the move, and the remove area;
  - `32_drag_remove.png`: the remove area filled under the lifted card;
  - `33_moved_toast.png`: "Moved to Day 2" with Undo;
  - `35_add_sheet.png`: the sheet's places on PICO's glass, those already planned marked with their day;
  - `36_long_day.png`: Day 3 with seven stops, the three added ones at night (Sunset cruise, Night market and the marina with its photo);
  - `37_plan_again_armed.png`: "Tap again to replace your changes";
  - `40_sea_board_top.png` to `43_sea_after_relaunch_top.png`: the human's SEA plan, the move, its sheet ("Space Needle … In your plan · Day 3") and the relaunch.
- **`99_errors.txt`:** an empty crash buffer, and no app exception, StrictMode line or ANR.
- **Checks:**
  - `:app:assembleDebug testDebugUnitTest :core:test` passed: 438 `:core` tests (22 new: `ItineraryEditsTest`, `DropTargetsTest`, `PlanUndoTest` and the codec's) and 25 app tests (`FileItineraryStoreTest` keeps `editedAtEpochMs`).
  - `:app:lintDebug` had 0 errors and the same 48 warnings, none in the new code.
  - The verifier, with `draggedStop` added, reports only D34's R1b.

### Human checklist
- [ ] **Real drags** (adb can't reach a spatial window), on the emulator's mouse (hold the left button: a pinch) and on the headset:
  - a hold of about half a second lifts the card, and the slot follows the hand;
  - the time of day clamps on drop (try the top of a day, after the landing, before the trip home);
  - releasing over nothing fades the card and changes nothing;
  - the remove area removes, and Undo brings the stop back;
  - a tap on a place stop opens Google Maps, but a hold let go without moving doesn't;
  - near the row's sides the days scroll, and near a long column's top or bottom its stops scroll.
- [ ] **Feel:** say whether the drag-begin and drag-end sounds suit it, and whether the lifted card reads well tilted.
- [ ] **Add a stop:** type a stop in the sheet with the system keyboard and add it; pick a place from the list.
- [ ] **Plan again** on an edited plan asks for a second tap; a single tap does nothing after 3 s.
- [ ] **If the drag doesn't hold on the headset** (the pointer stream breaks mid-drag, or long presses don't arrive), say so: the fallback is Android's drag-and-drop for the gesture only, with the OS's lifted card.

## V2 round 1: the World Hop icon, and the globe first (2026-11-16)

The human's feedback (2026-11-16): "1. Missing custom app icon 2. Flight search panel is huge and globe is small, I think the proportions should be reversed, so the earth is bigger and the search panel sits below it smaller." The mocks are the "Trip planner V2" page of the GlobeHop Mockups canvas (boards 16–20 in docs/ui). Asked, they chose:
- **the name:** rename the app to World Hop;
- **the globe first:** the globe is the window the system opens, with the search dock attached under it, so closing the globe closes the app;
- **the zoom:** re-space the levels, so each still grows, up to the system's cap;
- **the scope:** layout only (the results' restyle, the first-flight tour and the landmark shelf are later rounds);
- **the size:** the board's 36°. The knowledge base puts a window's center 1.75 m away, not the 1.3 m the board assumed, so that's a 1.42 m volume, and Close-up grows the globe 1.64×.

They approved the plan. Changes from it, found on the emulator, are under Findings.

#### D40. The World Hop icon and name (2026-11-16)
- **The icon** is board 18's, as PICO OS 6's layered icon (knowledge base `spatial-design_foundation_icon_app-icon-and-layered-design.md`). The files keep the template's names and its manifest wiring (`icon.3d.list`, `icon.sdf.list`):
  - `icon_3d_layer_0.png`: the back, a cobalt radial disc drawn 4 px past the inscribed circle, so no pixel inside it is transparent;
  - `icon_3d_layer_1.png`: the front, the globe, the gold dotted path and the plane, opaque, as the rules require of a foreground layer. The board's translucent fill and grid are solid colors pre-blended over the back's middle tone;
  - `icon_3d_sdf_0/1.png`: their distance-field masks, in the template's form (0 at the shape's edge, rising 8 a pixel to 255 at 32 px inside, RGB = alpha);
  - `ic_spatial_launcher.png`: the flat icon (1424 px, full-bleed), framed as the board's flat variant so the plane stays inside a round mask.
- The unused adaptive icon (`ic_launcher*`) is gone.
- **The tool:** `tools/app_icon/` (SVGs and `build_app_icon.py`: headless Chrome draws each SVG on black and on white, the alpha comes from the difference, and Pillow composes the files) with `--self-test`.
- **The name:** "World Hop" in `app_name`, the 13 other visible strings and the clipboard label. Internal names stay GlobeHop: the package, classes, the log tag, prefs, files, themes, the docs' project name and the Wikivoyage User-Agent.

#### D41. The globe is the launch window, with the search dock under it (2026-11-16)
- **The launch window.**
  - The manifest's launcher is the globe: id `globe`, Volumetric, `1.42x1.42x1.42` meters, ContentSize, fixed world scale, gravity alignment, the default base panel, no glass.
  - `MainApp` hosts `GlobeRoot` there: GlobeVolume plus its Augments. The volume follows each zoom level through `windowConstraints`, capped at 2,700 dp (`globe_volume_clamped`).
  - SearchWindow, its `search` id and Show globe are gone.
  - `launch_window_shown` comes from the globe, and `globe_opened` and `globe_ready` count from the container's creation.
- **Closing the globe** (`closeWindowContainer(GLOBE)`, no tag) closes the fares, Trips and Settings windows; the landmarks Stage follows the Trips window. The session goes back to the Globe level and 1.42 m, so a relaunch in the same process opens as the manifest says.
- **Where things sit** (`:core`'s `GlobeLayout`): the dock, the panels above it and the controls column share a plane 10 cm in front of the sphere's nearest point.
  - The dock's top sits 1.5° below the sphere's silhouette as seen from 1.75 m, and the column's right edge 1.5° left of it. Neither goes past 30° from straight ahead.
  - At Close-up the globe is wider than 30°, so they cross in front of its edge instead of riding the grown volume out of view.
  - The app turns the points into each Augment's anchor, normalized to the volume's current size.
- **The search dock** (board 19, `SearchDock`) is an Augment under the globe, 656 × 96 dp at `DOCK_SCALE` 1.3, focusable:
  - From and To are SpatialUI TextFields under a caption ("From" with the code in DM Mono), with the round Swap between them;
  - the Dates button reads "Round trip · 2 adults" over "Feb 3 – Feb 14", "Dec 9" or "Add dates";
  - Search is cobalt when ready, with ↗ when fares are off;
  - the active field has the accent globe in its caption;
  - while the date panel is open, the dock and the column are disabled.
- **Above the dock** (`DockPanels`) one Augment shows, in this order:
  1. the browser card (Copy link; it was a dialog);
  2. the date panel (board 20: Round trip | One way, the month, Adults 1–9, Cancel and Done);
  3. "Which airport?";
  4. the matching airports;
  5. the recent searches, while a field is focused and empty;
  6. the hint pill: the status sentence with a warning or a check, the globe's "No airports here" or "Link copied".
  
  It isn't focusable, so a field keeps the keyboard.
- **The controls column** (board 16, `GlobeControls`) is an Augment left of the globe: zoom in, the level's name, zoom out, Reset, then Trips with its count and Settings. The Pick From/To segment is gone: tapping a field makes it the active one.
- **The windows:** results (fares) and Trips open right of the globe and still close each other; Settings opens left of it.
- **The zoom.**
  - `VOLUME_M` is 1.42: Globe is a 1.14 m globe, 37.9° across at 1.75 m.
  - The caps are re-spaced to radii of 0.33/0.39/0.46 in volumes of 0.78/0.92/1.04 (reference meters). On the device that's 0.67/0.79/0.93 m in 1.58/1.87/2.11 m, so Close-up is 1.64× Globe.
  - Area's volume has room for its edge labels.
  - θ_k and the latitude limits don't change, and everything else keeps scaling with `VOLUME_M`: the pick radius is 4.1 cm in the world, 455 km on the ground at Globe and 386/327/277 km at the caps.
- **EVT:** `recents_shown field count`, `hint kind`, `globe_volume_clamped dp max_dp`; `trips_window`/`fares_window … reason=globe`.
- **DBG:**
  - `recents from|to` focuses an empty field, and `recent menu` is gone.
  - `show_globe`, `open_globe`, `globe_spot` and `base_panel` are gone, and `close_globe` stays.
  - `settings_spot` defaults to LEFT.

#### Findings on the emulator
- **Where the globe opens.** The globe's solved pose, (−0.81, 0.12, −0.93), against the head at (−0.81, 0.18, 0.82) puts its center 1.75 m straight ahead, as the knowledge base says. The fares window opens at (0.11, 0.12, −0.02) turned 44°, Trips at (0.29, 0.12, 0.28), and Settings at (−1.76, 0.12, 0.03) turned −46° (`02_placement.txt`, `03_placement.txt`).
- **An Augment of the fixed-scale volume draws at the volume's 0.8 mm a dp.** At 1.0 the dock was 0.52 m wide (`probe_container id=dock … w_m=0.52`), 0.65 of the globe's width against board 16's 0.85; 1.3 brings it there.
- **Typing works in the dock's Augment.** `field_focus to` then `input text can` gave `suggestions field=TO query=can`, and the system keyboard's container (`com.bytedance.pico.inputmethod`) opened in front of the user, though `mCurrentFocus` names the launch Activity's window.
- **Lists are Augments, not SpatialPopups:** a popup is cut to about its window's height (CLAUDE.md), which in the 96 dp dock is one row.
- **The plane moved from 3 cm to 10 cm in front of the sphere:** at 3 cm the route's "LAX → HND · 5,476 mi" label drew over the recent searches.
- **TextField, not SearchField:** SearchField always keeps room for a leading icon, which left "Los A". At `bodyLarge` the TextField's own end room still cut "Los Angele", so the value is `bodyMedium`.
- **A capture during a growth caught Close-up's globe as a ring,** its front missing. Captures 12 s after the level change show the whole globe at Area and Close-up (`10_area.png`, `15_closeup.png`), so it was the growth in progress, not clipping. The container's size had grown in all three axes (`updateSize … depth 5274`).
- **Area's volume is 0.92, not the plan's 0.90:** BoundsTest's `capLabelsInside` found Area's edge labels reaching 0.436 m against a 0.43 m half-volume.
- **Landmarks:** with the globe straight ahead, the first slots, (±0.9, −3.0), stand beside its silhouette, partly behind it: HND's Skytree showed left of the globe and SEA's Space Needle right of it (`17_trips_landmarks.png`, `18_landmarks_sea.png`). The editor's preview box is now the globe.

### Evidence
- **`docs/evidence/v2-icon/`:** `01_launcher.png`, the PICO app library with World Hop's icon and name; `02_icon_closeup.png`.
- **`docs/evidence/v2-layout/`:**
  - `01_launch.png` and `01_events.txt`: the first globe-first launch, the dock at scale 1.0;
  - `02_placement.txt` and `03_placement.txt`: the solved poses, and the head pose;
  - `03_steps.txt`, `03_events.txt` and `03_meminfo.txt`: the final run, with TOTAL PSS 278,120 KB after it. The run covered typing, the recent searches, the date panel, Close-up and back, fake fares, Trips with HND's landmarks, SEA's landmarks, `close_globe` with Trips, Settings and the Stage open, a relaunch in the same process (no second `launch_window_shown`), sleep and wake;
  - `10_area.png`, then `11_launch.png` to `20_dock_fields.png`: Area, the launch, the suggestions, the recent searches, the date panel, Close-up, the fares hint, the landmarks, the relaunch and the dock's fields.
- **The human's emulator data** was backed up first and restored after; it matched byte for byte. Fares and destinations were fake: no SerpApi, Claude or PromptLayer request.
- **Checks:**
  - `:app:assembleDebug testDebugUnitTest :core:test :app:compileReleaseKotlin :app:lintDebug` passed. There are 444 `:core` tests: 6 new (`GlobeLayoutTest`, the device volume cap in `LevelSpecTest`) and new expected values in `LevelSpecTest`, `ZoomGeometryTest`, `CapMeshBuilderTest`, `CapDragTest`, `PickResolverTest` and `LabelPlannerTest`. There are 29 app tests, 4 of them new (`DockDatesTest`).
  - Lint has 0 errors. The UnusedResources warnings are the template's leftovers; the old bar's resources are deleted.
  - The verifier reports only D34's R1b.
  - `build_app_icon.py --self-test` and the landmark editor's `--self-test` pass.

### Human checklist
- [ ] **The icon on the headset:** the library shows World Hop's icon, and its layers lift apart on hover.
- [ ] **The proportions:** the globe straight ahead at about 36°, the dock under it, the column on its left; say whether the dock's 1.3× (`DOCK_SCALE`) reads right.
- [ ] **The dock with real pinches:** a field takes the system keyboard; the recent searches show above an empty field; suggestions show while typing; the date panel's trip type, Adults and Done.
- [ ] **Zooming to Close-up:** comfort as the globe grows to 1.87 m across and its near side comes about 0.37 m closer, whether the dock and the column stay comfortable, and the side windows (the globe reaches about 0.22 m into them).
- [ ] **The windows:** results and Trips open right of the globe, Settings left.
- [ ] **Landmarks:** whether the front slots, partly behind the globe now, should move out to the sides (that would change the manifest's positions).
- [ ] **Closing the globe** closes the app's windows; relaunching opens the globe at the Globe level.

## V2 round 2: the landmark shelf beside the globe (2026-11-17)

The human's request (2026-11-16): "start planning out the implementation of the landmark shelf beside the globe", from the GlobeHop Mockups canvas's "Trip planner V2" page (boards 21–24 in docs/ui). Asked, they chose:
- **the start screen:** the shelf opens at launch, as board 21 draws it;
- **Place in my room:** hidden for now;
- **the facts:** Claude drafts the fact and place lines, and the human reviews them before anything is committed (`docs/evidence/v2-landmarks/01_facts.md`).

They approved the plan. Another session had written its marker-fade plan (D42) into the shared plan file, so this round is D43; that session was stopped before it changed any code, and the ring went in without it.

#### D43. A landmark shelf beside the globe, a landmark in 3D, and Set as destination (2026-11-17)
- **The data** is a sidecar, `landmarks/shelf.json`: 22 cities, in the board's order, with their places, regions and airports (a label for each of a big city's airports), and a fact for each of the 56 landmarks. `landmarks.json` and D37's room landmarks don't change.
  - `:core`'s `ShelfCodec` holds the rules: every destination in exactly one city, and each city airport with exactly the city's landmarks. The landmark editor checks the same rules on every save, and its `add` joins a city or creates one.
  - A broken `shelf.json` turns off only the shelf.
- **The pictures** are drawn from the models by the editor's new `thumbs` command (headless Chrome, three.js). Each is stamped with its model's SHA-256, so the self-test catches a picture that's stale or that no model uses. The 56 add 1.4 MB.
- **The shelf** (board 21) is a 480 × 720 dp window right of the globe. It has:
  - the header and search;
  - the region chips;
  - a 3-column grid of city cards, with the lead landmark's picture, the name, "Los Angeles · LAX +4" and a badge for the city's other landmarks.

  The column has a Landmarks button, and Trips and Settings now show when their windows are open, as toggles. At launch the shelf opens once the landmark files load, unless something already holds the right side.
- **The right side.** The fares, Trips, the shelf and the preview now share the globe's right through one small state machine (`platform/RightSpots`), since four windows swapping quickly race with plain flags:
  - an open closes the others with the opener's reason;
  - a close sent while a window is opening waits until it shows;
  - an open sent while it closes waits until it's gone.
- **The preview** (boards 22–23) replaces the shelf with a 0.48 × 0.54 × 0.48 m volume:
  - the landmark on a faint glass stand, fitted from its own bounds by `:core`'s `PreviewFit` and turned by a drag;
  - the pill "Pinch and drag to turn it";
  - a card under it: Back, the name, the place, the airport, the fact, "More in Los Angeles", "Fly into" and Set as destination.

  Opening it flies the globe to the city's airport, and Back reopens the shelf where it was.
- **Set as destination** (board 24) makes the airport the trip's To. From becomes the active field by itself, so the next pinch on the globe fills it, and the button turns into "Your destination".
- **The hints** are statuses, not timed messages:
  - "Pick a landmark on the right, or pinch an airport on the globe" while the trip is empty and the shelf shows;
  - "Seattle is your destination. Now pick where you're flying from." for any trip with a To and no From.
- **The ring** (board 22): a white ring in a translucent gold halo around the previewed airport, at every level, with a chip, "Seattle · SEA" or "Los Angeles · 5 airports". There's no ring on the trip's From or To, whose pins mark them, and at caps the airport labels keep clear of it.
- **Not as drawn** (docs/ui/README, V2 round 2):
  - no highlight from a look, since PICO OS keeps gaze hover from apps;
  - fills instead of outlines;
  - the chip in the globe labels' style;
  - the app's own glass stand;
  - no Place in my room.

#### Findings on the emulator
- **Step 0's probes** (`00_probe_*`):
  - A Volumetric container beside the globe works. Its Augments draw at the volume's 0.8 mm a dp, so the preview's card is drawn at 1.3× like the dock: 440 dp is 0.46 m.
  - The Space Needle measured 48.8 × 184.4 × 48.8 model units with its base at its origin, which `PreviewFitTest` keeps.
  - The planar fallback (a SpatialView in a 480 × 720 window) gave only a 0.35 × 0.34 m box, so the volume stayed.
- **A reopen 100 ms after a close was lost:** the window ended closed. RightSpots therefore holds an open sent while a window closes until the system reports it gone. Quick shelf open/close/open and shelf ↔ preview swaps then left exactly one window.
- **Placement.none places a window relative to the container that opened it:** with `preview_spot default`, the preview opened from the shelf landed by the shelf, off camera. The captures use DBG `volume 0.25` with `shelf_spot above` and `preview_spot above`.
- **Models load in 1–6 s** at the emulator's 2–3 FPS (the Mac's screen was locked; `PxrMetric: FPS=2/60`). Switching back to a kept landmark took 1 ms (`preview_ready … cached=true`).
- **Memory:**
  - TOTAL PSS was 269,470 KB with the shelf open, and 350,442 KB right after ten previews opened and closed.
  - The jump was mostly Ashmem (+36.5 MB) and Dalvik garbage. A few minutes later it was back to 293,929 KB, under PERF-08's 297.7 MB: the SDK frees a closed model's resources late at 2–3 FPS.
  - About 25 MB of native and SDK memory stays above the shelf-only baseline. The SDK's image pools held only the globe texture and the label atlases (`18_meminfo_*.txt`).
- **The ring's cap builds** took 5 s at 2–3 FPS (`cap_build … markers_ms=5042`): each SDK resource call waits for a frame, and the ring adds two meshes. They can't be timed on the emulator with the screen locked.
- **APK:** 114.3 MB (1.4 MB of pictures).

#### Done
- **`:core`:**
  - `landmarks/`: ShelfCodec, ShelfCatalog (ShelfCity, CityAirport, ShelfRegion), LandmarkShelf (ShelfCard), PreviewSelection, PreviewFit (ModelBox) and GlobeRing;
  - `mesh/RingMeshBuilder` (RingRadii, RingStand) and `LabelKind.RING` in LabelPlanner;
  - `config/ShelfConfig` and `PreviewConfig`, and GlobeConfig's RING_*;
  - `FocusReason.LANDMARK` and `SelectSource.LANDMARK`.
- **`:app`:**
  - `platform/RightSpots`; `domain/ShelfSession`; `data/landmarks/LandmarkThumbnails`;
  - `ui/windows/shelf/ShelfWindow`; `ui/volumes/preview/` (PreviewVolume, PreviewViewModel);
  - `ecs/PreviewProp` and `ecs/RingAssembler`;
  - ToolToggle and SmallBadge in `ui/common/ToolIcon`;
  - the statuses `ShelfPrompt` and `DestinationSet`;
  - three icons (`ic_gh_landmark`, `ic_gh_pin`, `ic_gh_turn`).
- **The editor:**
  - the shelf rules, `add --city --place --region --label --fact`, `find` with the city;
  - the `thumbs` command (`web/thumbs.html`, `thumbs.js`);
  - the README and the Cowork skill, which now drafts the city and the fact and runs `thumbs` after `add`.
- **Tests:**
  - `:core`: ShelfCodecTest, LandmarkShelfTest, PreviewFitTest, PreviewSelectionTest, RingMeshBuilderTest and GlobeRingTest; ring cases in LabelPlannerTest and BoundsTest; a landmark case in TripReducerTest;
  - the app: RightSpotsTest and SearchStatusTest, and `theShippedShelf` in BundledLandmarksTest;
  - the editor: ShelfRulesTest, ShelfFormatTest, SyncShelfTest, ShelfWorkspaceTest and ThumbTest.

### Evidence (`docs/evidence/v2-landmarks/`)
- `00_probe_*`: step 0's probes (the volume, its spots and a turn; the planar fallback) and their events.
- `01_facts.md`: the drafted facts and places for review, the doubtful ones marked ⚠.
- `03_thumbs.png`: the 56 pictures on one sheet.
- **The shelf:** `05_shelf.png` (and `05_shelf_events.txt`), `06_shelf_europe.png` (it lagged and shows All), `07_shelf_search.png` ("alcala" finds Puerta de Alcalá), `09_shelf_scrolled.png` (scrolled to card 10), `12_shelf_back_asia.png` (Back restored Asia).
- **The preview:** `08_preview_sea.png` (the Space Needle), `10_preview_la.png` (Griffith Observatory with More in and Fly into), `11_preview_la_bur.png` (BUR chosen, the model turned 90°), and `10_preview_events.txt`.
- **The destination:** `13_shelf_prompt.png` (board 21's hint with the trip empty), `14_destination_sea.png` ("Your destination" and board 24's hint), and `14_destination_events.txt`.
- **The ring:** `15_ring_lax.png` (around LAX, "Los Angeles · 5 airports", beside the TO · SEA pin), `16_ring_bur_closeup.png` (at Close-up around BUR, the airport labels clear of it), and `17_ring_events.txt`.
- **Memory and errors:** `18_meminfo_shelf.txt`, `18_meminfo_previews.txt` and `18_meminfo_settled.txt`; `99_errors.txt` (system lines and activity-timeout dumps, as in earlier rounds; no exception from the app).
- **Also checked:**
  - Search with fake fares closes the shelf (`reason=search`), and Trips closes it (`reason=trips`), with D37's Tokyo landmarks still opening the room Stage.
  - `close_globe` with the preview open closes it (`reason=globe`), and a relaunch opens the shelf again (`reason=launch`).
  - The column clears the dock at Close-up.
- **The human's emulator data** was backed up first and restored after; it matched byte for byte. Fares and destinations were fake: no SerpApi, Claude or PromptLayer request.
- **Checks:**
  - `:app:assembleDebug testDebugUnitTest :core:test :app:compileReleaseKotlin :app:lintDebug` passed: 475 `:core` tests (31 new) and 39 app tests (10 new).
  - Lint has 0 errors; its 43 warnings were there before (the template's leftovers and dependency versions). It caught a `remember` that returned Unit in the shelf's first draft.
  - The verifier reports only D34's R1b.
  - The landmark editor's `--self-test` passes its 46 tests and checks the committed manifest, shelf and pictures.

### Human checklist
- [ ] **Review the drafted facts and places** in `docs/evidence/v2-landmarks/01_facts.md` before the commit, above all Tijuana Arch's (⚠: built for the year 2000?). Merdeka 118, Qutub Minar, the Colorado State Capitol and the Bund have notes.
- [ ] **The shelf at launch on the headset:** it opens right of the globe; the pictures read at that size; pinching a card opens its landmark.
- [ ] **Turning a model by hand:** a pinch and drag on the model turns it; say whether TURN_DEG_PER_M (360° a meter) feels right.
- [ ] **The preview's place and size:** the volume right of the globe, and the card's 1.3× (`PREVIEW_AUGMENT_SCALE`).
- [ ] **The ring:** whether it reads well at Globe and Close-up, and whether the halo hides too many neighbors.
- [ ] **Memory while browsing:** open a dozen landmarks in a row and see that the headset stays smooth.
- [ ] **After the merge:** upload the updated Cowork skill (`globehop-add-landmark`) again; the copy in the Claude app is the old one.

## Airport markers that are always there, faded by view (2026-11-17)

The human's request (2026-11-17), with a Region capture marked "Opacity 1", ".5" and "Opacity 0" from the globe's middle out: "I don't like that delay when you rotate the Globe and all of the airport points need to load. Plan out how we could potentially render all of the airports and only show the ones that get into a focused view. Those materials might need a custom shader so we can fade them in." Asked, they chose:
- dots and labels both;
- a pinch can pick any airport at least half visible;
- a gentle edge fade at the Globe level too;
- the material as a prebuilt Spatial Editor bundle, not an editor-asset Gradle module.

They approved the plan. D43 landed on the branch in the meantime, so they asked for the latest commit to be read first, and this round folds D43's ring and chip in.

#### D42. Every airport drawn at every level, faded by its angle from the focus (2026-11-17)
- **The cause** (`docs/evidence/marker-fade/00_baseline_*`):
  - At Region, Area and Close-up, the dots and IATA labels belonged to the detail patch, limited to θ_k around the focus.
  - Every drag ended in a patch rebuild (`globe_detail_ready … ms=234` at 60 FPS, seconds at 2 FPS).
  - The baseline turned the globe 48° at Region: North America showed no dots until the turn stopped.
- **The material.** MarkerFade is a Shader Graph, the only custom shader PICO SDK 6.1.9 loads, and only from a Spatial Editor bundle.
  - **Its opacity** is atlas alpha × smoothstep(cos θ_out, cos θ_in, dot(normalize(object-space normal), focus_dir)).
  - **The meshes** carry each airport's direction as every vertex's normal, so a label fades as one with its dot.
  - **Turning the globe** sets one parameter (`GlobeAssembler.applyFocus`/`applyOrientation`) and rebuilds nothing.
  - **Shipping:** `app/src/main/assets/globe_markers.bundle` (46 KB), built from `tools/globe_materials/` (its README has the graph and how to pack it again). No Gradle plugin, no new dependency.
- **The layers.** Each level has a marker root under L0Group, scaled by 1 / the level's growth, so its markers are built in meters on R_k in the globe frame. The root holds:
  - **the level's `MarkerLayer`:** every airport of its tiers as a sprite quad, then the IATA labels over the whole sphere, in one mesh;
  - **its `LevelMarkers`:** the pins, the ring and the trip labels.

  Only the shown level's root is enabled.
  - **When they build:** the Globe level's before `globe_ready`, the others in the background right after. A level's layer rebuilds only when From, To, the ring or the label size changes; the shown level does at once, the others when they next show.
  - **`CapGroup`** is imagery only, and still refreshes after a drag.
- **The band** is the same for every level and set on screen: full opacity out to 90% of the visible disc's radius seen from VIEW_DISTANCE_M (1.75 m), gone at the rim (GlobeConfig's `FADE_INNER_DISC`/`FADE_OUTER_DISC`). `MarkerFade.angleForDisc` turns it into each level's angles. The first build set an angle band per level; the human's reports changed that (below).

  | Level | Full to | Gone at the rim | Pickable to (α ≥ 0.5) |
  | --- | --- | --- | --- |
  | Globe | 48.2° | 71.1° | 60.3° |
  | Region | 45.5° | 67.5° | 57.2° |
  | Area | 42.1° | 63.1° | 53.3° |
  | Close-up | 38.2° | 57.8° | 48.7° |

  DBG `fade_band "<level> <inner> <outer>"` tunes a level by eye, as disc fractions.
- **The labels.**
  - **Placement** (`LabelPlanner.planGlobe`): each level's IATA labels are laid out once over the whole sphere, as the caps placed them. By tier, then fewest same-tier neighbors, then code, a label is kept when it's clear of the kept labels, the trip labels, the pin heads and D43's white ring. There's no label box and no 40-label cap: the fade decides what shows.
  - **Drawing:** each label is its letters' quads (`GlyphLabelBuilder`) from `MarkerAtlas`'s letter cells. The cells carry the 55% plate's ends and repeat their edges into a gutter, so the letters join into today's label; kerning is dropped.
  - **Counts at the default size:** Region keeps 278, Area 510 and Close-up 660.
- **Departures from the PRD** (the PRD file stays unchanged):
  - FR-10: picking is where α ≥ 0.5, not "facing at L0, on the patch at a cap";
  - FR-13: every airport of the level's tiers, always, faded, as sprite quads (D-16's hexagons are gone; one mesh per level, not per tier);
  - FR-14: whole-globe IATA labels, no 40-label cap;
  - D-17: IATA labels come from the marker atlas's letter cells, and the 1024² label atlas is now four 1024 × 256 trip-label atlases;
  - PERF-07: the levels draw 18,688 / 11,164 / 14,334 / 15,234 triangles (`globe_level_ready tris`), under 40,000 without the plane, in one draw call per layer instead of one per tier plus the labels.

#### Findings on the emulator
- **The probe** (DBG `probe_fade`, `docs/evidence/marker-fade/1x_probe_*`) answered all six questions:
  1. the bundle loads (`params=focus_dir,cos_outer,cos_inner,atlas`);
  2. it draws on a code-built mesh with the same FLIP_V and colors as UnlitMaterial;
  3. per-frame `setParameter` moves the band while `frame_probe` turns the globe;
  4. object-space normals follow L0Group;
  5. `OpacityControllerComponent` multiplies its opacity (0.3 dims it);
  6. depth write off with depth test on lets the opaque globe hide the back side, and labels draw over dots.
- **Two fixes came out of the probe:**
  - **The material is made global.** The SDK closes a material a ModelComponent stops using, as it does meshes: swapping it out and back crashed ("You can't set material for ModelComponent with a closed ShaderGraphMaterial").
  - **The load retries.** Right after launch, `AssetBundle.load` on IO hit `UnsatisfiedLinkError` (the native loader wasn't registered yet); a retry 500 ms later on IO works (836–1,076 ms in all, nothing on Main).
- **The managed editor workflow can't finish on Spatial Editor 6.1.7:**
  - its headless material capture uses `camera_mode=set_transform`, refused for offscreen captures, and "open the editor window" left the session headless;
  - its final check needs orthographic captures, which 6.1.7 doesn't have.

  At the human's choice, the material was applied with the editor's MCP tools (validate, preview in the GUI, commit) and packed with `pico-cli editor pack`, so its provenance says `UNMANAGED_EDITOR_PACKAGE`. Also: `get_viewport_screenshot`'s `look_at` uses the screenshot height (720) as the camera height unless `camera_height` is given.
- **The run** (`20_markers_*`, `2x`–`31` captures):
  - **Turning:** `frame_probe` at Region brought Europe's dots and labels in as they turned into view.
  - **No marker rebuilds** on drags, turns or level changes (no `marker_layer_ready` after the prebuild); `globe_detail_ready` still refreshed the imagery.
  - **Label size:** a change rebuilt only the shown level (`reason=trip`, 984–995 ms at 2–3 FPS).
  - **Picking at Region:** YUL at 35.6° from the focus opened the pick list (22 candidates), YQB at 37.3° too, and YHZ at 42.8° was unpickable (`result=invisible`).
  - **`fade off`** shows the whole facing half, cluttered: the reason for the fade.
- **Timing:**
  - The run's startup ran at 2–3 FPS (the Mac's screen was locked): `globe_ready ms=6997`, of which the sphere's own resources took 2.8 s. The atlas now draws while the sphere builds, and the final build's crash check, also at 2 FPS, had `globe_ready ms=5968`.
  - Startup at 60 FPS wasn't measured this round; the probe's 60 FPS run had `globe_ready ms=740` before the layers.
  - The layers built in 1.0–2.0 s each at 2–3 FPS. The emulator held 62–69 FPS whenever it wasn't throttled.
- **Memory:** TOTAL PSS was 240,616 KB at the end of the run (Globe level, the shelf open), against D43's 269,470 KB with the shelf open. Each cap no longer draws a 1024² label atlas.

#### Done
- **`:core`:**
  - `globe/MarkerFade`;
  - `VisibleSet.pickable` by α ≥ 0.5 (`drawnOnCap`, `shownOnCap` and `onCap` are gone);
  - GlobeConfig's `FADE_INNER_DISC`/`FADE_OUTER_DISC`, one band for every level;
  - `DotMeshBuilder.layer` (sprite quads; `l0` and `cap` are gone);
  - LabelPlanner's `planTrip`, `planGlobe` and `globeRequests` (`planCap`, `iataRequests` and the label box are gone);
  - `GlyphLabelBuilder` (GlyphCell, GlyphCells, GlyphPosition) and `MeshData.concat`;
  - `RingMeshBuilder.stand` in the globe frame;
  - GlobeConfig's `DOT_SPRITE_FILL` (`CAP_VISIBLE_MARGIN_DEG` is gone) and LabelConfig's `MAX_GLOBE_LABELS` and `TRIP_ATLAS_HEIGHT_PX` (`MAX_LABELS`, `LABEL_BOX_MARGIN_M` and `POLE_BASIS_LAT_DEG` are gone).
- **`:app`:**
  - `ecs/FadeMaterial`, `ecs/MarkerAtlas` and `ecs/MarkerLayer` (LayerInputs);
  - GlobeAssembler's marker roots and fade focus;
  - LevelDirector's `LevelLayers`, and LevelFade over lists;
  - CapGroup as imagery only, and LevelMarkers without dots (`DotsAssembler` is gone);
  - LabelAssembler for trip labels, and pins and the ring in the globe frame;
  - GlobeViewModel's layers, prebuild, DBG `fade` and `fade_band`;
  - `noCompress` "bundle".
- **Debug:** `debug/probes/FadeProbe` (DBG `probe_fade`).
- **The material:** `tools/globe_materials/` (MarkerFade.usda, the editor project, the sidecars, the README) and `app/src/main/assets/globe_markers.bundle`.
- **Tests:**
  - new: MarkerFadeTest and GlyphLabelBuilderTest;
  - rewritten: DotMeshBuilderTest, the cap parts of LabelPlannerTest and BoundsTest, VisibleSetTest's picking, and RingMeshBuilderTest's stand.

#### The band on screen (the human's reports, 2026-11-17)
- **The first report:** "The fade out is not working consistently across different Zoom levels. Currently, the medium Zoom behaves the best, out of the three."
- **The cause:** each band was an angle on its level's sphere. The spheres grow (0.57, 0.67, 0.79 and 0.93 m) while the viewer stays 1.75 m from their center, so the same angle lands at a different spot on screen (`MarkerFadeTest.theOldAngleBandsDriftedOnScreen`):
  - the Globe level's 55° → 75° started at 95% of the visible disc's radius;
  - Region's 30° → 45° spanned 69% → 90%;
  - Area's 20° → 30° spanned 53% → 73.3%;
  - Close-up's 14° → 21° spanned 42% → 60%.
- **A wrong turn:** I took "the medium zoom" for Area, the middle of Region, Area and Close-up, and gave every zoom level Area's 53% → 73.3%.
  - The human answered "the middle zoom now has a smaller visible range".
  - The emulator log showed they had visited only Globe, Region and Area. So their middle zoom was Region, the band from their sketch.
- **The red line:** the human then drew the band on a Region and a Close-up capture: "The [fade] should start along that red line and be equivalent on all zoom sizes". The circles sat at about 87% and 92% of the visible disc.
- **The fix:** one band for every level, as fractions of the visible disc: full to 90%, gone at the rim.
  - `MarkerFade.angleForDisc` turns it into each level's angles (the table above), with `discAt` as its inverse.
  - LevelSpec's per-level fade fields and the Globe level's own band are gone.
  - DBG `fade_band` takes fractions and logs the angles.
- **Picking follows:** α ≥ 0.5 falls at about 98% of the disc at every level. That's 60.3° from the focus at Globe (was 65.4°), 57.2° at Region (was 38.1°), 53.3° at Area (was 25.5°) and 48.7° at Close-up (was 17.8°).
- **On the emulator** (all at the focus 33.244, −117.683; the Mac's screen was locked, 2–3 FPS):
  - `54_before_after.png` puts the first build's bands above the red line's. The first build's are `40`–`43_*_first_band`: the Globe level at 95% → the rim, the others set with DBG `fade_band` and their fractions. The red line's are `50`–`53_*_red_line`.
  - Before, the markers covered a different share of each globe: almost all of the Globe level's, a small patch at Close-up. After, every level shows them out to 90% of its disc and fades them only at the rim.
  - `50_red_line_events.txt` has the run's events: no crash, and the bundle's first IO load retried as before (`attempts=2`).
- **Checks:** `:core:test testDebugUnitTest :app:assembleDebug :app:compileReleaseKotlin :app:lintDebug` pass, with 488 `:core` tests and 39 app tests; lint has 0 errors and the same 43 warnings.
- **The human's emulator data** was backed up before each install and restored byte for byte after each run (18 files, nothing added).

### Evidence (`docs/evidence/marker-fade/`)
- `00_baseline_*`: today's Region before the change (the recording, start, turned, refreshed, events, FPS).
- **The probe:** `00_probe_*` and `02_probe_turning_*` (the first run: today's dots beside the probe's, and the swap that closed the material; its other captures are superseded) and `10_probe_*` and `1x_probe_*` (the second run: the 55/75 and 30/45 bands, turning, opacity 0.3, unlit and back). The recordings are re-encoded at 1080 px. `14_probe_band_all.png` shows nothing: `band 180 179` puts smoothstep's edges backwards (DBG `fade_band` now refuses that).
- **The run:** `20_globe_level`, `21_region`, `22_region_picked`, `23_region_turning_*` (and the `.mp4`), `24_region_after_turn`, `25_region_dragged`, `26_area`, `27_closeup`, `28_closeup_turning`, `29_closeup_fade_off`, `30_closeup_band_8_12`, `31_back_to_globe`, with `20_markers_events.txt`, `_errors`, `_crash` (none), `_fps` and `_meminfo`.
- **The last build's crash check:** `30_smoke_*` and `32_region_final.png`.
- **Checks:** `testDebugUnitTest :core:test :app:assembleDebug :app:compileReleaseKotlin :app:lintDebug` pass: 486 `:core` tests (11 new) and 39 app tests; lint has 0 errors and the same 43 warnings as before. No Compose change, so the design verifier wasn't needed.
- **The human's emulator data** was backed up and restored byte for byte. Their trip had changed during the session (at 10:47, TIJ → LAX), so the restore used the 11:45 backup. Nothing networked ran: no SerpApi, Claude or PromptLayer request.

### Human checklist
- [ ] **The band on the headset** at each level: markers stay full out to your red line, 90% of the visible disc, and fade out at the rim, the same at every level. Tune a level with DBG `fade_band "<level> <inner> <outer>"` (disc fractions) if needed.
- [ ] **Labels** read well near the band's edges, and the letter quads show no seams at a distance.
- [ ] **Pinching a half-faded airport** near the globe's edge (about 98% of the way out) picks it.
- [ ] **Startup and frame rate:** `globe_ready` (PERF-02) and FPS while turning at Close-up (PERF-05), since the emulator was throttled this round.
- [ ] **At the caps, markers outside the sharp patch** float about 8 mm over the base sphere (BASE_SINK_M + lift); say if that shows as parallax.
- [ ] **Keep or drop the probe:** `probe_fade` and its code can go once the headset confirms the fade.

## V2 round 3: the first-flight tour (2026-11-18)

The human's request (2026-11-18): "Start planning out how to implement the first time user experience". The GlobeHop Mockups canvas's "Trip planner V2" page already draws it, as the "First-flight tour": board 20 (imported in D41 without its card) and five more, boards 25–29 in docs/ui. Asked, they chose:
- **who sees it:** only a fresh install gets it by itself: no saved trips, recent searches or saved search. Anyone can replay it from Settings;
- **the shelf:** on that first launch the welcome replaces the landmark shelf. Skip for now opens the shelf, and from the next launch it opens as it did;
- **the last card:** it ends on today's results window. Its third tip, "Sort by price or time, or show nonstop only.", needs the V2 results redesign, so it became "Your saved trips are under Trips, on the left.";
- **a replay with a search filled in:** Show me how starts fresh, and a complete search goes to Recent searches first.

They approved the plan, on the new branch `sergio/enh/tour` from `main`.

#### D44. A first-flight tour beside the globe, on fresh installs (2026-11-18)
- **The record** is `tour` in `globehop_prefs` (pending, skipped, done or existing; `data/store/PrefsTourStore`, `:core`'s `TourRecord`):
  - **First sight:** it's decided the first time an install runs this version. No trip.json, no recents and no saved trips make it pending; anything else makes it existing.
  - **Pending** shows the welcome at every launch until Skip (skipped) or the last card (done). The last card writes done as soon as it shows, so closing the app there doesn't bring the welcome back.
- **The cards** (`:core`'s `TourCard`, `TourReducer`):
  - the welcome, then four steps whose card follows the search's own check, then the last card;
  - **the steps:** NO_FROM asks for From; NO_TO or the same airport twice asks for To; any date problem asks for the dates; a ready trip asks for Search. Picking out of order just moves the card;
  - **the last card** follows the fares: loading, ready, failed, or the browser when there's no SerpApi key. It ends with Done, or when the results window goes (saving a fare does that, which is tip 2).
- **Where they sit** (`:core`'s `TourLayout`): on GlobeLayout's plane in front of the sphere, like the dock and the column.
  - **Beside the globe:** the welcome and steps 1–3 sit just right of its silhouette, level with its center, mirroring the column. No card goes past 38°, so at the zoomed levels (and the 480 dp welcome at Globe) a card slides in over the globe's edge.
  - **Step 4** sits right of the dock, level with its bottom, its pointer on Search. Zoomed in, where it wouldn't fit, it goes beside the globe without its pointer.
  - **The last card** sits over the globe's upper right, 11° up, its pointer toward the results.
- **The card** is the app's own non-focusable Augment (`ui/volumes/globe/TourCard`), built to PICO's Coach Mark guidance, in the dock's 1.3× and `popupPanel`. Its pointer is a triangle in the card's color.
  - SpatialUI's `CoachmarkBox` isn't used: it shows its card in a focusable popup with no way to change that, which would take the keys from a dock field.
- **The dock and the column during the tour** (`ui/windows/search/TourDock`):
  - the step's control gets a Cobalt Light halo behind it (`tourHalo`, in place of the boards' outline and glow);
  - the controls each board dims go to 45% (60% at step 4), and the welcome dims the whole dock and the column to 55%;
  - the plain hint pill is hidden while a card shows, but warnings and messages still show;
  - **step 3** opens the date panel by itself 0.9 s after it starts, once per entry (`dates_panel state=open reason=tour`);
  - **the idle spin** holds still while a card shows (`GlobeAction.HoldSpin`), so the globe stays on the user's country.
- **Skip** opens the shelf (`shelf_window … reason=tour`) unless something holds the right side.
- **Replay** (Settings → Help → Replay the tour) closes Settings and the right-side windows, then shows the welcome. Its Show me how keeps a complete search in the recents, then `TripAction.StartOver` clears From, To and the dates, keeping the trip type and passengers.
- **Not as drawn** (docs/ui/README, V2 round 3):
  - nothing is ringed before a pinch, since PICO keeps gaze from apps and the app doesn't know your home;
  - a halo instead of outlines;
  - "Step 1 of 4" in Cobalt Light;
  - today's results window with another third tip;
  - the welcome and the last card a little further in over the globe than the boards draw them.

#### Findings on the emulator
- **At 40° the welcome's far edge sat on the emulator camera's edge,** about 40° out, and was cut. The limit became 38°, which slides the welcome about 1.2° in over the globe's edge; the 420 dp steps still clear the globe.
- **At 5° up, the last card covered the route's label** at the globe's center, and at 10° its top line. It sits at 11° now, with the tips 4 dp apart as on board 29.
- **Typing still works with a card showing:** `input text tij` reached the From field, with its suggestions above the dock, and the keyboard's search action picked TIJ.
- **The emulator ran at 2–3 FPS** (the Mac's display was asleep), so captures lagged the scene by about one action. They were taken 8–20 s after each action.
- **Memory:** 250,598 KB TOTAL PSS after the runs (D42's run measured 240,616 KB).

#### Done
- **`:core`:**
  - `tour/`: TourRecord, TourCards (TourStep, TourResult, TourSource, TourMode, TourPlacement, TourCard) and TourReducer (TourState, TourAction);
  - `globe/TourLayout` (TourAnchor, TourAlign, TourSizes), GlobeLayoutConfig's TOUR_*, and `config/TourConfig`;
  - `GlobeAction.HoldSpin`, `SpinReason.TOUR` and `GlobeViewState.spinHeld`;
  - `TripAction.StartOver`.
- **`:app`:**
  - `data/store/PrefsTourStore` and `domain/TourSession`;
  - `ui/volumes/globe/TourCard`, `ui/windows/search/TourDock` and `ui/common/TourHalo`;
  - `SearchCoordinator.started`, `GlobeSession.ready` and `holdSpin`;
  - `ContainerController.closeRight`, and the shelf's open reason;
  - Settings' Help group;
  - the icons `ic_gh_pinch` and `ic_gh_keyboard`.
- **Tests:**
  - `:core`: TourRecordTest, TourReducerTest and TourLayoutTest; HoldSpin in AutoSpinTest; StartOver in TripReducerTest;
  - the app: TourDockTest (the dock's look per card and the hint filter).

### Evidence (`docs/evidence/v2-tour/`)
- **The steps:**
  - `01_welcome.png`;
  - `02_from_typing.png`: step 1 with "tij" typed, the suggestions above the dock, From haloed and the rest dimmed;
  - `03_to.png`: TIJ pinned, To haloed;
  - `04_dates.png`: the date panel open by itself, the pointer at it;
  - `05_search.png`: the card right of the dock, Search haloed;
  - `06_done.png`: the last card over the globe, clear of the route's label;
  - `07_browser_done.png`: the last card without fares.
- **The edges:**
  - `08_same_airport.png`: step 2 again with the warning under it;
  - `09_closeup.png`: the step card over the globe's edge at Close-up.
- **`10_events.txt`:**
  - the human's existing install;
  - a fresh install, then the whole tour;
  - Done and a relaunch;
  - cut short at step 2, then Skip;
  - out of order and the same airport;
  - the replay from Settings;
  - the browser's ending.
- **`11_meminfo.txt`.**
- **The human's emulator data** was backed up first and restored after; it matched byte for byte. The relaunch on it then recorded `tour_record value=existing reason=existing` and opened the shelf as before. Fares were fake: no SerpApi, Claude or PromptLayer request.
- **No crash and no ANR.**
- **Checks:**
  - `:app:assembleDebug testDebugUnitTest :core:test :app:lintDebug` passed: 510 `:core` tests (22 new) and 42 app tests (3 new).
  - Lint has 0 errors; its 46 warnings aren't the tour's.
  - The verifier reports only D34's R1b, plus one info line on the welcome's step labels.

### Human checklist
- [ ] **Review the copy before the commit:** the boards' lines, plus the variants: one way, no fares, loading, failed, the browser's last card, the new third tip and Settings' Help.
- [ ] **The cards' place and size on the headset:** beside the globe at Globe (about 20°–38° right) and at Close-up; step 4 beside the dock; the last card in the upper right.
- [ ] **The halo** on the dock's controls, and whether the dimming reads.
- [ ] **The whole tour with real pinches,** and the keyboard in step 1.
- [ ] **A fresh install on the headset:** clear the app's data (or DBG `tour_record pending`) and relaunch to see the welcome in the shelf's place.

## Globe relief (2026-11-19)

The human's request (2026-11-19), idea B2 of the Living Globe brief: "Mountains catch the light at the Globe level. At Area and Close-up the terrain rises for real, exaggerated, so the Rockies, Andes and Himalayas stand up." They asked to keep the next round, water effects, in mind, and offered the Blender MCP for mesh work. Asked, they chose:
- **the imagery:** NASA's plain Blue Marble, so the new lighting does all the relief;
- **the lighting:** relief only, so flat land and the globe as a whole stay as evenly lit as today;
- **a preview first:** heights and spacing rendered in Blender before building.

From the Blender look-dev they picked **×15** for Area and Close-up, and **the ocean coloured by depth**, after the look-dev showed the plain map's oceans near black. They approved the plan on their branch `sergio/feature/relief`.

#### D45. Relief shading on the globe, and risen terrain at the close levels (2026-11-19)
- **Data** (`tools/build_basemap.py`):
  - the plain map replaces the topography-and-bathymetry imagery in t0/t1/t2;
  - NASA's GEBCO elevation (0–6400 m) and depth (0–8000 m) images become `basemap/terrain/`, a 2048 × 1024 world grid and 32 tiles of 45°;
  - each pixel is one signed square-root code, water under 128. Steps are 18 m at 200 m and 80 m at 4,000 m;
  - the manifest's version 2 adds the terrain and a 12-stop ocean ramp, measured as today's imagery's ocean colour less the plain map's, per depth;
  - the basemap is 32.8 MB, against PERF-09's 60 MB: the plain map's tiles shrank from about 29 to 22.6 MB, and the terrain adds 9.1 MB.
- **Shading** is GlobeSurface, a Shader Graph beside MarkerFade in the renamed `globe_materials.bundle` (tools/globe_materials):
  - **land:** slopes from the terrain texture bend the normal, and shade = clamp(1 + (n'·L − n·L)): flat land keeps its colour;
  - **dark water** gets the ramp by its depth, which brings back today's blue with its shelves, ridges and trenches; sea ice stays white;
  - **the light** is fixed to the viewer, upper left, turned into the globe frame with the globe;
  - **instances:** one per surface, from a pool of three (`ecs/SurfaceMaterial`);
  - **strength:** 60 at the Globe level, 20 at Close-up (150 and 50 since "Stronger defaults" below);
  - **fallback:** without the material or the terrain the globe wears today's unlit material.
- **Patches** at Region, Area and Close-up are `:core`'s TerrainPatchBuilder, replacing CapMeshBuilder:
  - **the grid** is anchored to the globe, rows of constant latitude at 1°, 0.5° and 0.35°, so a mountain keeps its vertices when the patch is rebuilt after a drag;
  - **the frame:** built in the globe frame and hung unturned under L0Group;
  - **the rise:** ×15 its true height at Area and Close-up (×40 since "Stronger defaults" below), fading out over the patch's outer 15%;
  - **the budget:** about 10,000 triangles at Area and Close-up, so Close-up draws 22,443 with its markers.
- **Markers stand on the terrain:**
  - every dot and label, pin and the ring rise with the land under the patch, to the highest land within their reach;
  - lifts fade with the patch, so markers off it stay on the sphere;
  - a level's marker mesh is lifted in place when its patch moves; nothing is planned again;
  - picking stays on the sphere: the worst miss is about 54 km, a fifth of Close-up's pick radius.
- **Not as planned:**
  - **the code** is a square root instead of linear: the linear code's 50 m steps drew contour lines across the plains;
  - **the ocean** gets a full depth ramp instead of a shelf tint, the human's pick;
  - **the markers' lift** moves finished meshes along their normals instead of adding lift parameters to the builders: since D42 each marker vertex's normal is its airport's direction;
  - **terrain decoding** happens in `:core`, not through Android Bitmaps, which would take slots of the SDK's image pool;
  - **the shader** re-encodes the terrain's channels, because bitmap textures can only be sRGB;
  - **the route's arc** doesn't rise at its ends: its ends already sit under the patch at caps.

#### Findings
- **The look-dev** (Blender 5.2.1; docs/evidence/relief/00_lookdev.txt):
  - **head-on,** ×5, ×8 and ×15 look alike in a mono render, and the height reads in profile and in stereo;
  - **×15** puts the Andes and Tibet about 11 mm proud at Close-up;
  - **0.10° spacing** adds 0.8 mm of ridgeline for 12× the triangles, so 0.35° stays;
  - **relief 10** was faint: 20 reads well at Close-up, and 40–80 at the Globe level.
- **Bitmap textures are sRGB:** `TextureResource.create(Bitmap)` takes no TextureCreateOption, so GlobeSurface re-encodes its data channels. On the emulator, flat land reads the same with the relief on and off, so the decode is right.
- **The emulator ran at 2 FPS** (the Mac's screen stayed locked), so every SDK resource call waited about a frame:
  - `globe_ready` took 10–14 s, and Close-up's `globe_level_ready` 6–7 s;
  - the relief's own share is the material's startup load, which the globe waits for, and one more texture;
  - the headset gives the real figures.
- **A grey spot at each pole** shows with the unlit material too: the UV sphere's convergence on the imagery's first row. It isn't this round's.
- **Memory:** 266,190 KB TOTAL PSS at Close-up, up from 233,902 KB (PERF-08: 297,673 KB), and 249,961 KB at the Globe level after a visit to Close-up.
- **APK:** debug 118.0 MB, release 109.2 MB (PERF-09: 120 MB).

#### Before and after (the human's question, 2026-11-19: "can you show me a before and after? I can't really notice it")
- **Why it's hard to see:** the imagery D45 replaced already had relief shading painted in, from the same GEBCO heights. At the default strength the new lighting lands close to it, so the pre-D45 globe (91363d3, built in a separate worktree) and D45 look alike at a glance. The checks above compared D45 with `relief off`, the plain map with no relief at all, which overstated the difference.
- **What does change:**
  - the light stays upper left as the globe turns;
  - at Close-up D45's ridges are crisper than the painted ones;
  - with `relief_shade 0 150` and `relief_shade 3 50` the mountains stand out (30, 31).
- **The rise points at the camera,** so a head-on capture can't show it. In profile it does: DBG `frame_probe` turned Denver's patch past the globe's edge, where ×60 stood the Rockies up past the sphere's outline, while ×15 barely moved it (32). On the headset, Close-up's 11 mm at about 0.82 m is about 3.6 arcminutes of stereo disparity, close to the smallest a headset's pixels can show; ×40–60 would give 10–14.
- **A crash it turned up:** DBG `relief off` a second time (after `relief on`) crashed. The SDK closes a material a ModelComponent stops using (D42), and GlobeAssembler and CapGroup reused their unlit fallback. `ecs/SurfaceLook` now makes a fresh one at each switch; off, on, off, on at the Globe level and at Close-up ran in one process.

#### Stronger defaults (the human's choice, 2026-11-19: "Yes, raise them")
- **ReliefConfig:**
  - SHADE goes from 60, 25, 20, 20 to 150, 62.5, 50, 50: the human approved 150 at the Globe level and 50 closer in, and Region keeps its ratio to Area;
  - RISE goes from ×15 to ×40 at Area and Close-up. On the emulator, Delhi's Close-up patch rises 35.0 mm, against 13.1 mm at ×15 (`33_defaults_delhi.png` has old against new at every level).
- **Bounds:** the tallest terrain at ×40 stays inside every level's volume (TerrainPatchBuilderTest, unchanged).
- **Picking:** the test's worst case was 6,400 m at full rise at the patch's rim, where the feather has already taken the lift to 0. Its bound was a third of the pick radius, which ×40 broke (144 km).
  - It now measures the real worst case: the highest marker lift, feathered, at every angle out to the rim, seen from the viewer's spot. That's 132 km at ×40 and 48 km at ×15.
  - The bound is now half of Close-up's 277 km pick radius. A pinch lands on R_k and every airport within the radius is a candidate (one selects, several open the list), so the airport under the marker stays a candidate with half the radius left for the hand's aim.
  - Not fixed: a high airport near other airports may now open the list where it selected directly before. Picking against the risen terrain would fix that if the headset shows it.
- **A lift fix it turned up:** at ×40 the Pamirs rose through the labels of LBD and BHK at Close-up over Delhi, 13.4° out, near the patch's rim (`34_label_lift_fix.png`).
  - A marker's lift was feathered at its airport, while the terrain it covers on the focus's side fades less. Now the feather is taken where its reach comes nearest the focus (`TerrainLift.Stand`, `VertexStands`).
  - The trip labels also reach their own far corner when it's past the ring's halo (`MarkerLift.liftM`).
  - Markers near the rim stand a little higher. The new TerrainLiftTest case fails with the old feather and passes with the new one.

#### Done
- **The tool:** the plain map, terrain tiers, manifest v2 with the ramp, and self-test checks at Everest, Titicaca, Kansas, the mid-Pacific, the Challenger Deep and the Grand Banks, plus the water share and the 60 MB total.
- **`:core`:**
  - `terrain/`: TerrainCode, HeightField, TerrainRegion, TerrainSlopes, OceanRamp (RampStop), ReliefLight, TerrainLift and GrayPng (GrayImage);
  - `mesh/TerrainPatchBuilder` (TerrainPatch);
  - `config/ReliefConfig`;
  - BasemapManifest's terrain (TerrainManifest, TerrainWorld, TerrainTiles) and TileMath's terrain paths;
  - `ZoomGeometry.patchTransform(pose)` for globe-frame patches;
  - CapMeshBuilder and GlobeConfig's CAP_RINGS and CAP_SEGMENTS are gone.
- **`:app`:**
  - `ecs/MaterialBundle`, `SurfaceMaterial`, `SurfaceLook`, `ReliefTuning` and `MarkerLift`;
  - `data/basemap/TerrainBasemap` (TerrainSource);
  - GlobeAssembler, CapGroup, LevelDirector (`LevelLayers.lift`), MarkerLayer (`relift`), LevelMarkers, the pin, ring and label assemblers, FadeMaterial on the shared bundle, and SelectedBasemap's terrain;
  - DBG `relief`, `relief_shade`, `relief_rise`, `relief_light` and `terrain_at`, and `dump_state`'s `relief`;
  - the imagery credit names GEBCO.
- **The material:** `GlobeSurface.usda`, applied with the Spatial Editor MCP tools on a second carrier and packed into `globe_materials.bundle` (105 KB).
- **Tests:**
  - `:core` has 552 tests, 47 of them new: TerrainCodeTest, HeightFieldTest, TerrainRegionTest, TerrainSlopesTest, OceanRampTest, TerrainLiftTest, ReliefLightTest, GrayPngTest and TerrainPatchBuilderTest;
  - the terrain in BasemapManifestTest, and globe-frame patches in ZoomGeometryTest;
  - CapMeshBuilderTest is gone.

### Evidence (`docs/evidence/relief/`)
- **The look-dev:**
  - `00_lookdev.txt`: the sources, their hashes and encodings, the code, the scene, and the picks;
  - `00_lookdev_sheet_heights.png`, `_look.png`, `_globe.png` and `_spacing.png`;
  - `00_lookdev_plains_linear_vs_sqrt.png`.
- **The emulator:**
  - `02`, `03`, `10`, `11`: the Andes at the Globe level, relief on and off;
  - `04`: Close-up before the markers' lift;
  - `05`: Close-up after it;
  - `06`, `07`, `12`: rise 0 against ×15;
  - `08`, `09`, `13`: the pole, relief on and off.
- **Before and after** (La Paz):
  - `20`, `21`: the pre-D45 build at the Globe level and Close-up;
  - `22`–`25`: D45 at the same views: `22b` and `24b` with relief off, `23` and `25` stronger;
  - `30`, `31`: the Andes side by side;
  - `32`: Denver's patch at the globe's edge at rise 0, ×15 and ×60, matched frames from recordings of the turn.
- **Stronger defaults** (Delhi, through the landmark shelf, so your trip stayed as it was):
  - `33`: old against new defaults at the Globe level, Region and Close-up;
  - `34`: LBD's label at ×40 before and after the lift fix.
- **`14_events.txt`** and **`15_meminfo.txt`.**
- **Your emulator data** was backed up first and restored after each run; it matched byte for byte. The stronger-defaults run changed none of it; only `files/profileInstalled`, the install marker, changes with each install. No fares were searched, and no SerpApi, Claude or PromptLayer request was made.
- **Crashes and ANRs:** none in the D45 run. The before-and-after run found the `relief off` crash above, which is fixed. The stronger-defaults run had none.
- **Checks:** `:app:assembleDebug assembleRelease testDebugUnitTest :core:test :app:lintDebug` passed: 550 `:core` tests and 42 app tests. Lint has 0 errors; its 46 warnings are the same as before. `assembleDebug testDebugUnitTest :core:test :app:lintDebug` passed again after the crash fix, and after the stronger defaults and the lift fix: 552 `:core` tests and 42 app tests. No Compose code changed, so the design-style verifier didn't need to run.

### Human checklist
- [ ] **The new strengths on the headset:** 150 at the Globe level, 50 at Close-up, rise ×40. To compare with the old ones, use `relief_shade 0 60`, `relief_shade 3 20` and `relief_rise 3 15`.
- [ ] **The patch's edge at ×40:** high ground fades back to the globe over its outer 2° (about 3 cm at Close-up). Check that a range crossing it doesn't look cut off; a wider FEATHER is the fix if it does.
- [ ] **Pinches on high airports** at Close-up (La Paz, Cusco, Kathmandu): they should still select, or list, the airport under the dot.
- [ ] **The relief at the Globe level on the headset:** mountains catching the light as the globe turns (DBG `relief off` and `relief on` to compare; `relief_shade 0 <x>` to tune).
- [ ] **The rise at Area and Close-up in stereo:** the Andes, the Himalayas, the Rockies at ×40 (`relief_rise 3 <x>` to tune).
- [ ] **Markers on high ground:** La Paz, Quito, Kathmandu: dots and labels standing on the terrain, not floating far above it.
- [ ] **A drag at Close-up:** no terrain popping when the patch rebuilds.
- [ ] **The ocean:** the depth colours against today's look.
- [ ] **The frame rate** while turning at Close-up.

## Relief everywhere (2026-11-19)

The human's report (2026-11-19, with two emulator screenshots of the Himalayas at the globe's top edge, raised, then flat): "Why is the relief going flat around the edges of the globe? ... once territories with mountains are out of view, it goes flat again." Then: "ALL of the globe should have the relief applied at all time". In D45 only the close levels' detail patch rose: 14° round the center at Close-up, 20° at Area, faded flat at its rim. A drag carried the old patch along, and once it was rebuilt round the new center, mountains more than 14° out dropped onto the smooth sphere.

#### D46. The whole globe is terrain, at every level (2026-11-19)
- **The terrain globe** (`:core`'s TerrainGlobeBuilder) replaces the two UV hemispheres at every level:
  - rows of constant latitude 1° apart, zipped, 82,530 triangles;
  - each vertex rises by the world terrain (t0) box-smoothed over 1° (GlobeHeights) × RISE (×40) / R_E, a fraction of the radius, so L0Group's growth grows the relief with each level: Tibet about 32 mm at Close-up, 18 mm at the Globe level;
  - it's built once per globe; DBG `relief_rise <x>` builds it again.
- **The detail patch** (PatchDrape replaces TerrainPatchBuilder) is the terrain globe's own triangles round the focus, split 1, 2 or 3 times a side (1°, 0.5°, 0.33°) and scaled onto R_k:
  - it has the globe's shape exactly, BASE_SINK_M above the base, so the two can't cross;
  - the patch still brings the sharp imagery and the fine shading; the shape, and so the height, is the 1° globe's everywhere, so nothing flattens when a range leaves the center.
- **The markers** stand on the terrain globe at every level: the highest smoothed land within their footprint plus 1.5 globe cells, × RISE × R_k / R_E.
  - The lift no longer depends on the patch, so each level's markers are built lifted and rebuilt only when the rise changes; D45's per-patch relift and feather are gone.
  - The route's ends stand on the terrain too.
- **Picking** measures from each raised dot's apparent spot (GlobePicker.lift), where the line of sight from the viewer's usual place, 1.75 m in front, crosses R_k.
  - Without it, a raised dot 30° out at Close-up is pinched about 460 km off, past the 277 km pick radius.
  - GlobeSession keeps the lift for whichever picker it makes.
- **Volumes:** Region's and Close-up's grew from 0.78 and 1.04 to 0.80 and 1.06 reference meters (1.62 and 2.15 m on the device; Close-up is 2,688 dp of the system's 2,700), so long labels raised on the terrain stay inside.
- **Gone:** SphereMeshBuilder (`Hemisphere` moved to its own file), TerrainPatchBuilder, GlobeConfig's SPHERE_*_SEGMENTS, ReliefConfig's CAP_SPACING_DEG, FEATHER and LIFT_MARGIN; RISE is one value.

#### Findings
- **On the emulator,** at Close-up with the focus at (−5°, 80°), the Himalayas, about 25° out, stand up along the globe's top edge, where the human's screenshot showed them flat; at the Globe level they do too (`40_everywhere_top_edge.png`, against `relief_rise 0`). Antarctica at the bottom edge is a raised dome (`41_everywhere_antarctica.png`).
- **A pinch on Lhasa's raised dot** at Close-up over Delhi landed about 1° east of Lhasa, where the dot shows, and opened the candidate list (6 airports within the pick radius); GlobePickerTest checks the airport comes first.
- **Bounds:** with the highest smoothed land on Earth (5,474 m, Tibet's) everywhere, a long label raised at 150% passed Region's and Close-up's old volumes by up to 6.6 mm at the reference scale; La Paz's own label by 2.7 mm. Hence the volumes above.
- **Timing:** `globe_ready` 6,954–6,979 ms at 2 FPS (D45's 9–14 s); a Close-up patch 3.0–3.9 s; `relief_rise` rebuilds the globe, the patch and the markers in about 5 s.
- **Memory:** 288,685 KB TOTAL PSS at Close-up once the heap settled (PERF-08: 297,673 KB), up 22.5 MB from D45: the terrain globe's mesh and data, and GlobeHeights' 8 MB grid. Right after the build it read 307,374 KB, the mesh's garbage not yet collected.
- **Triangles:** 84,828 at the Globe level and about 106,000 at Close-up with the patch and markers, over the PRD's 40,000 guideline, as the airliner already is (D32); the headset's frame rate decides.

#### Done
- **`:core`:** `terrain/GlobeHeights`; `mesh/TerrainGlobeBuilder` (TerrainGlobe), `mesh/PatchDrape` (TerrainPatch), `mesh/Hemisphere`; HeightField's `maxWithin`; TerrainLift's static lift (`reachDeg`, `heightM`, `liftM`, `dotFootprintDeg`, `lifted`); GlobePicker's `lift`; RouteArcBuilder's end lifts; ReliefConfig's RISE, GLOBE_SPACING_DEG and PATCH_SPLITS; LevelSpecs' volumes.
- **`:app`:** GlobeAssembler (the terrain globe, `heights`, `setRise`), CapGroup (PatchDrape), LevelDirector (no relift), MarkerLift, MarkerLayer (lifted at build), LabelAssembler, RouteAssembler (`lift`), GlobeSession (`pickLift`), GlobeViewModel (DBG `relief_rise <x>`), ReliefTuning (`rise`).
- **Tests:** TerrainGlobeBuilderTest (7), PatchDrapeTest (6: the patch lies on the globe, ray-cast), TerrainLiftTest (5), two raised-dot GlobePickerTest cases, HeightFieldTest's `maxWithin`, BoundsTest with the tallest terrain globe and raised markers; TerrainPatchBuilderTest and SphereMeshBuilderTest are gone. 549 `:core` and 42 app tests.

### Evidence (`docs/evidence/relief/`)
- `40_everywhere_top_edge.png` and `41_everywhere_antarctica.png`.
- **Your emulator data** was backed up and matched after the run (only `files/profileInstalled`, the install marker, differed); the Lhasa pinch's list was cancelled, so the trip didn't change. No fares were searched, and no SerpApi, Claude or PromptLayer request was made.
- **No crash and no ANR.**
- **Checks:** `:app:assembleDebug testDebugUnitTest :core:test :app:lintDebug` passed: 549 `:core` tests and 42 app tests; lint has 0 errors and the same 46 warnings. No Compose code changed, so the design-style verifier didn't need to run.

### Human checklist
- [ ] **Mountains at the edges on the headset:** turn the Andes, the Himalayas and the Rockies out to the globe's edge at every level; they should stay up, before and after letting go.
- [ ] **The 1° shape at Close-up:** ranges are a 1° (111 km) shape now, with the fine ridges in the shading; D45's patch rose at 0.35°. Judge whether the center needs more.
- [ ] **Pinches on raised dots** away from the center (La Paz, Cusco, Kathmandu): the airport under the dot selects or tops the list.
- [ ] **The frame rate** with the 82,500-triangle terrain globe, while turning at every level.

## Living oceans (2026-11-20)

The human's request (2026-11-20), idea A1 of the Living Globe brief: "Water that moves: fine ripples, a sun glint that slides across the sea as the globe turns, deeper blue over deep water and a faint shimmer along coasts. Land stays matte." Its build note: one Shader Graph material for the sphere, a water mask, ripples from noise so they cost no image memory. Its rules: calm motion, everything still with Reduce motion on, markers win. Asked, they chose oceans only (lakes above sea level stay matte; the Caspian and the Dead Sea are water already) and a look pick. They approved the plan on their branch `sergio/feature/livingwater`, cut from main after merging the relief (PR #14).

The round went three ways:
1. **The first look** was two drifting noise layers with a glint capped so the From pin kept 1.5:1, in calm, medium and bold presets. The emulator ran at 2 FPS, so the pick came from stills (`20_pick_sheet.png`, `21_*_presets.png`); they picked Medium.
2. **"It ain't working for me. I need something more akin to water movement in a videogame."** So I built the **Water Lab** (https://claude.ai/artifact/9279JFrZSJjpU7TvaM4xQy): a WebGL preview of the real globe (the imagery, the GEBCO depths, the app's tone curve, the airport dots) running wind-driven wave trains at full frame rate, with Game, Stormy, Stylized and Today presets and sliders.
3. **"That today effect is not accurate to whats on the emulator. But the simulator with today's look is a nice effect. This time try to match that effect in the actual app."** The app now runs the lab's "Today" wave model.

#### D47. The oceans move (2026-11-20)
- **The graph** (`tools/globe_materials/GlobeSurface.usda`, the ocean branch written by the new `tools/globe_materials/ocean_branch.py`) adds a water branch, multiplied by the existing water mask (wet × dark), so land and sea ice don't change, and switched by `ocean_mode` (0 D46's surface and the graph's default, 1 the oceans, 2–5 probe taps). 219 nodes; the bundle is 168 KB.
  - **Eight wave trains** on the sphere's own east and north: four round west in the tropics (the trade winds), four round east past about 35° (the westerlies), blended by latitude.
  - **Seamless:** each fits a whole number of waves round the equator, in u and v worked out from the sphere's direction, so the globe and the patches share them and nothing breaks at ±180°.
  - **Crests:** each train's slope is exp(sin φ − 1) cos φ, flat troughs and peaky crests; a slow noise warp bends them.
  - **The look:** the waves shade the water's own colour around zero, as land's relief does, and break up a soft Blinn-Phong glint that stays put while the sea slides under it.
  - **Calm:** the waves fade at the rim (the lab's limb band), past 68° and where they'd alias (from |ddx N| + |ddy N|), and while the globe turns faster than 6°/s.
- **Motion from Kotlin:** `:core`'s OceanClock turns each train's phase in double, wrapped, at most 100 ms a step, and drifts the warp round a circle, so the inputs stay bounded and a pause holds them. GlobeViewModel keeps the ticker running while the oceans move and pushes the eight phases, the warp and the gain each frame. Reduce motion, the background, `ocean off` and `relief off` pause it (`ocean_motion`).
- **The "today" look** (OceanConfig.TODAY, mirrored from the lab): 3.5 cm waves, speed 0.25 (about 3 cm/s), height 0.12, glint 0.05 at power 89, shade 2.5. The waves are angular, so at the close levels they grow with the globe.
- **Markers win as far as the look allows:** MarkerContrastTest checks the brightest water against every marker that can sit over water through the tone curve measured on the emulator. The From pin binds at about 1.34:1, so the floor is now 1.3 (the first look kept 1.5).
- **Not as planned:**
  - **the technique:** wave trains (sums of sines) instead of the brief's noise ripples, the human's pick from the lab; noise only warps them;
  - **no shimmer or deep tint:** the lab's "Today" has neither, so the graph dropped them;
  - **the idle spin keeps the waves:** at 4°/s the shortest train twinkles past the glint at about 2.3 Hz, under the 3 Hz bound;
  - **no recordings:** the emulator ran at 2 FPS all day, so motion was checked by pixel diffs and the lab shows it at full speed.

#### Findings
- **The research** (the editor's MaterialX nodedefs and `nodeDef.json`, and the engine's shader library `shader_sdk.db`): every node the branch needs exists; the Time node is one float of the renderer's uptime (coarse at mediump, a start the app can't read), and PICO's per-eye view direction costs a matrix inverse per pixel; hence the Kotlin clock and one view direction. CLAUDE.md lists the traps (`ND_ddy_vector3` takes `y`, `ND_saturate` isn't a clamp, `ND_switch_color4` is malformed).
- **The lab against the app** (`30_lab_vs_app.png`, focus (−2°, −50°), the Globe level): the same wave crests in the glint over the Caribbean and the same shading across the sea. The app's ocean is a brighter blue than the lab's (the lab applies the measured tone curve, but reads darker); the water's colours stay D45's.
- **A first port faded every train at the shortest one's antialiasing limit,** so the waves thinned from half the disc out, where the glint sits; the limit now follows a typical train (0.8 λ), as the lab keeps its long trains (`31_wave_probes.png`).
- **The probes** (`31_wave_probes.png`): the trains westward in the tropics and eastward beyond; the weight even across the disc; the trade-wind band where it should be. At Close-up the trains run across the patch's rim with no seam (`32_closeup_waves.png`).
- **The tone curve** (`01_tone_curve.txt`): linear 0.1 … 0.9 display as sRGB 59, 98, 126, 150, 168, 181, 191, 195, 201; plain sRGB would be 89 … 243.
- **Motion** (`33_motion.txt`): over 10 s the slope probe changed 173,507 pixels with Reduce motion off and none with it on.
- **`relief off`** still draws the unlit globe and pauses the oceans (`07_relief_off_on_area.png`, the first look's run).
- **Memory** (`05_meminfo.txt`): 289,755 KB TOTAL PSS at Close-up once settled (PERF-08: 297,673 KB), 1.1 MB over D46.

#### Done
- **The material:** `tools/globe_materials/GlobeSurface.usda` (219 nodes, 46 ocean inputs), written by `ocean_branch.py`, applied with Spatial Editor's MCP tools and packed into `globe_materials.bundle`; the README documents the branch.
- **`:core`:** `config/OceanConfig` (TODAY); `ocean/OceanLook` (OceanInput, WaveTrain) and `ocean/OceanClock`.
- **`:app`:** OceanTuning; SurfaceMaterial's ocean setters (`setOceanMode`, `setOceanLook`, `setView`, `setWaves`); GlobeAssembler's view direction and `glintAt`; GlobeViewModel's clock, `syncOcean` and DBG `ocean`, `ocean_preset`, `ocean_param`, `ocean_probe`, `ocean_glint`; `terrain_at`'s `wet` and `westerly`; DebugHooksImpl's command list and `dump_state`.
- **Tests:** OceanClockTest (6), OceanLookTest (7), OceanBundleTest (2: the graph declares every input Kotlin sets, and the bundle is the graph packed) and the app's MarkerContrastTest (2). 564 `:core` and 44 app tests.

### Evidence (`docs/evidence/oceans/`)
- The wave look: `30_lab_vs_app.png`, `31_wave_probes.png`, `32_closeup_waves.png`, `33_motion.txt`, `05_meminfo.txt`.
- Shared with the first look: `01_tone_curve*.{png,txt}`, `04_events.txt`, `07_relief_off_on_area.png`.
- The first look, for the record: `00_probes.png`, `02_closeup_rim.png`, `03_pacific_off_on.png`, `06_reduce_motion.txt`, `20_pick_sheet.png`, `21_globe_presets.png`, `21_closeup_presets.png`.
- **Your emulator data** was backed up before each run and restored byte for byte after it (no file added). No fares were searched, and no SerpApi, Claude or PromptLayer request was made.
- **No crash and no ANR.**
- **Checks:** `:app:assembleDebug testDebugUnitTest :core:test :app:lintDebug` passed: 564 `:core` and 44 app tests; lint has 0 errors and the same 46 warnings. No Compose code changed, so the design-style verifier didn't need to run.

### Human checklist
- [ ] **The waves on the headset:** smooth, not stepped or blocky (`ocean_probe 2`, then `off`). Their phases reach about 1,100 radians; if the headset computes them at lower precision than the emulator, they'd show steps.
- [ ] **Against the lab:** the waves travel like the lab's "Today" (westward in the tropics, eastward beyond about 35°), the glint breaks up on the crests, and nothing flickers at the rim.
- [ ] **The glint in stereo** and the dots, labels and pins in it (DBG `ocean_glint` gives its spot; `focus` parks an airport there).
- [ ] **The frame rate** at Close-up with `ocean on` and `ocean off`.
- [ ] **Reduce motion** holds the water still.

## One sharp globe (2026-11-20)

The human's request (2026-11-20), after asking whether the globe changes resolution: "I want everything at the highest level consistently, I don't want to catch the globe changing lod as I turn it around." What they saw:
- **Before:** at Region, Area and Close-up only a disc round the focus was sharp, the detail patch (30°, 20° or 14°: imagery at 22.76, about 49 or 60 px a degree, relief at 22.76). The rest was the 4096 × 2048 base (11.4 px a degree, relief at 5.7).
- **When turning:** the sharp disc slid away, and after the drag a new patch popped in. The waves also faded out above 6°/s.

Asked, they chose full detail with a bigger app, the waves staying on while the globe turns, Xcode's TextureConverter for the compression (build time only), and the latitude limits as they were. They approved the plan; the work is on `sergio/feature/sharp-globe`, cut from `sergio/feature/livingwater` (D47 isn't merged yet).

#### D48. One sharp globe: the whole globe at full detail, at every level (2026-11-20)
- **The textures**, two KTX files in `assets/basemap/sharp/`, each with a full Box-filtered mip chain (TextureConverter 4.0, ARM ASTC, Production, repeat wrap):
  - **`earth.ktx`:** the imagery at 16384 × 8192, 45.5 px a degree. That's the SDK's single-texture limit, past what the headset resolves from 1.75 m at any level. It's sRGB ASTC 6×6 holding Display P3 colours, 79.6 MB.
  - **`relief.ktx`:** the relief at 8192 × 4096, the t1 terrain's 22.76 px a degree, everywhere. ASTC 4×4, raw: R and G the slopes (slope max 0.3), B the code. 44.7 MB.
- **The pipeline**, in three steps:
  1. `tools/build_basemap.py --sharp` writes the sources: the imagery resampled with Lanczos across ±180°, and the codes averaged like terrain/t0.
  2. `./gradlew :core:sharpRelief` runs the app's own TerrainSlopes over the codes.
  3. `--sharp-ktx` compresses both, checks them and records them in manifest version 3's `sharp` section (files, sizes, formats, gamut, mips, bytes, SHA-256).
  - The main build now writes only t0 (the fallback) and terrain/t0 (the terrain globe's rise and the markers' lift). t1, t2 and terrain/t1 are gone (352 files, 30.4 MB).
- **The app** (`ecs/SharpTextures`):
  - **Loading:** both textures load at launch, at once, on IO with `TextureResource.load(FROM_ASSETS)`, with a retry for the native loader. They're made global and kept for the app's life.
  - **The globe waits for them**, up to 8 s, while its terrain globe builds, so it never shows t0 and then sharpens. Per texture it falls back to t0: a checkout without the files draws t0, `sharp_texture_failed reason=absent`.
  - **No detail patch** (CapGroup, PatchDrape, RegionBox, TerrainRegion, the regions in the basemap sources, `GlobeEffect.RefreshDetail`): a level change is the growth, the markers' fade and the hit sphere, and no drag or fly-to rebuilds anything. The globe sits at R_k exactly (BASE_SINK_M went with the patch). GlobeSurface needs one instance, not three.
- **The relief's strength** per level is ReliefConfig.SHADE_SHARP: 125, 62.5, 50, 50.
  - Region to Close-up keep their patches' values, since the resolution is the same.
  - The Globe level's 125 matches the contrast the human chose on t0's coarse slopes (150): it's the box-mip simulation's value for the mip the emulator samples there (about 2).
  - It eases along a level change's growth (`ReliefShade`, `ZoomGeometry.progressAt`). t0's fallback keeps 150 at every level.
- **The waves no longer fade while the globe turns** (the human's choice): OceanClock's gain is gone, and `wave_gain` is set to 1 once.
- **The budgets, amended by the human's choice of full detail and a bigger app:**
  - **PERF-07:** one 16384 × 8192 imagery and one 8192 × 4096 relief texture replace the hemispheres and the region texture. The globe's 82,530 triangles plus the level's markers, with no patch: 94,750 at Close-up.
  - **PERF-08:** the app's own memory went down (below). The textures' GPU memory moved into the PICO runtime, which the headset's perf tools show.
  - **PERF-09:** `assets/basemap/` is 126 MB (was 60 MB at most); the debug APK went from 117.5 to 210.2 MB.
- **Not as planned:**
  - **The relief's slope gate:** the plan said ≤ 2 codes RMS; 4×4, ASTC's finest block, measures 2.3 (6×6 measured 5.3), so the gate is 2.5.
  - **Two colour-management fixes,** found when the first sharp globe's oceans came out darker and its land warmer than t0's (below). The imagery is encoded in Display P3 and tagged DISPLAY_P3; the sharp relief gets a remapped ocean ramp.
  - **The Globe level's strength is 125, not the plan's starting 75:** the emulator samples the relief's mip 2 there, not mip 1.
  - **Faster than planned:** the two loads run at once and the terrain globe builds meanwhile (the first cold launch, sequential, took 5.6 s).
  - **No anisotropic filtering at the limb yet** (optional in the plan): the headset should judge the limb first.

#### Findings
- **KTX in the 6.1.9 SDK:** `TextureResource.load(path, FROM_ASSETS|FROM_STORAGE, option)` reads KTX 1.1 ASTC files, both sRGB (0x93D4) and linear (0x93B0). The file's own mips are used: a probe whose mip levels are solid colours drew the same pixels with mipmap mode NONE and GENERATE_ALL (`12_mip_probe_*.png`). Both 124 MB of KTX load in 240–290 ms on the emulator.
- **The textures don't count in the app's memory:** ten probe loads (625 MB of KTX) raised the app's TOTAL PSS by 4.4 MB.
- **The emulator resolves little:** the Globe level's centre samples the imagery's mip 3 (about 6 px a degree) and Close-up's mip 2 (about 11). So the emulator can't show the new sharpness, and couldn't show the old patch's edge much either; the headset resolves 2–4× more. Outside the old patch the difference still shows (`11_pair_closeup_tibet.png`: Siberia's rivers and snow).
- **Colour management** (`31_colour_measurements.txt`). The SDK turns a Bitmap texture from sRGB into Display P3 when sampling it, and in the Shader Graph doesn't do that for a KTX:
  - **t0's relief codes were read high.** That conversion mixed t0's flat slopes into the code channel, so the old relief read deep codes as shallower: 31 as 50, 58 as 68, 0 as 38; the shore stayed at 127, so coasts didn't move. DBG `ocean_ramp_probe` read the codes back through a grey ramp.
  - **The relief fix:** the sharp relief is read raw, so the ocean ramp is remapped through `OceanRamp.legacyCode` to keep the ocean the human approved. The Atlantic matches t0's to a level: [4, 12, 41] against [4, 12, 40].
  - **The imagery fix:** sRGB values in the KTX showed land a little too saturated in the Shader Graph (the Sahara [152, 121, 79] against [148, 123, 85]). Encoded in P3 and tagged DISPLAY_P3, the graph and the unlit look both match t0 within 1–3 levels.
- **TextureConverter traps:**
  - its `--gamma_in`/`--gamma_out` flags brighten the image (the mean went from 95 to 146); `--srgb_format` alone is right;
  - its mips are filtered in gamma space;
  - `--decompressed` writes a float KTX whatever the extension;
  - an uncompressed conversion needs `--mode=Convert`;
  - `--gamut_in=sRGB --gamut_out=DisplayP3` is exact (checked against the matrix).
- **The gates** (`--sharp-ktx`):
  - the imagery: 43.7 dB against its source (through P3 → sRGB) and 2.3 levels from t0;
  - the relief: 0.153% of pixels crossed sea level, and the slope RMS on land is 2.3 east and 2.1 north;
  - the seam at ±180°: the decoded step matches the source's, for both.
- **Seams and coasts:** no line at Greenwich, near the date line (Fiji) or across the Bering Strait (`40_*`); the Aegean's coasts are unchanged (`50_*`).
- **Memory** (`70_meminfo.txt`), TOTAL PSS on the same emulator boot:
  - the Globe level: 262,420 KB, down from 302,178;
  - Close-up: 267,437 KB, down from 298,776;
  - Region 256,142 and Area 260,416.
  - No imagery bitmap is kept any more (the joined 32 MiB, the terrain's 8 MiB, the patches' regions).
- **Times:**
  - warm launches reach `globe_ready` in 1,036–1,094 ms (D47's build: about 1,900, decoding and joining JPEGs and computing slopes on the device);
  - reopening the globe takes 601 ms;
  - a level change takes 608–627 ms, the growth; with Reduce motion, 8–28 ms.
- **The emulator restarted** at 15:43, 24 s after a 24 s screen recording, with nothing in its log. Later recordings were kept to 12–14 s and it stayed up.

#### Done
- **Tools:** `build_basemap.py` (`--sharp`, `--sharp-ktx`, manifest version 3, the gates, the self-test); `:core:sharpRelief` (`core/src/test/.../tools/SharpRelief.kt`); `.gitignore` for the KTX files until they're accepted; `noCompress` `ktx`.
- **`:core`:**
  - BasemapManifest version 3: SharpTexture and SharpManifest, `readableSharpImagery` and `readableSharpRelief`, and t1 no longer required. Old manifests used to need t1; without it they silently became the placeholder.
  - BasemapConfig's sharp values; ReliefConfig's SHADE_SHARP, SHADE_WORLD and SLOPE_MAX_SHARP; ReliefShade; OceanRamp.legacyCode.
  - LevelSpec's explicit latitude limits; ZoomGeometry without the sink and the patch transform; GlobeReducer without the refresh; OceanClock without the gain.
  - Deleted: PatchDrape, RegionBox, TerrainRegion.
- **`:app`:**
  - SharpTextures; GlobeAssembler (sharp or t0 per texture, `useSource`, `showShade`); LevelDirector without patches.
  - SurfaceMaterial: per-source textures, the remapped ramp, one instance, no per-frame gain.
  - The basemap sources without regions; TerrainBasemap without its tiles.
  - DBG `basemap sharp|t0|placeholder` (live), `relief_shade` per source, `relief_data_srgb 0|1` and `ocean_ramp_probe on [lo hi]|off`.
  - EVT `sharp_texture_loaded|failed`, `globe_ready … imagery relief`, `globe_level_ready` (no `main_ms`; tris counts the globe).
  - Deleted: CapGroup.
- **Tests:**
  - **New:** BasemapManifestTest's sharp cases, SharpTexturesTest (the KTX headers, mips, bytes and SHA-256 against the manifest), SharpReliefToolTest, ReliefShadeTest, OceanRampTest's legacy cases, and ZoomGeometryTest's marker and easing cases.
  - **Deleted:** PatchDrapeTest, RegionBoxTest, TerrainRegionTest and the region, refresh and gain cases.
  - 554 `:core` and 44 app tests.

### Evidence (`docs/evidence/sharp-globe/`)
- **Before** (the D47 build): `00_before_*` (Close-up at the Alps, Tibet, the Andes and the Aegean; Region, Area, the Globe level) and `00_before_closeup_turn.mp4`, drags with the patch popping in.
- **After:** `10_after_*` at the same places; `11_pair_*` side by side; `20_after_closeup_turn.mp4` (the same drags, nothing rebuilt); `21_glint_turn.mp4` (fast drags through the glint, for you to judge).
- **Findings:** `01_events.txt`, `12_mip_probe_*.png`, `30_ocean_sharp_vs_t0.png`, `31_colour_measurements.txt`, `40_seam_*`, `50_pair_coast_aegean.png`, `60_fallback_*` (no KTX files: `sharp_texture_failed reason=absent`, t0 drawn), `70_meminfo.txt`.
- **Your emulator data** was backed up and restored byte for byte (no file added). No fares were searched, and no SerpApi, Claude or PromptLayer request was made.
- **No crash and no ANR.**
- **Checks:** `testDebugUnitTest :core:test :app:assembleDebug :app:lintDebug` passed: 554 `:core` and 44 app tests; lint has 0 errors and 44 warnings, 2 fewer. The basemap self-test passes. No Compose code changed, so the design-style verifier didn't need to run.

### Human checklist
- [ ] **No change as you turn,** at Region, Area and Close-up: no boundary and no pop while dragging and spinning.
- [ ] **Sharpness** at each level against the old build at the same focus (`git checkout sergio/feature/livingwater` and install it), especially Close-up and Area's surroundings and the limb.
- [ ] **Colours against t0** (DBG `basemap t0`, then `basemap sharp`): land and oceans should match within a level or two. If the headset manages colour unlike the emulator, they won't.
- [ ] **The relief at the Globe level:** the headset samples a finer mip than the emulator, so it may show stronger than before. Tune with `relief_shade "0 <x>"` (125 now).
- [ ] **The seams** at 0° and 180°, and the coasts up close.
- [ ] **The glint during fast drags:** the waves no longer fade.
- [ ] **The frame rate, the PICO runtime's GPU memory and the launch time** (`pico-cli perf`).
- [x] **The textures are in git** (2026-11-23, your choice, ahead of this check). Kept out until then, they never reached the Windows PC, so its headset builds drew t0 (`sharp_texture_failed reason=absent`). `.gitattributes` marks `*.ktx` binary, and SharpTexturesTest and the basemap self-test now fail without them. Every re-encode adds its full size to the history.

## Line endings on Windows (2026-11-21)

The human asked for an APK on the headset from their Windows PC. The first build there showed a globe without airports: `airports_failed reason=BAD_HEADER`. The clone has `core.autocrlf=true` and the repo had no `.gitattributes`, so git checked out every text asset with CRLF, and AirportCodec, which splits on `\n`, read the header's last column as `region\r`. The tools write LF (`newline="\n"`, and the landmark editor's binary writes); only the checkout converted.

#### D49. The app's assets and the test fixtures keep LF in every checkout (2026-11-21)
- **`.gitattributes`:** `text=auto eol=lf` for `app/src/main/assets/**` and `core/src/test/resources/**` (the SSE streams and the live captures), whatever `core.autocrlf` says; Gradle's own `gradlew` LF and `*.bat` CRLF; png, jpg, glb, usdz, bundle and jar `binary`.
- **Renormalized:** only `licenses/OFL-DMMono.txt` changed in the index, CRLF to LF (whitespace only); every other covered file was already LF there.
- **Older clones** keep their CRLF copies until they check them out again (CLAUDE.md, Commands, Gradle).
- AirportCodec still takes LF only: the file's format is DATA-01's, and it's now LF wherever it's checked out.

#### Findings
- **On the headset** (PICO OS 6.2.0, API 36, a fresh install): with the CRLF assets, `airports_failed reason=BAD_HEADER ms=102` and `hint kind=data_failed`; landmarks.json, shelf.json and the basemap manifest parsed anyway (JSON doesn't mind). With LF, `airports_loaded count=4133 t1=1151 t2=2093 t3=889 skipped=0`, `globe_ready` in 6.9 s, the tour's welcome (`tour_shown card=welcome source=launch`), and no crash or ANR.
- **The checkout:** with `core.autocrlf=true`, the 24 covered text files deleted and checked out again came back LF, and `gradlew.bat` CRLF.
- **That PC's build** has no `.env`, so fares, Things to do and Plan my trip are off there (`fares_skipped reason=no_key`).

#### Done
- `.gitattributes`; `OFL-DMMono.txt` renormalized; CLAUDE.md's Commands, Gradle (Windows).
- **Checks** on Windows (JDK 21, `.\gradlew.bat`): `:app:assembleDebug testDebugUnitTest :core:test` passed: 549 `:core` and 42 app tests. No Kotlin or Compose code changed, so lint and the design-style verifier didn't need to run.

### Human checklist
- [ ] **Other Windows clones:** after pulling, list CRLF copies with `git ls-files --eol app/src/main/assets core/src/test/resources | grep w/crlf`, and check them out again.
- [ ] **The headset build** on the Windows PC: copy `.env` there for fares and Plan my trip, then rebuild.

## Chupi, the hummingbird companion: C0 probes (2026-11-21)

The human's request (2026-11-21): "integrate an AI companion to World Hop that will help you keep track of the app context and also, aid you in exploring the app. The companion should be animated and interact with the elements in the app." First, at their request, the Tripo hummingbird's textures were detailed in Blender (outside the repo, beside the source model). The plan, approved the same day, runs in phases C0–C6, one at a time; this is C0, the probes, run on the headset (the human's choice: not the emulator).

#### D50. Chupi, a hummingbird companion that flies in the room (2026-11-21)
- **The human's choices:**
  - the name Chupi;
  - it flies anywhere in the room, so it lives in a room Stage (Mixed; Full Space while it's on), shared with D37's landmarks, since one Stage opens at a time;
  - it speaks in chirps, like a bird, with what it says in a speech bubble; never speech, and a wide range of sound expressions (below);
  - **no voice input in this version** (2026-11-21, after C0 and the engine comparison): you talk to it by typing or by tapping the suggestions in its bubble, and you call it by pinching it or with its button in the controls column. Voice is a possible later feature (Later, below);
  - it acts in the app with your OK: a fare search (which spends SerpApi searches) and anything that clears the trip ask first;
  - it reacts with motion and speaks when asked, with rare tips you can mute; the first-flight tour stays as it is.
- **The phases:** C0 probes; C1 boards and copy (where the typing field lives, the bubble, the sound list's cues); C2 the asset (clips and the chirp bank); C3 Chupi in the room, no AI; C4 talk (typing and suggestions; Claude over D38's raw HTTPS with tool use, the app's state as mid-conversation system messages); C5 acting with your OK; C6 tips and performance.
- **Chupi's sounds:** short bird sounds from Chupi's position in the room (`ObjectAudioComponent`), each expression with several variants so it never repeats exactly:
  - **talking:** chirp syllables while its words appear in the bubble, a few per word, rising at a question and brighter at an exclamation;
  - **greeting** when it appears or you pinch it, and **goodbye** when it leaves;
  - **happy** (a quick upward trill) and **excited** (a cascading trill and a flutter) when a trip is saved or a good fare shows;
  - **curious** (a rising chirp) when it asks you something, like "Search now?";
  - **thinking** (soft looping burbles) while it waits for its answer or the fares;
  - **yes** (two quick rising notes) and **no** (two falling notes) for confirmations;
  - **oops** (low and wobbly) when something fails, like a search or the network;
  - **surprise** (a sharp high peep) and **attention** (three quick chips) when it points something out or has a tip;
  - **playful** (a rapid chip-chip-chip) and **sleepy** (slow soft tweets) when you've been idle a while;
  - **the wing hum**, a hummingbird's buzz, looping while it flies: louder and higher when it darts, soft while it hovers; with a take-off whoosh and a landing flutter.

  They're built by a script into a bank of short WAVs (`tools/companion_audio/`, C2), placeholders under PH_ until recorded ones replace them. AudioPlayerController documents volume and fades but no pitch, so the variants are separate files; `Entity.playAudioStream` (live, synthesized audio) is the alternative C2 can probe. The SDK allows 40 object and ambient audio controllers per app, at most 39 playing at once, so the bank plays through a small pool. Settings gets "Chupi's sounds" to mute them.
- **The model:** the Tripo hummingbird (29k triangles, 11 bones, no clips), detailed in headless Blender: relief from its painted feathers, the gorget's scales, barbs on the flight feathers, down on the belly, a glossy black eye, metallic sheen, and a `KHR_materials_sheen` rim (PICO supports sheen; `KHR_materials_iridescence` isn't in its list). Only its images changed; the mesh, skin and bones are byte for byte the source's. It moves into `tools/companion_model/` in C2.

#### Findings (the headset, PICO OS 6.2.0; `docs/evidence/companion/00_probes.md`)
- **The room Stage** (debug-only `chupi_probe`, Mixed): `openStage` is Allowed with the headset worn and NotAllowed while it sleeps. Head tracking (`HMDTrackingProvider` in `com.pico.spatial.tracking.hmd`, which has no API page in the knowledge base; `javap`) started SUCCESS and SUPPORTED.
- **The model** (the detailed GLB at 1024², sheen 512², with two test clips; 2.2 MB) loads on IO in 217 ms (1,218 ms the first time after the install) with one skeleton root, and draws in the room, lit by it, 0.25 m across.
- **Clips** loop by default (`AnimationEvents.Looped`); `repeat(0)` plays once and fires `Completed`; a 0.3 s `CROSSFADE` back to the loop works. Blender's exporter writes constant channels as STEP, which the SDK refuses, so they're switched to LINEAR after export (constant, so nothing moves differently).
- **Code can turn a bone:** the joints are entities (`findEntity("bone_2")`), and a rotation set every frame in `PostSystemUpdate` wins over a playing clip, with the skin following: the head tipped up 35° while the wings flapped. So Chupi can look at you or at a target without head-turn clips.
- **Windows draw over Chupi:** 0.8 m in front of the globe's center, between you and it, Chupi didn't show, as the knowledge base warns. Chupi flies around windows and perches at their edges.
- **The globe in the room:** `convertPositionTo(Vector3.ZERO, stageRoot)` from the globe's root gives its center in the Stage's frame: (0.02, 1.18, −2.03) m.
- **The bubble:** `AttachmentPanelComponent` with an Android View follows Chupi, and its button took pinches. It needs an Activity context: the Application crashed it ("must be activity or system app context"); the Stage composition's `SpatialStubActivity` works.
- **Chirps:** `ObjectAudioComponent` with `AudioResource.load(name, "asset://…")` and `playAudio` played a synthesized 48 kHz WAV.
- **Head pose:** raw (−0.02, 1.55, −0.03); `root.convertPositionFrom(raw, null)` gave z −0.29. C3 settles which is right with a marker before Chupi comes near you.
- **Speech:** Android reports one recognizer (`com.qualcomm.qti.voiceai.speech`, not on-device); the microphone is granted through PICO's `PicoGrantPermissionsActivity`. With it granted, recognition fails (errors 11 and 4): the service has no speech model ("model size 0 … no existing model to use", so `initSession` fails). Android's SpeechRecognizer can't serve Chupi on this build, and Claude takes no audio, so voice would need its own engine. The human chose no voice for this version (Later, below).
- **Memory:** 307,900 KB TOTAL PSS with the globe, the tour card and Chupi. The headset has no baseline without Chupi yet; C3 measures one.

#### Done (debug builds only)
- `debug/probes/ChupiProbe.kt`: the probe Stage, `ChupiProbeStage`, and DBG `probe_chupi open|close|load|clips|play <clip> [fade_s] [once]|stop|at "x y z"|joint <deg>|joint off|convert|front|bubble|chirp|head`.
- DebugHooksImpl (the Stage, the command); `app/src/debug/assets/chupi_probe/` (`PH_chupi_probe.glb`, `PH_chirp_probe.wav`).
- **Removed with the voice decision:** the speech probe (`SpeechProbe.kt`, DBG `speech|mic|listen`) and the debug manifest's RECORD_AUDIO; their answers stay in the evidence. The build without them was installed on the headset over the probe build, and World Hop no longer lists RECORD_AUDIO there.
- **Checks** on Windows: `:app:assembleDebug testDebugUnitTest :core:test` passed (no test changed); `:app:lintDebug` has 0 errors and 49 warnings, four of them in the probe code (two `ObsoleteSdkInt` version checks and two hard-coded probe strings, debug only). The design-style verifier's script isn't in this clone (`.claude/skills/` is git-ignored), and only debug Compose changed.

### Evidence (`docs/evidence/companion/`)
- `00_probes.md` (the answers), `12_flap_in_room.png`, `13_joint_hold_while_flapping.png`, `14_joint_no_clip.png`, `15_front_of_globe.png`, `16_bubble.png`, `17_meminfo.txt`, and the event and crash logs.
- **Your headset data:** the debug build was installed over World Hop with the same key, so it was kept. During the run you picked From and To on the globe yourself. No fares were searched, and no SerpApi, Claude or PromptLayer request was made.

### Later: voice input (not in this version; the human's decision, 2026-11-21)
Talking to Chupi out loud, starting when you say "Chupi", is a possible later feature. It costs more than this version: either a bigger app or a paid speech service, plus tuning time on the headset. What C0 and the comparison found (official sources, 2026-11-21):
- **The headset can't do it on its own.** Its only `SpeechRecognizer` service (Qualcomm's) has no speech model, and Claude takes no audio, so voice needs a speech engine of its own.
- **PICO's own speech-to-text doesn't fit.** `SpeechService`, in PICO Platform Services, appears only in the knowledge base's Unity docs: a cloud service "temporarily available only in Chinese mainland", Chinese and English only, at most 60 s a take, behind PICO Developer Platform registration. The Spatial SDK documents no speech service.
- **Fully on-device** (no audio leaves the headset; the only way to listen for "Chupi" all the time): **sherpa-onnx** (k2-fsa, Apache-2.0; a JNI library plus a Kotlin API) is one runtime for all three jobs.
  - **The wake word:** keyword spotting from text, with no training, so "CHUPI" can be written as a keyword (the English KWS model, about 6 MB).
  - **Cutting out what you say:** Silero VAD, under 1 MB.
  - **Transcription:** English through a streaming Zipformer (about 42 MB). Spanish through Moonshine `base-es` (63 MB; the Moonshine Community License allows commercial use only with registration and under a revenue threshold), else Vosk `small-es` (39 MB, Apache-2.0, a second native stack, weaker accuracy).
  - **Costs:** about 110 MB of models and 19 MB of native libraries added to the APK, CPU on the headset while listening, and tuning, since no keyword model is trained on Spanish and a short invented word may trigger by mistake or be missed. It needs testing with English and Spanish speakers.
- **Hybrid** (the wake word on the headset, the sentence after "Chupi" to a cloud speech service such as Google Cloud, Microsoft Azure, Deepgram or AssemblyAI):
  - **Smaller and better:** about 25 MB added, and better accuracy in both languages.
  - **What it adds:** each request's audio leaves the headset; a new host and key; a per-minute bill; a network round trip; and an update to the privacy text. Providers and prices weren't compared yet.
  - **Rule:** room audio would never go to the cloud just to hear the wake word.
- **Ruled out:**
  - Vosk alone: its grammar drops words outside its vocabulary, so it can't spot "Chupi".
  - whisper.cpp: it pads every take to 30 s, it's slow when streaming on Android, and it has no wake word.
  - Picovoice: its engine goes online to check its AccessKey, and its free tier is ending.
  - Android's on-device recognizer: it only uses the system's service.
  - openWakeWord: English only, with non-commercial pretrained models.
- **Already known:** RECORD_AUDIO comes through PICO's `PicoGrantPermissionsActivity`, so the request should come from a moment the user expects.

### Human checklist
- [x] **The speech engine** (the C0 gate): no voice in this version, the human's decision (2026-11-21), after first choosing on-device and seeing the costs (Later, above).
- [ ] **Did you hear the chirp,** and did it seem to come from Chupi's side?
- [ ] **Chupi's size** at 25 cm across, and its lighting in your room.
- [ ] **The bubble:** readable, and placed well above Chupi.

## Chupi, C1: boards and copy (2026-11-21)

D50's second phase: what Chupi looks like and says, before any code.

#### Done
- **Boards 30–33** (`docs/ui/`; their pages `mockups/V2ChupiHello`, `V2ChupiShows`, `V2ChupiAsks`, `V2ChupiSettings`): drawn here in the V2 boards' markup and tokens, not imported from the canvas, and rendered with headless Edge (the README has the Windows command).
  - **30, hello:** Chupi right of the globe with its bubble (the first greeting, three ideas, "Ask Chupi…"), and Talk to Chupi in the column above Landmarks.
  - **31, shows a place:** "Somewhere warm in December?". Chupi points at Cancún from just outside the globe, which rings it; "Set Cancún as To" comes first.
  - **32, asks first:** Chupi set Dec 9 – 16 and asks before spending a search, with Not now and Search.
  - **33, Settings:** the Chupi group (Chupi, Chupi's sounds, Chupi's tips) and the privacy footnote.
  - **Chupi's pictures** are the detailed model rendered in Blender (`mockups/assets/chupi_hover.png`, `chupi_point.png`).
  - **Placement:** Chupi stays clear of every window on all four, since C0 showed windows draw over it.
- **`docs/prompts/companion_lines.md`** holds the app's own lines:
  - how you reach Chupi, and the greetings;
  - the suggestions for each state, and the thinking state;
  - the four confirmations (round trip, one way, start over, book) and their timeout;
  - seven failure lines and five tips with their limits;
  - the reactions, the Settings strings and `about_privacy`;
  - the 16 sounds, with what each is like and when it plays.
- **`docs/prompts/companion_prompt.md`** is Claude's side:
  - **the template:** `globehop-companion`, one system message with no variables, so the cache holds;
  - **the model:** Opus 5.5 by default, Sonnet or Haiku 5.5 allowed, at low effort;
  - **the request:** streamed, strict tools, the app's state as a mid-conversation system message after each of your messages;
  - **the snapshot's format,** 15 tools (3 of them ask you first), and the reply as JSON (`mood`, `say`, up to 3 `suggestions`);
  - **a starter system prompt,** and privacy and cost (about one to three cents a message on Opus 5.5).
- **`docs/ui/README.md`:** the four rows and the notes.

#### Open for C4
- Structured outputs with tool use in one streamed request (expected to work; confirmed on the first live run).
- Whether a room panel takes the system keyboard. If it doesn't, "Ask Chupi…" moves to the dock's panels (a C3 probe).

### Human checklist
- [ ] **Review the copy** in `docs/prompts/companion_lines.md`: the greetings, the suggestions, the confirmations, the failure lines, the tips and the Settings strings.
- [ ] **Review boards 30–33:** Chupi's places, the bubble, the column's button, the Settings group.
- [ ] **The sound list:** add or drop expressions before C2 builds the bank.
- [ ] **Chupi's model** in PromptLayer: Opus 5.5 (the default), Sonnet 5.5 (what Plan my trip uses), or Haiku 5.5 (fastest and cheapest). Then create `globehop-companion` with the starter prompt before C4.

## Chupi, C2: the model and the chirp bank (2026-11-21)

D50's third phase: Chupi's moves and sounds, each built by a script with a self-test, then checked on the headset. The app doesn't use them yet; C3 does.

#### Done
- **`tools/companion_model/`:** `build_chupi.py`, its README, and C0's `detail_textures.py` (unchanged). Blender 5.2 runs the build and the renders; plain Python runs the self-test.
  - **`app/src/main/assets/models/chupi.glb`**, 2.1 MB, from the detailed hummingbird:
    - 29,342 triangles and the 11 bones;
    - 18 clips at 60 fps: 8 loops (hover, dart, talk, listen, think, point, perch_idle, nap) and 10 one-shots (greet, happy, excited, surprise, nod, shake, droop, perch_land, take_off, preen). The README has what each is for;
    - textures of 1024 px (base color, normal) and 512 px (roughness-metal, sheen), with `KHR_materials_sheen` kept;
    - a 1-unit wingspan with the origin at the body's center, so the app sizes Chupi and turns it about its middle.
  - **The hover** sweeps the wings fore and aft at 10 Hz in a figure eight, as a hummingbird's do; dart leans into a 12 Hz beat. Perched, the wings fold back along the tail.
  - **The source** (`hummingbird_detailed.glb`) stays outside the repo: copy it into the git-ignored `tools/input/chupi/`. The GLB records its SHA-256.
  - **The self-test's clip rules:**
    - every clip keys all the bones, LINEAR, on the 60 fps grid;
    - loops end where they start, and one-shots start and end on `hover` or `perch_idle` within 2°, so cross-fades never jump;
    - no bone turns more than 120° from rest. Flips and spins are the entity's own transform in C3, since a blend between q and −q could fold through zero.
- **`tools/companion_audio/`:** `build_chirps.py` (standard library) and its README.
  - **`app/src/main/assets/audio/chupi/`:** 70 WAVs (mono, 16-bit, 32 kHz; 3.0 MB) for 26 sounds:
    - the expressions in `companion_lines.md`, with take-off and landing separate and the wing hum as a hover loop and a dart loop;
    - talking as phrases, one per sentence: short, medium or long, each as a statement, question or exclamation, with 2 files of each.
  - **`sounds.json`** lists each sound's files, their lengths in ms and whether it loops. The app will read it, so recorded sounds can replace the placeholders file for file.
  - **The shape:** loops repeat without a seam, one-shots start and end silent, and each kind is levelled to its own loudness.
- **The probe (debug builds):** `probe_chupi load chupi` loads the built model; `sound <id> [n]`, `sound all` and `sound stop` play the bank from Chupi's position.
- **`.gitattributes`:** `*.wav binary`.

#### Findings (the headset, worn)
- **The model:** `chupi.glb` loads on IO in 229 ms, at 0.257 × 0.195 × 0.223 m at scale 0.25, with one skeleton and all 18 clips.
  - Each loop fires `Looped` and each one-shot `Completed`.
  - The hand-backs to `hover` and `perch_idle` cross-fade in 0.1–0.4 s.
- **The bank:** all 26 sounds played from Chupi, one controller at a time, closed after each. `getDuration` matched every listed length.
- **No crash.** Memory: 294,411 KB TOTAL PSS with the globe and a route, the shelf, the probe Stage, Chupi and the bank loaded. C0 measured 307,900 KB with bigger textures, in another state; there's still no baseline without Chupi (C3).
- **Blender, for whoever touches the build:**
  - The glTF importer turned the armature's parent −90° about the vertical, so poses go through the armature's world matrix.
  - A skinned mesh's positions are stored in world space.
  - The importer turns key times into frames at the scene's frame rate when it imports, so the renderer sets 60 fps first. At 24 fps, the first pose sheet showed the wrong moments.

#### Checks
- **Self-tests:** `build_chupi.py --self-test` and `build_chirps.py --self-test` pass.
- **Gradle:** `:app:assembleDebug testDebugUnitTest :core:test` passed; no test changed, and no app code outside the debug probe.
- **Lint:** `:app:lintDebug` has 0 errors and 47 warnings. The probe's are its two hard-coded bubble strings from C0, debug only.
- **The headset:** installed and launched without a crash or ANR.

#### Evidence (`docs/evidence/companion/`)
- **The poses:** `23_chupi_clips.png` (22 key poses from three-quarters on) and `24_chupi_clips_side.png` (the same from the side).
- **The sounds:** `25_chirps_spectrograms.png`, each sound's first file, 0–2.2 s across and 0–12 kHz up. The left column runs greeting, goodbye, happy, excited, curious, thinking, yes, no, oops, surprise, attention, playful and sleepy; the right runs wing_hover, wing_dart, take_off, landing and the nine talk phrases (short, medium, long; statement, question, exclaim).
- **The headset run:** `26_hover_in_room.png`, `27_think_in_room.png`, `29_meminfo.txt`, `30_events_c2.txt` and `31_crash_c2.txt` (empty). The perch shot missed Chupi (you were looking down), so it isn't kept.
- **To listen on the PC:** `build/chupi_audition.wav` plays every sound in order, the loops three times (83 s, git-ignored); `build/chupi_audition.txt` says what plays when. Rebuild it with `python -I tools/companion_audio/build_chirps.py --audition build/chupi_audition.wav`.

### Human checklist
- [ ] **The sounds:** from the headset run or the audition, which sound you'd change, and whether any expression is missing. C0's question (did the chirp seem to come from Chupi's side?) applies to these too.
- [ ] **The moves:** does the 10 Hz beat read as a hummingbird on the headset? Check also the folded wings, and any move you'd add before C3 places them.
- [ ] **Still open:** C0's size and bubble checks (C3 shows both again); C1's review of the copy and boards, and the model in PromptLayer.

## Chupi, C3: Chupi in the room, without AI (2026-11-22)

D50's fourth phase: Chupi flies in the room, reacts to what you do, rests and naps, all without Claude. The bubble and talking come in C4.

#### Done
- **The room Stage is shared.** D37's `landmarks` Stage is now `room` (`ui/stage/RoomStage`, one SpatialView with the landmarks' props and Chupi). `ContainerController.openRoom(user)` and `releaseRoom(user, reason)` keep it open while the landmarks or Chupi want it (`RoomUser`), and LandmarkDirector asks for it the same way.
  - **Chupi wants it** while its switch is on, once the globe is in front.
  - **Refused** (the headset asleep), Chupi asks again every 15 s; **closed by the system**, not until the globe comes back to the front.
- **`:core`'s `companion/`:**
  - `CompanionDirector`, the reducer for what Chupi does: it flies in and greets, waits at home and points at the globe when From or To changes; it thinks while fares load, reacts to the answer, a saved trip and a landmark preview; it perches and preens after 2 idle minutes and naps after 5; it stays home and quiet during a tour card, and flies off when switched off;
  - `RoomSpots` and `Flight`: every spot and flight keeps Chupi's whole body 5° outside the globe's silhouette, since windows draw over the Stage;
  - `SoundBank` reads C2's `sounds.json`;
  - `config/CompanionConfig` holds the numbers. Its tests are CompanionDirectorTest (15), RoomSpotsTest (12) and SoundBankTest (3).
- **The app:**
  - `domain/CompanionSession` runs Chupi from the app's flows (the trip, the fares, a saved trip, the preview, the tour, the windows on the right, the globe's level), the head tracker and the frames;
  - `ecs/CompanionProp` loads the model, plays clips and is the pinch target;
  - `ecs/CompanionAudio` plays the bank through two slots, the wing hum and a mood loop;
  - `ecs/AfterCallback` (below).
- **Facing you,** up and down too: Chupi tips its body toward your eyes, 75% of the way while hovering and 40% perched, within 25° up and 40° down.
- **A softer flight sound** (the human's feedback): the wing hum was rebuilt as a hummingbird's soft whir (harmonics round a formant, low noise), and it plays only in flight and for 1.5 s after.
- **Settings → Chupi:** "Chupi" and "Chupi's sounds", both on by default.
- **The perch window** (the human's idea, 2026-11-22; it replaces the perch on the controls column):
  - **What it is:** a fixed-scale volume like the landmark preview (0.44 × 0.50 × 0.38 m), left of the globe, holding a branch (`PH_chupi_perch.glb`). It opens the first time Chupi goes to rest; the branch fades in as Chupi heads there and out after it leaves. The window stays open while Chupi is in the room, so it keeps the spot you drag it to.
  - **Chupi on it is drawn inside the window:** Chupi flies in the room to a hover 10 cm over the branch, then the window's own copy of Chupi takes over and lands on the twig. So nothing draws over it, and it moves with the window when you drag it.
  - **To leave,** the copy rises back to the hover while take_off plays, and the room's Chupi flies on from there.
  - **What sends it off:** the window closed with its window bar (Chupi carries on from where it was, home), or a globe grown over it at a closer level (Chupi leaves, and the window closes so it opens beside the bigger globe next time). A zoom that leaves it clear, or a window opening on the right, doesn't move a resting Chupi.
  - **`tools/companion_model/build_perch.py`** (Blender) builds the branch: a wooden base with moss, a curved trunk, a thin twig with leaves and a fuchsia, mirrored so the flower faces away from the globe, and a `perch_point` node where Chupi's feet go. 3,208 triangles, 88 KB, plain colors; its self-test checks the size, the bounds, the materials and the node.
  - **Chupi's height on the twig:** its belly is 4.1 cm under its center (measured in Blender in perch_idle), so the center sits 4.2 cm over the twig. The bar perch's 6.5 cm came from a misread pivot.
  - **Its place:** `Placement.left(globe, 100 dp)`, so its middle lands about 30° left at the Globe level, clear of the controls column (whose outer edge is about 24° left). Settings opens above it while it's open.
  - **`platform/WindowSlot`** opens and closes it with RightSpots' rules for one window (WindowSlotTest).
- **Flights over the globe:** a flight's clock angle unwraps so it passes over the globe, never under it past the dock (`Flight.overTheTop`); the perch window sits at a clock near ±180°.

#### Findings (the headset, worn, before the perch window)
- **An ANR** (the human: "It crashed"): `AudioPlayerController.close()` inside `AudioEvents.PlaybackCompleted` deadlocked the main thread; its `runBlocking` waits on the SDK's thread. Clip, sound and landing work in answer to SDK events is now posted after the callback (`AfterCallback`).
- **No clips** (`chupi_loaded clips=0`) when the model was added under a disabled entity: Chupi hides by scale.
- **The head tracker** reports zeros right after it starts; Chupi waits for a real reading (at most 3 s) before it appears. The head its spots are planned from moves only when you move 25 cm, so turning your head doesn't move Chupi, and a spot that drifted is measured from where Chupi is (the headset logged 0 m flights every few seconds).
- **A pointing hold** was lost when a spot moved mid-hold; it's kept now (a test covers it).
- **The globe drew over Chupi** wherever their outlines met, as windows do over the Stage. The human chose to keep the room Stage, with Chupi kept outside the globe's outline (5°, since 3° still clipped it).
- **The bar perch didn't hold:** Chupi landed mid-bar or behind it at every correction (`43_perch_step1–4`, `44`–`47`). An Augment follows your view by default (`followViewpoints = ViewPoint.All`), so the bar's top edge moves with your head, and a SpatialView in the bar gave a constant point about 1.9 m off when converted into the room. Hence the perch window.
- **Memory:** 302,658 KB TOTAL PSS with Chupi on and 315,297 KB with it off, in different states (`39`, `40`); the numbers move by 30 MB or more between runs, so there's no clean baseline yet.

#### Checks
- **Gradle:** `:app:assembleDebug testDebugUnitTest :core:test` pass (app 48 tests, core 584, 2 skipped: the sharp textures aren't on this PC); `:app:lintDebug` passes.
- **Self-tests:** `build_perch.py --self-test`, `build_chupi.py --self-test` and `build_chirps.py --self-test` pass.
- **Not run:** the design-style verifier (its skill folder is git-ignored and isn't on this PC; the perch window has no 2D UI), and the perch window on the headset (the human was away; the build isn't installed).

#### Evidence (`docs/evidence/companion/`)
- **The headset runs before the perch window:** `32_c3_home.png`, `33_c3_called_perch.png`, `33_c3_near.png`, `34_c3_point.png`, `35_c3_home_right_free.png`, `36_c3_home_left_busy.png`, `37_c3_perch.png`, `38_c3_nap.png`, `39_meminfo_chupi_on.txt`, `40_meminfo_chupi_off.txt`, `41_events_c3.txt` and `42_crash_c3.txt` (empty).
- **The bar perch attempts:** `43_perch_step1–4.png`, `44_perch_now.png`, `45_perch_anchor.png`, `46_perch_globe_level.png` and `47_perch_region_level.png`.
- **The branch** (Blender renders): `48_perch_branch.png`, and Chupi on it in perch_idle, `49_perch_chupi_q34.png`, `50_perch_chupi_front.png` and `51_perch_chupi_side.png`.

### Human checklist
- [ ] **Install and run** (the headset worn): `adb install -r app\build\outputs\apk\debug\app-debug.apk`, then launch World Hop. Pinch Chupi: the perch window should open left of the globe, the branch fade in, and Chupi land on the twig.
- [ ] **Its place:** is the perch window clear of the controls column and the globe? If not, `UiConfig.PERCH_WINDOW_GAP` moves it.
- [ ] **Sitting:** do Chupi's feet sit on the twig, in front of nothing? (`PERCH_LIFT_M`, 4.2 cm, sets the height.)
- [ ] **Moving it:** drag the perch window by its window bar with Chupi on it. Chupi should move with it and keep facing you.
- [ ] **Leaving:** pick a From: Chupi rises off the branch and flies to the globe over the top, and the branch fades. Is the swap between the window's Chupi and the room's visible?
- [ ] **Zoom to Close-up** with Chupi on the branch: it should leave if the globe covers the window, and the window close.
- [ ] **Still open:** the hum (is it soothing now?), Chupi's size, and C0–C2's open checks.

## Chupi, C3: the headset's feedback, round 2 (2026-11-23)

The human ran the perch window build and reported four things. The headset restarted after the run, so its log was gone (it starts at 02:19); each fix comes from the code and the knowledge base.

#### Done
- **"Chupi still flies in front of the left side bar":** the controls column is now part of what Chupi keeps outside, like the globe. `:core`'s `Panel` and `RoomSpots.outline` turn its corners in the room into an outline seen from your head, and every spot and flight keeps Chupi's body 5° outside it. The footprint is generous (0.6 m tall) because the column turns to face you and sat higher on the headset than the layout said. The tour's cards now count as holding the right side, and Settings the left (home goes right, or above the globe when both sides are held).
- **"When zooming in, Chupi flies left to right":** each level change re-planned the spots round the bigger globe, and a perch the bigger globe covered sent Chupi home across the globe. Now `CompanionPlan` plans round the deepest level's globe and the column at every level, so nothing moves on a zoom (and the level no longer sends `Moved`). Home is about 38° off the globe's middle: 33° right and 9° up from your seat, or 29° left and 14° up while windows hold the right. The pointing spot leans 15° toward the top (it was 24°).
  - The perch window now opens far enough left that Chupi on its twig clears the Close-up globe and column: about 35° left of your seat, 0.53 m beside the Globe level's volume (0.16 m beside Close-up's). `perch_window_spot gap_m volume_m` logs it. A perch window you move nearer the globe still works until a zoom actually covers it.
- **The keyboard closes by itself:** after a pick from the suggestions, a recent search, a globe pick while typing, and on the keyboard's enter key (an unpicked query keeps its suggestions to pinch). `keyboard_closed reason`.
- **"Pinch and the fingers aren't being properly detected":** what's known so far:
  - **Never logged:** no headset run has ever logged a real pinch on Chupi. Every `chupi_tap` in the evidence is `source=debug`, and C0's probe never logged `probe_chupi_tap`.
  - **The target matching is fine:** the SDK's `TargetEntity.hit` matches by identity down the entity tree, as the preview's drag does on the headset. Chupi now uses `TargetEntity.hit(holder)`, as the docs do.
  - **The likely causes:**
    - Windows: the globe's volume reaches about 28° off its middle at the Globe level (47° at Close-up), and the knowledge base doesn't say whether a window's box takes a pinch before the room's entities.
    - Feedback: Chupi had no hover highlight, so you couldn't tell when it was targeted.
  - **What changed:** Chupi now has the system's hover highlight, and the room and the perch window log every press and release they receive, and what it hit (`chupi_input view event kind hit`). The next run tells which cause it is.

#### Checks
- `:app:assembleDebug testDebugUnitTest :core:test :app:lintDebug` pass: app 48 tests, core 588. The new tests are RoomSpotsTest's `spotsAndFlightsKeepClearOfTheControlsColumnAtEveryLevel`, `aSpotDoesntDependOnTheLevelShown`, `withWindowsOnBothSidesItWaitsAboveTheGlobe` and `thePerchWindowOpensClearOfTheDeepestLevel`.
- Installed on the headset, not run.

### Human checklist
- [ ] **The column:** does Chupi stay clear of the controls column wherever it waits and flies? Check with the shelf open at launch, when Chupi waits upper left.
- [ ] **Zooming:** zoom in and out with Chupi at home and on its perch: it should stay put.
- [ ] **The perch window's spot:** about 35° left, clear of the globe at Close-up. Is it too far out?
- [ ] **The keyboard:** type a city and pick a suggestion, then type an IATA code and press enter: the keyboard should close both times.
- [ ] **Pinching Chupi:** look at Chupi (it should highlight) and pinch it, in the room and on its perch, at the Globe level and at Close-up. Then send me the log (`adb logcat -d -s GlobeHop`, or ask me to pull it) before the headset restarts. If pinches fail on the app's windows too, turn Chupi off (the room Stage closes) and try again: that tells whether Full Space is involved.

## Chupi, C3: the headset's feedback, round 3 (2026-11-23)

The human: Chupi still first goes to a spot in the middle of the left bar, and it never goes to rest. This time the log was still on the headset (a 3-minute run, 02:54–02:57).

#### What the log showed
- **The first spot:** Chupi appeared and flew home at 02:54:13, but the globe was ready only at 02:54:15. So its spot was planned from a guessed globe position (the head plus C0's 0.37 m down, 2.03 m ahead) with no column to avoid. Once the globe existed, the next tick moved it 0.44 m.
- **The head:** `chupi_head raw=-0.002,1.590,0.002 stage=-0.002,1.590,-0.254`. The tracker reports the world's frame, and the knowledge base converts it into the room's root (`root.convertPositionFrom(position, null)`). Chupi planned from the raw one, 25 cm off.
- **Never resting:** Chupi re-flew home three times in 3 minutes: 0.44 m when the globe appeared, 0.06 m after a zoom, 0.40 m later. Each arrival restarted its 2-minute idle clock, so it never perched.
- **No pinch reached the room** (no `chupi_input` at all), but it isn't clear the human tried one this run.

#### Done
- **Not before the globe:** Chupi waits for the globe to be built and in the room before it appears. Without the globe there's no geometry, so no spot is ever planned from a guess.
- **The head** is converted into the room's frame, as the knowledge base does.
- **Resting:** a re-flight keeps the idle clock (only what you do restarts it). Chupi re-flies only when its spot moved 20 cm, or it's now closer than 2.5° to the globe or the column (`chupi_drift spot m clear_deg`). It perches after 60 s idle at home (it was 2 minutes).
- **Tests:** CompanionDirectorTest's `aReFlightKeepsTheIdleClockSoItStillGoesToRest`. Gradle builds, tests (app 48, core 589) and lint pass. Installed on the headset.

### Human checklist
- [ ] **The first spot:** from launch (the shelf on the right, so home is upper left), does Chupi fly straight to a spot clear of the left bar?
- [ ] **Resting:** leave Chupi a minute: it should fly to its perch window, land and preen, and nap after a few more minutes.
- [ ] **Pinching:** pinch Chupi once while it waits, and once on its perch. Then ask me to pull the log.

## Chupi, C3: the headset's feedback, round 4 (2026-11-23)

The human, after a fresh install: "Chupi now goes to the left … The second position it goes to is the desired initial position." The log (`53_events_round3.txt`) showed why:
- Chupi flew in to its right spot.
- The tour's welcome card appeared during that flight. Round 2 had made the tour's cards count as holding the right side, so the next tick moved Chupi 1.55 m to the upper left.
- It also came in from the far upper left whichever side its home was, so it crossed over the globe first.

#### Done
- **The tour's cards no longer hold the right side.** The welcome is 0.50 × 0.41 m right of the globe at its middle height; its top is about 7° under your eyes, and Chupi's body at the right spot stays above +3°. So Chupi stays at its right spot through the tour.
- **Chupi comes in and leaves beyond its home's side** (`RoomSpots.awayClockDeg`, RoomSpotsTest's `itComesInFromItsHomesSideNeverAcrossTheGlobe`).
- **Checks:** Gradle builds, tests and lint pass. Installed over the fresh install, whose tour is still pending, so the next launch shows the welcome again.

### Human checklist
- [ ] **From launch:** with the welcome card showing, Chupi comes in from the upper right and stays at its right spot.

## Chupi, C3: the headset's feedback, round 5 (2026-11-23)

The human: "When starting, Chupi goes too close to the tutorial's first menu. Can you move Chupi a bit to the right, so that it doesn't go through the text? As well, when Chupi is resting, it doesn't position itself on the perch … it is cut out in half." The log of that run is `54_events_round4.txt`.

#### What the log showed
- **The welcome card:** Chupi stayed at its right spot through the tour, as round 4 meant. Worked out from C0's seat, that spot is 33° right and 9° up, above the card's right half (the card reaches 32° right, its top 6° under your eyes). The plan didn't know the card was there.
- **The perch:** the hand-off ran (`chupi_perch state=in feet=0.000,-0.037,0.000`, the twig's point), but the log can't say where Chupi drew or what cut it. The headset was asleep, so there's no screenshot yet.
- **Pinching:** a gaze pinch on the perched Chupi arrived, press and release, both on Chupi, 166 ms apart (`chupi_input view=perch … hit=chupi`). The SDK's tap gesture didn't fire, so no `chupi_tap`.

#### Done
- **The tour's card is a panel Chupi keeps clear of.** The card reports where and how big it's drawn; Chupi plans round it as it does the column, and while a card shows its right spot is lower on the ring, so it waits beside the card's right edge: about 41° right and 6° up, instead of 33° right and 9° up over the card.
- **Pinching Chupi works from the events that arrive:** a press on Chupi released within 600 ms in the same view is the tap (`chupi_tap source=pinch view kind ms`). The SDK's tap detectors are gone from both views.
- **The perch:** once Chupi settles, the log says where its copy draws in the window (`chupi_perch state=landed body min max inside`), against the window's 0.44 × 0.50 × 0.38 m box.
- **Checks:** Gradle builds, tests (core 592, app 48) and lint pass. The design-style verifier isn't on this PC. Installed on the headset.

#### The cut in half, found (07:51, the human wearing the headset)
- **The log:** `chupi_perch state=landed body=0.000,0.005,0.000 min=-0.096,-0.327,-0.076 max=0.080,-0.179,0.127 inside=false`. Chupi's body was placed at the window's middle, but it drew 0.25 m lower, across the window's floor (−0.25 m).
- **The screenshot** (`55_perch_cut.png`): the branch where it belongs, and Chupi on its wooden base, half under the floor.
- **The clips** move the root bone only a few centimetres (the GLB's keys), so they aren't the cause.
- **The cause:** `chupi.glb`'s top node carries the build's centering translation, (−0.0098, −0.3293, 0.0332) model units. The app scaled that entity to 0.25 in place, and an entity's scale doesn't scale its own translation. So Chupi drew at 0.75 × that offset: (−0.007, −0.247, +0.025) m, the measured (−0.008, −0.247, +0.026).
- **It was everywhere:** in the room Chupi has drawn 25 cm under every spot planned for it since C3, about 11° low at 1.3 m, with its pinch collider in the air above it. That fits Chupi on the welcome card's text (planned 9° up, drawn about 2° down, the card's top 6° down) and over the left bar's middle in rounds 2 and 3.
- **The fix:** the scale goes on a parent of the loaded model (`CompanionProp`'s scaler), so the translation scales too.

#### Checked on the headset (08:01–08:03, `57_events_round5.txt`)
- **The welcome card:** the card reported itself (`chupi_card state=shown align=center_left w_m=0.50 h_m=0.41`), Chupi moved 0.26 m to its spot beside it, and the screenshot shows it upper right of the card, clear of its text (`57_welcome_beside.png`).
- **The perch:** `chupi_perch state=landed body=0.000,0.005,0.000 min=-0.123,-0.080,-0.080 max=0.126,0.067,0.096 inside=true`: Chupi draws on the twig, inside the window. The human was looking elsewhere, so there's no screenshot of it.
- **Pinching:** a real pinch in the room sent Chupi to its perch (`chupi_state at=perch … event=Tapped`), and 16 pinches on the perched Chupi each logged `chupi_tap source=pinch view=perch` (66–144 ms). A tap on the perch does nothing visible yet: the bubble it's meant to open is C4.

### Human checklist
- [ ] **The perch:** Chupi sits on the twig, whole (the log says so; look at it).
- [ ] **The room:** Chupi flies at the spots planned for it, now 25 cm higher than before, clear of the left bar.
- [ ] **Pinching:** pinch Chupi while it waits, and on its perch. It should go to its perch, or come off it.
- [ ] **The perch:** wear the headset while Chupi rests and tell me, so I can take a screenshot of the cut.

## Chupi, C3: a softer look-at glow and a textured perch (2026-11-23)

The human: "make Chupi glow less when the user is looking at it … make the twig's textures feel more in line with the design of Chupi … or give me a prompt so I can generate it with Tripo."

#### The glow
- **What PICO allows:** `HoverEffectComponent` has no settings (knowledge base, and `javap` of 6.1.9: only a no-argument constructor), and the SDK reports no gaze on an entity. So the glow can't be dimmed; the app can only choose which mesh the system lights.
- **The human's choice:** a faint ring lights up instead of the bird. `CompanionProp.halo` is a thin white annulus round Chupi's body (0.140–0.147 m, 10% opacity, double-sided PBR), in the plane Chupi faces. It carries the collider, the interactable flag and the hover effect, so only the ring glows. DBG `chupi_halo <0..1>` tunes its opacity live.

#### The perch
- **Baked textures:** procedural materials baked into one 1024 px color map (with ambient occlusion) and one normal map: bark with grain, cracks and a little lichen, a log-slice base with rings, clumpy moss, leaves with a midrib and veins, mottled petals. 3,560 triangles, 385 KB (`58_perch_textured_q34.png` with Chupi, `58_perch_textured_front.png` alone).
- **Tripo:** Chupi came from Tripo, so a Tripo perch would match it best. `docs/prompts/chupi_perch_tripo.md` has the prompt (image to 3D from the front render, or text to 3D), the settings, and the steps to bring the model in.
- **Missing clips, once:** the first build with the ring, launched while the headset slept, logged `chupi_loaded ms=1547 clips=0` (every clip missing; the build before found all 18 in 160 ms). It added the ring, whose mesh is built off the main thread, between attaching the model and reading its skeleton. The skeleton is read first again; whether the sleep or the order caused it, the next worn run's `chupi_loaded` line will tell.
- **Checks:** Gradle builds, tests and lint pass; the perch's self-test passes.

#### On the headset (08:47, `59_events_ring.txt`)
- **Clips:** `chupi_loaded clips=18` for the room's Chupi and the perch's copy, with the skeleton read before the ring is added.
- **Pinching the ring:** a pinch in the room sent Chupi to its perch, and pinches on the perched Chupi logged `chupi_tap source=pinch view=perch` (66–297 ms). The ring's collider takes them as the body's did.
- **The perch:** Chupi sits whole on the twig (`chupi_perch state=landed … inside=true`; the bounds now include the ring, ±0.147 m). In the room's dim, warm light the perch reads darker than in the render, its bark and moss textured (`59_ring_perch_headset.png`, `59_ring_perch_crop.png`).
- **The ring** shows as a faint circle round Chupi. A still can't say when the system lights it; that's the human's call.

### Human checklist
- [ ] **The glow:** look at Chupi: only a faint ring round it should light up. If the ring is too faint or too strong, tell me and I'll set `chupi_halo`.
- [ ] **The perch:** the bark, base, moss and leaves read as textured beside Chupi.
- [ ] **Tripo (optional):** generate a perch with the prompt and put the GLB in `tools/input/chupi/`.

## Chupi, C3: a slimmer perch, leaves on stalks (2026-11-23)

The human: "The mesh of the twig, specifically where the leaf connect doesn't look natural … the branch feels too big. It should be smaller."

#### Done
- **Slimmer:** the trunk, the twig and the side twigs are 20–30% thinner (the twig 4.2 mm under Chupi's feet, was 5.5; its top stays on `perch_point`, so the app doesn't change).
- **Leaves on stalks:** every twig narrows to a fine tip instead of a capped stump, and each leaf grows out of it on a 9 mm stalk shaded from olive-brown to green. The flower hangs from the side twig itself on a thin red stalk; before, a thick brown stalk poked out beside the twig.
- **The texture atlas** (found on the way): Smart UV Project cut the thin twigs into strips a texel or two wide, which took the flower's pink when the texture was sampled small, and a wider angle made bright streaks. Tubes now keep Blender's own along-and-around unwrap, scaled to meters, every island shares one texel density, and the build stops on any overlap.
- **Renders:** `60_perch_slim_q34.png`, and the leaf joins in `60_perch_leaf_join_side.png` and `60_perch_leaf_join_tip.png`. 3,608 triangles, 402 KB; the self-test passes.
- **On the headset** (09:04, `61_events_slim_perch.txt`): both copies of Chupi loaded all 18 clips, the new perch loaded with its `perch_point` where the app expects it (`perch_loaded … node=-0.000,-0.036,0.000`), and Chupi landed on the twig inside the window (`chupi_perch state=landed … inside=true`). The human: "This is good."

### Human checklist
- [x] **The leaf joins:** the leaves grow out of the twig tips naturally, and the branch no longer feels too big (the human, 2026-11-23).

## Chupi, C4: a simple trip-planning chat (2026-11-23)

D50's fifth phase, made simpler at the human's request: "The bird would have a simple chatbox so I can add questions and have it reply to me. The system prompt should be in prompt layer and use the claude platform … the system prompt should only focus on helping you figure out what kind of trip you should plan. This initial phase should not introduce the first time user experience. Just prompt and replies tailored to trip planning." The canvas's "Chupi — first-time experience" row (hello, where from, what you love, when, three picks, a closer look, asks before searching) set the prompt's conversation; its screens wait for later.

#### D50, C4: the human's choices (2026-11-23)
- **The chat:** a box on the bird. You type a question and Chupi replies; the prompt only helps you work out what kind of trip to plan.
- **The prompt** lives in PromptLayer (`globehop-companion`, label `prod`), and the answers come from the Claude API, with the two keys Plan my trip uses.
- **The model:** Claude Sonnet 5.5 by default.
- **What Chupi is told:** only today's date goes with your questions, so Chupi asks where you fly from.
- **Not in this phase:**
  - the first-time experience;
  - C1's 15 tools and confirmations (C5), Claude-written suggestion chips and moods;
  - the Talk to Chupi button, the tips (C6) and voice.

#### Done
- **`:core`'s `companion/chat/`:**
  - **`ChatTemplates`** (the template's rules):
    - one system message, no variables, Anthropic chat only;
    - Sonnet 5.5 or Haiku 5.5, else Sonnet 5.5 (`chupi_model_substituted`);
    - effort low to high, else low; 256–2,048 max tokens, else 1,024.
  - **`ChatRequest`** (the body):
    - the prompt as one cached block;
    - thinking off: `between_tools` on Sonnet 5.5, `disabled` on Haiku 5.5;
    - the effort; no tools, structured output or fallbacks.
  - **`ChatConversation`:**
    - append-only;
    - the date as a mid-conversation system message after the first question and on a new day;
    - a failed question dropped with its date message;
    - a fresh start after 30 answered questions or 30 idle minutes.
  - **`ChatTrouble`:** Plan my trip's failure reasons sorted into C1's lines.
  - **`TalkPhrases`:** a reply's finished sentences as C2's talk phrases, found as it streams.
  - **`config/ChupiChatConfig`** holds the numbers.
  - **`ClaudeStream`** adds the text so far and the cached input tokens.
- **The network** (`data/companion/`, a fourth network package, same hosts):
  - `ClaudeChatSource`: Plan my trip's `PromptLayerSource` (now with its EVT name) and `ClaudePlanner` (now with `stream(body, onText)`; its plan requests are unchanged), with one retry for an overload before any text.
  - `AppContainer.companionChat()` is null without both keys.
  - `.env`'s optional `PROMPTLAYER_COMPANION_NAME` and `PROMPTLAYER_COMPANION_LABEL` name another template.
- **Chupi's behaviour** (`CompanionDirector`):
  - a call from the room flies Chupi to its perch and opens the box as it lands, and a pinch on the perch toggles the box;
  - while the box is open, Chupi stays on the perch, awake, and reacts with a sound only;
  - the perch window closing, a covering globe, a tour card, Chupi turned off or the room going all close it;
  - the thinking burble plays while it waits for the first words.
- **The chat session** (`domain/ChupiChat`, app-scoped):
  - the transcript, the requests on the app's scope, the reply shown as it streams, and a chirp per sentence queued back to back by each phrase's length (`CompanionAudio.longestMs`);
  - an oops for a failure;
  - closing the box doesn't stop an answer;
  - Settings opening closes the box (it opens above the perch).
- **The box** (`ui/volumes/perch/ChatBubble`, boards 30 and 32 without the chips):
  - an Augment of the perch window, above it, focusable so its field takes the keyboard (as the dock's does), glass off, the dark panel, at DOCK_SCALE;
  - its content: "CHUPI" with the chirp mark (`ic_gh_chirp`), a close button, the greeting, your questions as pills (`chatYou`) and Chupi's replies, three bouncing dots while it thinks, and `Ask Chupi…` with Send (`ic_gh_send`);
  - Send or the keyboard's enter key sends and closes the keyboard (`keyboard_closed reason=chat_send`);
  - without both keys it says it can't chat instead of showing the field.
- **Settings and privacy:** the Chupi group's footnote (`chupi_privacy`, a footnote slot added to Settings' groups), and `about_privacy`'s new sentence.
- **The docs:**
  - `docs/prompts/companion_prompt.md` is the simple chat's contract and its prompt, with C1's tools under "Later";
  - `companion_lines.md` marks what C4 uses;
  - `core/src/test/resources/promptlayer/template_globehop_companion.json` holds the prompt in PromptLayer's shape.
- **Debug builds:**
  - `debug/FakeChupiChat`: the canvas's conversation as canned replies, streamed a word at a time;
  - DBG `chupi_chat open|close`, `chupi_ask "<text>"`, `chupi_chat_reset`, `chupi_field_focus`, `chupi_chat_source fake|fake slow|real|off`, `chupi_chat_fail <reason>` and `chupi_capture on|off`;
  - `dump_state` adds `chupi_chat chupi_chat_source chupi_turns chupi_answering`.

#### Findings (the emulator, fake answers)
- **The real path runs on the emulator:**
  - the room Stage opens and Chupi shows;
  - DBG `chupi_chat open` (a call) flew it to the perch;
  - the window's copy landed on the twig (`chupi_perch state=landed … inside=true`);
  - the box opened (`chupi_chat state=open reason=pinch`, 420 × 222 dp, 0.44 × 0.23 m).
- **Typing with key events:** the field took the keyboard in the perch window's Augment (C1's open question, settled on the emulator; the headset confirms it).
  - The question went out (`chupi_asked turn=1 chars=19`), the burble played and the keyboard closed.
  - The first words came at 602 ms (the fake's 600), and two chirp phrases played one after the other.
- **Fixed on the way:**
  - **The newest lines stayed out of view.** A bottom-up lazy list keeps the line you were looking at in place when new ones arrive, so the fourth reply never showed. The box now scrolls to the newest line whenever one arrives or grows.
  - **The placeholder was barely readable.** The field's default placeholder on the dark panel was too faint, so it's now board 30's light grey (`onPanelSecondary`).
- **The rules held:**
  - a reaction while chatting was a sound only (`chupi_sound id=curious`, no flight);
  - a pinch on the perch closed the box, and another greeted and reopened it;
  - Settings closed it (`reason=settings`);
  - closing the perch window closed it (`reason=perch_gone`);
  - three failures in a row (offline, overloaded, declined) showed their lines and chirped oops, and the next question was answered as turn 1, since failed questions never entered the conversation.
- **The box's height:** with a long conversation it reaches 420 × 462 dp (0.44 × 0.48 m) over the 0.50 m perch window (`CHAT_LINES_MAX_HEIGHT`, 300 dp of lines). The headset judges it.
- **Captures:** the perch window opens about 35° left, outside the emulator's camera. DBG `volume 0.25` with `perch_spot right` put it beside the small globe, in view. `above` put the box above the frame, and `below` put it behind the dock. A capture lags the scene by up to about 10 s.

#### The live run (2026-11-23, the emulator; the human: "Create it and test")
- **The template:** created through PromptLayer's publish API (`POST https://api.promptlayer.com/rest/prompt-templates`, the key read from `.env`, never printed):
  - `globehop-companion` version 1, released at `prod`, with the prompt from `companion_prompt.md` byte for byte and model `claude-sonnet-5-5`;
  - fetched back the app's way (`template_live_companion.json`), a chat template whose one message is the system prompt.
- **PromptLayer serves its model as `claude-sonnet-4-6`,** though the publish answer said `claude-sonnet-5-5`, with no warning; Plan my trip's template behaves the same (D38). The app logged `chupi_model_substituted from=claude-sonnet-4-6 to=claude-sonnet-5-5`, as designed.
- **Five questions** through Claude (`chupi_chat_source=network`, the build's keys), the canvas's conversation:
  1. "Help me pick a trip": *"Chirp! Happy to help you pick one. First things first: where would you be flying from?"*
  2. "From Tijuana": what you love on a trip, with the prompt's list.
  3. "Cities, food and history": when, and for how long.
  4. "March or April, for a week": Oaxaca, Lisbon and Kyoto with their seasons; Kyoto fits best for the cherry blossoms, "though bloom dates shift each year".
  5. "Tell me more about your first pick": Oaxaca's food and ruins, and "check when [Holy Week] falls in 2027": it reads the date message.
- **Every answer:** Sonnet 5.5, `end_turn`, only a text block (thinking off), first words in 450–964 ms, the whole answer in 0.9–2.3 s.
- **The cache:** the first request wrote the 603-token prompt to the cache (`cache_creation_input_tokens=603`); each later one read it (`cache_read=603`). Billed input grew with the conversation: 30, 69, 143, 193 and 364 tokens. Output was 29–167 tokens.
- **Cost:** about 0.8 cents for the five at Sonnet 5.5's prices, roughly 0.16 cents a question.
- **Longer than the prompt asks:** the picks and the follow-up ran 439 and 452 characters in two paragraphs, over the prompt's "under 300 characters". The box shows up to 1,000; the prompt can be tightened in PromptLayer without a build.
- **Kept as fixtures** (message ids replaced with `msg_fixture`, PromptLayer's ids nulled):
  - `core/src/test/resources/promptlayer/template_live_companion.json`;
  - `claude/stream_live_chupi.txt` (the first answer) and `claude/stream_live_chupi_picks.txt` (the picks);
  - `LiveChatTest` checks the substitution, the tokens, the cache and the chirp phrases.
- **Your emulator data** was backed up before the run and restored byte for byte after it; the capture folder was removed.

#### Checks
- **Gradle:** `:app:assembleDebug testDebugUnitTest :core:test :app:lintDebug` pass: core 623 tests (31 new, `LiveChatTest`'s 3 with the live run), app 48. Lint has 0 errors and 46 warnings; the only one in a changed file is the old unused `tagline`.
- **The design-style verifier** reports only the R1b error D34 accepts (`GlobeHopTheme.kt`).
- **The emulator:** no crash or ANR. Your emulator data was backed up first and restored byte for byte afterwards; the tests added no files.
- **Live:** the run above, with your OK. **Not run:** nothing on the headset.

#### Evidence (`docs/evidence/chupi-chat/`)
- `01_open_greeting.png`: the box above the perch, Chupi on the twig.
- `02_typing.png`: "From Tijuana" typed with key events.
- `03_answer.png`: the first question as a pill, then the reply.
- `04_picks.png`: the conversation scrolled to Chupi's three picks.
- `05_thinking.png`: the dots under a question, with the slow fake.
- `06_failures.png`: offline, busy and declined, then an answer.
- `07_settings_footnote.png`: About's privacy text with Chupi's sentence.
- `08_live_claude.png`: the live conversation, scrolled to Chupi's answer about Oaxaca.

### Human checklist
- [x] **The template** exists: `globehop-companion` version 1 at `prod`, created through the publish API at your request (2026-11-23). To change Chupi's words, edit it in PromptLayer and move `prod`; no build needed. Keep `companion_prompt.md` and the two template fixtures in step if you change it.
- [x] **The live run:** five questions answered by Claude on the emulator (2026-11-23).
- [ ] **The answers' length:** the picks ran about 440 characters. Is that fine in the box, or should the prompt ask for shorter ones?
- [ ] **On the headset:**
  - pinch Chupi. It should land on its perch, and the box should open above the window, readable and clear of the controls column;
  - type a question with the system keyboard, then send. The keyboard should close, and Chupi should chirp while its reply appears;
  - is the box's size right? `CHAT_WIDTH` and `CHAT_LINES_MAX_HEIGHT` set it.
- [ ] **While it's open,** pick a From in the dock. Chupi should stay on its perch and chirp, not fly off.
- [ ] **Settings → Chupi:** the privacy footnote under the switches reads well.

## V2 round 4: a trip planner at first sight, boards (2026-11-25)

The client's feedback, passed on by the human (2026-11-25): World Hop still isn't understood as a travel planner. They asked for a first-time experience that makes the app's purpose crystal clear (simplifying it, if that helps); bigger landmark cards on the right, in two columns, with small icons of a city's other landmarks at each card's bottom right in place of the "+1" and "+2" badges; and a line above the Earth such as "Plan your trip".

#### D51. Chupi walks you through planning one trip, under a "Plan your trip" title (2026-11-25; boards for the client's review)
- **The human's choices:**
  - **Chupi first:** "Ideally, Chupi should be the first thing the user sees when opening World Hop. The companion should walk the user through the first time onboarding." This replaces D44's tour cards and D50's "keeps home and quiet while a tour card shows";
  - **the title follows the trip:** "Plan your trip" until there's a destination, then "Plan your trip to Seattle", always shown;
  - **boards first:** draw them for the client to approve, then stop before building.
- **The walk-through** (boards 34–38; the lines in `docs/prompts/companion_lines.md`, "First-launch walk-through"):
  - **simpler than D44:** one welcome that says what the app is for, then one line at a time from Chupi, under a three-stage bar that matches the welcome: 1 Pick a place, 2 Find a flight, 3 Plan your days;
  - **destination first:** it asks where you'd like to go before where you fly from, and the landmark shelf opens for it;
  - **it ends on planning,** not on the fares: saving a fare opens the trip in Trips on Plan my trip, and Chupi points at it;
  - **Chupi stays on its perch** left of the globe the whole time, so its box is C4's (the human's 2026-11-22 rule: the bubble only on the perch), and the right side stays free for the shelf, the results and Trips;
  - **without Chupi** (switched off, the Stage refused, the model not loaded) the same lines show in a card beside the globe, where D44's cards sit.
- **The title** is a dark pill above the globe with the plane icon, "Plan your trip" or "Plan your trip to {city}" (the city in Cobalt Light). It's not part of the walk-through: it stays.
- **The shelf** (boards 35 and 39):
  - **the header** reads "Pick a destination", over "56 landmarks in 22 cities · pinch one to see it in 3D";
  - **two columns** of 234 dp cards in a window of 520 × 760 dp (480 × 720 today), so each card is about twice today's 140 dp one: a 136 dp picture, the name, the city, then a plane and the airport code ("✈ CDG +1");
  - **the city's other landmarks** show as small round pictures at the card's bottom right, up to three, then "+N", where the "+2" badge was. They're pictures, not buttons (42 dp, under MIN_TARGET): the card opens its lead landmark, and More in {city} shows the others.

#### Done
- **Boards 34–39** (`docs/ui/`, pages `mockups/V2Onboard*` and `V2ShelfCards`), drawn by `tools/ui_boards/build_onboarding_boards.py` (standard library only; `--render` uses headless Edge on this PC) at 1920 × 1080, with the older boards' layout moved inside a layer so its markup carries over.
- **Chupi on its branch** for the boards: `tools/ui_boards/render_perch.py` renders build_perch.py's view with a transparent background in Blender 5.2 (`mockups/assets/chupi_perch_front.png`). The shelf pictures are the app's thumbnails (`mockups/assets/lm_<Model>.png`).
- **`docs/ui/README.md`:** the six rows and the round's notes. **`companion_lines.md`:** the walk-through's 14 lines and its rules.

#### Open for the build (checked against the knowledge base then)
- **How far left the perch is:** about 35° from your seat, past PICO's ±33.5° for core content (`spatial-design_pico-design-guidelines.md`). During the walk-through the perch could be planned for the Globe level, nearer, and move out if you zoom in.
- **The title at closer levels:** an Augment of the globe like the dock, MARGIN_DEG above the silhouette and capped like MAX_DOWN_DEG, so past Area it crosses in front of the globe's top. Chupi's flights over the globe (`Flight.overTheTop`) must keep clear of it, as of the column.
- **Chupi before the dock:** the room Stage must be allowed first; until Chupi lands, the dock and the column wait at 28%.
- **The order:** `TourStep.of` follows `TripRules.check`, which reports NO_FROM first; the walk-through needs its own order.

### Human checklist
- [ ] **Show the client boards 34–39** (the review page), and bring back their answers.
- [ ] **The walk-through's lines** in `companion_lines.md`, and the stage names (Pick a place, Find a flight, Plan your days).
- [ ] **The shelf:** "Pick a destination" for its header, and the bigger window (520 × 760).
- [ ] **At first launch,** should the dock and the column wait at 28% (as drawn) or stay hidden until you answer Chupi?
- [x] **Then:** the go-ahead to build V2 round 4 (the human, 2026-11-25: "Can you now implement them on the app and make a build"), on `v2-round4-boards`, before the client's answers. The drawn choices stand until then: the dock and the column at 28%, "Pick a destination", 520 × 760.

## V2 round 4: the build (2026-11-25)

Boards 34–39 in the app, on branch `v2-round4-boards`. The shelf's cards were written by a subagent from the boards' generator; the rest here.

#### Done
- **The walk-through is destination first** (`:core`'s `TourCards`, `TourReducer`):
  - `TourStep` is TO, FROM, DATES, SEARCH. `TourStep.of(check, hasTo)` asks for To whenever the trip has none, then follows the search's check, where the same airport twice now asks for From again;
  - `TourStage` (PLACE, FLIGHT, DAYS) groups the steps for the welcome and the stage bar;
  - **the trip saved:** a new phase SAVED and card `TourCard.Saved`. `TourAction.TripSaved` (from DONE only) logs `tour_saved source`; Finish ends DONE or SAVED; the results window going no longer ends a card that a Save replaced;
  - `TourState.card` and `TourReducer.reduce` take `hasTo`.
- **Chupi guides from its perch** (`:core`'s `CompanionDirector`): `CompanionState.quiet` became `guiding`, and `CompanionEvent.Quiet` became `Guide(on, nowMs, boxOffered, keepChat)`:
  - starting, Chupi flies to its perch (or opens the box where it sits) and lands with `Chat(open, reason=guide, guide=true)`; without the box offered (no perch, Settings over it) it waits, and each Tick (`boxOffered`) tries again;
  - while it guides, a pinch is a chirp, the box has no close button, reactions are sounds on the perch, and it doesn't go to rest;
  - ending with Done, the box becomes the chat (`chupi_chat reason=guide_done`); with Skip it closes (`guide_skip`). Chupi greets and chirps as before; nothing is silenced any more.
- **The box shows the card** (`ChupiChat`'s `ChatUi.guide`, `show(open, reason, guide)`; `ChatBubble`'s `GuideBox`; `PerchVolume`). `chupi_chat` adds `guide`.
- **The card beside the globe** (`TourCardAugment`) shows only while Chupi can't: its switch is off, it hasn't landed within `TourConfig.CHUPI_WAIT_MS` (12 s), or it was there and left. Both use `ui/common/TourContent` (with `TourCopy`, `rememberTourCopy`, `cityName`): the welcome's three stages, the stage bar with Skip, and each line of `companion_lines.md`.
- **The walk-through drives the app** (`TourSession`): where you'd like to go opens the shelf (`shelf_window reason=tour`); `SearchCoordinator.saved` (a Save added, or the trip already saved) leads to the last card and opens Trips on Plan my trip (`saved_trip_tab tab=plan`). `endedByDone` tells Chupi whether to keep its box.
- **The dock under the cards** (`TourDock`): To ringed first, then From, the dates and Search; the welcome dims the dock and the column to 28% (`TOUR_WELCOME_DIM_ALPHA`).
- **The title** (`ui/volumes/globe/TripTitle`): a non-focusable Augment of the globe at `:core`'s new `GlobeLayout.titleBottom(level)`, MARGIN_DEG above the silhouette and at most `GlobeLayoutConfig.MAX_UP_DEG` (21°), so 20.4° at the Globe level. "Plan your trip", then "Plan your trip to {city}" with the city in Cobalt Light (the shelf's city name, else the airport's). Logs `trip_title city`. On the headset it measured 253 × 64 dp, 0.26 × 0.07 m (`probe_container id=trip_title`).
- **The shelf** (`ShelfWindow`, `UiConfig`'s SHELF block, `:core`'s `ShelfCard.others`): "Pick a destination", 520 × 760 dp, two columns of 262 dp cards (136 dp picture, name, city, then the plane, the code and "+N" airports), and up to three 42 dp round pictures of the city's other landmarks at the bottom right (the third "+N" past three), decorative; the card's click label names them. `moreLandmarks` and the top-right badge are gone.
- **Strings:** the walk-through's lines, `globe_title` and `globe_title_to` (`trip_title` was the Trips window's), Settings → Help → "Plan a trip with Chupi". The old tour's chips, tips and step numbers are gone.
- **DBG:** `dump_state` reports `chupi_guiding` and `chupi_chat=closed|open|guide`.

#### Checks
- `./gradlew testDebugUnitTest :core:test :app:assembleDebug` on the Windows PC: 48 app tests and 631 `:core` tests pass. New tests: the destination-first steps, the stages, the trip saved (TourReducerTest); guiding from the perch, Done and Skip, waiting for the box, no rest while guiding (CompanionDirectorTest); the title's place (GlobeLayoutTest); a card's others (LandmarkShelfTest); the dock under To first (TourDockTest).
- `./gradlew :app:lintDebug`: 0 errors, 46 warnings. The one this round added, the old tour's now unused `ic_gh_keyboard`, was removed afterwards; the rest were there before (the template's colours, `tagline`, `sci_fi_box`).
- **The design verifier** isn't in this Windows checkout (`.claude/skills/` is git-ignored), so it wasn't run; the new composables use only UiConfig sizes and GlobeHopColors or PicoTheme tokens.
- **Installed on the headset** (PB321XPGL6110024G). It slept unworn, so the app only reached the foreground for a moment: the title showed (`trip_title city=-`, its probe above) and the shelf opened at launch. The walk-through itself isn't checked yet: a paused app gets no DBG commands.

#### Not done
- Chupi doesn't say "Okay! I'll be on my branch if you need me." after Skip, or the landmark preview's own line ("{landmark}! Pinch Set as destination…"): Skip closes the box, and the preview keeps the To step's line.
- The same-airport line: the dock's warning hint shows instead.
- Chupi's flights over the globe don't yet keep clear of the title (`Flight.overTheTop`).

### Human checklist
- [ ] **Wear the headset** and replay the walk-through: Settings → Help → Plan a trip with Chupi (or DBG `tour welcome`, or `tour_record pending` and a relaunch for a fresh install's).
  - Chupi should land on its branch left of the globe and its box show the welcome, with the dock and the column at 28%. If Chupi takes more than 12 s, the card shows beside the globe instead: say if `CHUPI_WAIT_MS` should be longer.
  - Let's plan a trip: the shelf opens and To is ringed. Pick a landmark, Set as destination: the title reads "Plan your trip to …" and Chupi asks where you fly from.
  - From, dates, Search; then save a fare: Trips opens on Plan my trip and Chupi says the trip is saved. Done turns the box into the chat.
  - Is the box readable at about 35° left? Is the title's size and place (20° up) right?
- [ ] **The shelf:** are the cards big enough, and the small pictures of the other landmarks legible?
- [ ] **This PC has no `.env`,** so Search opens the browser here: the walk-through ends on "Your flights to … are open in your browser". Build with the keys to see the fares and the saved-trip card.

## V2 round 4: on the headset, and the human's first round of feedback (2026-11-26)

The branch was already up to date with `origin/main` (484e491, its base). World Hop had been uninstalled from the headset at 06:32, so the 06:34 install was a real first install, and the walk-through started by itself (`tour_record value=pending reason=fresh`, `tour_shown card=welcome source=launch`).

#### The human's run (06:59–07:01, from the event log)
- The welcome showed as the card beside the globe: Chupi never reached its branch (below). Let's plan a trip opened the shelf at 520 × 760 (`shelf_window reason=tour`).
- The Burj Khalifa's preview, then Set as destination: `airport_selected field=TO iata=DXB source=landmark`, `trip_title city=Dubai`, and the card moved to where you fly from.
- From (TGZ, from the suggestions), the dates, Search: `search_started mode=browser` (no SerpApi key on this PC), `tour_done`, the browser card, then Done (`tour_closed card=done reason=done`) 67 s after Let's plan a trip.

#### Found and fixed
- **Chupi wasn't animated** (the human: "Chupi isn't animated when the first user experience launches"). The model loaded at 06:35:06 while the app was paused (the headset asleep, the room window gone to the background a second before): `chupi_loaded clips=0 missing=hover,dart,…`, then every clip `result=missing`. At 07:03, worn, it loaded with all 18. Now Chupi loads only with the globe in front, and a model that still comes without clips is dropped and loaded again (`chupi_reload reason=no_clips try`, at most CompanionConfig.CLIP_RELOAD_TRIES 2, CLIP_RELOAD_DELAY_MS after the globe is in front; `CompanionProp.hasClips`, `dropModel`). Relaunched asleep at 07:20, Chupi waited instead of loading.
- **The perch window never opened:** its first request went out at 06:59:31 as the app woke, 6 s before its windows came back, and the system dropped it. `WindowSlot` stayed OPENING, so every later request was taken as already on its way and Chupi timed out each time (`chupi_perch result=lost reason=timeout`, four times). Now the perch isn't offered while the globe is in the background, and a timeout with no window drops the open (`WindowSlot.abandonOpen`, `ContainerController.dropPerchOpen`, `perch_window state=dropped`), so the next request asks again (WindowSlotTest).
- **The human's layout requests:**
  - the controls column further left: its edge `COLUMN_MARGIN_DEG` (3.5°) outside the silhouette, not MARGIN_DEG's 1.5°; Chupi's room plan follows it, as it reads GlobeLayout;
  - the title higher: `TITLE_MARGIN_DEG` (3°) over the silhouette, at most `MAX_UP_DEG`, now 22.5° (PICO's limit), so 21.9° at the Globe level;
  - the date panel lower: first 3 cm lower and 6 cm nearer you, then, since "it still looks too close to the globe" and "the planet should look free, and no UI should appear in front", it hangs under the dock instead: its top DOCK_PANEL_GAP below the dock's bottom, on the dock's plane (`AugmentContentAlignment.TopCenter` from the dock's top, offset by the dock's height). DockPanels recreates its Augment when the date panel comes or goes, since an Augment's alignment is set when it's created;
  - Chupi's box back over Chupi: anchored at the perch window's middle in depth (`UiConfig.CHAT_ANCHOR_DEPTH` 0.5), not its front face.

#### On the headset
- **DBG commands need `--receiver-foreground`:** without it the system defers them while the app is in its room space (`dumpsys activity broadcasts`: "DEFERRED for manifest"), and they never arrive.
- **The log wraps in seconds:** `SpatialPack: Entity ConvertPositionTo` fills it at error level many times a frame, so read the events from a stream (`adb logcat -v time -s GlobeHop:I > file`), not `logcat -d`.
- **Unworn, the headset sleeps** (`mWakefulness=Asleep`, `mProximityPositive=false`) and pauses the app.

#### Checks
- The `:core` and app tests pass (GlobeLayoutTest: the column, the title; TourLayoutTest: the card no longer mirrors the column exactly; WindowSlotTest: a dropped open).
- **Worn, 07:50:** Chupi's clips play (hover, greet, dart, perch_land, preen; none `missing`), and the perch window opened on its first request (`perch_window state=open reason=chupi`, then `chupi_perch state=landed … inside=true`).

#### Off the globe (the human: "The planet should look free, and no UI should appear in front"; then "Yes, move them")
What covered the globe at the Globe level, and where it went:
- **Every panel by the dock hangs under it now** (`DockPanels`: one `TopCenter` Augment from the dock's top, offset by the dock's height and DOCK_PANEL_GAP): the date panel, the hint pill (it rose about 2 cm into the globe), the suggestions, the recent searches, "Which airport?" and the browser card. D41 had them above the dock.
- **The walk-through's card beside the globe** (only without Chupi) no longer slides in over the globe's edge: it may reach out to `TOUR_EDGE_MAX_DEG` (42°, PICO's limit; the 480 dp welcome reaches 39.8°) and slides in only when even that can't hold it (zoomed in). The results' and the saved trip's cards hang under the dock (`TourPlacement.UNDER_DOCK`, `TourAlign.TOP_CENTER`, `TourLayout.underDock`; `OVER_GLOBE`, `TOUR_DONE_INSET_DEG` and `TOUR_DONE_UP_DEG` are gone). Only Search's card right of the dock keeps a pointer; the dates' pointed at a panel that's now under the dock.
- **Chupi** waits beside that card a little higher (`HOME_RIGHT_TOUR_CLOCK_DEG` 24°, not 20°), since the card's far edge moved out 1.8° and Chupi's spot reached 42.2° right (RoomSpotsTest).
- **Still over the edge, by design:** from Region in the globe is wider than PICO's comfortable limits, so the dock (30°), the column (30°) and the title (22.5°) cross in front of its edge (D41), and a card beside the globe can't fit within 42°.
- **Not checked:** a fares hint (a warning) could share the space under the dock with the results' card; both hang there.

#### Chupi's perch nearer the globe (the human: "Chupi now stand very far from the globe, this isn't what I intended")
- **Why it looked far:** the perch window was planned for the deepest level's globe (Close-up, 0.93 m radius) so no zoom would cover it, which put it 39.8° off the globe's center beside the Globe level's 0.57 m globe. On the headset (08:16, `chupi_geometry`) the perch stood 1.72 m from the globe's center, about 26° left of the head with the globe 34° right. Nothing in D51 moved it (`perch_window_spot gap_m=0.53` before and after), but guiding from it through the whole walk-through made the empty band show.
- **Now** the perch is planned for the level the globe shows when the window opens (`CompanionPlan.perchCenterXM(at)`, `levelFor(volumeM)`; `perchGapM` uses them): at the Globe level 31.8° off the center, about 8° (0.37 m) nearer, still clear of the column at 3.5°. A zoom that grows the globe over it closes the window as before (CompanionSession's `Moved(perchKept)` and `closePerchWhenClear`), and it reopens beside the bigger globe. Chupi's other spots in the room still plan round the deepest level.
- RoomSpotsTest: the perch at each level clears that level's globe and column; the Globe level's is 31.8°, the deepest's 39.8°. Installed 00:31; not yet seen worn.
- `:core` and app tests pass (TourLayoutTest's cards beside the globe, under the dock and within 42°; TourReducerTest's placements). Installed and relaunched on the headset.

### Human checklist
- [x] **Put the headset on:** Chupi loads and moves (07:50).
- [ ] **Settings → Help → Plan a trip with Chupi:** Chupi should land on its branch with the welcome in its box, set back over it now.
- [ ] **Under the dock:** pinch the dates, type in From (the suggestions), and look at the hint: each should hang under the dock with the globe clear.
- [ ] **Is under the dock comfortable?** It's about 20–35° down at the Globe level, past PICO's ±20° for core content.

## D52. The North Pole's star, a flick that coasts, and dots that step aside (2026-11-26)

The human's three requests:
- "The globe has a visual artifact on the Arctic, right above Greenland … it looks like a star … It should be covered normally."
- "Rotate the globe if they hold the pinch … move to one side, then release … like those old globe models … the velocity decreases over time." It should be discovered, so **nothing in the app mentions it**: no hint, tour card, Chupi line or Settings text. Only these developer docs and the code describe it.
- "When the user pinches the globe and starts rotating it, the dots … fade out … once the user stops it, … fade in."

#### The star at the North Pole
- **Not in the data:** a top-down render of t0's imagery and terrain above 78°N (`docs/evidence/d52-globe-gestures/00_arctic_data.png`) shows clean dark ocean and water codes 29–94 all the way to the pole. The rows the notes called "the imagery's convergence on its first row" are fine.
- **The cause is mip selection.** Near a pole the equirectangular u runs about 1 / cos φ faster across the screen than the ground does, and the 89° ring has only 6 segments. Within about 1° of the pole the sampler picked mips 8–10. The top texel row of mip 9 (32 × 16) spans 78.75°–90° and averages in the ice of Greenland, Ellesmere, Svalbard, Franz Josef Land and Severnaya Zemlya: one bright texel per landmass longitude, so bright rays around the pole. Those texels also fail GlobeSurface's dark-water gate (brightest channel over 0.012–0.03), so the ocean ramp's blue dropped out: a grey star. The relief's codes blend land in too. No mesh fixes it: any continuous mapping that's equirectangular at 85° has the singularity, and the pole triangles' gradient equals a smooth sphere's at 1° from the pole.
- **The fix is in the shader:** GlobeSurface samples its imagery and relief with PICO's `ND_Texture2D_color4`, not MaterialX's `ND_image_color4`. It takes a per-pixel mip `bias` (its GLSL is `texture(sampler, uv, bias)`). The bias is clamp(log2(cos φ / cos 85°), −2.5, 0), from N.y: 0 below 85°, then finer toward the pole, at most 2.5 mips. That brings the pole's mip back to about 6, whose top rows are all ocean. Above 85° there's only the Arctic Ocean (and Antarctica's ice), so the extra aliasing along u has nothing to show.
  - **No other change:** the generated GLSL in the editor's cache shows the same V flip as before (`FLIP_UV_ATTRIBUTE` flips once; `no_flip_v = true` keeps that), and the samplers keep repeat in u, clamp in v and trilinear filtering.
  - **New inputs** `polar_bias_offset` (−log2 cos 85° ≈ 3.52026; the graph's default reads 3.520271) and `polar_bias_min` (−2.5). Kotlin sets them from ReliefConfig.POLAR_BIAS_FROM_DEG and POLAR_BIAS_MAX through `:core`'s PolarBias, which mirrors the graph (PolarBiasTest, which also checks the graph and the packed bundle). `ocean_branch.py` keeps the two inputs and regenerates the graph unchanged.
  - **Packed on the Windows PC** with Spatial Editor 6.1.9, the SDK's own version: preview, commit, then `pico-cli editor pack`. The project file now says 6.1.9. The bundle is 171 KB, still `UNMANAGED_EDITOR_PACKAGE`.
  - DBG `polar_bias off|default|"<from_deg> <max>"` (`debug_polar_bias from_deg max bias_89`) shows the star again for a before and after.

#### A flick coasts, like a desk globe
- `:core`'s **DragVelocity** reads the hand's x speed over the drag's last 100 ms (FLING_WINDOW_MS) as it lets go. A hand held still before letting go reads 0, whether or not the SDK sends events meanwhile.
- **The release:** DragEnd carries that speed. Over COAST_MIN_DEG_PER_S (20°/s on the level's sphere, the same mapping the drag uses), the session starts a **Coast** (GlobeViewState.coast), capped at 270°/s. Only the longitude turns: a desk globe spins on its axis, and the latitude stays where the drag left it.
- **The friction** is viscous plus constant, dω/dt = −ω/τ − a (τ 2 s, a 12°/s²), so it slows smoothly and stops at a finite time at zero speed, with no snap: 100°/s turns about 121° in 3.3 s, 240°/s about 365° in 4.8 s.
- **Drawn like the idle spin:** the focus stays at the release point, `AutoSpin.focusAt` gives the drawn one, and FrameDriver turns the globe each frame. At its end FrameDriver sends CoastDone, and the globe rests there (`globe_focus reason=coast`). The idle timer starts over then.
- **What stops it:** any pinch or drag on the globe stops it where it's drawn (grab it to stop it), and so do a zoom or level change, the background, a new route and Reduce motion. With Reduce motion on, no coast starts. A tap during a coast picks from where the globe is drawn. It works at every level.
- GlobeReducerCoastTest, CoastTest, DragVelocityTest.

#### The dots step aside while the globe turns
- While the user turns the globe (`GlobeViewState.turning`: a drag, then its coast), every level's MarkerLayer (the airport dots and their IATA labels, one mesh) fades out over 700 ms and back in over 1.4 s once it rests (DOTS_FADE_OUT_MS, DOTS_FADE_IN_MS; first 180 and 400 ms, which the human found "too quick … it should be slower"). `:core`'s DotsVeil runs it, eased, reversing from wherever a fade got to (DotsVeilTest). With Reduce motion it's instant.
- **What stays:** the trip's From and To pins, the ring, the trip labels and the route. Labels go with their dots, since a label floating without its dot read as broken. The idle spin and fly-tos don't hide anything: only the user's own turning does.
- **How:** the layer's entity carries an OpacityControllerComponent changed in place (FADE_IN_PLACE), which multiplies MarkerFade's opacity (D42's probe).

#### EVT and DBG
- EVT: `globe_coast state=on deg_s ms`, `globe_coast state=off reason=done|interaction|level|route|setting`, `globe_focus reason=coast`, `dots_fade state=out|in`.
- DBG: `fling <deg/s>` (`debug_fling`; + turns the focus east), `dots_fade_ms "<out> <in>"` (`debug_dots_fade_ms`, until the globe closes), `polar_bias …`; `dump_state` adds `coast`.

#### Checks
- **On the Windows PC:** `:core` 665 tests and app 49 tests pass (new: CoastTest, DragVelocityTest, DotsVeilTest, GlobeReducerCoastTest, PolarBiasTest), and so do lint and the debug build.
- **On the headset** (installed 10:20, the human wearing it; `docs/evidence/d52-globe-gestures/20_headset_run.txt`):
  - the new bundle loads (`surface_material_loaded … params=…polar_bias_offset…polar_bias_min…`, no `surface_param_failed`), with `globe_ready imagery=sharp relief=sharp`;
  - the human flicked twice: `globe_coast state=on deg_s=-270.00 ms=5011` each time, at the cap, then grabbed it (`globe_coast state=off reason=interaction`);
  - every drag and coast faded the dots out and back in (`dots_fade state=out|in`); a short drag with no flick faded them in again 226 ms later;
  - after DBG `focus "70 -40"`, looking over Greenland at the pole, the human: **"This is good"**.
- **Not captured:** `screencap --spatial --size 1920x1080` came back all black, so there's no picture of the pole. DBG `auto_rotate off` for the look was set back to on.
- **Both flicks hit COAST_MAX_DEG_PER_S** (270°/s, a 2.7 m/s hand on the Globe level's 0.57 m sphere). Either the human throws hard, or the drag's hand speed reads high on the headset. If coasts feel too long or too alike, look at `DragVelocity`'s speeds first: a DBG log of them, or a lower cap.

### Human checklist
- [x] **The North Pole:** plain dark-blue ocean to the pole, with no star ("This is good", 10:22). DBG `polar_bias off` brings the old look back for comparison.
- [x] **Flick it:** it coasts and stops when grabbed (10:21).
- [x] **The dots:** they fade away while it turns and back once it stops (10:21). The human: "Make it last longer … it should be slower", so 700 ms out and 1.4 s in now.
- [ ] **The slower fade:** does 700 ms out and 1.4 s in feel right? DBG `dots_fade_ms "<out> <in>"` tries other times live.
- [ ] **Feel:** say if the coast is too long or too short, or the throw too touchy. Both flicks so far coasted at the 270°/s cap for 5 s (GlobeConfig COAST_*, FLING_WINDOW_MS).
- [ ] **Let a coast run out:** flick gently and leave it. It should slow to a stop by itself (`globe_coast state=off reason=done`); nobody has seen one end on its own yet.

## D53. Chupi's daily questions (2026-11-26)

The human's request: "ensure that the user cannot do multiple calls to Chupi and spend all of the credits in our accounts. Each user should have a maximum daily usage of 3 actions with the companion, and this should also have the generated interface elements … Chupi cannot go over that limit ever. Not even if the user changes the local date. This should only work with Internet connection … This cannot have any workarounds whatsoever … For now, don't allow the user to send request. This will come in a later stage." Also: update the documents and the review artifact.

#### D53: the human's choices (2026-11-26)
The plan asked four questions:
- **This stage:** "Just for the actual limitation without any API call." The limit is real, and no question reaches an AI.
- **Where it's enforced:** a server holds the keys. A limit kept on the headset can't be airtight: a key compiled into the APK can be pulled out and used directly, a counter in the app's files resets with Clear data or a reinstall, and the headset's clock is the user's to change.
- **What counts:** only Chupi's questions. Plan my trip doesn't count, and gets its own limit when it moves behind the same protection.
- **The reset:** any 24 hours (a rolling window), not midnight in one time zone, where 6 could land around midnight.

#### The requirement (CHUPI-Q)
- **CHUPI-Q-01:** each headset asks Chupi at most 3 questions in any 24 hours.
- **CHUPI-Q-02:** only World Hop's gate counts them, on its own clock. No date, time, time zone or clock on the headset changes the count, and the app keeps no count of its own.
- **CHUPI-Q-03:** the count belongs to the headset, not the app's data: Clear data and a reinstall keep it (HeadsetId from the ANDROID_ID; only a factory reset changes it).
- **CHUPI-Q-04:** nothing works without the internet. Without the gate's fresh word (at most FRESH_MS old) that a question is free, the app offers no field and sends nothing.
- **CHUPI-Q-05:** the AI keys for Chupi live only on the gate. The app has no route from Chupi to Claude or PromptLayer.
- **CHUPI-Q-06:** the gate counts a question before the AI is asked, atomically, and gives it back only when the AI never took the request. It also caps one network address (12) and everyone together (300) in the same window, and it refuses whenever it's in doubt.
- **CHUPI-Q-07:** Chupi's box always shows the count and why no question can be asked: questions open soon, checking, all used with the time until the next one, offline, trouble, or paused (board 40).
- **CHUPI-Q-08 (this stage):** no question reaches an AI. The gate's `ASK_OPEN` is a constant false, and the app has no answer source but a debug build's fake. Questions open in a later stage, as a code change.

The PRD stays as saved on 2026-10-25, as every decision since D1 has left it. The requirement lives here and in CLAUDE.md.

#### Done
- **The gate** (`server/chupi-gate/`, with a README): a Cloudflare Worker with one SQLite-backed Durable Object class, `QuotaWindow`. Plain JavaScript, no dependencies, Node's own test runner.
  - **Its endpoints:** `GET /v1/chupi/quota` (contract version 1: open, limit, window_ms, used, left, now, next_free_at, paused) and `POST /v1/chupi/ask`. In this stage the ask refuses every question before counting: `403 not_open`, or `429 used_up` with when the next frees up, or `503 paused`.
  - **The windows:** a rolling one per headset (named by an HMAC of HeadsetId with `HEADSET_ID_SECRET`, so its storage names no headset), per network address, and for everyone together. `reserveAll` counts in all three or none; `releaseAll` gives back.
  - **Fails closed:** a missing secret, a setting out of bounds or a storage error answers `500`.
  - **The contract** is `contract/*.json`: four quota answers and four refusals. The gate's tests check its answers against them, and `:core`'s QuotaCodecTest reads the same files.
- **`:core`'s `companion/quota/`:**
  - QuotaAnswer and QuotaCodec (the contract's rules; an answer that breaks one is trouble, never trusted) and GateError;
  - QuotaState and QuotaView (the box's line, dots, countdown, `canAsk`, `canRetry`), QuotaTrouble, QuotaLine and WaitParts;
  - HeadsetId and GateUrl (https only), and `config/ChupiQuotaConfig`.
  - The countdown runs on elapsed realtime from the gate's answer, so a date change can't shorten it.
- **The app:**
  - **The gate client:** `data/companion/ChupiGate` (`NetworkChupiGate`, `GateReply`), reached at `.env`'s new `CHUPI_GATE_URL` (BuildConfig). Empty means no gate, and the box says questions open soon.
  - **The direct route is gone:** `ClaudeChatSource`, `AppContainer.companionChat()`, `chupiCapture` and the `PROMPTLAYER_COMPANION_NAME`/`LABEL` fields. Plan my trip's own Claude and PromptLayer requests are unchanged.
  - **ChupiChat** asks the gate:
    - when the box opens;
    - every TICK_MS while it's open, once the answer is stale;
    - after each answer;
    - on Try again.

    `send` refuses (`chupi_ask_refused`) without a source or without `QuotaView.canAsk`.
  - **The box** (`ChatBubble`): the field shows only while a question can be asked, with "2 of 3 questions left" and its dots over it. Otherwise the dots and the line take its place, with Try again after a failed check. New tokens `quotaFree`/`quotaUsed` and `QUOTA_*`; strings `chupi_quota_*` (three plurals). The waits use no-break spaces so "5 h 13 min" never wraps.
  - **Privacy:** `chupi_privacy` and `about_privacy` say what the gate sees. `chupi_chat_off` is gone.
- **Debug builds:**
  - `debug/FakeChupiGate`, with no network, counts as the gate does on a clock of its own. It takes questions, unlike this stage's gate, and the fake chat counts on it as it takes one.
  - DBG `chupi_gate fake|real|off`, `chupi_gate_used "<n> [<wait_min>]"`, `chupi_gate_open on|off`, `chupi_gate_paused on|off`, `chupi_gate_fail <trouble>|none` and `chupi_quota_check`. `chupi_chat_source` lost `real`, and `chupi_capture` is gone. `dump_state` adds `chupi_gate chupi_quota chupi_quota_left chupi_can_ask`.
- **Board 40** (`docs/ui/40_v2_chupi_limit.png`, page `mockups/V2ChupiLimit`) from `tools/ui_boards/build_onboarding_boards.py`, which gained `--only`: the box in four states and the four rules. It's also on the round 4 review page (https://claude.ai/artifact/5UpMLyPHcZFrq3owoq9JeD, version 2), with a sixth question for the client.
- **The docs:** CLAUDE.md (the stack row, a D53 section, the network rule, Commands), `companion_prompt.md` (the gate takes over the contract), `companion_lines.md` (the box's lines, the footnotes), `docs/ui/README.md` (board 40 and its notes), `.env.example`.

#### Not covered, and what's left
- **Plan my trip still calls Claude from the app,** with `ANTHROPIC_API_KEY` and `PROMPTLAYER_API_KEY` compiled into the APK (D38). Anyone who pulls the key out of an APK can spend the account's credits, whatever Chupi's limit does. Moving Plan my trip behind the gate, and taking the keys out of the app, closes that.
- **No accounts:** the Spatial SDK has no PICO account API (the knowledge base documents accounts and entitlements for Unity only), so a headset is the closest thing to a user. Someone who writes their own client can make up headset IDs. The address and global caps bound that; a spend limit on the gate's Claude Console workspace is the provider's own ceiling.
- **The gate isn't deployed.** It needs the human's Cloudflare account. Until then builds have no `CHUPI_GATE_URL`, and the box shows "Questions to Chupi open soon" with dim dots.
- **Opening questions** (a later stage): the gate's ask with Claude between `reserveAll` and `releaseAll`, the keys as gate secrets, and a gate answer source in the app.

#### Checks
- **Gradle on the Windows PC:** `:app:assembleDebug testDebugUnitTest :core:test :app:lintDebug` pass. `:core` has 688 tests (21 new: QuotaCodecTest, QuotaViewTest, HeadsetIdTest) and the app 49. Lint has 0 errors and 45 warnings; none is in a changed file but the old unused `tagline`.
- **The gate:** `npm test` passes all 23 tests on Node 24.21 (`00_gate_tests.txt`). They cover:
  - every contract answer;
  - 20 simultaneous questions letting exactly 3 through;
  - a question freeing up exactly 24 hours later on the gate's clock;
  - a request's `Date` header changing nothing;
  - made-up headset IDs stopped by the address cap;
  - stored names without the headset's ID;
  - a refusal for a missing or bad ID, a missing secret, a bad setting and a broken window.
- **The design-style verifier** isn't installed on this PC (no `.claude/skills/`). By hand: the new composables use only GlobeHopColors and UiConfig tokens.
- **On the headset** (installed 11:17, the headset asleep; DBG with `--receiver-foreground`; `01_headset_dbg.txt`): no crash.
  - **This build:** `dump_state` showed `chupi_gate=none chupi_quota=opens_soon chupi_can_ask=false`, and `chupi_ask` was refused (`reason=no_source`).
  - **With the fake gate and the fake chat:** three questions were answered, the count going 3 → 2 → 1 → 0 after each answer, and the fourth and fifth were refused (`used_up`).
  - **DBG `today 2027-12-01`** (the app's date a year ahead): still `used_up`, the wait unchanged.
  - **Offline:** refused (`offline`). **Gate trouble** (`parse`) was a failed check. **The everyone cap:** refused (`paused`).
  - **A 313-minute wait** read `wait_ms=18779747`, about 5 h 13 min.
  - **`chupi_gate real`,** which this build doesn't have, refused even with the fake chat (`opens_soon`).
  - DBG `today off` and `chupi_chat_source off` put the app back as it was.
- **Not checked:** the box's look on the headset, since the headset was asleep and spatial screenshots come back black (D52); a deployed gate; anything with a real AI (by design: no API call in this stage).

#### Evidence (`docs/evidence/d53-chupi-limit/`)
- `00_gate_tests.txt`: the gate's 23 tests.
- `01_headset_dbg.txt`: the headset run above.
- Board 40: `docs/ui/40_v2_chupi_limit.png`.

### Human checklist
- [ ] **Wear the headset and pinch Chupi:** the box should show three dim dots and "Questions to Chupi open soon: 3 every 24 hours.", with no field. With DBG `chupi_gate fake` it should read "3 of 3 questions left" over the field. After `chupi_gate_used "3 313"` it should read "That's your 3 questions for now. The next one frees up in 5 h 13 min." After `chupi_gate_fail offline` it should show the offline line and Try again.
- [ ] **Deploy the gate** with your Cloudflare account (`server/chupi-gate/README.md`: `npx wrangler login`, `npx wrangler secret put HEADSET_ID_SECRET`, `npx wrangler deploy`). Then put its URL in `.env` as `CHUPI_GATE_URL` and rebuild: the box shows this headset's live count (3 Cobalt dots).
- [ ] **Set a monthly spend limit** on the Claude Console workspace whose key the gate will hold.
- [ ] **Plan my trip still has its key in the APK:** decide when it moves behind the gate. Until then, that key can spend the account's credits whatever Chupi's limit does.
- [ ] **Board 40 and its lines** (`companion_lines.md`, "Daily questions"), and the sixth question on the round 4 review page for the client.

## D54. Chupi answers from the first visit, through the gate (2026-11-27)

The human, after D53's build on the headset: "There is a wall preventing the user from accessing the questions right away, can you get rid of this when it is the first time the player is accessing the app?" The wall was D53's "Questions to Chupi open soon" in place of the field. Then: "make sure to implement the failsafes that we discussed … update the PR with the AI connection and make sure that the user can't abuse this system … make a comment at the end what is missing from our side."

#### D54: the human's choices (2026-11-27)
- **Real answers from the first visit:** "Real answers from the app" was the first pick.
  - The first build did that with the app calling Claude directly again, counting on the headset with Anthropic's `Date` header as the clock (`LocalChupiGate`).
  - It was installed on the headset, but a key in the APK and a count in the app's data can both be got around.
- **Then the failsafes:** the human asked for the ones D53 planned, so the same day the AI connection moved into the gate and the direct path came out again.

#### The requirement, as it stands (CHUPI-Q, amended)
- **CHUPI-Q-05:** the AI keys for Chupi live only on the gate, and the gate asks Claude itself. The app sends only the conversation; the gate picks the prompt, the model, the effort and the length.
- **CHUPI-Q-08 (replaced):** a first visit can ask at once, wherever the gate is deployed with both AI keys. Without the gate (no `CHUPI_GATE_URL`) or without its keys, no question can be asked, and the box says questions open soon.
- **CHUPI-Q-09 (new):** the gate takes only the conversation the app builds (`checkConversation`), so it can't be used as a general-purpose AI:
  - questions of at most 400 characters, earlier answers of at most 8,000, at most 31 questions and 64 KB;
  - the roles in the app's order;
  - the only system message allowed is the date line.
- **CHUPI-Q-10 (new):** a question Claude never took is given back: PromptLayer down, Claude unreachable, or Claude refusing before it answers, with one retry for an overload. A stream that breaks after it started stays counted.
- **CHUPI-Q-11 (new):** `PAUSE_ASKS = "true"` on the gate stops every question at once; it can only close the gate.
- CHUPI-Q-01 to 04, 06 and 07 stand.

#### Done
- **The gate's AI connection** (`server/chupi-gate/src/chat.js`, `index.js`). `POST /v1/chupi/ask` works in this order:
  1. the ID, then the state: `403 not_open` without both AI keys, `503 paused` with PAUSE_ASKS;
  2. the body: `413 too_large`, `400 bad_conversation` with the rule broken;
  3. the count (`reserveAll`): `429 used_up` for the headset, `503 paused` for the address or everyone;
  4. `globehop-companion` from PromptLayer with the gate's key, kept 10 minutes, held to ChatTemplates' rules (`502 prompt`);
  5. Claude with ChatRequest's body and the gate's key, retried once after 2 s for an overload (`502 claude` with Claude's status and error type);
  6. Claude's stream back to the app as it comes, with `x-chupi-model`.

  `ASK_OPEN` is now `true`. New settings: `PROMPT_NAME`, `PROMPT_LABEL`, `PAUSE_ASKS`; new secrets `ANTHROPIC_API_KEY` and `PROMPTLAYER_API_KEY`.
- **The contract** adds:
  - `ask_request.json`, the app's ask;
  - `promptlayer_companion.json`, the live template;
  - `claude_body.json`, the request the gate builds;
  - `error_prompt.json`, `error_claude.json` and `error_bad_conversation.json`.

  `quota_fresh.json` now says `"open":true`. `:core`'s GateAskTest checks that `claude_body.json` is exactly what ChatRequest built in C4, so the gate's request is the app's own.
- **The app:**
  - `data/companion/GateChatSource` streams the answer through PlannerHttp and ClaudeStream, as C4 did.
  - The gate's refusals come back as `ChatAnswer.Refused`: the question leaves the box, and the count, checked again, says why.
  - `:core`'s `GateAsk` builds the body, and `GateError` has the new codes.
  - `AppContainer`: with `CHUPI_GATE_URL`, the gate counts and answers; without it, Chupi can't chat.
  - Gone: `ClaudeChatSource`, `LocalChupiGate`, `PrefsChupiQuestionStore`, `PROMPTLAYER_COMPANION_NAME`/`LABEL`, DBG `chupi_capture` and `chupi_questions_clear`. The app holds no key for Chupi; `ANTHROPIC_API_KEY` and `PROMPTLAYER_API_KEY` serve Plan my trip only.
  - `QuotaWindowRule` (the gate's rule in Kotlin) now runs `debug/FakeChupiGate`.
  - The privacy texts say the questions go through World Hop's server.
- **Board 40 and the review page** (version 4): the first visit with "3 of 3 questions left" over the field, and the server's rules.

#### Not covered
- **Plan my trip** still calls Claude from the app with both keys in the APK (D38). It's the only way left to spend the Claude account's credits without going through the gate.
- **No accounts** (unchanged from D53): made-up headset IDs are bounded by the address cap (12), the everyone cap (300) and the Claude Console spend limit.

#### Checks
- **The gate:** `npm test` passes 41 tests: D53's, plus the ask:
  - the request equal to `claude_body.json`, and the gate's keys sent;
  - a body that asks for another model, prompt or length changing nothing;
  - the fourth question refused with no call;
  - an injected system message refused before counting;
  - 64 KB;
  - PromptLayer down, Claude overloaded twice (given back), overloaded once then answering (counted once), and Claude unreachable, 401 and 429 (given back, no retry);
  - one template fetch for several questions;
  - no keys, or PAUSE_ASKS;
  - 20 asks at once giving exactly 3 Claude calls;
  - made-up IDs from one address stopped after 4.
- **Gradle** (Windows PC): `:core` has 698 tests (GateAskTest new; the headset count's tests went with it), the app 49.
- **Not run:** the headset (not installed this round); a deployed gate; a live question.

### Human checklist
- [ ] **Deploy the gate** (`server/chupi-gate/README.md`): `npx wrangler login`; `npx wrangler secret put` for `HEADSET_ID_SECRET`, `ANTHROPIC_API_KEY` and `PROMPTLAYER_API_KEY`; then `npx wrangler deploy`.
- [ ] **Put its URL in `.env`** as `CHUPI_GATE_URL` and rebuild. Until then Chupi can't chat in any build.
- [ ] **Set a monthly spend limit** on the Claude Console workspace whose key the gate holds. Ideally use a separate key from Plan my trip's.
- [ ] **On the headset, once it's deployed,** pinch Chupi:
  - "3 of 3 questions left" over the field on a first visit;
  - ask three questions, and the fourth is refused with the countdown;
  - change the headset's date: still refused;
  - turn Wi-Fi off: the offline line.
- [ ] **Plan my trip:** decide whether it moves behind the gate too, with its own daily limit, so no Claude key ships in the APK.
- [ ] **The earlier headset build** (the stopped D54 test run) may have left a fixed app date: DBG `today off`, or Clear data.

## V2 round 5: offline, the results on the left, a clearer welcome, the plan (2026-11-27)

The client's feedback, passed on by the human (2026-11-27):
1. "Add a No Internet page, since the user needs to know that they should connect first. Please update all of the interfaces that might require this and also add a popup that reinforces this."
2. "The flight booking planning UI should be on the left side and not cover the globe. This makes the app confusing to use and might hinder user experience."
3. "The first onboarding experience isn't clear enough what is the point of the app. As well, there should be elements that reinforce the idea to the user so that they know this is a trip planner rather than anything else."

#### What was there (`main` at ed4c525)
- **Offline:** nothing watches the connection. There's no `ConnectivityManager`, and the manifest has only INTERNET. Each part says so only after its own request fails:
  - the fares window: "Couldn't reach the fares service. Check the connection.";
  - Plan my trip: `plan_failed_offline`;
  - Chupi's box: `chupi_quota_offline` and `chupi_trouble_offline`;
  - Things to do: `places_failed`;
  - Refresh price: `price_check_failed`.

  No board draws an offline state.
- **The booking UI:** the fares window opens right of the globe (`Placement.right(globe)`, turned about 44° toward you), sharing the right with the shelf, the preview and Trips (RightSpots). The left has the controls column, Chupi's perch (31.8° off the globe's center) and Settings above it.
- **Onboarding:** D51 built these:
  - the walk-through: Chupi's "Hi, I'm Chupi! Let's plan your next trip together.", the three stages, destination first, ending on Plan my trip;
  - the "Plan your trip" title;
  - the shelf's "Pick a destination".

  What's still open from D51:
  - the client hasn't reviewed boards 34–39;
  - nobody has seen the walk-through worn with Chupi on its branch. The first headset run showed the card beside the globe instead; that's fixed, but not rechecked;
  - a build without `.env` ends the walk-through in the browser.

#### D55. A No Internet page and popup, the results left of the globe, Chupi's perch on the right, and a welcome that says what World Hop is (2026-11-27; boards first)
- **The human's choices (2026-11-27):**
  - **The results move left,** not the dock ("The results, not the dock. The popup that appears after selecting where to go and when"). The fares window opens left of the globe, and the dock stays under it. *Reversed the same day: the results stay on the right (step 0, below).*
  - **Chupi moves to the right for good,** above the shelf or Trips. The left belongs to the results and Settings. *Reversed the same day: the perch stays on the left (step 0, below).*
  - **Watch the connection.** Add `ACCESS_NETWORK_STATE` (a normal permission, granted at install with no prompt; the human's OK for this round).
    - A popup shows at launch and the moment the headset goes offline.
    - Each part that needs the internet shows a No Internet page.
    - The globe, the landmarks (the shelf, the preview, the room) and the saved trips keep working.
  - **A clearer welcome:** one line saying what World Hop is, before Chupi's greeting. Not chosen: a progress bar that stays, trip-planner wording elsewhere, a launch splash.
  - **Boards first,** as in D51: draw them for the human and the client, then stop before building.
- **What needs the internet.** Each part gets the page or the popup, and what's already loaded or cached stays:

| Part | Online for | Offline |
| --- | --- | --- |
| Search (the dock) | The fares (SerpApi), or the browser without a key | The popup instead of a search, with no request spent; the hint pill says it |
| The results window (left) | The fares, the airline logos, each row's Google Flights link | Opened offline: the page. Went offline while open: the rows stay, a strip says the links need the internet, and a row's pinch shows the popup |
| Trips, Overview | About (Wikivoyage), the city photo, Refresh price, Book | A cached About shows, else the page in About's card; Refresh price and Book show the popup |
| Trips, Things to do | The places (SerpApi Maps), their photos, the Maps links | Cached places show (photos not on disk as placeholders), else the page |
| Trips, Plan my trip | The places, PromptLayer, Claude | A saved plan shows and stays editable (moves, removals and typed stops are local); a new plan or Plan again shows the page |
| Add a stop | Things to do's places | Typed stops still work; the places list shows the page unless cached |
| Chupi's box | The gate (the count and the answers) | The page in the field's place, replacing `chupi_quota_offline`'s line, with Try again |
| The shelf, the preview, Settings, the globe | Nothing | Unchanged |

- **The connection** (new):
  - **`:core`'s `connection/`:**
    - `Connection` is ONLINE, OFFLINE or UNKNOWN. `ConnectionRule` says ONLINE only with a validated internet network (`NET_CAPABILITY_INTERNET` and `NET_CAPABILITY_VALIDATED`).
    - OFFLINE comes only after `OFFLINE_DEBOUNCE_MS` without such a network, so a Wi-Fi hand-over doesn't flash the popup.
    - A request that fails `offline` is a hint to ask the system again, never proof.
    - Pure, with tests, and `config/ConnectionConfig`.
  - **The watcher:** `platform/NetworkWatcher`, over `ConnectivityManager.registerDefaultNetworkCallback`, starts in `AppContainer.start()`. It feeds `domain/ConnectionSession`, an app-scoped `StateFlow<Connection>`, which the fares, destination, itinerary and Chupi parts read before they ask.
  - **Android's API, not PICO's:** step 0 checks how PICO OS 6.2 reports Wi-Fi going off and on, and a network without internet.
- **The popup** is the app's own dark card in the dock's panels (`DockPanels`, under the dock, like the results' tour card).
  - **Not an `AlertDialog`:** a Dialog Alert centres on its window and dims it (knowledge base `spatial-design_foundation_component_presentation_dialog-alert.md`). On the globe it would cover the planet, which D51 ruled out.
  - **Its content:** a Wi-Fi-off icon, "You're offline", "World Hop needs the internet to find flights, plan your days and chat with Chupi. You can still spin the globe and look at landmarks.", OK, and Wi-Fi settings if the system's Wi-Fi settings resolve (step 0).
  - **When it shows:** at launch while offline, when the connection drops, and on each online action pinched while offline. OK hides it until the next drop.
  - **Back online:** a brand snack, "You're back online." (`showBrand`). It follows PICO's Snack rules: it takes no focus, lasts 4 s and shows one at a time.
- **The page** is one composable, `ui/common/NoInternetPage`:
  - the icon, "No internet connection", and a line for its part ("Connect to the internet to see fares for this trip.", …);
  - Try again, which asks the system again, then retries the part;
  - the dark panel's tokens, with no new colours;
  - a new icon, `ic_gh_offline`, looked for in PICO's function icons first (`spatial-design_foundation_icon_function-icons.md`).
- **The results on the left:**
  - **A slot shared with Settings:** the fares window leaves RightSpots for a left slot (`platform/RightSpots` generalised to a side's spots, `SideSpots`). An open closes the other with the opener's reason, as on the right. The boards' default: when Settings closes, results that are still Ready come back.
  - **No more cross-closing:** with the results and Trips on different sides, opening Trips no longer closes the results, and Search no longer closes Trips. A Save still opens Trips on the right. The boards' default: the results stay open.
  - **The spot** is `Placement.left(globe)`. DBG `fares_spot` keeps working, defaulting to `left`.
  - **Chupi's room plan:** the results now hold the left (`RoomSpots`' left_busy), not the right.
- **Chupi's perch on the right:**
  - **The window** opens right of the globe: `perchSpot`, mirrored to `Placement.right(globe, gap)` with `CompanionPlan.perchGapM`. Step 0 decides between two ways: the right windows (the shelf, the preview, Trips) open under it, or it opens above them. `Placement.top(anchor)` already works for Settings over the perch.
  - **Its box** opens beside Chupi, on the side away from the globe, not above it. That keeps it within PICO's 22.5° up (`spatial-design_pico-design-guidelines.md`) and off the globe.
  - **Chupi's home** in the room follows: right of the globe, with the left held by the results and Settings (`RoomSpots`, `CompanionPlan` and their tests).
  - **Settings** no longer opens above the perch (`settingsSpot`): it's back on the left, sharing it with the results.
  - **Chupi's lines** that say where things are ("on the right") get checked against the new sides (`companion_lines.md`).
- **The welcome's line** shows in Chupi's box and in the card beside the globe, over "Hi, I'm Chupi! Let's plan your next trip together." (or "Let's plan your next trip."). The boards show three drafts:
  1. "World Hop is your trip planner: pick a place, find your flights, then get a day-by-day plan."
  2. "Plan a whole trip here: where to go, how to fly there, and what to do each day."
  3. "World Hop plans trips: the destination, the flights, and every day once you land."
- **EVT (planned):**
  - `connection state=online|offline|unknown transport validated reason=start|change|request|retry|debug`;
  - `offline_popup state=shown|hidden reason=launch|dropped|action|ok|online action=search|fare|book|refresh|place|plan|chupi`;
  - `offline_page part=results|about|things|plan|add_stop|chupi`;
  - `fares_window … reason=settings`, `settings_closed … reason=fares` for the shared left, and `perch_window_spot side`.
- **DBG (planned):**
  - `connection offline|online|real` fakes the watcher (not persisted);
  - `offline_popup show|hide`;
  - `fares_spot` defaults to `left` and `perch_spot` to `right`.

#### Steps
0. **Probes on the headset** (`debug/probes/`):
   - the default-network callback with Wi-Fi off, on, and on a network without internet: the events, their timing, VALIDATED;
   - whether `Settings.ACTION_WIFI_SETTINGS` resolves (`cmd package resolve-activity`);
   - the perch at `Placement.right(globe, gap)` with the shelf and Trips opened after it, then at `Placement.top(shelf)`: where each lands (`onCreateSolveTransform`) and whether they overlap;
   - the fares window at `Placement.left(globe)`, beside the column and Settings.
1. **Boards 41–44,** from `tools/ui_boards/build_onboarding_boards.py` (pages `mockups/V2Offline*`, `V2Sides` and `V2Welcome`):
   - 41: the popup under the dock at launch, and the dock's hint offline;
   - 42: the page in the results, About, Things to do, Plan my trip and Chupi's box, and the back-online snack;
   - 43: the new sides: the results on the left, Settings sharing it, and Chupi perched on the right over the shelf, then over Trips, with its box beside it;
   - 44: the welcome with the line, in Chupi's box on the right and in the card without Chupi.

   Then `docs/ui/README.md`'s rows, and a round 5 review page for the client.
2. **Stop** for the human's and the client's answers.
3. **The build,** in this order, each part with its tests:
   1. the connection (`:core`, the watcher, the session);
   2. the page and the popup in every part;
   3. the results on the left and the shared left;
   4. the perch on the right and Chupi's room plan;
   5. the welcome's line.
4. **Checks:**
   - the `:core` and app tests, lint, the debug build, and the design verifier where the checkout has it;
   - on the headset: Wi-Fi off at launch, mid-search, in each Trips tab and in Chupi's box; Wi-Fi back on; the walk-through from a fresh install with the new sides.

#### Open for the boards
- **The perch over the right windows** depends on step 0. A window's placement is set when it opens. If `Placement.top(rightWindow)` is the only way, the perch has to close and reopen when the shelf gives way to Trips, with Chupi flying off and back. Trips (1440 × 860 dp) is much wider and taller than the shelf (520 × 760).
- **Before any right window:** the walk-through's welcome comes before the shelf opens, so the perch needs a spot of its own on the right.
- **After a Save:** the results stay open on the left, or close as they have since D30.
- **Settings and the results:** they share the left, or Settings moves (above the column?).
- **Copy:** the popup's and the pages' lines, and which welcome line.
- **Unchanged and known:** at closer levels the globe's volume grows past windows placed beside it, as on the right today.

### Human checklist
- [ ] **The welcome line:** pick one of the three drafts, or write your own.
- [ ] **Ask the client which build they tried,** and show them boards 34–39 too. A build without the keys ends the walk-through in the browser, and Chupi didn't reach its branch on the first headset run, so their "isn't clear enough" may be about that build.
- [ ] **The go-ahead** for step 0 (the headset probes) and the boards.

## V2 round 5: step 0 on the headset, and the human's changes (2026-11-27)

#### The human's changes, during step 0
- **Chupi's perch stays on the left:** "Chupi's perch should be on the left side like before. Please fix this, it was good as it was before moving it to the right". This reverses D55's "Chupi moves to the right". Only the probe's DBG `perch_spot right` had moved it.
- **The fare results stay on the right,** sharing that side with the shelf and Trips as before (asked once the perch stayed left). This reverses D55's "the results move left". Dropped with it:
  - the left slot shared with Settings (SideSpots);
  - the perch over the right windows;
  - board 43.
- **Nearer, along each window's own z:** "Can you move Chupi a little closer to the player? I got the feedback that there was a lot of empty space to the left of the player. As well, please move closer to the player the menus at the right. By closer, I mean moving them in their local Z axis". Built and seen on the headset: "Both look right".

#### Done
- **Chupi 0.30 m nearer** (`CompanionConfig.PERCH_FORWARD_M`):
  - **Why:** the perch window's center stood about 1.69 m from your head, as far as the globe's (1.70 m), while the shelf's stood 1.05 m away (the poses below).
  - **The window can't open nearer:** `Placement` takes only an anchor, a side and a gap (knowledge base `com.pico.spatial.ui.foundation.dsl`: `left|right|top|bottom(anchor, offset: Dp)` and `placement(anchor, orientation, offset)`).
  - **So the volume is deeper,** by the offset on each side of its center (`PerchProp.volumeDepthM`: 0.38 + 2 × 0.30 = 0.98 m). `PerchProp.setForward` moves its root, with the branch and Chupi's copy, 0.30 m toward you.
  - **What stays:** the front clearance is 0.38 m's, as before. The room's Chupi follows through `toRoom`, which converts from that root. The width is unchanged, so `CompanionPlan.perchGapM` and the spot beside the globe are too.
  - **Chupi's box** moves with it: its anchor depth is `PerchProp.chatAnchorDepth`, 0.5 + 0.30 / 0.98 ≈ 0.81 of the way to the front.
- **The shelf, the results and Trips 0.15 m nearer** (`UiConfig.RIGHT_WINDOW_FORWARD_M`):
  - each window's root gets SpatialUI's `Modifier.offset(z)` (`com.pico.spatial.ui.foundation.layout.offset`; the knowledge base's spatial-floating page; `javap`: `offset-3ABfNKs(Modifier, float)`);
  - the distance is in dp from the window's `LocalPhysicalLengthConverter` (0.15 m = 187.5 dp in the shelf);
  - it logs `window_forward id m dp`.
- **DBG:** `window_forward <m>` and `perch_forward <m>` (0 to 0.8, live; `debug_window_forward`, `debug_perch_forward`).
- **Not moved:** the landmark preview (a volume in the shelf's place, still at the old distance) and Settings (on the left).

#### Step 0: the probes (the headset; Wi-Fi off and on over USB)
- **DBG broadcasts were all held this time.** `dumpsys activity broadcasts` showed each one as "DEFERRED URGENT for manifest … DebugCommandReceiver" (reason `mBroadcastConsumerDeferApply`), even with `--receiver-foreground`. The app was in front, with Chupi's room open.
  - Debug builds now also take DBG commands as a content-provider call, which is a direct binder call: `adb shell content call --uri content://com.uaybalam.globehop.debug --method <cmd> [--arg '<value>']` (`debug/DebugCommandProvider`, which logs `debug_cmd … via=provider`).
  - It worked on the first try.
- **The connection** (`debug/probes/NetworkProbe`, DBG `probe_network on|off|state|wifi_settings|panel`). ACCESS_NETWORK_STATE is in the debug manifest for now, granted at install.
  - **Registering** the default-network callback calls `available`, `capabilities` (internet, validated, wifi) and `blocked_false` at once (3 ms).
  - **Wi-Fi off:** `lost` about 1 s later, with no `losing` first; the active network is then none.
  - **Wi-Fi on:** `available` about 3 s later, first with `internet=true validated=false`, then `validated=true` 0.8 s after. So ONLINE needs VALIDATED, or the app would report "online" before the internet works.
  - **Blocked:** 0.5 s after validating, `blocked_true` for 4.3 s, then `blocked_false`, while the headset was asleep and the app paused. The watcher should count a blocked network as not online.
  - **The human turning Wi-Fi off** in the settings page: `lost` as they did it.
  - **Not tried:** a network without internet (a captive portal, or a hotspot without data).
- **Wi-Fi settings:**
  - `Settings.ACTION_WIFI_SETTINGS` resolves to `com.android.settings/.Settings$WifiSettingsActivity`, and `ACTION_WIRELESS_SETTINGS` and `Settings.Panel.ACTION_INTERNET_CONNECTIVITY` resolve too (`cmd package resolve-activity`).
  - Opened from the app (`probe_network wifi_settings`), it showed the Wi-Fi list and worked: the human turned Wi-Fi off there. So the popup can offer Wi-Fi settings.
- **Window poses** (`WorldSpaceNative`'s `onCreateSolveTransform`; distances from the world's origin, about where your head was at launch):
  - the globe: 1.70 m;
  - right of it (`Placement.right`, turned 27–44° toward you): the shelf at 1.05 m and the fares window at 1.03–1.18 m;
  - Chupi's perch: 1.69 m, on the left (gap 388 dp).
- **The system doesn't keep windows apart.** With the perch mirrored to the right (DBG `perch_spot right`, the same gap), it opened at 49.8° and 1.46 m while the fares window sat at 47.5° and 1.18 m, so they overlapped. `Placement` lines a window up with its anchor only. That's moot now that the perch stays left.

#### Checks
- **The build:** the `:core` and app unit tests pass; lint has 0 errors (47 warnings); the debug and release builds succeed.
- **On the headset:** the build with both offsets, and the human's "Both look right".
- **Not installed:** the final build (the same, less a probe spot nobody tried), because the headset had disconnected.

#### D55: what's left
- **Step 1, the boards:**
  - 41: the popup under the dock;
  - 42: the No Internet page in the results, About, Things to do, Plan my trip and Chupi's box, and the back-online snack;
  - 44: the welcome's line.

  Board 43 (the new sides) is dropped.
- **The build:** the connection watcher (ONLINE needs a validated, unblocked default network), the popup with Wi-Fi settings, the pages and the welcome's line. ACCESS_NETWORK_STATE moves to the main manifest then.

### Human checklist
- [ ] **The welcome line:** pick one of D55's three drafts, or write your own.
- [ ] **The landmark preview:** should it come nearer too, like the shelf it replaces?
- [ ] **The go-ahead** for the boards (step 1).

## V2 round 5: the nearer windows undone, and Chupi's ring (2026-11-27)

#### The human's reports on the step 0 build
- **"The low white dot button is rendered behind the menu and I cannot interact with it":** the shelf's content, drawn 0.15 m nearer, covered the system's caption bar under the window, which stays on the window's plane.
  - **First try:** the window was made 0.075 m taller than its content, so the bar dropped clear. Then: "The button still looks a bit behind the Z axis of the main menu. Can you actually move it closer to the player."
  - **Their choice:** "Undo the 0.15 m". Done: the shelf, the results and Trips are as on `main`.
- **"Chupi volume is far bigger than it needs to be … a huge rectangle appears white below":** the volume's base panel, sized to the 0.44 × 0.98 m footprint. "The current placement of the perch is good, it's just the size of the volume that's too big … Move the volume … And shrink it."
- **"Chupi's white circle around it needs to disappear when the user is not focusing their view on the bird":** done (below).

#### What the headset showed
- **No API places a window nearer:**
  - `Placement` takes only an anchor, Top/Bottom/Left/Right (`Placement.Orientation`) and a gap;
  - the system's call (`PlacementConfiguration`, `javap` of core 6.1.9) carries only the anchor id, the orientation and the offset;
  - `WindowContainerParamsUpdater` sets only the caption bar's type, the resize restriction, the base panel and the glass.
- **The perch never moved:**
  - opened at 0.38 m deep, its center was 1.58 m from the origin; at 0.98 m, 1.89 m, 0.31 m farther along its own z. So the system keeps a volume's front face where it places it, and a deeper volume only grows backward;
  - Chupi, 0.30 m in front of the deep volume's center, sat where it sits at the shallow one's center;
  - the volume is back to 0.38 m, with Chupi at its center: the same spot the human called good, with the old small base panel. `chupi_perch state=landed … inside=true`.
- **The ring at opacity 0** (DBG `chupi_halo 0`): the human saw it "only on look". `CompanionVisualConfig.HALO_OPACITY` is now 0 (it was 0.10, always faintly there).
  - A pinch still lands: `chupi_tap source=pinch view=room` opened the box, and `view=perch` closed it.

#### Done
- **Removed:** `PERCH_FORWARD_M`, `RIGHT_WINDOW_FORWARD_M`, the bar clearance, `PerchProp.setForward`, DBG `perch_forward` and `window_forward`.
- **Kept:** the connection probe, DebugCommandProvider, and DBG `perch_spot right` (debug builds only).
- **CLAUDE.md:** the facts above replace the nearer-windows notes.

#### Checks
- The `:core` and app unit tests pass (130 result files, 0 failures), lint has 0 errors, and the debug build succeeds.
- Installed on the headset. The human: the menus and their bar are OK. The perch and the ring were confirmed from the event log.

### Human checklist
- [ ] **Chupi:** the perch's size and Chupi's spot, and the ring showing only when you look.
- [ ] **D55's open items:** the welcome line, and the go-ahead for the boards.

## V2 round 5: Chupi's ring rolled back, and the trip labels apart (2026-11-28)

#### Chupi's ring
- **The 3D ring at 0:** "The ring outline doesn't increase its alpha when I look at it at all". At opacity 0 the system's highlight has nothing to brighten. (The first "shows only on look" was likely misread.)
- **A 2D ring** in the perch window, round Chupi, with SpatialUI's `spatialHoverEffect`, alpha 0 at rest and 0.35 on look. The human: "still barely visible when I'm not looking", then the same with `scale(0.01f)` added at rest, after an uninstall (`cmd package uninstall -k`, keeping the data) and a reinstall.
- **Rolled back:** "it was better before … keep it how it was". The ring is 0.10 again, as on `main`, and the 2D ring is gone.

#### The trip labels
- **The human:** "From - City A, To - City B … get overlayed on top of the main City A to City B - distance text … there should be space between each other". On the headset's trip (SYZ → DXB, about 500 km), the arc's midpoint lies among the pins.
- **Now** (`LabelPlanner.planTrip`, `clearOfPins`): the route's label moves north and the fare's south, a label height + LABEL_GAP_M at a time, at most `LabelConfig.MAX_ROUTE_MOVES` (6), until each clears the From and To labels. Long trips don't move (TIJ → CUN).
- **Tests:** LabelPlannerTest `onAShortTripTheRouteAndFareLabelsMoveOffTheFromAndToLabels` and `onALongTripTheRouteLabelStaysOverTheArc`. All 130 result files pass, BoundsTest included.
- **On the headset** (SYZ → DXB): the human, "Clear now".

### Human checklist
- [x] **A short trip on the headset** (SYZ → DXB): the route label clear of the From and To labels ("Clear now").
- [ ] **D55's open items:** the welcome line, and the go-ahead for the boards.

## V2 round 5: Talk to Chupi in the controls column (2026-11-28)

The human, pointing at the design canvas's Chupi page: "Can you add a button to summon Chupi again like it shows in this artifact? Also, add it to the left side tool bar and make sure the current size is expanded to add this new button."

#### What the boards show
- Talk to Chupi, a hummingbird icon, in the controls column after the divider and above Landmarks, pressed while Chupi's box is open (the canvas's `V2ChupiFtue*` boards; `docs/ui/30_v2_chupi_hello.png`, whose README row says the same).
- Until now nothing built it: the only way to call Chupi back was to pinch the bird, and once Settings' switch was off it stayed away.

#### Done
- **The button** (`GlobeControls`): a `ToolToggle` with `ic_gh_chupi` (transcribed from the boards' SVG) and `chupi_button`, "Talk to Chupi". It's pressed while the box shows (`ChupiChat.ui.open`) and waits while the date panel is open, as the other buttons do.
- **What it does** (`CompanionSession.summon`, through `SearchViewModel.onChupi`). It makes the same call as a pinch on Chupi (`CompanionEvent.Tapped`), so the director needed no change:
  - Chupi in the room: it flies to its perch and its box opens there. With the box open, it closes. While the walk-through shows in the box, it chirps, as a pinch does.
  - Chupi switched off: Settings' switch turns on, and Chupi is called once it has flown in.
  - Not in the room yet (the Stage opening, the model loading, the room closed by the system): the room is asked for again, and Chupi is called once it's there, within `CompanionConfig.SUMMON_WAIT_MS` (30 s).
  - Settings opens above the perch, where the box sits, so it closes first.
- **Fixed on the way:** a Chupi switched on again while it was flying off never came back (`maybeShow` saw it still shown). It now comes back once it has gone (`vanish`).
- **The column's size.** It wraps its buttons, so it grew by the button and a gap: about 480 dp tall (0.50 m at DOCK_SCALE), from about 418 dp (0.44 m). Its width and the buttons' 56 dp are unchanged.
  - **Chupi's room plan:** the column still fits in its 0.6 m footprint (`COLUMN_FOOTPRINT_HEIGHT_M`), now 5 cm clear above and below instead of 8.
  - **Tried and kept:** at 0.66 m, RoomSpotsTest's perch came out at 31.4°, not 31.8°. A taller box gets sparser samples in `RoomSpots.outline`, so the perch moved nearer the globe, not away. The footprint stays 0.6, and the perch stays where the human approved it.
- **EVT:** `chupi_summon source=button|debug result=call|close|chirp|switch_on|pending settings_closed at`, then `chupi_summon result=call when=shown` when a pending call goes.
- **DBG:** `chupi_summon`, the button's path.
- **CLAUDE.md** has the section.

#### Checks
- **The build:** the `:core` and app unit tests pass (130 result files, 749 tests, 0 failures), lint has 0 errors (46 warnings, none in the new code), and the debug build succeeds.
- **The design verifier** isn't on this PC (no `.claude/skills/spatial-ui-design-style`), so it didn't run. The new code uses only `ToolToggle`, the existing tokens and a new string, with no color or size literals.
- **On the headset:** installed (PB321XPGL6110024G, 2026-11-29 02:34). Not run yet: the headset was asleep and not being worn.

### Human checklist
- [ ] **On the headset:** Talk to Chupi with the box closed, with it open, and with Chupi switched off in Settings; the column's height beside the globe.
- [ ] **D55's open items:** the welcome line, and the go-ahead for the boards.

## V2 round 5: is Chupi on the scene, and Talk to Chupi in the walk-through (2026-11-29)

The human: "Can you make sure this new button is covered in the first time user experience? As well, there was a bug that made Chupi disappeared. Please make sure to keep track of when Chupi is and isn't on the scene, and if it doesn't detect, this button should automatically be usable. If the user is on the first time user experience, then it would be unusable. It only ever becomes usable if there is another bug that forces Chupi to disappear. If the latter is ever the case, please just add a tooltip that lets the user know something like 'Ooops, seems like Chupi went for a walk. Press X button to summon it back'."

#### The disappearance
- **Not reproduced.** The headset's log buffer held nothing from the app, so the human's own case is unknown.
- **Found by reading the code,** the ways Chupi can be gone while the app's state says it's here, or with nothing left to bring it back:
  1. the system closes the room while the globe stays in front: the app waits for the globe to come back to the front, which never happens;
  2. the room went as the globe came back, in that order reversed: the same wait;
  3. a new room attached before the old one said it went: the new one's Chupi was taken as already shown (**fixed**);
  4. Chupi wanted again while our own close of the room was on its way: nothing asked for it again (**fixed**);
  5. the model failed to load: never tried again;
  6. no geometry as it appeared, so it stayed hidden with the director sure it was there.
- 1, 2, 5 and 6 are left to the button. In 1 you may have closed the room yourself, so the app doesn't open it again by itself.

#### Done
- **Keeping track** (`:core`'s `Presence`, `PresenceTracker`; `CompanionSession.presence`): once a second, from what's drawn rather than from the director's state. States off, waiting, coming, on_scene and missing; a first arrival gets 20 s and a Chupi that was here 5 s before it counts as missing. Every change logs `chupi_presence`, with why, so the next disappearance leaves its cause in the log.
- **The button** (`ChupiButton`): unusable while the walk-through runs, a replay and the moments before the welcome included; usable whenever Chupi is missing, even with the date panel open. Outside the walk-through, with Chupi here, it works as before.
- **The note** (`ChupiTip`): while Chupi is missing, beside the column with its pointer on the button, which is ringed: "Oops, seems like Chupi went for a walk! Press Talk to Chupi to summon it back." It keeps off the globe at the Globe level and Region.
- **Bringing it back** (`recover`): everything that could have stranded Chupi starts over, the room included.
- **Covered in the walk-through:** the last card says "Can't see Chupi later? Pinch Talk to Chupi, on the left." with the button's icon. A draft line for the client's review; boards 37 and 38 aren't redrawn.
- **DBG:** `chupi_lose hide|room` strands Chupi on purpose, to try all this.
- **CLAUDE.md** and `docs/prompts/companion_lines.md` have it.

#### Checks
- **The build:** the `:core` and app unit tests pass (131 result files, 760 tests, 0 failures; 11 new: PresenceTest and GlobeLayoutTest's note), lint has 0 errors (46 warnings, none in the new code), and the debug build succeeds.
- **The design verifier** isn't on this PC, so it didn't run.
- **On the headset, worn** (2026-11-29, 03:21–03:28; docs/evidence/chupi-presence/01_headset_events.txt). Chupi was stranded with DBG, and the human pressed the button each time:

| Case | Missing after | Back on its branch, box open, after the press |
| --- | --- | --- |
| Hidden (the headset had just come back from a pause, so a first arrival's time) | 20.1 s | 2.2 s |
| The room closed as the system closes it | 5.0 s | 4.2 s |
| The room closed, again, with the sounds fixed | 5.0 s | 4.3 s |
| Hidden on its perch, in the walk-through | 5.1 s | 3.1 s, the walk-through back in the box |

  - **In the walk-through,** the call was refused while Chupi was there and through the 5 s grace (DBG `chupi_summon`, the button's rule), and worked once Chupi was missing.
  - **No false alarm** in the session: `chupi_presence` went `waiting`, `on_scene`, and `missing` only after a DBG `chupi_lose`.
  - **The SDK measures Chupi in the room** (`drawn_m` 0.27–0.34), and the column is 473 dp, 0.49 m.
- **Found and fixed on the headset: Chupi's sounds died with its room.** After the room closed and opened again, the sounds it had already played failed (`chupi_sound … result=error`): a resource is released with the entity that used it unless it's persistent (knowledge base, resource management overview, its own example being audio). `CompanionAudio` now calls `toGlobal()` on each. After the fix, 0 errors, the same files included.
- **The perch window closed four times with `reason=user`** (03:25:12, 03:26:56, 03:27:02, 03:27:44). Chupi flew home each time, and in the walk-through it came back to a new perch by itself. If nobody closed it, the system did, and that's the next thing to look at.
- **The human's data:** the walk-through was shown with DBG `tour welcome` and the human ran it to the results, so the stored `tour` record went from skipped to done. The search failed offline, so no fare search was spent.

### Human checklist
- [x] **Worn, after the walk-through:** hidden and with the room closed, the note showed and Talk to Chupi brought Chupi back.
- [x] **Worn, in the walk-through:** refused while Chupi was there; after `chupi_lose hide` it worked, and the walk-through was back in Chupi's box.
- [x] **The perch window:** the human closed it those times, from its window bar (the system's log: `operation: CLOSE, reason: FROM_BUTTON`). What Chupi does then changed the same day (below).
- [ ] **How it looks:** the locked button in the walk-through, the ring, the note's place and text size.
- [ ] **No false alarm** in a longer session: zooming, every window, resting on the perch, taking the headset off and on.
- [ ] **The wording** of the note and of the last card's line.
- [ ] **D55's open items:** the welcome line, and the go-ahead for the boards.

## V2 round 5: the window bars' dot, no stretched text, and a Chupi the player sent off (2026-11-29)

The human, after the headset session:
1. "Chupi icon has the World Hop icon on the bottom button to close the volume. Can you make it to only be a white dot like the others. As well the same thing goes for the 'pick a destination' one. The icon should only go on the one below the planet, which would actually close the app altogether."
2. "When the player starts the first player onboarding, there is a slight resize issue that is visible for quite a small window of time before the next menu appears. The text appears stretched."
3. "Chupi is forced to reappear when the third stage of the onboarding takes place … It should always force the player to tap on the button if that happens."
4. "Chupi is forced to reappear sometimes … if the player closes the volume, Chupi shouldn't reappear automatically but they should be forced to [press] the button. In this instance, the tooltip shouldn't appear since it was the player who made that happen."

#### Done
- **The window bars (1).** The SDK has no setting for the bar's icon, so the rule was read from the headset's window-bar service: it draws the icon of the window's Activity, the app's where the Activity has none, and a dot while it knows no Activity. Every window but the globe is the SDK's `SpatialStubActivity`, which the app's manifest now gives a dot of its own (`ic_window_dot`, drawn as the system's). That covers every window but the globe's, the preview, Settings, the results and Trips included.
- **The stretched text (2).** Chupi's box was one window whose height went from 1021 to 482 px as the walk-through started, and the system scaled the old picture into the new size for a few frames. The window now keeps one size, clear but for the box at its foot; a growing answer doesn't resize it either. The card beside the globe is a new window for each card.
- **Sent off by the player (3, 4).** In the third stage Chupi came back because the walk-through fetched it a second or two after its volume closed, at any stage. Now closing its volume sends Chupi off:
  - sitting in it, Chupi goes with it, silently; elsewhere in the room it flies off with a goodbye;
  - nothing brings it back but Talk to Chupi, Settings' switch off and on, or opening the app again;
  - the button can be used, in the walk-through too, with no note and no ring; the walk-through goes on in the card beside the globe meanwhile.
- **Chosen here, for the human to change:** Settings' "Plan a trip with Chupi" doesn't bring a sent-off Chupi back by itself ("always force the player to tap on the button"); closing the empty branch window while Chupi is elsewhere counts as sending it off too.
- **EVT:** `chupi_dismissed with_window guiding`, `chupi_presence state=dismissed`, `chupi_summon result=return`. **DBG:** `chupi_lose close`.

#### Checks
- **The build:** 768 unit tests pass (131 result files, 0 failures; 8 new: CompanionDirectorTest 5, PresenceTest 2, WindowSlotTest 1), lint has 0 errors (46 warnings, none in the new code), the debug build succeeds, and its merged manifest gives SpatialStubActivity the dot.
- **On the headset, worn by the human** (2026-11-29, 03:51–04:05; docs/evidence/chupi-presence/02_headset_sent_off.txt), with a fresh install's first launch of their own (the stored data had been cleared):
  - **Sent off, after the walk-through:** Chupi's volume closed three times from its bar; each time Chupi went with it (`chupi_dismissed with_window=true`) and no note showed. Two presses brought it back (`result=return`), on its branch with its box open 1.8 s later; the third time it stayed away for the 31 s until the app was closed.
  - **Not seen:** sending it off inside the walk-through (its tests cover it).
  - **The bars and the stretched text:** the human, asked afterwards: "Both look right".

### Human checklist
- [x] **The bars:** a white dot under Chupi's volume, the shelf, Settings, the results and Trips; World Hop's icon under the planet only.
- [x] **The walk-through's start:** "Let's plan a trip", and every card after it, with no stretched text.
- [x] **Close Chupi's volume** after the walk-through: Chupi stays away, no note shows, and Talk to Chupi brings it back.
- [ ] **Close Chupi's volume** in each stage of the walk-through: the same.
- [ ] **The clear part of Chupi's box** (above it, up to 0.58 m): nothing behind it there needs a pinch.
- [ ] **D55's open items:** the welcome line, and the go-ahead for the boards.

## V2 round 5: the calendar on the right (2026-11-29)

The human, on the headset: "When choosing a date, the calendar view should appear on the right. Overlaying on top of the landscape window" (the landmark window: the shelf or the preview), then "Apply these changes without having to open the App".

#### Done
- **The date panel** no longer hangs under the dock. It opens over the window on the globe's right, 16 dp in front of it (PICO's guidance for an Augment before its window), as an Augment of that window, so it moves with it: the landmark shelf, the landmark preview (what the human's run had open), the results, and Trips (at its left, since it's far wider).
- **With no window on the right** it opens there anyway, beside the globe.
- **The dates step's card**, when Chupi can't show it, hangs under the dock, where the calendar was.
- **How:** `domain/DatesSession` holds the panel's state for the whole app; `DatesOverlay`, `DatesSpot`. The picker starts over from the trip's dates if the window under it changes while it's open.

#### Checks
- **The build:** 771 unit tests pass (132 result files, 0 failures; 3 new: DatesSpotTest), lint has 0 errors (46 warnings, none in the new code), and the debug build succeeds. The design verifier isn't on this PC.
- **On the headset:** installed (2026-11-29 04:12) and not opened, as asked. Not seen yet.

### Human checklist
- [ ] **The calendar** over the preview and over the shelf: in front of the window, readable, and every control pinchable; then over the results and Trips, and with no window on the right.
- [x] **From the last round:** the bars' dots and no stretched text as the walk-through starts ("Both look right").
- [ ] **From the last round:** closing Chupi's volume inside the walk-through.
- [ ] **D55's open items:** the welcome line, and the go-ahead for the boards.

## D56. Chupi offline: a multiple-choice trip finder (2026-11-28; boards first)

The human (2026-11-28): "We need a Convex auth gate to enable requests to be send to chupy … But before we to have chupy be available fully offline and without the need of AI capabilities. And ask basic questions to infer where you should go. It wouldn't be free chat, but instead be a multi option questionnare. First least change the mockups so have a visual on how this would look like."

#### D56: the human's choices (2026-11-28)
- **The places:** a bigger built-in guide of about 60 places (beaches, nature, snow and cities), each with its airport, best months and why it fits.
  - The 22 landmark cities keep their 3D preview.
  - The other places show on the globe.
- **The questions:**
  - the canvas's three: where you fly from, what you love on a trip, and when and for how long;
  - plus how far you'd fly, the weather you like, and who's coming.
- **Where it shows:**
  - at first launch, as step 1 of the walk-through: "Pick a place", with Help me pick, I know where I'm going, or browse the landmarks;
  - and whenever you pinch Chupi.
- **The canvas:** the "Chupi — first-time experience" row changed in place. The canvas keeps its versions.
- **Later:** a Convex auth gate in `uaybalam-website-tools`, so signed-in users can send Chupi real questions.

#### Step 1: the boards (done)
- **Where they are:** the canvas "GlobeHop Mockups" (https://claude.ai/artifact/DWhike76iSeJQDR3F7z9b9), page "Trip planner V2".
  - It's now version 1795898306-06c3; it was 1795889582-3f4a.
  - The row is now "Chupi — offline trip finder": 8 boards at 1920 × 1000.
- **The boards:**
  1. **Pick a place:**
     - "Where would you like to go?" and "Not sure? Answer four quick questions and I'll suggest a place and the best time to be there.";
     - Help me pick, I know where I'm going, and I'll look around;
     - the footer: "Works offline. Pinch me any time to pick again."
  2. **Where do you fly from?** Question 1 of 4.
  3. **Who's coming, and how far would you fly?** Question 2 of 4. This board is new: `V2ChupiFtueTravel`.
  4. **What do you love on a trip, and what weather?** Question 3 of 4.
  5. **When could you go, and for how long?** Question 4 of 4.
  6. **Chupi's picks:**
     - Tokyo (best match), Mexico City and Istanbul, each with its best months;
     - Mexico City has no 3D landmark, so its card says "Shown on the globe";
     - the footnote: "Picked from World Hop's built-in guide, right on your headset."
  7. **Tokyo in 3D:** "Set up Mar 27 – Apr 3" or "Back to my picks".
  8. **Trip set up:** Not now or Search, with "Searching fares needs the internet. Everything before this works offline."
- **Six questions in four steps:** two short ones share a step, as When already paired months and trip length.
- **Chupi's box** takes the walk-through's look (board 35):
  - "CHUPI" with the chirp mark, and Skip;
  - the stage bar;
  - a bold question, the chips, then Back and Next.
- **Gone:** every text field and Send button, and every reply that needs an AI ("What about fall?", "Is it crowded then?").
- **Unchanged:** the globe, the dock, the controls column and the shelf, as the row drew them before D51. So there's no "Plan your trip" title. The column's Talk to Chupi button is in the app now too (2026-11-28, above).
- **Not in the repo yet:**
  - the boards go into `docs/ui` (pages and PNGs) with the build;
  - Chupi's lines on the boards are drafts for `docs/prompts/companion_lines.md`.

#### How it touches what's planned
- **D55's board 42** (the No Internet page in Chupi's box) no longer covers Chupi, which works offline. It comes back with the signed-in chat.
- **D55's offline popup** ("…and chat with Chupi") needs new words.
- **D55's welcome line** goes over Chupi's greeting, before step 1's card.
- **D53/D54's gate:** the app stops asking it until the Convex gate is decided.
- **Talk to Chupi** (the column's button, 2026-11-28) calls Chupi as a pinch does, so it starts the questionnaire too. Its locked state in the walk-through and its note for a missing Chupi stay as they are.

#### Step 2: the build (2026-11-28)
The human's choices for it (2026-11-28): a bigger built-in guide that Claude drafts and they review; how far, the weather and who's coming as the extra questions; it starts at the walk-through's step 1, any pinch of Chupi and Talk to Chupi; the picks window only (no "Your first trip" panel); the AI chat switched off with its code kept for step 3; answers and picks kept only while the app runs.

- **What's built** (CLAUDE.md's D56 section has the detail):
  - **`:core`:** the guide (`finder/Guide`, `GuideCodec`, `config/FinderConfig`); the picks (`FinderScorer`, `TripDates`, `HomeAirports`, `BestTime`); the flow (`FinderReducer`); and `TripAction.SetUp`, one trip change for From, To and the dates, with `SelectSource.CHUPI` and `FocusReason.CHUPI`.
  - **The guide:** `app/src/main/assets/finder/places.json`, 60 places: the 22 landmark cities and 38 more. Claude's draft is for the human's review in `docs/evidence/d56-finder/01_guide.md`, with seven values marked to look at twice.
  - **The app:**
    - `AssetFinderGuide` and `FinderSession`;
    - the finder in Chupi's box (`FinderContent`) and in the walk-through's step 1;
    - the picks window (`chupi_picks`, one of `RightSpots`);
    - the preview's dates with Back to my picks;
    - the globe's ring for a place without a landmark;
    - the Ready card with Not now and Search.
  - **The chat is off** (`ChupiChatConfig.CHAT_ON = false`): the app makes no gate, PromptLayer or Claude request for Chupi, and Settings' privacy text says Chupi sends nothing.
  - **The words and boards:** Chupi's finder lines in `docs/prompts/companion_lines.md`; the canvas's 8 boards imported as `docs/ui` boards 45–52, with their README rows.
- **Fixed after the emulator run:**
  - The picks window's answer chips ran off its edge; they wrap now, as on board 50 (Compose's `FlowRow`, already in the app's layout library).
  - Every date choice without a peak read "Another good week", the first one too and whatever the length. The first now reads "The best fit for your months" ("The next good time" when your months can't be booked), the others "Another good time".
  - "Next · N picked" is a plural (lint's PluralsCandidate).
  - The guide scored ski season twice for Lake Tahoe, Banff and Queenstown: in their best months and in their snow months. Their winter months now count only what isn't skiing.
- **Checks:**
  - **Unit tests:** 831 pass (`testDebugUnitTest :core:test`), none fail. New: GuideCodecTest (11), FinderScorerTest (13), TripDatesTest (8), HomeAirportsTest (6), BestTimeTest (4), FinderReducerTest (14), BundledFinderGuideTest (3), and TripReducerTest's SetUp case.
  - **Lint:** 0 errors, 47 warnings, none in the finder's code.
  - **The design verifier:** only D34's accepted R1b.
  - `:app:assembleDebug` builds.
- **On the emulator** (2026-11-28; the human's data backed up first and restored after, identical byte for byte; fake fares, so no SerpApi search; 2–3 FPS with the Mac's screen asleep; `docs/evidence/d56-finder/`):
  - **The guide** loads in 24–110 ms (60 places).
  - **A pinch** opens the offer in Chupi's box. Question 1 offers San Diego (the trip's From) and Timbuktu (a recent search's From).
  - **From San Diego** (a couple, anywhere, cities, food and history, mild, March and April, a week) the picks are Lisbon, Madrid and Rome, and the picks window takes the shelf's place. Show me others: New Orleans, Tokyo, Kyoto & Osaka. Somewhere closer: San Francisco, Los Cabos, Denver.
  - **San Francisco** (no landmark): the globe flies there and rings SFO, and the picks window shows its months and two date choices. Set up gives SAN → SFO, Sat Mar 13 – Sat Mar 20, in one trip change (both airports `source=chupi`); the route and the title follow. Search runs the fake fares, and the results replace the picks.
  - **A pinch afterwards** says "Your picks are still here".
  - **Denver** (a landmark city): the Colorado State Capitol's preview with Chupi's dates; Back to my picks returns to the picks window.
  - **The walk-through** (DBG `tour replay`, then `tour show_me`): the welcome in Chupi's box, then step 1 offers the finder under the stage bar while the shelf opens, as before. From San Diego (family, under 4 h, beaches and nature, warm, December and January, a long weekend) the picks are Puerto Vallarta, Los Cabos and Lake Tahoe. Set up gives SAN → PVR, Fri Dec 18 – Mon Dec 21, and the walk-through moves on to Search by itself.
  - **No network for Chupi:** no gate, PromptLayer or Claude event in the 557 lines of the run.
  - **No crash or ANR.**
- **Seen in the run, for the human to decide:** the weather counts 15% and never rules a place out. So a warm trip can still get a cold place when few warm ones are within reach: Lake Tahoe, third for the warm beach long weekend above. The fix to Lake Tahoe's winter months doesn't change that pick (its score drops from about 0.69 to 0.59, still above Denver's 0.56).
- **Captures:** DBG `volume 0.25` shrinks the globe's window but clips its sphere, so the globe doesn't show in them; the full-size globe with the trip's pins was checked separately.
- **Not checked:** the headset (the box and its chips under a pinch, the picks window beside the full-size globe, the preview's taller card), real pinches on the chips, and a fresh install's first walk-through.

#### Typing your airport (2026-11-28)
The human, on Question 1: "Here lets allow manual input", then "The manual input field will show when clicking on somewhere else".

- **What changed:** Somewhere else no longer hands over to the dock's From.
  - It opens a field in Chupi's box ("Type a city or airport code", with a close icon), focused, with the keyboard open.
  - Up to three matching airports show under it as chips, from the dock's own airport search after its debounce. With none: "No airport found. Try a city or a 3-letter code."
  - A match, a home chip or the keyboard's search key (an exact code or the only match, the dock's rule, now `AirportSearch.keyPick`) answers step 1 and sets the trip's From.
  - The field closes with a pick, its close icon or another step, and the keyboard goes with it.
  - Chupi's box is focusable again (C4's value) so the field takes the keyboard.
- **Checks:** 834 unit tests pass (FinderReducerTest's two new cases and `keyPick`'s); lint 0 errors; the design verifier only R1b.
- **On the emulator** (your data backed up first, restored after; real keys through the system keyboard with `input text`):
  - "tiju" gave one match (`finder_from_search chars=4 count=1`), and picking it set From to TIJ (`source=chupi`), closing the field and the keyboard (`keyboard_closed reason=finder_field`);
  - "LAX" and the keyboard's Enter picked LAX;
  - "zzqx" found nothing (`count=0`);
  - the close icon closed the field without an answer;
  - the walk-through's step 1 opens the same field under the stage bar.
  - No crash, and no gate, PromptLayer or Claude event (402 lines).
- **Fixed in the run:** the field's placeholder was dark grey on the dark box, barely readable. It now uses the boards' light grey, as C4's chat field did.
- **Evidence** (`docs/evidence/d56-finder/`): 25 (the field open), 26 ("tiju" typed, Tijuana offered), 27 (Tijuana picked), 29 (no match), 30 (the walk-through), and `03_typing_events.txt`.
- **Captures:** the emulator's camera had been turned to the left by then, so the perch window was reopened on the left (DBG `chupi_perch close`, `perch_spot left`) to bring Chupi's box into view.

#### The picks window fits what it shows (2026-11-29)
The human, on a capture of Zurich's details (one date, the Set up button far below it): "This screen might need to dynamically change height based on how many entries are in the results".

- **What changed:** the picks window opens at 780 dp as before, then takes its content's height, from 240 to 780 dp.
  - `ui/common/fitWindowHeight` lays the content out at its own height, whatever the window's height is now, and hands it to MainApp. MainApp pins the window to it with `windowConstraints` (min = max), as the globe's side follows its level (`WindowContainerConstraintsScope`: with ContentSize, the constraints set the window's size).
  - Past 780 dp the list scrolls, as before; the list's and the details' scrolling parts now wrap their content (`weight(1f, fill = false)`), so Set up sits right under the dates.
  - Until the window has the new height, the content is drawn transparent (at most 1.5 s), so a frame the system scales during the resize can't show squeezed text (Chupi's box, 2026-11-29).
- **Checks:** 834 unit tests pass; lint 0 errors; the design verifier only R1b.
- **On the emulator** (60 FPS; your data backed up first):
  - three picks: 780 dp, the list scrolling as before;
  - Lisbon's details, two dates: 469 dp, the window there in 43 ms; back to the picks, 780 dp in 46 ms;
  - Lake Tahoe's details, 14 nights in December, one date (your Zurich case): 397 dp in 24 ms;
  - the picks with none to show (after DBG `finder reset`): 240 dp, the minimum.
  - **The resize** in a recording (about 45 fps): one frame at the new height with the window's top where it was, one blank frame, then the window recentered on its old center. No squeezed text in any frame. The blank frame and the recentering are the system's.
  - No crash and no ANR.
- **Your data:** someone was using the emulator during the run (the camera moved, and Talk to Chupi was pressed about 20 times in five seconds), so I didn't stop the app to restore. The data matched the backup byte for byte but for `files/profileInstalled`, which Android rewrites on each install. The session went back to real fares and the full-size globe (DBG `fares real`, `volume 1.42`, `perch_spot left`).
- **Evidence** (`docs/evidence/d56-finder/fit/`): `01_picks.png`, `02_to_details.mp4` (picks to Lisbon's details), `03_details_two_dates.png`, `04_back_to_picks.png`, `05_snow_picks.png`, `06_details_one_date.png`, `07_normal_layout.png` (Lake Tahoe's 397 dp window beside the full globe) and `events.txt`.

#### Next
- **Step 2, the build:** done (above). Its plan, kept for the record (its own plan once the human approves the boards):
  - **`:core`:**
    - the guide, `assets/finder/places.json`: about 60 places, each with its airport, tags, monthly scores, peak windows and reasons. A codec and rules check it against `airports.tsv`;
    - the scorer: styles, weather by month, who's coming, distance band and months. It gives the best match, "Show me others" and "Somewhere closer";
    - suggested dates, aligned to weekends.
  - **The guide's places:** Claude drafts them and the human reviews them, as with D43's facts.
  - **The app:**
    - the questionnaire takes the place of the chat field and the quota line in Chupi's box;
    - the walk-through's "Pick a place" starts it;
    - the picks get a panel on the right (`RightSpots`);
    - "Set up this trip" fills From, To and the dates.
- **Step 3, the Convex auth gate** (`uaybalam-website-tools`, surveyed 2026-11-28):
  - **What's there:**
    - Convex 1.47.0 with Convex Auth (a Resend magic link and a studio allowlist; production `proficient-guanaco-615`);
    - one HTTP action gated on a signed-in user (`convex/http.ts` `/rooms/remove`).
  - **What's missing:** an AI call, a rate limiter, and a way to sign in on a headset (a pairing code through Convex Auth's `ConvexCredentials` provider).
  - **What blocks it:** that repo's PRD lists "Claude API or any AI feature" as a non-goal, holds to $0 a month, and admits only studio members.
  - **So step 3 starts with a decision:** amend that PRD, or use a separate Convex project.

### Human checklist
- [ ] **Review the 8 boards** on the canvas's "Trip planner V2" page, row "Chupi — offline trip finder" (now also `docs/ui` boards 45–52): the questions, their order and options, and Chupi's lines.
- [ ] **Review the guide's draft** (`docs/evidence/d56-finder/01_guide.md`): the places, their months, highs and peaks, and the pitches, the ones marked ⚑ first. Name any places it must have.
- [x] **The go-ahead** for step 2, the build (2026-11-28).
- [ ] **The weather rule:** keep it a 15% weight, or leave out places far off the chosen weather (as the reach does with distance).
- [ ] **On the headset:** pinch Chupi and answer the four steps (type your airport through Somewhere else too); the picks window beside the globe; Tell me about a landmark city (the preview's dates) and another place (the ring); Set up and Search.
- [ ] **The first walk-through** (Settings → Help → Plan a trip with Chupi): step 1's offer in Chupi's box, and Set up moving on to Search.
- [ ] **The picks window's height, worn:** Tell me about a place without a landmark and go back. The window should shrink and grow with no stretched text. Is the blink and the recentering as it resizes acceptable?
- [ ] **Step 3's decision:** amend `uaybalam-website-tools`' PRD for Chupi, or use a separate Convex project.

## D57. Offline mode and live mode: Save plan and offline day plans (2026-11-29)
The human, on the saved trip's Flights card ("Pick your return flight on Google Flights"): "I worry about Serp API requests and want to ensure I can still offer an offline experience. Im thinking instead of "Search" it would say "Save Plan" and would skip the departure. Perhaps that section would link you directly to book." Then: "Lets not keep the live fares with the save plan mock. That said, lets remember that it's part of the offline mode, there should be another mode where the live services can still work".

#### D57: the human's choices (2026-11-29)
- **Two modes.** World Hop gets an offline mode, which needs no internet and makes no SerpApi request, and a live mode, where the live services still work: SerpApi's fares and places, Wikivoyage, Plan my trip, and Chupi's chat once step 3's gate is in.
- **Offline mode ends in Save plan, not Search.** Chupi's last card and the dock's button save the trip as a plan: From, To, the dates and the travellers, with no fare search.
- **No departure to pick.** A saved plan has no chosen flights. Its Flights card shows the two legs and Book on Google Flights, which opens Google's search for that trip: the `q=` link the app already builds, with no API call.
- **The mock shows no live fares** (the human's answer, 2026-11-29). Live mode keeps today's Search, fares and results.

#### Step 1: the boards (2026-11-29)
On the canvas's "Trip planner V2" page, row "Chupi — offline trip finder" (version 1795980171-3f81), and in `docs/ui` (52 redrawn, 53 new):
- **Chupi 8 · Trip set up — Save plan, no fare search** (board 52): Chupi's Ready card says "Save Tijuana → Tokyo, Mar 27 – Apr 3 to your trips? You can book it from there.", with Not now and Save plan, and "Saving works offline. Booking opens Google Flights." The dock's button reads Save plan.
- **Chupi 9 · Plan saved — Book opens Google Flights** (board 53): the Trips window with the new plan selected (New, Plan, "Saved just now").
  - Its Flights card, "Not picked yet", lists Going and Coming back with their dates and "any flight that day", then Book on Google Flights: "Opens Google Flights with these dates in the browser. You pick the flights and pay there."
  - Beside it: Tokyo from Chupi's built-in guide (the pitch, Best time, the bars) and When you land (the guide's highs and the cherry blossoms' peak, and the money). The toast says "Plan saved to your trips", with Undo.
- **What I drew beyond the request** (yours to change):
  - board 53 has no tab row, since Things to do and Plan my trip need the internet;
  - Chupi's guide takes Wikivoyage's About, and the local time (worked out from the chosen flights) is gone;
  - the header's Book moved into the Flights card, so there's one Book.

#### The human's answers (2026-11-29, planning step 2)
- **The mode:** "Settings switch, offline default". Live services, in Settings, is off on a fresh install.
- **The walk-through keeps its three steps:** "We need an offline version of "Plan your Days" with some premade plans of any suggestions chupy can provide".

#### Step 2: the build (2026-11-29)
What's built, in CLAUDE.md's "Offline mode and live mode (D57)":
- **The switch:** Settings → Live services, off by default.
- **No request while it's off:** `platform/NetworkGate` before every connection, and quiet paths so the UI never gets that far.
- **Save plan:** in the dock and Chupi's Ready card. A plan (a saved trip with no fare) shows in Trips with Book on Google Flights.
- **Offline Trips:** Overview | Plan my trip, Chupi's guide card and an offline When you land.
- **Plan my trip from Chupi's ideas:** `GuidePlanner` and `GuideItinerarySource`, with Plan again, editing and Add a stop's ideas.
- **The walk-through offline,** and boards 53 (with its tab row) and 54.

**What changed from the plan:**
- **DBG `save_plan` and `plan_guide_seed` weren't added.** Offline, DBG `search` is the dock's Save plan, and each plan takes the next seed.
- **DBG `plan_saved_undo` was added** for the toast's Undo, which adb can't pinch.
- **The ideas are spread over the trip.** On the emulator a week front-loaded them: days 2 and 3 got three stops, days 5–7 one, and the day home no morning. So `GuidePlanner` lays the parts out in rounds: every day gets one idea before any gets two.
- **The Plan tab's wording.** It said "from your flights" for a plan without flights, and "World Hop drafts a day-by-day plan from your flights" for the guide. It now names the guide, and a plan's dates; the AI's copy for a plan says dates too.
- **`plan_add_sheet` logs `ideas`.**
- **The canvas:** board 53 has a tab row (Overview | Plan my trip) and board 54 is new (version 1795985946-850d).

**Checks:**
- 854 unit tests pass (`testDebugUnitTest :core:test`).
- Lint has 0 errors (47 warnings, all from before).
- The design verifier reports only R1b.

**The emulator run** (`docs/evidence/d57-offline/`, the events in `events.txt`). The human's data was backed up first and restored byte for byte after.
1. **Offline from the first launch** (`live_services on=false`): the dock reads Save plan, with "Ready. Save plan keeps this trip in Trips." (`05_dock_save_plan.png`).
2. **Save plan from Chupi's box:** Chupi's finder, then Lisbon, then Set up: the Ready card's offline copy (`01_ready_card.png`). Save plan logged `saved_plan_added source=chupi`, and Trips opened on the plan (`02_plan_in_trips.png`): the Plan chip, "Saved as a plan", Not picked yet, Book on Google Flights, Lisbon's guide card, highs of 68° F, the euro. Book with DBG `link_opener fake` captured `https://www.google.com/travel/flights?q=Flights+from+SAN+to+LIS+on+2027-04-03+returning+2027-04-10`.
3. **Plan my trip:** the ask card (`03_plan_ask_guide.png`), then `plan_ready … source=guide` in 9–11 ms, 8 days and 14 stops, "· from your dates" (`04_guide_plan.png`).
   - Plan again rearranged every day.
   - A move and its Undo both applied.
   - Add a stop lists Chupi's ideas with the day each is on (`06_add_stop_ideas.png`), and an added stop landed on Day 2's evening.
4. **The walk-through, replayed offline:**
   - the welcome's offline stages (`07_tour_welcome_offline.png`);
   - Chupi's finder, then Lake Tahoe, then Set up, then "Pinch Save plan to keep Reno in your trips." (`08_tour_save_step.png`);
   - Save plan (`saved_plan_added source=dock`, `tour_done mode=plan`): "Your trip to Reno is saved!", with Trips on Plan my trip (`09_tour_saved.png`);
   - a plan of Lake Tahoe's ideas (`10_tour_plan.png`).
5. **The human's fare trip offline** (`11_fare_trip_offline.png`): its flights with the Delta logo from the disk cache, Book, Overview | Plan my trip, Tokyo's guide card, highs of 50–54° F, the yen.
6. **No network use offline.** Across five offline launches the log has no `fares_requested`, `destination_requested`, `plan_prompt_loaded` or network logo or photo load, and no `network_blocked`: nothing even tried.
7. **Live mode:** `live on` with `fares fake`, `destination fake` and `plan fake` showed three tabs (`12_live_trips.png`) and the hint `ready_fares`, and Search opened the fake fares window (`13_live_fares.png`). `live off` closed it (`reason=offline`), and the hint went back to `ready_offline`. Logos and photos came from disk.
8. **The toast's Undo** removed a fresh plan (`saved_plan_undone`). Saving the trip again, twice, gave `saved_plan_duplicate` the second time.

**Not checked:**
- the toast on screen (the capture came before Trips opened);
- the gate's own refusal, since nothing reached it;
- anything on the headset.

**Your install is offline now.** Your prefs have no `live_services`, so after this build the app makes no request until you turn on Live services in Settings.

#### Open
- **A plan in live mode:** whether it can check prices ("Search fares for this plan").
- **D55's No Internet page and popup,** for live mode.
- **Things to do offline.**
- **A guide place flying into another city's airport** is named after the airport's city in the walk-through and the title: Lake Tahoe's trip says "Reno", as D51's titles do.

### Human checklist
- [ ] **Review boards 52–54** on the canvas (row "Chupi — offline trip finder", version 1795985946-850d) or `docs/ui/52_v2_finder_ready.png`, `53_v2_finder_saved.png` and `54_v2_finder_plan.png`: board 53's new tab row, and board 54, Plan my trip from Chupi's guide.
- [ ] **Review Chupi's ideas** in `docs/evidence/d57-offline/01_ideas.md`, the ⚑ ones first.
- [ ] **On the headset, offline (the default):**
  - the dock's Save plan and Chupi's Ready card;
  - the plan in Trips, and Book opening Google Flights with the dates;
  - Plan my trip from the guide: Plan again, moving a stop, and Add a stop's ideas;
  - the walk-through, from Settings → Help.
- [ ] **On the headset, live:** turn on Settings → Live services, then check Search and the fares window, Things to do, and Plan my trip with AI. Turning it off closes the fares window.

## D58. A fuller offline day: meals, check-in and check-out, the landing, neighborhoods (2026-11-29)
The human: "I need you to improve the offline planner, for example, breakfast, lunch, dinner entries." D57's offline Plan my trip laid out only Chupi's sights, about two a day for a week.

#### D58: the human's choices (2026-11-29)
- **Meals are local picks per place:** Claude drafts about 15 meal suggestions for each of the 60 guide places, unsure ones flagged; plain lines fill in when a long trip runs out.
- **Five stops a day, as before:** breakfast, a morning sight, lunch, an afternoon sight, dinner. Sunset and night ideas appear on lighter days. AI plans are unchanged.
- **Also:**
  - "Check in and settle" on Day 1, and "Check out" before the trip home;
  - for trips saved with a flight, Day 1 starts after the landing;
  - meals near the day's sights, so every idea and meal gets a neighborhood.
- **Board 54** redrawn from a real plan after the build.
- **Defaults in the approved plan:**
  - a day trip can fill one of a long weekend's two full days, with at most one per three full days;
  - the plain lines: "A café near where you stay", "A bite in {area}" or "A bite nearby", "A table in {area}" or "A table in {city}";
  - picking from Chupi's ideas in Add a stop puts the stop at the idea's own time of day;
  - about 1–3 new sights per place.

#### The build (2026-11-29)
What's built, in CLAUDE.md's "A fuller offline day (D58)":
- **The planner** (`:core`'s GuidePlanner): day frames from the landing, day trips, D57's fair sight layout with evening sights filling in, a day's second sight near its first, and meals following the day's areas. It holds every day to 5 stops counting the flights, so the parser keeps every stop it writes.
- **A meal on a stop:** `ItineraryStop.meal`, which the planner's JSON carries outside Claude's schema and the plan file stores; cards say Breakfast, Lunch or Dinner while the stop is in its part of the day.
- **Add a stop:** Chupi's ideas land at their own time and the column scrolls to the new card; the list shows each idea's meal or time and its area.
- **The content:** `ideas.json` version 2, with 869 sights (13–16 a place; 66 day trips in 48 places) and 1,007 meal picks (15–18 a place; 558 that work anywhere) in 454 areas (5–10 a place).
  - Three agents drafted it from v1 through `tools/finder_ideas/build_ideas.py`, which checks every rule, every v1 idea, and writes the review page.
  - Every v1 idea came back, reworded or turned into a meal; 50 lines are flagged ⚑ for you.
- **What changed from the plan:**
  - **A day trip's lunch** comes from its town or reads "A bite in {town}", never from the city's "anywhere" picks.
  - **Day columns fade at the bottom while they scroll.** A full day of meals with notes runs past the column's height, which was set for the AI's shorter cards.

**Checks:** 872 unit tests pass (811 in `:core`). The parser property tests cover every day count, trip-home day, landing time and three seeds, and the bundled test covers all 60 places in every season. The tool's self-test passes.

**The emulator run** (`docs/evidence/d58-meals/`, the events in `events.txt`). Your data was backed up first and restored byte for byte after. Offline throughout:
1. **A Lisbon long weekend** (`01_long_weekend.png`):
   - Day 1: check-in, Tram 28, sunset at Santa Catarina, then "Petiscos in Bairro Alto before the bars".
   - Day 2: sunrise at Senhora do Monte, breakfast, "Bacalhau à Brás at an Alfama tasca", Praça do Comércio, dinner.
   - Day 3: the Sintra day trip with "A bite in Sintra".
   - Day 4: "Pastéis de nata in Belém" before Jerónimos, then check-out.
   - Cards name their meals.
2. **Plan again** rearranged every day (`02_plan_again.png`).
3. **Adding from Chupi's ideas:** a Time Out Market lunch landed at midday and Tram 28 in the afternoon, both before dinner. The sheet lists each idea's time and area (`03_add_stop_ideas.png`).
4. **A lunch dragged after dinner** kept its meal but read Evening; Undo put it back at midday.
5. **A Lisbon week:** a sight every day and three meals on each full day. Evening sights filled the days that ran out of morning ones, and plain lines near the day's sights appeared late in the week (`04_week.png`).
6. **Your SAN → HND fare trip,** landing at 3:05 PM: Day 1 is the landing, check-in, Shibuya Crossing at night and "Wagyu yakiniku in Shibuya" (`05_fare_trip_landing.png`).
7. **A Tijuana → Tokyo week,** Mar 27 – Apr 3 (`06_tokyo_week.png`), which board 54 now shows: a hanami picnic in season, the Kamakura day trip, Kabuki, and Golden Gai after dinner.
8. **No network:** none of `fares_requested`, `destination_requested`, `plan_prompt_loaded`, network logo or photo loads or `network_blocked`; no crash.

**Not checked:** the headset, and a meal card's label on the board after a drag (the plan file shows its time of day changed).

#### Open
- **A 5-stop day with notes** runs past the column; the fade shows it. A taller column or a compact meal card would need a board change.
- **Breakfast in a sight's area** is rare: most places have one or two area breakfasts, so breakfast usually comes from the picks that work anywhere.

### Human checklist
- [ ] **Review the drafted content** in `docs/evidence/d57-offline/01_ideas.md`: the 50 ⚑ lines first, then each place's areas, meals and new sights. Edits go in `app/src/main/assets/finder/ideas.json`, or in the drafts through the tool's `--merge`.
- [ ] **Review board 54** (canvas version 1795993967-8373, or `docs/ui/54_v2_finder_plan.png`).
- [ ] **On the headset, offline:**
  - a long weekend and a week: meals, check-in and check-out, and a day trip;
  - Plan again, adding one of Chupi's meals (it lands at its time), and dragging a meal (its label hides outside its part of the day);
  - a trip saved with a flight: Day 1 starts after the landing.
- [ ] **The column fade** on a full day: whether it's enough, or a day should show all five stops.

## D59. World Hop in Simplified Chinese (2026-11-29)
The human: "Help me translate the app to Chinese."

#### D59: the human's choices (2026-11-29)
- **Simplified Chinese only** (zh-Hans), with 你.
- **Everything, airports too:** every screen, Chupi's guide and its ideas (now, before the English review), and Chinese airport and city names on the globe and in search.
- **Choosing:** the headset's language, plus Settings → Language (System, English, 简体中文).
- **Names:** World Hop and Chupi stay; Taiwan, Hong Kong and Macau, named as regions, are 中国台湾, 中国香港 and 中国澳门.
- **Things to do** (live mode) stays English: its categories read Google's English place types.
- **Upkeep:** a changed English line fails the tests until its Chinese is updated.
- **Defaults in the approved plan:** Google 航班, Google 地图 and 维基导游; Chinese names searchable in the English app too, shown only in Chinese; a system language change while World Hop runs restarts it; no new board.
- **The new data source** (approved with the plan): Wikidata (CC0) and Chinese Wikipedia's mainland titles for the airports' names, through `tools/build_airports.py`, from a committed snapshot.

#### The build (2026-11-29)
What's built, in CLAUDE.md's "World Hop in Simplified Chinese (D59)":
- **Language and region apart:** the UI's language is the resources Android chose, and the region is the headset's, so 简体中文 on a US headset keeps dollars, miles and Google's `gl=us`.
- **Settings → Language and the restart:** a choice restarts World Hop. The globe closes, the stores write what's pending, and a small helper in its own process opens the globe again once the old process is gone. A language change from outside (the system's App languages page, or the headset's language) restarts it too.
- **The English built in code became parameters:** the offline planner's lines, the month ranges (3月–5月、10月–11月), separators, distances, dates (the locale's own patterns) and the chirps' word count.
- **Search keeps Chinese:** FR-02's normalization now keeps every letter and digit and folds ø, ł, ß and the like (the PRD stays unchanged, as with every decision since D1; the 85 changed Latin names are reviewed in a golden test). A query with Han characters matches the Chinese city, aliases, name and country.
- **The airports' Chinese names:** 3,109 of 4,133 (1,128 of the 1,151 large ones), with cities and aliases, built from the snapshot; Traditional labels go through Chinese Wikipedia's own converter; four reviewed overrides (NRT, TPE, SJD, IBR) and one city fix (东京都 is 东京).
- **The translations:** 3,919 entries (549 strings and plurals, the guide's 196, the shelf's 184, 2,990 ideas and areas), drafted by seven agents through `tools/l10n/build_l10n.py`, which checks every rule and keeps each translation's English hash.
- **The looks:** in Chinese, every type role up to 17 sp is Medium (PICO Sans SC Medium behind Inter), larger SemiBold is Bold, nothing under 12 sp, and the body roles take their multiline line heights; the globe's labels are Inter Medium.
- **Live mode in Chinese:** fares ask Google in zh-CN; Wikivoyage tries the Chinese city names on Chinese Wikivoyage in mainland script, then English; Things to do stays `hl=en`.
- **The landmark editor** takes a new landmark's Chinese (`--name-zh`, `--fact-zh`, and a new city's), and its skill asks for it.
- **What changed from the plan:**
  - **The restart helper.** Restarting from the dying process handed the new launch to it, and PICO removes an app's windows when its main process ends; a helper activity (no window, its own process) ends the old process, waits for it, then opens the globe.
  - **Traditional labels are converted** by Chinese Wikipedia's converter (3,089 labels in 39 requests, kept in the snapshot): 129 of the large airports' names come from it.
  - **The overlays' text lengths count columns,** a Han character being two, as planned; the strings got no width rule (Chinese ran shorter everywhere seen).

**Checks:** 912 unit tests pass (core and app), including every bundled string, guide text, idea and shelf text fresh against its English, placeholders, numbers and plural forms kept, Simplified characters only, and an offline plan with Chinese on every stop for all 60 places. Lint passes. The design verifier reports only D34's R1b. `build_l10n.py --self-test`, `build_airports.py --self-test` and the landmark editor's 47 tests pass.

**The emulator run** (`docs/evidence/d59-zh/`, the events in `events.txt`). Your data was backed up first and restored byte for byte after, with the app's language back to System:
1. **The restart** (`01`, `02`): System → English → System → English. Each time a new process started within a second of the close, the helper waited about 50 ms for the old one, and the globe was ready about 7 s later, as at any launch; nothing was lost (`flushed=true`).
2. **In Chinese** (`10_globe_zh.png`): 规划你的圣何塞之旅, 出发地 · TIJ and 目的地 · SJO on the globe, TIJ → SJO · 2,603 英里, the dock's 蒂华纳 → 圣何塞, 往返 · 1 位成人, 1月2日 – 1月9日 and 保存计划. Every overlay loaded with nothing missing or stale.
3. **Settings** (`11_settings_zh.png`): 应用语言 with 跟随系统 · English · 简体中文.
4. **Search** (`16_final_search_zh.png`, the final build): 东京 lists HND 东京国际机场 and NRT 成田国际机场 (东京, 日本), then IBR 茨城机场 (水户, 日本). IBR's override fixed its name and moved it after Narita; `12` shows it before, as 百里飞行场机场 between them. The finder's Somewhere else found 2 airports for 北京.
5. **The shelf** (`12`, `13_shelf_zh.png`): 选择目的地 with 太空针塔 · 西雅图, 格里菲斯天文台 · 洛杉矶, 埃菲尔铁塔 · 巴黎.
6. **An offline plan in Chinese** for your San José trip: 办理入住，安顿下来, then the ideas and meals, and 在波阿斯简单吃点 on the day trip.
7. **A change from outside** (`cmd locale set-app-locales`) restarted it in English, then DBG `language system` brought back the headset's language.

**Not checked:** the headset; Chupi's box, the picks window and the Trips window in Chinese, which opened outside the emulator camera's view (the plan file and the events show their content); live mode in Chinese (no SerpApi, Wikivoyage or Claude request was made).

#### Open
- **Your review:** 210 flagged translations, and 2,854 airport rows on the names' review page: 1,024 airports with no Chinese name (they show English), 896 names from a converted Traditional label, 781 cities that didn't match OurAirports' town, and fewer of the rest, sorted by kind with the large airports first in each. Its last table adds Chinese Wikipedia's title for the 171 large airports where it isn't the name chosen (often a dash or an older official name; sometimes the one travellers use, as 阿姆斯特丹史基浦机场 for AMS).
- **SerpApi in zh-CN:** whether its price levels still read as low, typical and high (one live search, with your OK).

### Human checklist
- [ ] **Review the translations** in `docs/evidence/d59-zh/03_review.md`: the glossary (`tools/l10n/glossary.zh-Hans.tsv`) first, then the 210 ⚑ entries, the privacy and About texts, and Chupi's lines. Edits go in a draft through `python3 -I tools/l10n/build_l10n.py --merge`.
- [ ] **Review the airports' names** in `docs/evidence/d59-zh/02_airports.md`, the flagged rows first; fixes go in `tools/l10n/data/airport_names_overrides.zh-Hans.tsv`.
- [ ] **On the headset:**
  - Settings → Language: 简体中文, then English, then System; the restart on PICO's shell;
  - the type: PICO Sans SC Medium, legible at every size, nothing clipped;
  - Chupi's box, the picks, Trips and an offline plan in Chinese;
  - typing Chinese with the PICO keyboard in the dock and in Chupi's Somewhere else.
- [ ] **One live zh-CN fare search,** if you want it checked.



## D60. Your own API keys, and Plan my trip's prompt in the app (2026-11-30)
The human: "I want to start removing the .env api keys, we'll now require the keys to be local and having the user be the one to provide it in the settings menu for this initial release to get the live services to work, we can keep the current system prompts we added locally in the app instead of relying on prompt layer."

#### D60: the human's choices (2026-11-30)
- **Storage:** the keys are encrypted on the headset with an Android Keystore key, kept out of backups and never logged; Settings shows only their last 4 characters.
- **A free check** when a key is saved: SerpApi's account page and Anthropic's model list.
- **Only Plan my trip's prompt** moves into the app: "we'll keep chupi offline". Chupi's chat (off since D56) and its gate are untouched.

#### The build (2026-11-30)
What's built, in CLAUDE.md's "Your own API keys, and Plan my trip's prompt in the app (D60)":
- **No key in the APK.** The build reads only `CHUPI_GATE_URL` from `.env` (not a key). Your own `.env` is untouched, but its keys are no longer read: enter them in Settings once.
- **Plan my trip's prompt** is `BundledPlanPrompt` in `:core`: PromptLayer's live version 3 with only "GlobeHop" made "World Hop", Sonnet 5.5 at medium effort as before, version 4. The fetch, its cache and its keys are gone.
- **Settings → Your API keys,** under Live services:
  - a row each for SerpApi ("Flight prices and Things to do") and Anthropic ("Plan my trip with AI (Claude)"), showing "•••• 1a2b" and the check;
  - a sheet with a masked field, Show, Paste, Get a key (the service's key page in the browser), Remove (two taps) and Save.
- **The checks:** a key saved while Live services is on is checked first, and a wrong one isn't saved. One saved offline is checked when Live services comes on. A busy or unreachable service leaves it "Not checked yet" or "Couldn't check", never "Not accepted".
- **The keys take effect at once:** the fares and Things to do follow the SerpApi key, and Plan my trip follows the Anthropic key (Claude with a key, Chupi's guide without one, which then says where to add it).
- **Logs:** no key material is logged, not even the last 4 characters. The debug command that takes a key works only from the shell, and is logged as `<redacted>`.
- **The wording** for a missing or wrong key, the privacy text and the credits, in English and Chinese (43 entries; `sk-ant-` joins the protected tokens).
- **What changed from the plan:**
  - **A Keystore key that stops working** is made again at the next save, and the other service's key is stored again with it, so one renewal doesn't lose the other key.
  - **A debug fake checker** (DBG `key_check fake`) lets Settings' "Works · 212 searches left" show without real keys.

**Checks:** 930 unit tests pass (71 app, 859 core).
- **New tests:**
  - BundledPlanPromptTest (the request is the live one but for the name and the version);
  - ApiKeyTextTest, KeyBlobTest, KeyCheckTest and KeySlotTest;
  - ApiKeysOffTheApkTest (no key in BuildConfig, and the keys file left out of backups).
- **Also passing:** lint (no errors), the release build's compile, the design verifier (only D34's R1b) and `build_l10n.py --self-test`.

**The emulator run** (`docs/evidence/d60-keys/`, the events in `events.txt`). Your data was backed up first and restored byte for byte after, with made-up keys only:
1. **No keys:** the fares off, Plan my trip on Chupi's guide.
2. **Saved offline:** a made-up SerpApi key saved with Live services off was stored unchecked, and the fares took it at once.
3. **An unreachable service:** with the emulator's DNS down, turning Live services on gave an OFFLINE check, not a rejection.
4. **The real checks:** after an emulator restart (DNS back), the key decrypted, and SerpApi's account page rejected it (614 ms). A made-up Anthropic key was rejected by Anthropic's model list (243 ms) and wasn't saved.
5. **With the fake checker:** an Anthropic key turned Plan my trip to Claude, and the SerpApi row read 212 searches left (`03_key_sheet.png`).
6. **A restart:** both keys decrypted.
7. **Removal:** Remove and DBG `api_key_clear` emptied `globehop_keys.xml`.
8. **No leaks:** no made-up key sent through the provider or a broadcast appears in any log buffer.

**Not checked:**
- the headset (the Keystore there, Paste in a spatial window, the password keyboard);
- your real keys;
- a fare search or a plan with them, which would spend your SerpApi searches and Anthropic credits.

#### Follow-up: Settings' rows (2026-11-30)
The human, with a Settings screenshot: "Fix the artifacts below the labels on the settings page (Is there subtext?) also increase the padding a bit on the Not Added labels."
- **Yes, there's subtext:** Live services, SerpApi, Anthropic, Chupi, Chupi's sounds and Help's Plan a trip with Chupi have a line under their label. Their rows had a fixed 60 dp height, too short for two lines, so the second was cut off. They now start at 60 dp and grow to fit (`heightIn(min = SETTINGS_ROW_HEIGHT)`).
- **The key status** ("Not added", "•••• 1a2b" and its check) sits `KEY_STATUS_END` (8 dp) further in from the row's edge.
- **Evidence:** `04_settings_rows.png`.

#### Follow-up: Live services needs both keys (2026-11-30)
The human, with a Settings screenshot: "Only allow the user to enable live services if the API keys are added, otherwise gray the option out and keep it disabled."
- **The human's answers:**
  - both keys, SerpApi's and Anthropic's;
  - a Live services that's on without them is switched off, and stays off until it's turned on again;
  - the keys are still checked only once Live services is on, so nothing goes out while it's off (D57).
- **What's built** (CLAUDE.md's D60 section, "Live services needs both keys"):
  - **"Added" means stored,** checked or not, since a key added while Live services is off can't be checked yet (`:core`'s `LiveGate`, `ApiKeyConfig.LIVE_NEEDS`).
  - **Nothing goes out without both,** even before the keys are read at startup: what the app follows (`AppContainer.live`) is the setting and both keys together.
  - **Switched off:** a Live services that's on without both keys (an install from before D60, or a key removed) is turned off and saved off (`live_services_off reason=no_keys`).
  - **Settings:** until both keys are added, the switch is grayed out and off, and its line reads "Add your SerpApi and Anthropic keys below to turn this on." (with its Chinese).
  - **Refused:** turning it on without both keys is refused in Settings (`live_services_refused`) and through DBG `live on` (`debug_cmd_refused … reason=no_keys`).
- **Checks:** 934 unit tests pass (71 app, 863 core, with LiveGateTest's 4). Also passing: lint (no errors), the release build's compile, the design verifier (only D34's R1b) and `build_l10n.py --self-test`.
- **The emulator run** (items 12–16 in `events.txt`; made-up keys and the fake checker). Your data was backed up first and restored byte for byte after.
  1. **The launch:** your Live services was on with no keys, so it was switched off and saved off, with no moment of it on.
  2. **No keys, then one:** DBG `live on` was refused, and still was with only a SerpApi key.
  3. **Both keys:** `live on` worked, both keys were checked, and Plan my trip turned to Claude.
  4. **A key removed:** removing the SerpApi key turned Live services off, the fares off and Plan my trip back to Chupi's guide. From there to the capture, nothing was requested or blocked.
  5. **Settings** with only the Anthropic key: the switch grayed out with its line, and SerpApi "Not added" (`05_live_needs_keys.png`).
- **Your emulator** is restored as it was: Live services on, no keys. So its next launch turns Live services off; that's the gate, not a lost setting.

#### Open
- **The app's language.** When the D60 run began it was set to English (`[en-US]`), though I'd left it on System after D59. If you didn't set it, something else did; I put it back to English as I found it.

### Human checklist
- [ ] **Enter your keys** in Settings → Your API keys (copy them from your `.env` first, then you can delete those lines). Live services stays grayed out until both are in; then turn it on, and check that each row reads "Works", and SerpApi's searches left.
- [ ] **Live services without both keys:** grayed out and off, with "Add your SerpApi and Anthropic keys below to turn this on."; removing a key turns it off.
- [ ] **Settings' rows:** the line under Live services, SerpApi, Anthropic, Chupi, Chupi's sounds and Plan a trip with Chupi shows whole, and "Not added" sits a little in from the edge.
- [ ] **On the headset:**
  - Paste from PICO Browser after Get a key;
  - the password keyboard (no suggestions) and Show;
  - Remove's two taps;
  - a restart keeping the keys.
- [ ] **One fare search and one plan with your keys,** when you're ready to spend them.
- [ ] **Read the reworded texts:** the privacy text in Settings → About, the keys footnote, and the "Add your … key in Settings" lines (and their Chinese, now on `docs/evidence/d59-zh/03_review.md`).

## D61. A new package for VibeLab: com.uaybalam.worldhop (2026-12-18)
VibeLab rejected World Hop's first submission (commit `22ea1ab`) with "作品包名已被占用，请修改源码后重新提交": the package name is taken, change the source and resubmit. `com.uaybalam.globehop` is the package of World Hop's earlier PICO submission (`docs/SUBMISSION.md`), which isn't a VibeLab work, so there's no VibeLab work to update instead. The human: "Can you use this for everything, including the namespace and Kotlin packages? com.uaybalam.worldhop".

#### What changed
- **The package:** `applicationId` and `namespace` are `com.uaybalam.worldhop` (`app/build.gradle.kts`), and so is every Kotlin package: the 541 sources moved from `com/uaybalam/globehop/` to `com/uaybalam/worldhop/` in all seven source sets (`git mv`, so their history follows), with every `package`, `import` and full name changed (2,942 in 545 files). Every file's package matches its folder.
- **Also changed:** `:core:sharpRelief`'s main class (`core/build.gradle.kts`), the debug manifest's DBG action and provider authority (`com.uaybalam.worldhop.DEBUG`, `content://com.uaybalam.worldhop.debug`), RestartActivity's extra, the instrumented test's package and `docs/prompts/plan_my_trip_prompt.md`'s path. CLAUDE.md's commands name the new package.
- **Kept:** class names (GlobeHopApp, GlobeHopTheme…), the log tag `GlobeHop`, `globehop_prefs` and the other files' names, the Wikivoyage User-Agent, the PRD and this file's history.
- **On a headset** it's a new app beside the old one: nothing stored carries over (saved trips, settings, the keys, the tour's record), and it opens with the walk-through. Its debug commands don't reach the old app, and its provider no longer clashes with the old one's. The PRD's D-01 makes an applicationId permanent after the first store upload, which is why the old one can't be reused here.
- **No literal package elsewhere:** the code reads its own package at runtime (`packageName`); no asset, resource, test fixture or tool names it.

#### Checks (2026-12-18, the Windows PC, keyless: no `.env` or `local.properties` in the worktree)
- **934 unit tests pass** (71 app, 863 core) with `:app:compileDebugKotlin` and `:app:compileReleaseKotlin` (`docs/evidence/d61-package/01_checks.txt`).
- **The release manifests and BuildConfig** read `com.uaybalam.worldhop`, and the debug manifest's receiver, provider and classes are under it.
- **Not checked:** an APK (`assembleRelease`, VibeLab's build), lint, the emulator and the headset, and whether VibeLab takes the new package: only its own check can say.

#### Your checklist
- [ ] Resubmit the VibeLab work with the new commit (its draft gets the commit; the agreement and Submit for review are yours).
- [ ] On the headset, the next debug build installs as a new app beside the old one; uninstall `com.uaybalam.globehop` when you're done with it, and add your API keys again in Settings.
- [ ] Branches made before D61 (`sergio/chupi-offline` and others) still use `com.uaybalam.globehop`: merging them into `main` moves their new files to `com/uaybalam/worldhop/` by hand, and their `package` and `import` lines need the same change.
