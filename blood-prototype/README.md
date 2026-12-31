# Infinity Sky — Blood Prototype

A standalone, pre-alpha proof of concept that expresses Infinity Sky's core product surfaces in the
[Blood](https://github.com/anomalyco/blood) language with the first-party `ui` package. It lives next to
the production Android app and is intentionally separate from it: the shipped app remains Kotlin +
Jetpack Compose, and the Android release pipeline is untouched.

> **Status:** proof of concept only. This is not a full Blood rewrite of the Android application.
> It has no Android APIs, no real assistant, no microphone, no model inference and no device automation.

## What the prototype covers

| Surface | Implemented in this package |
|---|---|
| Home | Hero, feature summary cards, three-step segmented rail to Assistant / Chat / Macros |
| Assistant | Simulated listening / standby state, voice-replies switch, illustrative transcript, prompt buttons into Chat |
| Chat | Local transcript with seeded conversation, canned keyword replies, quick prompts, Clear / Restore, single-line composer with focus, selection, paste, undo, backspace and Enter-to-send |
| Macros | Four sample routines with local enable / run / stop state, duplicate-run notice, stop-on-disable |
| About | Infinity Sky branding, Arepally Jashwanth, “Innovation Beyond Limits”, OpenAI SkyDive inspiration, independent-project disclaimer, © 2026 Infinity Sky. All Rights Reserved. |
| Shell | Five-tab sidebar with selected semantics, Dark / Light palette toggle matching the Kotlin app's navy + sky palette, notice bar with dismiss, scrollable content |

Every interactive control is real `ui` state with stable ids, accessibility labels and keyboard focus.
Nothing is a screenshot or a mocked frame.

## What is deliberately not here

- Android `AccessibilityService`, overlay windows, foreground microphone/audio, `MediaProjection`,
  notification listener access, SMS / phone / contacts, LiteRT-LM, OCR and the MCP server.
- Real voice capture or speech synthesis; listening and voice replies are state previews only.
- Real macro execution, intents, shortcuts, background work or notifications.
- Network calls or model inference; replies are canned strings selected from keywords.
- A chat transcript with full multi-line editing or persisted history; all state is in memory.

Opening a native window also requires a Linux desktop stack the CI does not install (`wgpu-native` v29,
a Vulkan driver and the Wayland/XCB/FreeType/HarfBuzz/Fontconfig runtime libraries). Without a renderer,
`ui.run` returns `2`; the headless test suite still runs.

## Package layout

```
blood-prototype/
├── package.blood     # standalone manifest: infinity_sky_blood, toolchain 0.0.28, ui dependency
├── package.lock      # pins ui and its transitive Blood packages to the v0.0.28 revision
├── main.blood        # State, Msg, draw, on and main (infinity_sky.main)
└── main_tests.blood  # 20 headless interaction tests (ui.Scene + ui.Window.headless)
```

- Package name: `infinity_sky_blood`
- Namespace: `infinity_sky`
- Entry: `infinity_sky.main`
- Toolchain pin: `0.0.28`
- Capabilities: `caps: []`; tests get `test_caps: [.Env, .Fs, .Process, .Stdio]`
- Dependency: `Dep { name: "ui", source: .Blood, allow_ffi: true, allow_callbacks: ["blood_ui_live_relayout_cb"] }`

## Running it (Linux x86_64)

CI uses the pinned Blood `0.0.28` Linux archive:

```
https://github.com/anomalyco/blood/releases/download/v0.0.28/blood-0.0.28-linux-x86_64.tar.gz
sha256 6722f48ec0407017595c0539682077132385607710f1657e3766884a6483365b
```

Extract it to a directory that keeps `blood` and `std-store/` side by side, put that directory on
`PATH`, and export `BLOOD_STD_STORE=/path/to/unpacked/std-store`. The package targets `ui`, which
needs Clang 19 or newer on Linux (CI installs `clang-20` from apt.llvm.org and sets `BLOOD_CC=clang-20`),
plus the development headers for Wayland, XCB, xkbcommon, FreeType, HarfBuzz, Fontconfig and D-Bus for a
full desktop build. Headless check/test/build also work with Clang 20 and the archive's std-store alone.

```sh
# From blood-prototype/, with Blood 0.0.28 on PATH:
export BLOOD_TOOLCHAIN=local          # use the pinned binary directly
export BLOOD_TOOLCHAIN_AUTO=0
export BLOOD_CC=clang-20
export BLOOD_STD_STORE=/path/to/blood-0.0.28/std-store

blood pkg lock
blood pkg fetch
blood check
blood lint .
blood test                            # 20 tests, no native window required
blood build infinity_sky.main -o /tmp/infinity-sky-blood
```

`package.lock` is committed and only needs regenerating with `blood pkg lock` if the dependency graph
changes. `blood` resolves the `ui` dependency and its transitive packages from the `v0.0.28` tag of
`anomalyco/blood`.

## Tests

`main_tests.blood` drives the real `draw` / `on` pair through `ui.Scene`, `ui.Window.headless(.Dark)`
and `ui.OutlineText` with instant motion. The 20 tests cover:

1. Initial shell, five navigation targets, seeded state and accessibility labels
2. Sidebar navigation and selected-state semantics
3. Home hero buttons and segmented rail navigation
4. Theme toggle and checked semantics
5. Send button appends user message + canned reply and clears the draft
6. Enter key sends the focused draft
7. Blank and whitespace-only drafts are rejected with a dismissible notice
8. Quick prompt chip three
9. Quick prompt chip zero
10. Assistant prompt buttons route into Chat
11. Clear and Restore swap the transcript and report notices
12. Focused composer accepts commit and backspace before Enter-to-send
13. Listening and voice-reply switches update state and notices
14. Macro run, duplicate run, stop, toggle, disabled rejection and stop-on-disable
15. Macro reducer edge cases via `ui.dispatch_with` (initially disabled routine)
16. About screen branding, creator, inspiration, links, disclaimer and copyright text in the a11y tree
17. Palette reaches encoded framebuffer quads in both dark and light modes (background, sidebar, primary button)
18. Real pointer `Down`/`Up` clicks and wheel scrolling through hit-tested controls, including scrolled macro 3 and live summary counters
19. Keyword reply branches (Android, macro, voice, fallback), whitespace trimming and quick prompt mappings 1 and 2
20. Out-of-range tab, prompt and macro actions are rejected without side effects

## CI

[`.github/workflows/blood-prototype.yml`](../.github/workflows/blood-prototype.yml) runs on pushes and
pull requests that touch `blood-prototype/**` or the workflow file, plus manual dispatch. It installs
Clang 20 + desktop headers, unpacks the pinned Blood archive (SHA-256 verified), runs
`blood pkg lock`, `blood pkg fetch`, `blood check`, `blood lint .`, `blood test` and
`blood build infinity_sky.main`, and uploads `package.lock` plus per-step logs as an artifact (even on
failure). The workflow never modifies or replaces the Android APK workflows.

## Relation to the Android app

The production app is the Kotlin + Jetpack Compose Infinity Sky build (v4.6.4 at the time of writing);
its About content, colors, versioning, signing workflow and GitHub Releases are unchanged by this
package. Blood is pre-alpha and does not yet support Android's production system services, so this
prototype validates the language, the UI model and the interaction design headlessly rather than
shipping as an APK.
