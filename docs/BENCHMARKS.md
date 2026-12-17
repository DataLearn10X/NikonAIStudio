# Benchmarks

**Rule:** no quality claim without measured results. This file separates build
facts from image-quality/performance benchmarks. No image-quality benchmark has
been run yet.

**Last updated:** 2026-12-17

## 1. Phase 0 status

Phase 0 is an environment and shell milestone. It has **no** image processing,
AI inference, or comparison against Samsung Gallery. The entries below are build
and verification facts only.

### Local build facts (PC, 2026-12-16)

| Item | Value |
|---|---|
| Host | Windows PC (`C:\Users\SHUBHAM S\Documents\NikonAIStudio`) |
| JDK | Eclipse Temurin 17.0.21.1+2 |
| Gradle | 9.6.0 (wrapper, SHA-256 pinned) |
| Android Gradle Plugin | 9.5.3 |
| Compile SDK platform | Android 17 minor API 2 (`platforms;android-37.2`) |
| Target / min SDK | 37 / 34 |
| Build Tools | 37.0.0 |
| Command | `.\gradlew.bat clean lintDebug assembleDebug assembleRelease --console=plain` |
| Result | Final clean run: BUILD SUCCESSFUL in 32 s; Android Lint: **No issues found** |
| Debug APK | 33,344,227 bytes (31.8 MiB), versionCode 1, versionName `0.1.0-dev` |
| Unsigned release sanity build | `app-release-unsigned.apk`: 1,420,179 bytes (1.35 MiB); R8 + resource shrinking passed |
| Local signed preview APK | 1,428,359 bytes (1.36 MiB), versionCode 1, versionName `0.1.0` |
| Local signed preview SHA-256 | `bcb9118f60f47c9c3ac5e853336ec52937e953fdd82197c0c6eb0afc5c56b3e8` |
| Signature check | `apksigner verify`: Verifies; APK Signature Scheme v2: true |
| Permissions check | No `android.permission.INTERNET` (only auto-generated `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`) |
| ABI check | `native-code: 'arm64-v8a'` only |
| Resolved runtime artifacts (Phase 0) | 65 artifacts, 28,611,956 bytes (27.29 MiB) raw AAR/JAR size before R8 |
| Clean-cache resolution test | Empty `GRADLE_USER_HOME` + `gradlew --no-daemon help`: BUILD SUCCESSFUL in 2m 24s (766 MB Gradle home) |

These are build-size facts, not device performance measurements. Build time
depends on machine, cache state, and network.

### GitHub Actions build facts (2026-12-16)

| Item | Value |
|---|---|
| Repository | <https://github.com/DataLearn10X/NikonAIStudio> (Public) |
| Runner | `ubuntu-latest`, JDK 17 (`17.0.21-2`), Android SDK `platforms;android-37.2` + `build-tools;37.0.0` |
| Build workflow run | [49868378752](https://github.com/DataLearn10X/NikonAIStudio/actions/runs/49868378752) — success on attempt 2 in 2m 33s |
| Release workflow run | [49869389791](https://github.com/DataLearn10X/NikonAIStudio/actions/runs/49869389791) — success on attempt 2 in 2m 37s |
| First-attempt failures | Both workflows failed at plugin resolution for `org.jetbrains.kotlin.plugin.compose:2.5.0`; reruns passed; local clean-cache test passed |
| Release | [v0.1.0](https://github.com/DataLearn10X/NikonAIStudio/releases/tag/v0.1.0), published 2026-12-16T18:19:07Z |
| Release APK asset | `NikonAIStudio-v0.1.0.apk` — 1,428,359 bytes (1.36 MiB) |
| Release APK SHA-256 | `a6c1ba03ff6ad1b6311f484f260c0f64eb33b2fafa5ccf98614dc51e06da409d` (matches `.sha256` asset and GitHub digest) |
| Release APK signature | `apksigner verify`: Verifies; v2 scheme true; DN `CN=Nikon AI Studio, O=Personal, C=IN`; cert SHA-256 `24cc27e1db720ff7a30132c038e160db90bb10352e9560aa000fad0263e1d7f3` (same cert as personal keystore/local preview) |
| Release APK manifest | package `com.shubh.nikonaistudio`, versionCode 1, versionName `0.1.0`, minSdk 34, targetSdk 37, compileSdk 37, `native-code: 'arm64-v8a'` |
| Release APK permissions | No `android.permission.INTERNET`; only `com.shubh.nikonaistudio.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` |

Build durations above are CI wall-clock values for a Compose debug/release build
and are not app runtime benchmarks.

### Phase 0 device smoke / offline test (Galaxy S25 Ultra)

| Check | Status | Evidence |
|---|---|---|
| Signed Release APK from GitHub Actions downloads | **VERIFIED** | Downloaded from Release v0.1.0; SHA-256 matched `.sha256` asset |
| Installs on Galaxy S25 Ultra | **PENDING** | Requires real device |
| Launches without crash | **PENDING** | Requires real device |
| Dark charcoal + gold UI visible | **PENDING** | Requires screenshot |
| Version footer shows release version | **PENDING** | Requires screenshot |
| Airplane mode: relaunch from Recents, no crash | **PENDING** | Requires real device proof |
| No network permission in Release APK | **VERIFIED** on CI Release APK (local `aapt2` recheck + CI workflow check), signed preview, and debug build | `aapt2 dump permissions` |

## 2. Phase 1 status (2026-12-17)

Phase 1 is the working JPEG editor. These entries are local build facts; **no
on-device performance or quality measurement exists yet**.

### Local build facts (PC, 2026-12-17)

| Item | Value |
|---|---|
| Command | `.\gradlew.bat clean testDebugUnitTest lintDebug assembleDebug assembleRelease --console=plain` |
| Result | **BUILD SUCCESSFUL in 4m 10s** (108 actionable tasks: 78 executed, 28 from cache, 2 up-to-date) |
| Android Lint (`lintDebug`) | **No issues found** |
| JVM unit tests | **49 tests, 0 failures, 0 errors, 0 skipped** (6 classes: `EditHistoryTest` 9, `EditParameterTest` 8, `MiniJsonTest` 5, `HistoryCodecTest` 5, `JpegSamplingTest` 5, `ColorPipelineTest` 17) |
| Debug APK | `app-debug.apk`: 35,503,702 bytes (33.86 MiB), versionCode 1, versionName `0.2.0-dev` |
| Debug APK SHA-256 | `31b363b0afbddec713471007055ec1f909f97b26905a562653cbae5a64226c52` |
| Unsigned release sanity build | `app-release-unsigned.apk`: 2,525,175 bytes (2.41 MiB); R8 + resource shrinking passed with Room 2.8.5, Navigation Compose 2.10.2, ExifInterface 1.4.2 |
| Unsigned release SHA-256 | `0fd2cb9a94470e980045b970fb3ec258516a8c693a14fc6d57663d2689325260` |
| Release manifest check (local unsigned) | `versionName='0.2.0-dev'`, `targetSdkVersion:'37'`, `native-code: 'arm64-v8a'` |
| Permissions check (local unsigned) | No `android.permission.INTERNET`; only `com.shubh.nikonaistudio.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` |
| Resolved runtime artifacts (Phase 1) | 75 runtime artifacts, 30,220,531 bytes (28.82 MiB) raw AAR/JAR size before R8; +2 debug-only (256,970 bytes) |
| Lint error fixed during Phase 1 | `NewApi` `RuntimeShader#setWorkingColorSpace` (API 37) guarded with `SDK_INT >= 37`; API 34–36 window kept in `COLOR_MODE_DEFAULT` sRGB |
| Build log | `NikonAIStudio-staging\logs\phase1-full-build-2.log` |

### GitHub Actions build facts — Phase 1 (2026-12-17)

| Item | Value |
|---|---|
| Build workflow run | [49976719310](https://github.com/DataLearn10X/NikonAIStudio/actions/runs/49976719310) — success on attempt 1 in 3m51s (`f6c57fc`) |
| Release workflow run | [49977270828](https://github.com/DataLearn10X/NikonAIStudio/actions/runs/49977270828) — success on attempt 1 in 2m16s |
| Release | [v0.2.0](https://github.com/DataLearn10X/NikonAIStudio/releases/tag/v0.2.0), published 2026-12-17T04:40:42Z |
| Release APK asset | `NikonAIStudio-v0.2.0.apk` — 2,537,455 bytes (2.42 MiB) |
| Release APK SHA-256 | `ff08bd193fa0d85fdc83df23825aa93ae7a2aa535a3d904770cce6fd54d79bb3` (matches `.sha256` asset and GitHub digest) |
| Release APK signature | `apksigner verify`: Verifies; v2 scheme true; DN `CN=Nikon AI Studio, O=Personal, C=IN`; cert SHA-256 `24cc27e1db720ff7a30132c038e160db90bb10352e9560aa000fad0263e1d7f3` (same cert as v0.1.0 / personal keystore); RSA 4096 |
| Release APK manifest | package `com.shubh.nikonaistudio`, versionCode 2, versionName `0.2.0`, minSdk 34, targetSdk 37, compileSdk 37, `native-code: 'arm64-v8a'` |
| Release APK permissions | No `android.permission.INTERNET`; only `com.shubh.nikonaistudio.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` |

### Phase 1 device checks (Galaxy S25 Ultra) — pending

Procedure: [`docs/PHASE-1-TESTING.md`](PHASE-1-TESTING.md) (16 steps) with the
signed `v0.2.0` Release APK and Airplane mode on.

| Check | Budget / target | Status | Evidence |
|---|---|---|---|
| Real Nikon Z50 II JPEG imports via Photo Picker | — | **PENDING** | Requires real device |
| Portrait-orientation JPEG is upright (EXIF orientation) | — | **PENDING** | Requires real device |
| 11 sliders respond in preview | preview response < 100 ms | **PENDING** | Requires real device |
| AGSL preview shader compiles on S25 Ultra GPU | no `SHADER` fallback notice | **PENDING** | Requires real device / `studio.log` |
| Before/after toggle + hold-to-compare | — | **PENDING** | Requires screenshot |
| Undo / redo / reset; history survives reopen + force-close | — | **PENDING** | Requires real device |
| JPEG quality 95 export succeeds | — | **PENDING** | Requires screenshot of success dialog |
| **20.9 MP JPEG 95 export time** | **≤ 15.0 s** | **PENDING** | Success dialog shows measured time |
| Original untouched (SHA-256 verified, Gallery original unchanged) | — | **PENDING** | Requires real device |
| Exported metadata: orientation 1, capture tags, `Software = Nikon AI Studio` | — | **PENDING** | Requires Gallery details screenshot |
| Export lands in `Pictures/NikonAIStudio` via MediaStore | — | **PENDING** | Requires real device |
| On-device JPEG encoder check (quality 90/95/100 + sampling) | informational | **PENDING** | Diagnostics screenshot |
| Airplane mode: no network prompt, no crash | — | **PENDING** | Requires real device |
| Release APK v0.2.0 verification (SHA-256, signature, version, SDK, ABI, permissions) | — | **VERIFIED** | Release run 49977270828 + local recheck: SHA-256 matches `.sha256` asset and GitHub digest; v2 signature verifies with the personal-keystore cert; versionCode 2 / versionName 0.2.0; minSdk 34 / targetSdk 37; `arm64-v8a`; no `INTERNET` |

### Phase 1 limitations recorded (not benchmark results)

- Preview works on a ≤2048 px proxy; export re-decodes the original.
- Export cap `EXPORT_MAX_PIXELS = 24_000_000`: a 20.9 MP Z50 II JPEG exports at
  full resolution; larger inputs are scaled down.
- No foreground service yet; export must run with the app in the foreground.
- JPEG-only import in Phase 1.

## 3. Quality benchmarks (later phases — not started)

No Nikon Z50 II images have been imported or processed yet. No 30-image test
set has been collected. No real-photo quality numbers exist yet.

**Staging-only synthetic sanity (2026-12-17, PC CPU, not a quality benchmark):**
the staged NAFNet-SIDD-width32 ONNX candidate was run on a procedural 512×512
image + Gaussian noise σ=25/255: PSNR vs clean 20.357 dB (noisy) → 26.878 dB
(FP32) / 26.879 dB (FP16); FP16 vs FP32 PSNR 88.5 dB (max abs diff 0.000476).
No NaN/Inf. High-frequency synthetic texture was visibly smoothed by the model
(real-photo impact unmeasured). Data:
`NikonAIStudio-staging\logs\nafnet-w32-pc-sanity.json`; model card:
`NikonAIStudio-staging\models\candidates\nafnet-sidd-w32\MODEL-CARD.md`.

**Staging-only tiling prototype (2026-12-17, PC CPU, not a quality benchmark):**
on a 1024×768 synthetic noisy scene, 512 px tiles / 32 px overlap with cosine
feather blending (6 tiles) vs a single full-image run: PSNR between outputs
40.65 dB, no visible seams, seam-band mean abs diff 0.0081 vs 0.0055 interior;
tiled PSNR vs clean 25.88 dB (full 26.26 dB, noisy 20.41 dB). Grid math checks
pass (4000×3000 = 63 tiles; weights normalize exactly to 1.0). Data:
`NikonAIStudio-staging\logs\nafnet-w32-pc-tiling.json`; real-photo/on-device
seam checks still pending.

### Planned test set (Phase 2–5)

| Category | Target count | Collected | Notes |
|---|---:|---:|---|
| Portraits (different skin tones) | 10 | 0 | Phase 1/2 prep |
| Landscapes (sky, water, greenery) | 10 | 0 | Phase 1/2 prep |
| Low-light / high-ISO | 5 | 0 | Phase 2+ |
| Wildlife | 5 | 0 | Phase 2+ |
| **Total** | **30** | **0** | Full-res Nikon Z50 II JPEGs |

### Planned metrics and status

| Metric | Tool / method | Status |
|---|---|---|
| Colour accuracy | ColorChecker ΔE2000 | Not started |
| Synthetic degradation restoration | PSNR / SSIM | Not started |
| No-reference quality | BRISQUE | Not started |
| Blind A/B comparison | Full-screen on Galaxy S25 Ultra | Not started |
| Processing time | Per-image wall clock on S25 Ultra | Not started |
| Battery drop | Battery % before/after batch | Not started |
| Thermal throttling | Battery temperature before/after | Not started |
| Phase 1 export benchmark | 20 MP JPEG 95 export ≤ 15 s | Pending device |
| Phase 2 denoise benchmark | 12 MP ≤ 30 s, no OOM, cancellable | Not started |

### Samsung comparison protocol (when images exist)

1. Same Nikon JPEG → Samsung Gallery auto/Remaster → export.
2. Same JPEG → Nikon AI Studio → export.
3. Blind full-screen comparison on the Galaxy S25 Ultra.
4. Record in this file: which won, which metric, how many images, date, device,
   app/model version.
5. Never optimize only for synthetic benchmarks.

### Result log template (add rows only after real measurements)

| Date | Device | App / model version | Test set | Metric | Result | Notes |
|---|---|---|---|---|---|---|
| — | — | — | — | — | — | No measurements yet |

## 4. Acceptance summaries

### Phase 0

- Local compile, lint, R8 shrinking, signing, permissions, and ABI checks pass.
- GitHub Actions Build and Release workflows pass; signed Release APK
  `NikonAIStudio-v0.1.0.apk` is published and verified (SHA-256, v2 signature,
  same signer certificate, no `INTERNET`, `arm64-v8a` only).
- Real-device install, dark UI screenshot, airplane-mode relaunch, and no-crash
  proof are still **pending**.
- Keystore offline backup confirmation is still **pending**.

### Phase 1

- Local compile, 49 JVM unit tests, Android Lint (no issues), R8 shrinking,
  permissions, and ABI checks pass.
- CI Build (run 49976719310) and CI Release (run 49977270828) both green on
  attempt 1; signed Release APK `NikonAIStudio-v0.2.0.apk` is published and
  verified locally (SHA-256, v2 signature with same signer certificate,
  versionCode 2 / versionName `0.2.0`, minSdk 34 / targetSdk 37,
  `arm64-v8a` only, no `INTERNET`).
- **All on-device Phase 1 checks are still pending**; Phase 1 is not marked
  complete until they are evidenced via `docs/PHASE-1-TESTING.md`.
