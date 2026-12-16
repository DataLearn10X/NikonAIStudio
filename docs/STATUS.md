# Nikon AI Studio — Status

**Last updated:** 2026-12-16
**Current milestone:** Phase 0 — Environment & first APK
**Overall Phase 0 status:** **IN PROGRESS — local build, GitHub repository,
CI Build, and signed GitHub Release APK are done and verified. Pending: install
+ launch + dark UI + airplane-mode/no-crash proof on the Galaxy S25 Ultra, and
offline keystore-backup confirmation.**

Do not start Phase 1 until Phase 0 Definition of Done is evidenced and the user
confirms.

## Phase 0 Definition of Done checklist

| Requirement | Status | Evidence / what is missing |
|---|---|---|
| Phone-only workflow verified with official links/dates | **Done** | `docs/WORKFLOW-VERIFICATION.md` (verified 2026-12-16) |
| Gradle configuration + version catalog | **Done** | `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml` |
| Dark home screen / theme files | **Done locally** | `MainActivity.kt`, `ui/home/HomeScreen.kt`, `ui/theme/*`; visual proof on phone pending |
| GitHub repository created | **Done** | Public repo: <https://github.com/DataLearn10X/NikonAIStudio> |
| CI build (`build.yml`) green | **Done** | Build run [49868378752](https://github.com/DataLearn10X/NikonAIStudio/actions/runs/49868378752) — green on attempt 2 |
| Signed APK via GitHub Actions (`release.yml`) | **Done** | Release run [49869389791](https://github.com/DataLearn10X/NikonAIStudio/actions/runs/49869389791) — green on attempt 2; Release [v0.1.0](https://github.com/DataLearn10X/NikonAIStudio/releases/tag/v0.1.0) published |
| APK installs on Galaxy S25 Ultra | **Pending** | Requires user action / proof on the phone |
| Launches, dark UI appears, no crash | **Pending** | Requires user screenshot/proof on the phone |
| Works offline (airplane mode) | **Pending** | Manifest and built APKs have no `INTERNET` permission (verified locally + in CI); real-device airplane-mode proof still required |
| Keystore stored in GitHub secrets | **Done** | Four repository secrets present (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`); Release workflow validated and used them without printing values |
| Keystore backed up offline | **Pending** | Requires user to copy `release.keystore` + password record to two offline, private locations |
| `docs/STATUS.md`, `docs/DECISIONS.md`, `docs/BENCHMARKS.md` created | **Done** | This file, `docs/DECISIONS.md`, `docs/BENCHMARKS.md` |
| Original files untouched | **Done so far** | Phase 0 never opens user photos or writes to MediaStore; staging folders unchanged |

## GitHub CI and Release evidence (2026-12-16)

### Build workflow (`build.yml`)

- Run: <https://github.com/DataLearn10X/NikonAIStudio/actions/runs/49868378752>
  (`main`, push, workflow run 49868378752)
- Result: **success** on attempt 2; job `Debug APK + lint` passed in 2m33s on
  `ubuntu-latest`.
- Steps passed: JDK 17, Android SDK platform `platforms;android-37.2` and
  `build-tools;37.0.0`, Gradle setup with `cache-provider: basic`,
  `lintDebug assembleDebug`, offline manifest + `arm64-v8a` verification,
  debug APK and lint report upload.
- Attempt 1 failed with a transient plugin-resolution error (`Plugin [id:
  'org.jetbrains.kotlin.plugin.compose', version: '2.5.0'] was not found`);
  rerunning the failed job succeeded. A local clean-cache test
  (`GRADLE_USER_HOME` empty, `gradlew --no-daemon help`) also passed
  (`BUILD SUCCESSFUL in 2m 24s`), confirming the plugin resolves from a fresh
  environment.

### Release workflow (`release.yml`) and GitHub Release

- Tag pushed: `v0.1.0` (annotated, points at commit `4107d05`).
- Run: <https://github.com/DataLearn10X/NikonAIStudio/actions/runs/49869389791>
- Result: **success** on attempt 2; job `Signed release APK` passed in 2m37s.
- Steps passed: validate four secrets (values hidden), decode keystore to
  runner temp, build with `-PappVersionCode=1 -PappVersionName=0.1.0`,
  `apksigner verify --verbose --print-certs`, permission/SDK/version/ABI checks,
  SHA-256 file generation, GitHub Release publish.
- Attempt 1 failed with the same transient plugin-resolution error; rerun
  succeeded.
- Release page: <https://github.com/DataLearn10X/NikonAIStudio/releases/tag/v0.1.0>
  (published 2026-12-16T18:19:07Z, not draft, not prerelease).
- Assets:
  - `NikonAIStudio-v0.1.0.apk` — 1,428,359 bytes (1.36 MiB)
  - `NikonAIStudio-v0.1.0.apk.sha256` — contains
    `a6c1ba03ff6ad1b6311f484f260c0f64eb33b2fafa5ccf98614dc51e06da409d  NikonAIStudio-v0.1.0.apk`

### Downloaded Release APK re-verified locally

- Downloaded from GitHub Release into
  `C:\Users\SHUBHAM S\Documents\NikonAIStudio-staging\release-download\v0.1.0\`.
- SHA-256 of downloaded file:
  `a6c1ba03ff6ad1b6311f484f260c0f64eb33b2fafa5ccf98614dc51e06da409d`
  — matches the `.sha256` asset and GitHub's asset digest.
- `apksigner verify --verbose --print-certs`: **Verifies**; APK Signature
  Scheme v2: **true**; signer DN `CN=Nikon AI Studio, O=Personal, C=IN`;
  certificate SHA-256
  `24cc27e1db720ff7a30132c038e160db90bb10352e9560aa000fad0263e1d7f3`
  (same certificate as the local preview and the personal keystore).
- `aapt2 dump badging`: package `com.shubh.nikonaistudio`, `versionCode=1`,
  `versionName=0.1.0`, `minSdkVersion=34`, `targetSdkVersion=37`,
  `compileSdkVersion=37`, `native-code: 'arm64-v8a'`.
- `aapt2 dump permissions`: no `android.permission.INTERNET`; only
  `com.shubh.nikonaistudio.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`
  (auto-generated AndroidX signature permission).

## Completed and verified locally (2026-12-16)

### Build and lint

- Final `.\gradlew.bat clean lintDebug assembleDebug assembleRelease` →
  **BUILD SUCCESSFUL** (32 s) with Android Lint: **No issues found.**
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk` —
  33,344,227 bytes (31.8 MiB), `versionName=0.1.0-dev`, `versionCode=1`.
- Unsigned release sanity build:
  `app/build/outputs/apk/release/app-release-unsigned.apk` — 1,420,179 bytes
  (1.35 MiB); passed R8 shrinking and resource shrinking.
- Gradle wrapper: Gradle 9.6.0 with pinned SHA-256
  `bbaeb2fef8710818cf0e261201dab964c572f92b942812df0c3620d62a529a01`.
- Tooling logs are kept outside the repo under
  `C:\Users\SHUBHAM S\Documents\NikonAIStudio-staging\logs\`.

### Local signed preview (not the CI acceptance APK)

- Keystore generated outside the repo:
  `C:\Users\SHUBHAM S\Documents\NikonAIStudio-signing\release.keystore`
  (PKCS12, RSA 4096, alias `nikonaistudio`, validity 10,000 days).
- Local signed preview built with that keystore:
  `C:\Users\SHUBHAM S\Documents\NikonAIStudio-signing\local-preview\NikonAIStudio-v0.1.0-local-preview.apk`
  - 1,428,359 bytes (1.36 MiB)
  - SHA-256 `bcb9118f60f47c9c3ac5e853336ec52937e953fdd82197c0c6eb0afc5c56b3e8`
  - `apksigner verify`: **Verifies**; APK Signature Scheme v2: **true**
  - Certificate DN: `CN=Nikon AI Studio, O=Personal, C=IN`; certificate SHA-256
    `24cc27e1db720ff7a30132c038e160db90bb10352e9560aa000fad0263e1d7f3`
  - Package `com.shubh.nikonaistudio`, `versionName=0.1.0`, `versionCode=1`
  - `minSdkVersion=34`, `targetSdkVersion=37`, `compileSdkVersion=37`
  - `native-code: 'arm64-v8a'`
  - Permissions: no `INTERNET`; only auto-generated
    `com.shubh.nikonaistudio.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`
- A temporary throwaway keystore was used earlier only to test local release
  signing and was deleted. The final preview uses the personal keystore.

### Workflows

- `.github/workflows/build.yml`: push to any branch, pull request, manual
  dispatch; `lintDebug assembleDebug`; verifies no `INTERNET` permission and
  `arm64-v8a`; uploads debug APK and lint report artifacts.
- `.github/workflows/release.yml`: tag `v*`; checks four signing secrets, decodes
  keystore to `$RUNNER_TEMP/release.keystore`, builds signed release, verifies
  signature/version/SDK/permissions/ABI with `apksigner` + `aapt2`, publishes
  APK + `.sha256` via GitHub Release.
- `actionlint` 1.7.12 passed with exit 0; YAML parses cleanly.
- `gradle/actions/setup-gradle@v6.5.0` uses `cache-provider: basic` (MIT-licensed
  actions/cache wrapper, free for public and private repos).

### Dependencies and offline checks

- Full inventory (license, size, minSdk, publication date): `docs/DEPENDENCIES.md`.
- 65 resolved runtime artifacts, 28,611,956 bytes (27.29 MiB) download size
  before R8; 4 extra debug-only artifacts. All resolved artifacts are
  Apache-2.0; declared artifact minSdk values are 14–24 or JAR (no Android
  minSdk), all below our minSdk 34.
- Local APK inspection via `aapt2`: no `android.permission.INTERNET`; only
  `arm64-v8a` native code; package and SDK values match the spec.

## Pending work (requires the Galaxy S25 Ultra and user confirmation)

1. Install the Release APK from
   <https://github.com/DataLearn10X/NikonAIStudio/releases/tag/v0.1.0> on the
   Galaxy S25 Ultra (steps in `docs/PHONE-SETUP.md`).
2. Verify launch, dark charcoal + gold home UI, **OFFLINE** badge, version
   footer; provide a screenshot.
3. Enable Airplane mode, remove the app from Recents, reopen it; confirm no
   crash and provide a second screenshot if possible.
4. Confirm `release.keystore` + `signing-secrets.txt` are backed up offline in
   at least two private locations.
5. Once all evidence is in, update this file to mark Phase 0 complete, then
   **stop** and wait for explicit Phase 1 confirmation.

## Known issues / notes

- First attempts of both workflows hit a transient plugin-resolution failure
  for `org.jetbrains.kotlin.plugin.compose:2.5.0`; rerunning the failed job
  succeeded both times, and a clean-cache local build also resolved it. If a
  future run hits the same message, rerun the failed job first.
- GitHub Actions shows a non-blocking setup-gradle annotation that Gradle 9.6.0
  is "out of date"; 9.6.0 is intentionally pinned because it is the verified
  minimum/default for AGP 9.5.3 (documented in `docs/DECISIONS.md`).
- No physical Galaxy S25 Ultra is connected to this PC; no install proof yet.
- `compileSdk` uses Android 17 minor API level 2 (`compileSdk` 37 with
  `minorApiLevel = 2`, SDK package `platforms;android-37.2`) because Compose BOM
  2026.12.00 / Compose UI 1.13.1 requires compileSdk 37.1+. `targetSdk` remains
  37. Both workflows install `platforms;android-37.2` and `build-tools;37.0.0`.
- Adaptive launcher icons use `res/mipmap-anydpi-v26/` (plain
  `mipmap-anydpi` was not merged by AGP 9.5.3 in local testing). `ObsoleteSdkInt`
  lint is disabled with an explanatory comment; minSdk is 34.
- Lint `AndroidGradlePluginVersion` is disabled: Gradle 9.6.0 is the verified
  minimum/default for AGP 9.5.3.
- Lint `ChromeOsAbiSupport` is disabled: S25 Ultra-only `arm64-v8a` is
  intentional.
- Phase 0 contains **no** AI models, ONNX Runtime, photo picker, editor, or
  network code. Staging candidates remain outside `app/`:
  - SCUNet candidate: license inconsistent between sources; not approved.
  - smol NAFNet candidate: truncated weights / missing external data; unusable.
- Nothing from `C:\Users\SHUBHAM S\Documents\NikonAIStudio-staging` is copied
  into `app/`; only build toolchains/logs are reused from staging.

## Version pinning summary

| Component | Version | Notes |
|---|---|---|
| AGP | 9.5.3 | Stable, verified against Gradle 9.6.0 / API 37 |
| Gradle | 9.6.0 | Minimum + default for AGP 9.5; SHA-256 pinned |
| Kotlin | 2.5.0 | Via AGP built-in Kotlin; aligned by Compose plugin 2.5.0 |
| Compose compiler plugin | 2.5.0 | `org.jetbrains.kotlin.plugin.compose` |
| Compose BOM | 2026.12.00 | Compose UI 1.13.1, Material3 1.5.0 |
| core-ktx | 1.20.0 | Google Maven |
| lifecycle-runtime-ktx | 2.11.1 | Google Maven |
| activity-compose | 1.13.0 | Google Maven |
| compileSdk | 37 (minor API 2, SDK `android-37.2`) | Driven by Compose UI 1.13.1 AAR metadata |
| targetSdk | 37 | Latest stable API level |
| minSdk | 34 | Android 14+ |
| Build Tools | 37.0.0 | Local + CI |
| JDK | Temurin 17.0.21.1+2 | AGP 9.5 requires JDK 17 |
| ABI | `arm64-v8a` only | Verified in APK badging |

## Next action

Follow `docs/PHONE-SETUP.md` Steps 7–9: download
`NikonAIStudio-v0.1.0.apk` from the GitHub Release on the Galaxy S25 Ultra,
install it, complete the airplane-mode/no-crash proof, and back up the keystore
offline. After that evidence arrives, Phase 0 can be marked complete. **Phase 1
has not started.**
