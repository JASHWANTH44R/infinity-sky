<div align="center">

<img src="docs/Infinity-Sky-Thumbnail.png" alt="Infinity Sky v4.6.5" width="420" />

# Infinity Sky (`v4.6.5`)

**Live 3D Voice & Screen AI Companion for Android**

[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026–36)-3DDC84?logo=android&logoColor=white)](#build-from-source)
[![Version](https://img.shields.io/badge/Release-v4.6.5%20(build%2072)-8B5CF6)](#release-notes)
[![Tests](https://img.shields.io/badge/Unit%20Tests-342%2F342%20passed-16A34A)](#verification)

Kotlin + Jetpack Compose native Android assistant (`ai.infinitysky.agent`) combining **real-time Gemini Live duplex voice**, **6 Blender Cycles 3D companions**, **universal zero-hardcoding voice screen control**, **on-device OCR/segmentation & LiteRT-LM support**, **SQLite WAL memory**, and a **local loopback MCP bridge**.

</div>

---

## Features at a Glance

### 1. Six Blender 4.5.17 LTS (Cycles + AgX) 3D Companions
All 6 companions render inside the floating overlay (`118dp`), Home carousel (swipe + arrows), and Live Voice Call overlay with calm, rock-steady speaking posture — **only the pixel-measured obsidian-masked live RMS mouth equalizer animates during speech** (no whole-body vibration):

| Companion | Design |
| --- | --- |
| **AURA 3D** | Pearl ceramic-glass bot, titanium ear-fins, floating ion halo ring, cyan 5-bar equalizer |
| **Winged Visor 3D** | Cyber-falcon crest, 3-tier swept airfoil wings, gyro arc, cyan 5-bar equalizer |
| **Aero 3D** | Matte-slate & solar-amber explorer drone, rabbit-ear antennas, amber 5-bar equalizer |
| **Nova 3D** | Warm cream porcelain cat-ear pet, rose-gold bell, curved tail, pink 5-bar equalizer |
| **Lumi 3D** | Sapphire crystal orb, diamond star finial, gold astrolabe rings, cyan 5-bar equalizer |
| **Pulse 3D** | Titanium-slate hover mecha, samurai horns, hex reactor core, 7-bar cyan equalizer |

Each companion includes 5 animated `256×256` WebP loops (`idle`, `happy`, `wave`, `listen`, `think`) plus 5 crisp `512×512` HD stills (`hero` + `listen`, `think`, `happy`, `wave`) cached via `LruCache` so large Home and Live Call views stay sharp in every state.

### 2. Real-Time Live Voice & Audio Safety
- **Full-duplex Gemini Live Audio (`InfinitySkyLiveAudioEngine.kt`):**
  - `16 kHz` PCM16 uplink with hardware `AcousticEchoCanceler`, `NoiseSuppressor`, and `AutomaticGainControl` (`InfinitySkyLoudAudioEngine.kt`).
  - `24 kHz` PCM16 streaming downlink with native barge-in flush.
  - `16s` turn-stall watchdog (`awaitingReplySinceMs`, `lastServerFrameAtMs`), automatic `HTTP 429` model fallback, reliable `clientContent(turnComplete = true)` tool-result delivery, and last-6-turn context restore from SQLite.
- **Zero audio overlap & API-only voice lock (`NaturalVoicePipeline.kt`):**
  - `stopPlayerAndTrack()` prevents simultaneous `MediaPlayer` / `AudioTrack` / local `TextToSpeech` playback.
  - Suppresses robotic local Android TTS whenever a cloud voice (Gemini / Cartesia) is active.
  - `2.4s` duplicate-utterance suppression.
- **Clean audio mode teardown:** `InfinitySkyLoudAudioEngine.stopAll()` resets `AudioManager.mode` back to `MODE_NORMAL` when a Live Call ends.

### 3. Universal Screen Control & Fast Voice Tap (`sideload` Flavor)
- **Zero hardcoded app/channel/person aliases (`VisibleVoiceTap.kt`):**
  - Matches visible controls across any app via exact → role-stripped → word-boundary → space-collapsed → Devanagari spelled letters → `CrossScriptMatcher` consonant-skeleton (including 1-edit phonetic tolerance with `minLen >= 4` and matching leading consonant) → cross-script Hindi ↔ English → bounded Damerau-Levenshtein similarity.
  - Strict tie rejection (prompts `"show numbers"` instead of guessing wrong).
  - Supports `"show numbers"` → `"tap number three"`, exact normalized coordinates, non-clickable tab leaf tapping, and stationary cursor taps (`"yahan par click karo"`).
- **Fast verified tapping (`InfinitySkyAccessibilityService.kt`, `ScreenVoice.kt`):**
  - Reuses the freshly scanned Accessibility tree inside `tapPointVerified` (avoids redundant 300–600 ms Binder IPC scans and false OCR fallbacks).
  - `32ms` tap stroke, `95ms` `performVerifiedClick` deadline, `18ms / 35ms` `ScreenVoice` retry waits, and `45ms` live-result reply wait.
- **Safety floor:** Single-use human confirmation tokens for real `Send` / `Pay` / `Delete` / `Transfer` controls (long multi-line chat previews won't falsely block opening a chat), password/PIN/OTP masking, and untrusted screen-data filtering.

### 4. Knowledge, Memory & On-Device ML
- **Parallel Knowledge Matrix** (`education/` + `brain/`): Fetches multi-source visual explanations in parallel.
- **SQLite WAL Memory (`InfinitySkyBrainMemoryDb.kt`):** WAL journaling + `PRAGMA busy_timeout = 3000`, regex boundary hardening (`(?<![A-Za-z0-9])` + `[_\s-]*`) so secrets like `my_otp` and `api_key` cannot be persisted.
- **On-device ML Kit & LiteRT-LM:** Offline Latin + Devanagari OCR, subject segmentation, and optional on-device LLM support (`com.google.ai.edge.litertlm:litertlm-android:0.19.0`).

### 5. Local Loopback MCP Bridge (`127.0.0.1:8789/mcp`)
- Streamable HTTP MCP server (`mcp/McpServer.kt`) with port auto-fallback (`8789..8799`), token rotation, and helper scripts (`pair_antigem_all_agents.sh`, `antigem_live_listener.py`).

---

## Install Guide (Read This First — Android 13–16 & Play Protect)

> **Important:** The warnings below are enforced by **Android OS / Google Play Protect** based on **how the APK is installed**, not bugs in Infinity Sky's code.

### Why Google Play Protect Shows `"App blocked to protect your device"`
On Android phones, Google Play Protect **Enhanced Fraud Protection** automatically blocks APKs installed from **Telegram, WhatsApp, browsers, or file managers** if the APK declares **any** of these 4 permissions:
- `RECEIVE_SMS` / `READ_SMS`
- `BIND_NOTIFICATION_LISTENER_SERVICE` (Notification Reader)
- `BIND_ACCESSIBILITY_SERVICE` (Screen Control)

Because the full **`sideload`** edition declares `Screen Control`, there is **no "Install anyway" button** on that block screen.

### Why `"Scan apps with Play Protect"` Can Be Greyed Out
Google Play Protect locks that toggle whenever **any** cellular call or VoIP/mic session (`AudioManager.MODE_IN_COMMUNICATION`) is active — including an active **Infinity Sky Live Voice Call**:
1. End all phone / WhatsApp / Telegram calls.
2. Close/stop any active **Infinity Sky Live Voice Call** until the **green mic dot** disappears from the top-right status bar.
3. Open **Play Store → Profile icon → Play Protect → Settings gear → Turn off "Scan apps with Play Protect"**.
4. Install **`Infinity-Sky-v4.6.5.apk`** (allow *"Install unknown apps"* from your source if asked).
5. *(Recommended)* Turn **Scan apps with Play Protect** back **ON** afterward.

### Why `"Restricted setting"` / Missing `⋮` Three Dots Happens on Android 13–16
Android checks `PackageInstaller.PackageSource` and hides the top-right **`⋮ → Allow restricted settings`** menu in **App info** until you trigger the block once:
1. Open **Settings → Accessibility** *(on Oppo/Realme/OnePlus: Settings → Additional settings → Accessibility → Downloaded apps)* → **Infinity Sky Screen Control**.
2. Tap the switch **once** → Android shows **"Restricted setting"** → tap **OK**.
3. Open **Infinity Sky App info** → tap **`⋮` (top right) → Allow restricted settings** → confirm PIN/fingerprint.
4. Return to **Accessibility → Infinity Sky Screen Control** and toggle it **ON**.

> On some **Android 15/16** OEM builds, the `⋮` menu is hidden entirely for raw file-manager sideloads. In that case, uninstall and install via a Play Store session installer (e.g., **SAI** or **APKMirror Installer**) or via computer:
> ```bash
> adb install -r Infinity-Sky-v4.6.5.apk
> ```

---

## Build Flavors

Defined in [`app/build.gradle.kts`](app/build.gradle.kts):

| Flavor | Screen Control / Accessibility | SMS / Notification Reader | Best For |
| --- | --- | --- | --- |
| **`sideload`** | Yes | Yes | Full autonomous phone control (`Infinity-Sky-v4.6.5.apk`) |
| **`voiceLite`** | No | No | Direct WhatsApp/Telegram sharing with zero Play Protect EFP or Restricted Settings blocks |
| **`playStore`** | No | No | Google Play AAB compliance (bundles 16 KB-aligned `liblitertlm_jni.so`) |

---

## Build from Source

**Requirements:** JDK 17–21, Android SDK (`compileSdk = 36`, `minSdk = 26`, `targetSdk = 36`), Gradle wrapper included (`8.10.2`).

```bash
# Run unit tests (both debug and release variants)
./gradlew testSideloadDebugUnitTest testSideloadReleaseUnitTest

# Build full Screen Control release APK
./gradlew assembleSideloadRelease

# Build Play Protect-safe Voice-only release APK
./gradlew assembleVoiceLiteRelease

# Build Google Play flavor
./gradlew assemblePlayStoreRelease
```

### Public Release Signing
By default (when `INFINITYSKY_KEYSTORE_PATH` is unset), release builds fall back to the local Android debug keystore (v2 signing). Before distributing public updates, set these environment variables so Gradle enables `release` signing (`v1`, `v2`, `v3`, `v4`):

```bash
export INFINITYSKY_KEYSTORE_PATH=/path/to/release.keystore
export INFINITYSKY_KEYSTORE_PASSWORD=...
export INFINITYSKY_KEY_ALIAS=...
export INFINITYSKY_KEY_PASSWORD=...
```

---

## Project Structure

```text
app/src/main/java/ai/infinitysky/agent/
├── accessibility/   # AccessibilityService, visual tap proof, screen reliability
├── agent/           # PhoneAgentBackend, MediaAndFileHub
├── automation/      # VisibleVoiceTap, ScreenVoice, InstagramVoice, VoiceNumbers, SmartTaskPilot
├── brain/           # HybridInfinitySkyBrain, AutonomousScreenAgent, GeminiModelDiscovery, LiteRT-LM
├── capabilities/    # ContactsAndCommsHub, SystemSettingsHub, ImageToolsHub, MacroHub, WindowControlHub
├── control/         # ExecutionControlGate, takeover safety
├── core/            # AgentPrefs, InfinitySkyBrainMemoryDb (SQLite WAL), SecurePreferences
├── education/       # VisualLessonPanel, LessonPresenter, parallel explanations
├── holo/            # HoloImageEngine, InfinitySkyHoloOverlayManager
├── mcp/             # Local loopback Streamable HTTP MCP server & AntiGem helper
├── overlay/         # Floating 3D companion HUD, cursor, highlights, live captions
├── permissions/     # PermissionChecker, Android 14+ Selected Photos support
├── screen/          # ScreenActionCoordinator, tree reader, active window resolver
├── security/        # Safety & prompt-injection guards
├── service/         # McpService, InfinitySkyNotificationService, BootReceiver, Quick Tile
├── ui/              # Jetpack Compose screens, Automation Studio, 6x 3D companion views
├── vision/          # ScreenVisionStreamer, LiveScreenMemoryEngine
└── voice/           # InfinitySkyLiveAudioEngine, InfinitySkyLoudAudioEngine, NaturalVoicePipeline, CartesiaTtsClient
app/src/main/assets/ # 6x Blender 3D companions (loops + 512x512 HD stills), fonts
app/src/sideload/    # Full screen control manifest
app/src/voiceLite/   # Play Protect-safe voice-only manifest
app/src/playStore/   # Play Store manifest
app/src/test/        # 59 JUnit + Robolectric test suites (342 tests)
blood-prototype/     # Standalone pre-alpha Blood UI proof of concept (see its README)
```

### Blood Prototype (Experimental)

[`blood-prototype/`](blood-prototype/README.md) is a standalone, pre-alpha proof of concept written in
the [Blood](https://github.com/anomalyco/blood) language with the first-party `ui` package. It mirrors
the Home, Assistant, Chat, Macros and About surfaces, palette and branding for headless validation
through `blood check`, `blood lint`, `blood test` and `blood build` in
[`.github/workflows/blood-prototype.yml`](.github/workflows/blood-prototype.yml). It is intentionally
separate from the production Android app: it has no Android system services, real assistant, microphone,
model inference or APK output, and its CI workflow does not touch the Android debug/release workflows.

---

## Release Notes

### `v4.6.5` (`versionCode = 72`)
- Maintenance release: the Android feature set is unchanged from `v4.6.4`, including the Material 3 redesign, the Infinity Sky cloud-infinity logo, and Macros on the Home tab.
- Added the `4.6.5` entry to About → Version History; App Info reads `4.6.5` / build `72` from `BuildConfig`.
- Rebuilt both release flavors (`sideload` and `voiceLite`) through the `Infinity Sky Release APK` GitHub Actions workflow with 16 KB alignment and signature checks.
- Outside the APK, the repository now includes the standalone pre-alpha [`blood-prototype/`](blood-prototype/README.md) proof of concept with 20 headless tests and a real Vulkan-rendered CI screenshot artifact.

See [`RELEASE-4.6.5.md`](RELEASE-4.6.5.md) for release details and SHA-256 checksums.

### `v4.6.4` (`versionCode = 71`)
- Replaced the app logo with the Infinity Sky cloud-infinity mark: new adaptive launcher icon, regenerated legacy round/launcher mipmaps, themed monochrome icon, status-bar notification glyph and About screen emblem.
- Upgraded the app to Material 3: full type scale, shared shape scale, filled surface/container/inverse color roles, and dynamic system-bar icon contrast.
- Reworked Appearance settings with a **System / Light / Dark** segmented control, wrapping `FilterChip` palette and font pickers, and persisted theme-preference normalization.
- Converted phone-control toggles to Material 3 `Switch`, chat send/model controls to `FilledIconButton`/`FilterChip`, live-call controls to M3 buttons/chips, and onboarding/macro CTAs to Material 3 buttons.
- Promoted Macros to a top-level Home tab alongside Assistant and Chat.
- Fixed the Android 13+ restricted-settings ADB hint to read `BuildConfig.VERSION_NAME` instead of a hardcoded version.

See [`RELEASE-4.6.4.md`](RELEASE-4.6.4.md) for release details and SHA-256 checksums.

### `v4.6.3` (`versionCode = 70`)
- Added **3-Step Unlock** helper right under Screen Control on Permissions screen and routed Automation Studio restricted-permission hints directly to it.
- Reordered Settings → Permissions so **Screen Control (Accessibility)** appears above **Restricted Setting Help (Android 13+)**, and changed the dialog's primary button to **1. Open Screen Control** (plus Oppo/Realme/OnePlus menu path).
- Fixed permanently-denied runtime permission taps (`Microphone`, `Notifications`, `Contacts`, `Phone Calls`, `Direct SMS`) to open **App info → Permissions** with a toast instead of failing silently.
- Added Android 14+ Selected Photos Access (`READ_MEDIA_VISUAL_USER_SELECTED`) to `sideload/AndroidManifest.xml` and `PermissionChecker.kt`.
- Updated stale `app-sideload-release.apk` / `app-voiceLite-release.apk` labels inside the unlock dialog.

See [`RELEASE-4.6.3.md`](RELEASE-4.6.3.md) for full release notes and SHA-256 checksums.

---

## Verification

Latest GitHub Actions verification on `v4.6.5` (`5e4e5c8`):
- `Build Infinity Sky Android Debug APK`: `testSideloadDebugUnitTest` — **59 test classes, 342 tests, 0 failures, 0 ignored**; debug APK build **BUILD SUCCESSFUL**.
- `Infinity Sky Release APK` (tag `v4.6.5`): `assembleSideloadRelease` + `assembleVoiceLiteRelease` with R8 minify/resource shrinking **BUILD SUCCESSFUL**; `zipalign -c -P 16 -v 4 Infinity-Sky-v4.6.5.apk` (all 4 ABIs: `arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`) and `apksigner` v2 verification **passed** for both APKs.
- `Blood Prototype CI`: `blood check`, **0 lint findings**, **20/20 tests**, entry build and real Vulkan-rendered PNG verification **success**.
- Both release APKs are attached to the [v4.6.5 GitHub Release](https://github.com/JASHWANTH44R/infinity-sky/releases/tag/v4.6.5); signing uses the debug-certificate v2 fallback (`testOnly` and `debuggable` are not set). See [`RELEASE-4.6.5.md`](RELEASE-4.6.5.md) for checksums and run links.

> **Note:** Tested via JUnit/Robolectric unit tests and static APK verification (`zipalign`, `apksigner`). Not yet live-tested across physical Android 15/16 devices from every OEM.

---

## Security Note
No real API keys, OAuth client secrets, or keystores are committed to this repository. Unit test files contain placeholder strings only (e.g., `AIzaSyFakeKey...`, `sk_car_dummy_test_key_123`). **Gemini no longer uses pasted API keys:** Infinity Sky signs in with your Google account through Google Identity Services and uses short-lived OAuth access tokens in memory only. Only your signed-in email/name/photo are saved on the device so the token can be refreshed silently; disconnecting revokes the app's Google grant. Optional Cartesia, OpenRouter, and Groq keys remain BYOK and are encrypted in app-private storage.

### Google Sign-In setup (required for Gemini)
Gemini OAuth uses the app's **own Android OAuth client** — do not paste a Google AI Studio API key or reuse another app's OAuth client ID:

1. In [Google Cloud Console](https://console.cloud.google.com/), create/select a project and **enable the Generative Language API**.
2. Configure the **OAuth consent screen** (External + Test users, or Internal for Workspace) with scopes `userinfo.email`, `userinfo.profile`, `https://www.googleapis.com/auth/generative-language`, and `https://www.googleapis.com/auth/generative-language.retriever`. Add your Google account as a test user while the app is in Testing.
3. Create an **Android** OAuth client with package `ai.infinitysky.agent` and the **SHA-1 of the signing certificate** used by your APK. For CI builds using the debug-certificate fallback, check the signing SHA-1 shown in the Google Sign-In error message or run `keytool -list -v -keystore <your-debug.keystore> -alias androiddebugkey -storepass android`. For stable sign-in across releases, configure the repository secrets `INFINITYSKY_KEYSTORE_PATH`, `INFINITYSKY_KEYSTORE_PASSWORD`, `INFINITYSKY_KEY_ALIAS`, `INFINITYSKY_KEY_PASSWORD` and register that release SHA-1.
4. If the project needs a quota/billing header, set `-Pinfinitysky.googleCloudProjectId=<project-id>` or the `GOOGLE_CLOUD_PROJECT_ID` environment variable when building; the app sends `x-goog-user-project` with OAuth bearer requests when configured.

Local builds without a registered Android OAuth client still work for offline voice, on-device models, OpenRouter/Groq, and AntiGem MCP; tapping "Continue with Google" shows the exact SHA-1 to register.
