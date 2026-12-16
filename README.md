# Nikon AI Studio

Offline Android app for enhancing full-resolution Nikon Z50 II JPEGs with
natural colour, AI denoising, and upscaling. Samsung Galaxy S25 Ultra is the
primary target (`arm64-v8a` only).

**Phase 0 status:** project scaffold, local builds, CI Build, and the signed
GitHub Release APK are done and verified. Device install / dark UI /
airplane-mode proof on the Galaxy S25 Ultra and offline keystore backup
confirmation are still pending. See [`docs/STATUS.md`](docs/STATUS.md).

- Repository: <https://github.com/DataLearn10X/NikonAIStudio>
- First signed release: <https://github.com/DataLearn10X/NikonAIStudio/releases/tag/v0.1.0>
  (`NikonAIStudio-v0.1.0.apk` + `.sha256`)

**Phase scope:** Phase 0 only — no AI models, ONNX Runtime, photo picker, or
editor are included yet. Nothing from `NikonAIStudio-staging` is copied into
`app/`.

> Not affiliated with Nikon. "Nikon" is a trademark of its owner.

## Tech stack (pinned)

| Component | Version |
|---|---|
| Package / applicationId | `com.shubh.nikonaistudio` |
| AGP | 9.5.3 |
| Gradle | 9.6.0 (wrapper SHA-256 pinned) |
| Kotlin | 2.5.0 via AGP built-in Kotlin, aligned by Compose compiler plugin 2.5.0 |
| Compose BOM | 2026.12.00 (Compose UI 1.13.1, Material3 1.5.0) |
| core-ktx / lifecycle-runtime-ktx / activity-compose | 1.20.0 / 2.11.1 / 1.13.0 |
| compileSdk | 37 (minor API level 2 → `platforms;android-37.2`) |
| targetSdk / minSdk | 37 / 34 |
| Build Tools | 37.0.0 |
| JDK | 17 (Temurin 17.0.21.1+2 verified locally) |
| ABI | `arm64-v8a` only |

Versions live in [`gradle/libs.versions.toml`](gradle/libs.versions.toml). Every
runtime/debug dependency is audited in
[`docs/DEPENDENCIES.md`](docs/DEPENDENCIES.md).

## Project layout

```text
NikonAIStudio/
├── .github/workflows/
│   ├── build.yml          # push/PR: lint + debug APK + offline/ABI checks
│   └── release.yml        # tag v*: signed Release APK + GitHub Release
├── app/
│   ├── build.gradle.kts   # signing, versions, R8, lint config
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml          # no permissions, offline-only
│       ├── java/com/shubh/nikonaistudio/
│       │   ├── MainActivity.kt
│       │   └── ui/
│       │       ├── home/HomeScreen.kt
│       │       └── theme/Color.kt, Theme.kt, Type.kt
│       └── res/            # strings, colors, splash theme, adaptive icon, backup rules
├── docs/
│   ├── STATUS.md
│   ├── DECISIONS.md
│   ├── BENCHMARKS.md
│   ├── WORKFLOW-VERIFICATION.md
│   ├── PHONE-SETUP.md
│   └── DEPENDENCIES.md
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
└── README.md
```

## Build locally (Windows PowerShell)

Requirements: JDK 17, Android SDK with `platforms;android-37.2` and
`build-tools;37.0.0`. On this PC, temporary tools are installed under
`C:\Users\SHUBHAM S\Documents\NikonAIStudio-staging\tools`.

```powershell
$jdk = "C:\Users\SHUBHAM S\Documents\NikonAIStudio-staging\tools\jdk17\jdk-17.0.21.1+2"
$sdk = "C:\Users\SHUBHAM S\Documents\NikonAIStudio-staging\tools\android-sdk"
$env:JAVA_HOME = $jdk
$env:ANDROID_HOME = $sdk
$env:ANDROID_SDK_ROOT = $sdk
$env:Path = "$jdk\bin;$env:Path"

cd "C:\Users\SHUBHAM S\Documents\NikonAIStudio"
.\gradlew.bat lintDebug assembleDebug --console=plain
```

Debug APK output: `app\build\outputs\apk\debug\app-debug.apk`.

### Signed release build (local)

Release signing is enabled only when all four environment variables are set;
secret values are never logged:

```powershell
$env:ANDROID_KEYSTORE_PATH = "C:\Users\SHUBHAM S\Documents\NikonAIStudio-signing\release.keystore"
$env:ANDROID_KEYSTORE_PASSWORD = "<from signing-secrets.txt>"
$env:ANDROID_KEY_ALIAS = "nikonaistudio"
$env:ANDROID_KEY_PASSWORD = "<from signing-secrets.txt>"
.\gradlew.bat assembleRelease "-PappVersionCode=1" "-PappVersionName=0.1.0" --console=plain
```

Never commit the keystore, `keystore-base64.txt`, `signing-secrets.txt`, or
passwords. On CI, the keystore is supplied via GitHub Actions secrets.

## CI and release

- **Build** (`build.yml`): runs on pushes, pull requests, and manual dispatch.
  Runs `lintDebug assembleDebug`, checks the APK has no `INTERNET` permission and
  ships `arm64-v8a` only, and uploads the debug APK plus lint report as artifacts.
- **Release** (`release.yml`): triggered by pushing a tag matching `v*` (for
  example `v0.1.0`). It validates the four signing secrets, builds with
  `versionName` from the tag and `versionCode` from the workflow run number,
  verifies the APK with `apksigner` and `aapt2`, and publishes
  `NikonAIStudio-<tag>.apk` + `.sha256` to GitHub Releases.
- Dependency caching uses `gradle/actions/setup-gradle@v6.5.0` with
  `cache-provider: basic` (MIT-licensed wrapper, free for public/private repos).

## Docs

- [Phase 0 status](docs/STATUS.md)
- [Phone-only workflow verification](docs/WORKFLOW-VERIFICATION.md)
- [Setup checklist for PC + S25 Ultra](docs/PHONE-SETUP.md)
- [Decision log](docs/DECISIONS.md)
- [Benchmarks (no quality claims yet)](docs/BENCHMARKS.md)
- [Dependency inventory](docs/DEPENDENCIES.md)

## Rules for future phases

- Never overwrite original images; save exports separately.
- Stay offline-only: no cloud APIs, no accounts, no network permission without an
  explicit product decision.
- Every AI model needs a verified license, model card, size, input spec, and
  benchmark before entering `app/`.
- Every new dependency must be documented with license, size, minSdk, and last
  release date.
- Do not start Phase 1 until Phase 0 Definition of Done is evidenced and the
  user confirms.
