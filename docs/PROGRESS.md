# GlobeHop — Progress

PRD: docs/PRD.md (v1.0, saved unchanged on 2026-10-25; same sha256 as the supplied file, `89b6bdaf…cefaf2`). Evidence: docs/evidence/phase-N/. UI references: docs/ui/ (see docs/ui/README.md).

| Phase | Status |
| --- | --- |
| 0 — Environment & scaffold | Done on the emulator (2026-10-25). Part A set up the PICO tooling at local scope. Part B added the planar scaffold, `:core`, EVT logging and the launch evidence. The human device steps are pending |
| 1 — Spatial shell & probes | Not started |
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
