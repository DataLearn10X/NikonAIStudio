# Benchmarks

**Rule:** no quality claim without measured results. This file separates build
facts from image-quality/performance benchmarks. No image-quality benchmark has
been run yet.

**Last updated:** 2026-12-16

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
| Resolved runtime artifacts | 65 artifacts, 28,611,956 bytes (27.29 MiB) raw AAR/JAR size before R8 |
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

### Device smoke / offline test (Galaxy S25 Ultra)

| Check | Status | Evidence |
|---|---|---|
| Signed Release APK from GitHub Actions downloads | **VERIFIED** | Downloaded from Release v0.1.0; SHA-256 matched `.sha256` asset |
| Installs on Galaxy S25 Ultra | **PENDING** | Requires real device |
| Launches without crash | **PENDING** | Requires real device |
| Dark charcoal + gold UI visible | **PENDING** | Requires screenshot |
| Version footer shows release version | **PENDING** | Requires screenshot |
| Airplane mode: relaunch from Recents, no crash | **PENDING** | Requires real device proof |
| No network permission in Release APK | **VERIFIED** on CI Release APK (local `aapt2` recheck + CI workflow check), signed preview, and debug build | `aapt2 dump permissions` |

## 2. Quality benchmarks (later phases — not started)

No Nikon Z50 II images have been imported or processed. No 30-image test set has
been collected. No quality numbers exist yet.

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
| Phase 1 export benchmark | 20 MP JPEG 95 export ≤ 15 s | Not started |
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

## 3. Phase 0 acceptance summary

- Local compile, lint, R8 shrinking, signing, permissions, and ABI checks pass.
- GitHub Actions Build and Release workflows pass; signed Release APK
  `NikonAIStudio-v0.1.0.apk` is published and verified (SHA-256, v2 signature,
  same signer certificate, no `INTERNET`, `arm64-v8a` only).
- Real-device install, dark UI screenshot, airplane-mode relaunch, and no-crash
  proof are still **pending**.
- Keystore offline backup confirmation is still **pending**.
