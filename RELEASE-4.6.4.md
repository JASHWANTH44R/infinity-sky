# Infinity Sky `v4.6.4` (`versionCode = 71`)

## Assets
- **`Infinity-Sky-v4.6.4.apk`** (`12,178,730` bytes)
  - Flavor: `sideload` (full Screen Control / automation build)
  - Package: `ai.infinitysky.agent`
  - Min / Target SDK: Android 8.0 (`26`) / Android 16 (`36`)
  - SHA-256: `2dcd95e5133e0deba595deba0ce8df10b06bedffd09b9b813391217ea5a7b5b5`
- **`Infinity-Sky-VoiceLite-v4.6.4.apk`** (`11,992,705` bytes)
  - Flavor: `voiceLite` (no Accessibility, Notification Reader or SMS permissions)
  - SHA-256: `b2aa7ff6d66c95a1e225e3e1bc733f0aed929918eb4d487976a5abe9b8a86c46`
- Both APKs: 16 KB page-aligned, v2 signed, built by GitHub Actions workflow `Infinity Sky Release APK` on tag `v4.6.4`. Signing uses the built-in debug certificate fallback until `INFINITYSKY_KEYSTORE_*` repository secrets are configured.

## What's New in `v4.6.4`
- **New Infinity Sky logo:** cloud-infinity adaptive launcher icon (background + foreground layers), regenerated legacy `ic_launcher` / `ic_launcher_round` mipmaps for all densities, themed monochrome icon, status-bar notification glyph, and the new emblem on the About screen.
- **Material 3 foundation:** full type scale, shared shape scale, derived surface-container/inverse color roles, and system-bar icon contrast that follows the active app theme.
- **Material 3 controls:** System / Light / Dark segmented appearance selector, wrapping palette and font chips, `Switch` toggles for phone controls, `FilterChip` chat model picker, `FilledIconButton` send/call controls, M3 buttons and chips in Macro Studio and onboarding, clickable M3 permission surfaces.
- **Home & reliability:** Macros promoted to a top-level Home tab; normalized persisted theme preference; Android 13+ restricted-settings ADB hint now reads `BuildConfig.VERSION_NAME`; single-line home tab labels.
- **Version history:** About → Version History now includes the `4.6.4` entry, and App Info reads the installed version/build from `BuildConfig`.

## Verification
- GitHub Actions debug workflow (`main`, `c875ac2`): unit tests and debug APK **success**.
- GitHub Actions release workflow (`v4.6.4`): `assembleSideloadRelease`, `assembleVoiceLiteRelease`, 16 KB alignment check and APK signature verification **success**; GitHub Release assets uploaded.

## Install Notes
- Download from the GitHub Release: <https://github.com/JASHWANTH44R/infinity-sky/releases/tag/v4.6.4>
- Because this build is signed with the debug-certificate fallback, installing over an older Infinity Sky build requires the same signing certificate (uninstall the old app first if prompted).
- See the README install guide for Android 13–16 Play Protect and Restricted Settings steps.
