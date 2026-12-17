# Nikon AI Studio

Offline Android app for enhancing full-resolution Nikon Z50 II JPEGs with
natural colour, AI denoising, and upscaling. Samsung Galaxy S25 Ultra is the
primary target (`arm64-v8a` only).

**Phase 1 status (current):** working JPEG editor — Photo Picker import,
EXIF-orientation-correct decode, 11 sliders with AGSL preview, before/after
compare, persistent undo/redo history, JPEG 90/95/100 export to
`Pictures/NikonAIStudio` with metadata preservation, and in-app Diagnostics.
Local build, 49 JVM unit tests, Android Lint, CI Build, and the signed
`v0.2.0` Release all pass; the Release APK is re-verified (SHA-256, v2
signature, version `0.2.0`, no `INTERNET`, `arm64-v8a` only). **Pending:** all
real-device evidence on the Galaxy S25 Ultra (see
[`docs/PHASE-1-TESTING.md`](docs/PHASE-1-TESTING.md)). See
[`docs/STATUS.md`](docs/STATUS.md).

- Repository: <https://github.com/DataLearn10X/NikonAIStudio>
- Phase 0 signed release: <https://github.com/DataLearn10X/NikonAIStudio/releases/tag/v0.1.0>
- Phase 1 signed release: <https://github.com/DataLearn10X/NikonAIStudio/releases/tag/v0.2.0>
  (`NikonAIStudio-v0.2.0.apk` + `.sha256`)

**Phase scope:** Phase 1 only — no AI models, ONNX Runtime, or network code
are included yet. Phase 2 (AI engine) is gated on Phase 1 phone evidence and a
licensed, mobile-viable denoiser model. Nothing from `NikonAIStudio-staging` is
copied into `app/`.

> Not affiliated with Nikon. "Nikon" is a trademark of its owner.

## Tech stack (pinned)

| Component | Version |
|---|---|
| Package / applicationId | `com.shubh.nikonaistudio` |
| AGP | 9.5.3 |
| Gradle | 9.6.0 (wrapper SHA-256 pinned) |
| Kotlin | 2.5.0 via AGP built-in Kotlin, aligned by Compose compiler plugin 2.5.0 |
| Compose BOM | 2026.12.00 (Compose UI 1.13.1, Material3 1.5.0) |
| core-ktx / lifecycle-runtime-ktx / lifecycle-viewmodel-compose / activity-compose | 1.20.0 / 2.11.1 / 2.11.1 / 1.13.0 |
| navigation-compose / exifinterface | 2.10.2 / 1.4.2 |
| Room (runtime, ktx, compiler via KSP) / KSP | 2.8.5 / 2.3.15 |
| JUnit (test only) | 4.13.2 |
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
│   ├── build.yml          # push/PR: unit tests + lint + debug APK + offline/ABI checks
│   └── release.yml        # tag v*: unit tests + signed Release APK + GitHub Release
├── app/
│   ├── build.gradle.kts   # signing, versions, R8, lint config
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml      # no network permissions, offline-only
│       │   ├── java/com/shubh/nikonaistudio/
│       │   │   ├── NikonAIStudioApp.kt  # Application + manual AppContainer
│       │   │   ├── MainActivity.kt
│       │   │   ├── domain/              # EditSettings, EditParameter, EditHistory, PhotoSession, ExportQuality
│       │   │   ├── data/                # Room DB/DAO/entities, PhotoStorage, SessionRepository,
│       │   │   │                        # HistoryCodec + MiniJson, DiagnosticsLogger, JpegEncoderCheck, DeviceDiagnostics
│       │   │   ├── imaging/             # PhotoDecoder, ColorPipeline, PreviewShader, JpegExporter,
│       │   │   │                        # ExifMetadataWriter, Srgb
│       │   │   └── ui/                  # StudioApp (NavHost), home/, editor/, diagnostics/, components/, theme/
│       │   └── res/                     # strings, colors, splash theme, adaptive icon, backup rules, file_paths.xml
│       └── test/java/com/shubh/nikonaistudio/   # 49 JVM unit tests (6 classes)
├── docs/
│   ├── STATUS.md
│   ├── DECISIONS.md
│   ├── BENCHMARKS.md
│   ├── PHASE-1-TESTING.md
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
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug --console=plain
```

Debug APK output: `app\build\outputs\apk\debug\app-debug.apk`. JVM unit tests:
49 tests in 6 classes under `app\src\test\java\com\shubh\nikonaistudio\`.

### Signed release build (local)

Release signing is enabled only when all four environment variables are set;
secret values are never logged:

```powershell
$env:ANDROID_KEYSTORE_PATH = "C:\Users\SHUBHAM S\Documents\NikonAIStudio-signing\release.keystore"
$env:ANDROID_KEYSTORE_PASSWORD = "<from signing-secrets.txt>"
$env:ANDROID_KEY_ALIAS = "nikonaistudio"
$env:ANDROID_KEY_PASSWORD = "<from signing-secrets.txt>"
.\gradlew.bat assembleRelease "-PappVersionCode=2" "-PappVersionName=0.2.0" --console=plain
```

Never commit the keystore, `keystore-base64.txt`, `signing-secrets.txt`, or
passwords. On CI, the keystore is supplied via GitHub Actions secrets.

## CI and release

- **Build** (`build.yml`): runs on pushes, pull requests, and manual dispatch.
  Runs `testDebugUnitTest lintDebug assembleDebug` with
  `-PappVersionName="0.2.0-dev.${GITHUB_RUN_NUMBER}"`, checks the APK has no
  `INTERNET` permission and ships `arm64-v8a` only, and uploads the debug APK
  plus lint report as artifacts.
- **Release** (`release.yml`): triggered by pushing a tag matching `v*` (for
  example `v0.2.0`). Runs `testDebugUnitTest` and `assembleRelease`, validates
  the four signing secrets, builds with
  `versionName` from the tag and `versionCode` from the workflow run number,
  verifies the APK with `apksigner` and `aapt2`, and publishes
  `NikonAIStudio-<tag>.apk` + `.sha256` to GitHub Releases.
- Dependency caching uses `gradle/actions/setup-gradle@v6.5.0` with
  `cache-provider: basic` (MIT-licensed wrapper, free for public/private repos).

## Docs

- [Project status (Phase 0 + Phase 1)](docs/STATUS.md)
- [Phase 1 phone test guide (Galaxy S25 Ultra)](docs/PHASE-1-TESTING.md)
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
- Phases are sequential: Phase 2 (AI engine) starts only after Phase 1 DoD
  evidence on the Galaxy S25 Ultra and approval of a licensed, mobile-viable
  denoiser model.
