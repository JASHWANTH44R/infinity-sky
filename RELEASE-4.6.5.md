# Infinity Sky `v4.6.5` (`versionCode = 72`)

## Assets
- **`Infinity-Sky-v4.6.5.apk`** (`12,178,734` bytes)
  - Flavor: `sideload` (full Screen Control / automation build)
  - Package: `ai.infinitysky.agent`
  - Min / Target SDK: Android 8.0 (`26`) / Android 16 (`36`)
  - SHA-256: `9d685e47cbd615f8a919e7ed7b0e8e1a494ca5de69b6c3b7efd36f94948d9cd5`
- **`Infinity-Sky-VoiceLite-v4.6.5.apk`** (`11,992,705` bytes)
  - Flavor: `voiceLite` (no Accessibility, Notification Reader or SMS permissions)
  - SHA-256: `57efb7ede48ee0e90e77c2f7ae00c80f775d43bf002d5f6b34249587fcc5bf63`
- Both APKs: 16 KB page-aligned, v2 signed, built by GitHub Actions workflow `Infinity Sky Release APK` on tag `v4.6.5`. Signing uses the built-in debug certificate fallback until `INFINITYSKY_KEYSTORE_*` repository secrets are configured.

## What's New in `v4.6.5`
- **Maintenance release:** the Android runtime feature set is unchanged from `v4.6.4` (Material 3 redesign, new Infinity Sky cloud-infinity logo, and Macros on the Home tab).
- **Version history:** About → Version History now includes the `4.6.5` entry; App Info reads `4.6.5` / build `72` from `BuildConfig`.
- **Release pipeline:** both flavors were rebuilt by GitHub Actions with R8 minification/resource shrinking, 16 KB `zipalign` verification and `apksigner` verification.
- **Outside the APK:** the repository now includes the standalone pre-alpha [`blood-prototype/`](blood-prototype/README.md) proof of concept with 20 headless tests and a real Vulkan-rendered CI screenshot artifact. It is not packaged into the Android app.

## Verification
- GitHub Actions debug workflow (`main`, `5e4e5c8`): <https://github.com/JASHWANTH44R/infinity-sky/actions/runs/52890011602>
  - `testSideloadDebugUnitTest`: **59 test classes, 342 tests, 0 failures, 0 ignored**.
  - Debug APK build: **BUILD SUCCESSFUL**.
- GitHub Actions release workflow (`v4.6.5`, `5e4e5c8`): <https://github.com/JASHWANTH44R/infinity-sky/actions/runs/52890011958>
  - `assembleSideloadRelease` + `assembleVoiceLiteRelease`: **BUILD SUCCESSFUL**.
  - `zipalign -c -P 16 -v 4` and `apksigner verify` (v2): **passed** for both APKs; GitHub Release assets published.
- GitHub Actions Blood prototype workflow (`main`, `5e4e5c8`): <https://github.com/JASHWANTH44R/infinity-sky/actions/runs/52890011668>
  - `blood check`, `0 lint findings`, `20/20` tests, entry build and headless Vulkan PNG verification: **success**.

## Install Notes
- Download from the GitHub Release: <https://github.com/JASHWANTH44R/infinity-sky/releases/tag/v4.6.5>
- Because this build is signed with the debug-certificate fallback, installing over an older Infinity Sky build requires the same signing certificate (uninstall the old app first if prompted).
- See the README install guide for Android 13–16 Play Protect and Restricted Settings steps.
