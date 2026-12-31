# Infinity Sky `v4.7.0` (`versionCode = 73`)

## Assets
- **`Infinity-Sky-v4.7.0.apk`** (`12,247,152` bytes)
  - Flavor: `sideload` (full Screen Control / automation build)
  - Package: `ai.infinitysky.agent`
  - Min / Target SDK: Android 8.0 (`26`) / Android 16 (`36`)
  - SHA-256: `598669f16fa8699760992774df567790274b748343d07f9635d6cb2907eb5a4a`
- **`Infinity-Sky-VoiceLite-v4.7.0.apk`** (`12,044,731` bytes)
  - Flavor: `voiceLite` (no Accessibility, Notification Reader or SMS permissions)
  - SHA-256: `277583c54fa114d7696a18945dcb91e10d353a4e8d15166b25dc20309f054da1`
- Both APKs: 16 KB page-aligned, v2 signed, built by GitHub Actions workflow `Infinity Sky Release APK` on tag `v4.7.0`. Signing uses the built-in debug certificate fallback until `INFINITYSKY_KEYSTORE_*` repository secrets are configured.

## Highlights
- **Google Sign-In replaces pasted Gemini API keys**: Connect, switch, reconnect or disconnect your Google account with one tap (`GoogleAuthManager` + Google Identity Services `AuthorizationClient`).
- **Short-lived OAuth tokens in memory only**: persisted state is limited to signed-in email/name/photo for silent refresh; legacy pasted Gemini keys are purged on startup. Optional Cartesia, OpenRouter, Groq, and local/on-device providers remain BYOK.
- **Bearer OAuth across the Gemini stack**: chat, Live voice, transcription, TTS, vision, hologram image generation, deep research, and grounded web search (with optional `x-goog-user-project` quota header via `GOOGLE_CLOUD_PROJECT_ID`).
- **Setup & About updates**: refreshed onboarding, voice setup, Settings AI card, version history, and README Google Cloud / Android OAuth client setup instructions.

## Google Sign-In configuration
Register an Android OAuth client in Google Cloud Console for package `ai.infinitysky.agent` with the SHA-1 of the signing certificate used for your APK, enable the Generative Language API, and configure the OAuth consent screen with `userinfo.email`, `userinfo.profile`, `generative-language`, and `generative-language.retriever` scopes. The sign-in error message displays the exact SHA-1 of the current build when the client is not yet registered. See [`README.md`](README.md#google-sign-in-setup-required-for-gemini) for full steps.

## Verification
- `Build Infinity Sky Android Debug APK` (`52904066483`): **60 test classes, 347 tests, 0 failures, 0 ignored**; debug APK build **BUILD SUCCESSFUL**.
- `Infinity Sky Release APK` (`52904066450`): `assembleSideloadRelease` + `assembleVoiceLiteRelease` with R8 minify/resource shrinking **BUILD SUCCESSFUL**; `zipalign -c -P 16 -v 4` and `apksigner` v2 verification **passed** for both APKs.
- Blood prototype is unchanged from `v4.6.5` CI (`52890011668`: 0 lint findings, 20/20 tests, Vulkan PNG verification success).

> **Note:** Tested via JUnit/Robolectric unit tests and static APK verification (`zipalign`, `apksigner`). Google Sign-In against live Google Cloud OAuth clients requires the developer's own Cloud project and signing SHA-1 registration; not yet live-tested across physical Android 15/16 devices from every OEM.
