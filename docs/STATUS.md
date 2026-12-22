# Nikon AI Studio — Status

**Last updated:** 2026-12-22
**Current milestone:** Phase 1 — Working editor
**Overall Phase 1 status:** **CODE COMPLETE + SIGNED RELEASE v0.2.0 PUBLISHED
AND VERIFIED — local build, 49 JVM unit tests, Android Lint, CI Build, and CI
Release all pass. Pending: all real-device evidence on the Galaxy S25 Ultra
(see [`docs/PHASE-1-TESTING.md`](PHASE-1-TESTING.md)).**

**Phase 0 status:** build, CI, and signed Release `v0.1.0` verified; **device
install/launch/dark-UI/airplane-mode proof and offline keystore-backup
confirmation are still pending** (unchanged — no phone was connected).

Phase 2 (AI engine) has **not** started. It is gated on: (1) Phase 1 DoD
evidence from the phone, and (2) a licensed, mobile-viable on-device denoiser
model passing review (see "Phase 2 gate" below).

## Progress at a glance (2026-12-21)

| Track | Status | What is running / what is left |
|---|---|---|
| Phase 0 | Code + release done; device proof pending | Phone install/launch/dark-UI/airplane-mode proof + offline keystore-backup confirmation |
| Phase 1 | Code + signed `v0.2.0` done; **device proof 0/15** | `docs/PHASE-1-TESTING.md` steps 1–15 on the S25 Ultra (Airplane mode) |
| Phase 2 | **0% in `app/`**; staging prep complete | Gate: Phase 1 device evidence + S25 Ultra NAFNet 12 MP ≤ 30 s benchmark. Then ORT 1.32.0 + FP16 NAFNet tiled denoise, cancellable, quality delta |
| Phase 3 | Not started | Rule-based Director, scene classification, clipping/noise/sharpness, skin-tone protection, highlight/shadow recovery, recommendations + override |
| Phase 4 | Not started | 5 presets, batch editing, advanced export, AI 2x upscale (≤ 12 MP, ≤ 60 s), experimental 4x; staging PC eval of Real-ESRGAN + streaming tile/strip 2x prototype (2026-12-18: synthetic tile-256 PSNR 63.3 dB vs full-image ref; 5-still real-photo seam test interior bit-identical; aligned partial edge-tile variant removes replicate-pad edge error: max diff 2–9 u8 vs 12–181, edge >10 u8 0% on all 5, PSNR 57.2–67.9 dB, faster on small images; model smooths noisy flower grain; 12 MP PC tile-256 **measured** 349.0 s / 629.4 s vs earlier 323.6 s extrapolation and 60 s budget; tile-512 12 MP measured 426.0 s, 458.7 MiB peak working set; 256.9 MiB logical buffers - on-device unproven) |
| Phase 5 | Not started | 30-photo Nikon Z50 II test set (0/30), Samsung comparison, airplane-mode test, battery/thermal/memory tests, final signed release, rollback docs |
| User-approved additions (2026-12-17) | Approved; staging evaluation ongoing (nothing in `app/`) | Portrait blur: MediaPipe + MODNet ONNX staged/SHA-verified; multi-portrait PC test 2026-12-18: MediaPipe fast but all-zero mask on helmet close-up; MODNet failed one portrait (3.5% coverage) + body holes; mask-sanity guardrail prototype 2026-12-18 (reject empty/<5%, >85%, fragmented largest <80% or bbox fill <35%; warn holes/>70%): 7/7 self-tests, 15/15 expected decisions on 15 masks (10 accepted, 3 warnings, 5 catastrophic rejected) — structural safety only, not quality; preview/toggle/default OFF still required. AI 2x: Real-ESRGAN PC eval + streaming tile/strip prototype + real-photo seam test + aligned partial edge-tile variant 2026-12-18 (tile 256 provisional, 32 px overlap, cosine feather blend, fixed carries; 17/17 planner self-tests; synthetic 1024x768→2048x1536 PSNR 63.305 dB vs full-image ref, mean diff 0.027 u8; 5 real stills vs full-image ref 37.29–63.67 dB with replicate-pad edge tiles, interior bit-identical; aligned partial edge tiles (no padding, dynamic H/W) improve to 57.24–67.91 dB / max 2–9 u8 / 0 edge pixels >10 u8 on all 5, seams 0.15–0.80 u8, and run faster on small images; logical 12 MP→48 MP buffers 256.9 MiB; PC 12 MP tile-256 measured runs 349.0 s (5.8 min) / 629.4 s (10.5 min) vs earlier 323.6 s extrapolation and 60 s budget; PC only, no ground truth, on-device + real Nikon photos pending). People/Object Remover: MI-GAN 28.08 MB (MIT) fits APK math on paper (~118.3 MB); real-photo tests show only small/simple objects work and full-res ROI + paste-back prototype with draft guardrails (area ≤8% of 512² ROI, bbox side ≤224 px) matched 10/10 earlier verdicts (6 accepted, 4 rejected; 1.42–1.61 s/crop PC; outside-ROI untouched, feather halo max 2 u8) → still only a "small object cleanup" candidate. **User scope decision 2026-12-20: option (a) — scoped strictly as guardrailed "Small Object Cleanup" (MI-GAN, separate post-Phase 5 Generative Lab, NOT a people remover; no LaMa-class package now).** Classical Tier 1–2 extras PC prototype done 2026-12-20 (staging only, no app code): boundary JPEG deblock (+0.028 dB q55 / +0.027 dB q75 clean-reference, blockiness ratio −0.20/−0.13, safe but modest), 5×5-clamped luminance-only sharpening (overshoot 0.00% vs naive 8.7–15.0%, keeps 64–69% of added HF), skin smoothing default 0.35 (strict per-pixel ΔE00 ≤3 + HF retention ≥0.80 pass on 2 portraits; coarse mask leaks → needs portrait/skin analysis), lens finishing off by default (vignette/grain/contrast within ≤0.1% extra highlight clipping; grain must be off on skin); JVM reference + golden vectors 14/14 + 8/8 self-tests (staging, PC only); bench-harness v0.3.0 bundles the same reference + golden file for on-device ART parity/timing (built/verified 2026-12-20, not yet run on a phone); deterministic grain RNG/seed policy reference done 2026-12-21 (counter-based SplitMix64 + 4-uniform CLT, seed V1 `4E494B4F4E5F4752`, golden 4/4 + self-tests 10/10 incl. tiling bit-exact and mask=1 zero grain; bundled in bench-harness v0.4.0 for ART parity/timing, desktop shim re-checked, not yet on a phone). **20.7 MP strip-streaming + parallel classical prototype 2026-12-21:** `ClassicalStream`/`StreamCheck` parity 120/120 bit-exact vs the full-frame reference chain; synthetic 5568×3712 PC JVM under `-Xmx384m`: 4 threads 6,623 ms detail / 9,791 ms all six ops vs 1 thread 15,449 / 27,296 ms (PC only, no ART/JPEG encode/Bitmap I/O; phone ≤15 s export unproven). **Harness v0.5.0 (2026-12-21):** the same strip-streaming chain is now a harness section (`streamParity` 120/120 bit-exact + `streamTimings` synthetic 20.67 MP at 1/4/8 threads); desktop shim re-check 1t 17,828 ms / 4t 7,019 / 8t 7,829 under `-Xmx512m`; release APK 117,691,097 B, zero permissions; not yet on a phone. **Preview grain policy reference (2026-12-22):** adaptive downscaled-preview sigma proxy `sigma_preview = sigma_export / s^p`, `p = clamp(0.60*(sigma_export-0.30), 0, 0.75)` (identity at s≤1 or σ≤0.30; area/Lanczos-like downscale, same seed, preview-resolution skin mask). 224-case PC numpy sweep on 5 public non-Nikon stills across export σ 0.2–1.5 (BOX+LANCZOS): fixed p=0.55 had 22 zero-ratio cases, mean 0.802, 139/224 within ±20%; adaptive law mean 1.023, mean abs log 0.076, 200/224 within ±20%, 223/224 within ±30%, range 0.716–1.352; default σ=1.2 nearly unchanged from the 48-case study; bilinear targets off-law (1.258× at σ=1.2); reference `ClassicalGrain.previewExponent/previewSigma` + GrainCheck 4/4 golden + 11/11 self-tests; PC only, σ outside 0.2–1.5/Kotlin/ART/phone open. **Preview grain resampler sweep (2026-12-22):** 224-case BILINEAR+BICUBIC follow-up (same 5 stills × 16 previews × export σ 0.2–1.5): BICUBIC is close to the adaptive law (mean 1.073, abs log 0.100, 96/112 within ±20%, 109/112 within ±30%, range 0.76–1.32); BILINEAR remains off-law (mean 1.199, abs log 0.180, 57/112 within ±20%, 85/112 within ±30%, range 0.82–1.50; triangle-kernel variance ≈1.22×) and stronger slopes 0.80–1.00 collapse at Obama 480×600 (0.26–0.35× vs 0.82×); law unchanged, combined 4-filter 448 cases adaptive mean 1.080, abs log 0.108, 353/448 ±20%, 417/448 ±30%; PC numpy only, preview resampler pinning/Kotlin/ART/phone open - see `docs/ROADMAP.md` |

**Blocked right now:** Re-checked on 2026-12-22 at 23:11: the Galaxy S25 Ultra
is still disconnected (no present Samsung/ADB USB device; `adb devices -l`
and `adb mdns services` empty; the PnP list only has stale `Present=False`
entries for `RZGL61WHYNB` — MTP/Modem/RNDIS/MIDI — with no ADB interface).
Phone-side **USB debugging is not active yet** (Developer options toggle /
RSA allow / wireless pairing still pending), so no phone evidence can be
collected yet. Staging-only work continues meanwhile: bench-harness **v0.5.0**
is built/verified (not on phone); the **downscaled-preview grain display
policy reference (2026-12-22)** uses the sigma-dependent exponent
`p(σ)=clamp(0.60*(σ-0.30),0,0.75)`, `sigma_preview=σ/s^p` (identity at s≤1 or
σ≤0.30), calibrated on 224 BOX/LANCZOS cases across export σ 0.2–1.5
(adaptive mean 1.023, abs log 0.076, 200/224 within ±20%, 223/224 within
±30%, zero-ratio 0/224); `ClassicalGrain.previewExponent/previewSigma` +
`GrainCheck` 4/4 golden + 11/11 self-tests. **Resampler follow-up (2026-12-22,
§8f):** 224 BILINEAR+BICUBIC cases on the same grid — BICUBIC is close to the
law (mean 1.073, abs log 0.100, 96/112 within ±20%, 109/112 within ±30%);
BILINEAR remains off-law (mean 1.199, abs log 0.180, 57/112 within ±20%,
85/112 within ±30%, range 0.82–1.50), stronger slopes 0.80–1.00 collapse at
Obama 480×600 (0.26–0.35× vs 0.82×), so the reference law is unchanged and the
preview resampler should be pinned area/Lanczos-like; combined 4-filter 448
cases adaptive mean 1.080, abs log 0.108, 353/448 within ±20%, 417/448 within
±30%. PC only, bilinear preview resampler/σ outside 0.2–1.5/Kotlin/ART/phone
open; not bundled in the already-built harness v0.5.0 snapshot. No `app/`
change.
Latest confirmed green CI: run `51127098403` (commit `b20ce48`, preview grain
BILINEAR+BICUBIC resampler sweep docs - staging only).
Earlier green: run `51122641495` (commit `1850ce4`, CI record for the adaptive
preview grain exponent docs); run `51122119756` (commit `15c7b3e`, adaptive
preview grain exponent sweep docs); run `50991284396` (commit `d852a8d`, CI
record for the preview grain policy docs); run `50990949534` (commit `d78098a`, its recorded green
run); run `50990577561` (commit `82a9fcf`, downscaled-preview grain display
sigma policy record); run `50986441148` (commit `5998b8f`,
bench-harness v0.5.0 stream parity/timing record); run `50745280466`
(commit `fc95686`, 20.7 MP classical strip-streaming + parallel prototype record); run `50741736305` (commit
`fdaee07`, bench-harness v0.4.0 deterministic grain parity/timing record);
run `50742026196` (commit `3159fec`, CI record for v0.4.0); run `50740258916` (commit `257ee96`, CI
record for the grain reference); its recorded run `50739972024` (commit `4f7e9c5`, deterministic
grain RNG + skin-masked grain reference); run `50737400340` (commit `e8a69c7`,
desktop shim pre-check of bench-harness v0.3.0 classical glue); run
`50736363716` (commit `67a3e42`, staging bench-harness v0.3.0 classical parity
+ ART timing record); run `50648381218` (commit `c9e36d1`,
classical finishing JVM reference + golden vectors record); run `50647109889`
(commit `5b2bc08`, classical Tier 1–2 extras PC prototype record); run
`50644376501` (commit `759d0be`, staging bench-harness v0.2.0 record — MI-GAN
ROI mode + Real-ESRGAN 2x tile screen).

## Phase 1 Definition of Done checklist

| Requirement | Status | Evidence / what is missing |
|---|---|---|
| Real Nikon JPEG imports (Photo Picker, copy to app storage) | **Done in code; device proof pending** | `HomeViewModel` / `PhotoStorage` / `PhotoDecoder`; steps 2–3 in `docs/PHASE-1-TESTING.md` |
| EXIF orientation correct | **Done in code; device proof pending** | `ImageDecoder` auto-applies EXIF orientation; software allocator + sRGB target; portrait JPEG test step 4 |
| Sliders work | **Done in code; device proof pending** | 11 sliders in 3 groups (master prompt names 11 despite saying "10"): Light (Exposure, Contrast, Highlights, Shadows), Colour (Temperature, Tint, Saturation, Vibrance), Detail (Texture, Clarity, Sharpening); AGSL preview + CPU export mirror |
| Before/after comparison | **Done in code; device proof pending** | Compare toggle + press-and-hold preview (step 6) |
| Undo / redo / reset | **Done in code; device proof pending** | One gesture = one history commit, max 100 states, JSON operation stack in Room; JVM tests `EditHistoryTest`, `HistoryCodecTest`; step 7 |
| JPEG 95 export succeeds | **Done in code; device proof pending** | MediaStore `Pictures/NikonAIStudio` with `IS_PENDING`, qualities 90/95/100, verified locally in unit tests and diagnostics encoder check; step 9 |
| Original untouched | **Done in code; device proof pending** | Original copied to app-private storage and SHA-256 re-checked after export; partial export deleted on cancel/failure; step 11 |
| 20 MP export ≤ 15 s | **Pending** | Measured on-device export time shown in success dialog; step 10 |
| History persists across reopen/force-close | **Done in code; device proof pending** | Room + conflated `Channel` save on dedicated `saveScope`; step 8 |
| Metadata: orientation normalized to 1, capture tags preserved, `Software = Nikon AI Studio` | **Done in code; device proof pending** | `ExifMetadataWriter`; step 12 |
| Offline (no `INTERNET` permission) | **Verified in built APKs** | `aapt2 dump permissions` on the signed `v0.2.0` Release APK plus local debug and unsigned release APKs: only auto-generated `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`; airplane-mode run in step 13 |

## Phase 1 CI and Release evidence (2026-12-17)

### Build workflow (`build.yml`)

- Run: <https://github.com/DataLearn10X/NikonAIStudio/actions/runs/49976719310>
  (`main`, commit `f6c57fc`, push)
- Result: **success on attempt 1**; job `Debug APK + lint` passed in 3m51s on
  `ubuntu-latest`.
- Steps passed: JDK 17, Android SDK `platforms;android-37.2` +
  `build-tools;37.0.0`, Gradle setup (`cache-provider: basic`),
  `testDebugUnitTest lintDebug assembleDebug` with
  `-PappVersionName=0.2.0-dev.<run_number>`, offline manifest + `arm64-v8a`
  check, debug APK + lint report upload.
- Only annotation: the known non-blocking "Gradle 9.6.0 is out of date"
  notice from setup-gradle (intentionally pinned).

### Release workflow (`release.yml`) and GitHub Release

- Tag pushed: `v0.2.0` (annotated, points at commit `f6c57fc`).
- Run: <https://github.com/DataLearn10X/NikonAIStudio/actions/runs/49977270828>
- Result: **success on attempt 1**; job `Signed release APK` passed in 2m16s.
- Steps passed: validate four secrets (values hidden), decode keystore to
  runner temp, `testDebugUnitTest assembleRelease` with
  `-PappVersionCode=2 -PappVersionName=0.2.0`, `apksigner verify`, permission /
  SDK / version / ABI checks, SHA-256 file, GitHub Release publish.
- Release page: <https://github.com/DataLearn10X/NikonAIStudio/releases/tag/v0.2.0>
  (published 2026-12-17T04:40:42Z, not draft, not prerelease).
- Assets:
  - `NikonAIStudio-v0.2.0.apk` — 2,537,455 bytes (2.42 MiB)
  - `NikonAIStudio-v0.2.0.apk.sha256` — contains
    `ff08bd193fa0d85fdc83df23825aa93ae7a2aa535a3d904770cce6fd54d79bb3  NikonAIStudio-v0.2.0.apk`

### Downloaded Release APK re-verified locally

- Downloaded from GitHub Release into
  `C:\Users\SHUBHAM S\Documents\NikonAIStudio-staging\release-download\v0.2.0\`.
- SHA-256 of downloaded file:
  `ff08bd193fa0d85fdc83df23825aa93ae7a2aa535a3d904770cce6fd54d79bb3`
  — matches the `.sha256` asset and GitHub's asset digest.
- `apksigner verify --verbose --print-certs`: **Verifies**; APK Signature
  Scheme v2: **true**; V2 Signer DN `CN=Nikon AI Studio, O=Personal, C=IN`;
  certificate SHA-256
  `24cc27e1db720ff7a30132c038e160db90bb10352e9560aa000fad0263e1d7f3`
  (same certificate as v0.1.0 and the personal keystore); RSA 4096.
- `aapt2 dump badging`: package `com.shubh.nikonaistudio`, `versionCode=2`,
  `versionName=0.2.0`, `minSdkVersion=34`, `targetSdkVersion=37`,
  `compileSdkVersion=37`, `native-code: 'arm64-v8a'`.
- `aapt2 dump permissions`: no `android.permission.INTERNET`; only
  `com.shubh.nikonaistudio.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`
  (auto-generated AndroidX signature permission).

## Local build evidence (2026-12-17)

- Command: `.\gradlew.bat clean testDebugUnitTest lintDebug assembleDebug assembleRelease --console=plain`
- Result: **BUILD SUCCESSFUL in 4m 10s** (108 actionable tasks: 78 executed,
  28 from cache, 2 up-to-date). Log:
  `C:\Users\SHUBHAM S\Documents\NikonAIStudio-staging\logs\phase1-full-build-2.log`.
- Android Lint (`lintDebug`): **No issues found.** The single lint error from
  the first full build — `NewApi` for `RuntimeShader#setWorkingColorSpace`
  (requires API 37, minSdk 34) — was fixed in code by guarding the call with
  `Build.VERSION.SDK_INT >= 37`; on API 34–36 `MainActivity` keeps the window
  in default sRGB colour mode (`ActivityInfo.COLOR_MODE_DEFAULT`) so the
  shader maths runs in sRGB. No lint rule was disabled for it. Three earlier
  warnings (`EmptySuperCall`, missing plurals, proxy badge wording) were also
  fixed.
- JVM unit tests: **49 tests, 0 failures, 0 errors, 0 skipped** in 6 classes:
  `EditHistoryTest` (9), `EditParameterTest` (8), `MiniJsonTest` (5),
  `HistoryCodecTest` (5), `JpegSamplingTest` (5), `ColorPipelineTest` (17).
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk` —
  35,503,702 bytes (33.86 MiB), `versionName=0.2.0-dev`, `versionCode=1`,
  SHA-256 `31b363b0afbddec713471007055ec1f909f97b26905a562653cbae5a64226c52`.
- Unsigned release sanity build (no signing env vars on the local run):
  `app/build/outputs/apk/release/app-release-unsigned.apk` — 2,525,175 bytes
  (2.41 MiB), R8 shrinking and resource shrinking passed with Room,
  Navigation Compose, and ExifInterface included; SHA-256
  `0fd2cb9a94470e980045b970fb3ec258516a8c693a14fc6d57663d2689325260`.
  `aapt2`: `targetSdkVersion:'37'`, `native-code: 'arm64-v8a'`, no `INTERNET`
  permission. The first signed `v0.2.0` APK comes from the Release workflow.
- `app/proguard-rules.pro` needed no extra keep rules; Room, Navigation
  Compose, and ExifInterface ship their consumer rules and the app has no
  reflection-based models.

## What Phase 1 adds

- **Home:** Photo Picker (`PickVisualMedia`) import, recent sessions with
  edited badge, delete with confirmation, Diagnostics link, import overlay.
- **Editor:** aspect-fit preview, compare toggle + hold-to-compare, Light /
  Colour / Detail tabs with 11 sliders, Undo / Redo / Reset, export sheet with
  quality 90/95/100, export progress with cancel, success/failure dialogs,
  loading/error overlays, message banner.
- **Imaging:** `ImageDecoder` decode (EXIF orientation auto-applied, ICC-aware,
  software allocator, sRGB target), 2048 px preview proxy, AGSL `RuntimeShader`
  preview that mirrors the CPU pipeline (with visible fallback + `SHADER` log
  entry if shader compilation fails), linear-light CPU `ColorPipeline` for
  export, `JpegExporter` with MediaStore `IS_PENDING`, `ExifMetadataWriter`,
  `PhotoDecoder`.
- **Data:** Room database (sessions + JSON operation stack), `PhotoStorage`
  (app-private original copies), `SessionRepository`, dependency-free
  `MiniJson`/`HistoryCodec`, `DiagnosticsLogger`, `JpegEncoderCheck` (quality
  90/95/100 + SOF sampling factor parser), `DeviceDiagnostics`.
- **Diagnostics:** device/memory/thermal summary, on-device JPEG encoder
  check, shareable log via `FileProvider` (+ text fallback).
- **Wiring:** `NikonAIStudioApp` + `AppContainer` manual DI, Navigation
  Compose routes `home`, `editor/{sessionId}`, `diagnostics`.
- **Dependencies added:** Room 2.8.5, Navigation Compose 2.10.2,
  ExifInterface 1.4.2, lifecycle-viewmodel-compose 2.11.1, KSP 2.3.15, JUnit
  4.13.2 (test only). Full audit: `docs/DEPENDENCIES.md`.
- **Workflows:** `build.yml` runs `testDebugUnitTest lintDebug assembleDebug`
  with `-PappVersionName="0.2.0-dev.${GITHUB_RUN_NUMBER}"`; `release.yml` runs
  `testDebugUnitTest assembleRelease`.

## Pending work — on the Galaxy S25 Ultra

Follow [`docs/PHASE-1-TESTING.md`](PHASE-1-TESTING.md) (16 steps) with the
signed `v0.2.0` Release APK and Airplane mode on. Evidence needed:

1. Import a real Z50 II JPEG, and a portrait-orientation JPEG (upright check).
2. All 11 sliders respond in preview; compare toggle/hold works.
3. Undo/redo/reset works; history survives leaving the editor and
   force-closing the app.
4. Export JPEG 95 succeeds, success dialog shows **export time ≤ 15.0 s** for
   the 20.9 MP file, original verified unchanged, exported file appears in
   `Pictures/NikonAIStudio` with metadata.
5. Diagnostics encoder check (quality 90/95/100 with sampling), shared
   `studio.log`, phone model + Android build.
6. Still pending from Phase 0: install/launch/dark-UI/airplane-mode proof for
   the app and confirmation that `release.keystore` + `signing-secrets.txt` are
   backed up offline in two private locations.

## Known issues / notes

- **AGSL preview shader has not been compile-tested on a real device.** On
  Android 14–16 the shader's working colour space is the window destination
  space; `window.colorMode = COLOR_MODE_DEFAULT` (sRGB) is set in
  `MainActivity`. If anything still fails, the preview falls back to the plain
  proxy bitmap with a visible note and a `SHADER` log entry; export still runs
  the CPU pipeline.
- **11 sliders, not 10:** the master prompt Phase 1 DoD says "10 sliders" but
  its parameter list names 11; all 11 are implemented.
- **Export cap is 24 MP** (`ColorPipeline.EXPORT_MAX_PIXELS = 24_000_000`):
  a 20.9 MP Z50 II JPEG exports at full resolution; larger files are scaled
  down and the dialog says so. The 50 MP hard cap is deferred (Phase 4
  advanced export controls).
- **No foreground service yet:** keep the app open while exporting; cancelled
  or failed exports delete the pending MediaStore row. Cancellable foreground
  work is planned with Phase 2 long-running AI jobs.
- **JPEG-only import:** HEIC, RAW/NEF, and PNG are rejected with a clear
  message.
- **Deprecated `Slider(value = …)` overload** retained with
  `@Suppress("DEPRECATION")` so undo/redo/reset update sliders automatically.
- Local unsigned release build is expected when the four signing env vars are
  absent; CI release signing is verified in `release.yml`.

## Phase 2 gate (not started)

Next phase is **Phase 2 — AI engine**: ONNX Runtime Mobile with XNNPACK,
one denoise model with a model card and verified license, 512 px tiles with
32 px overlap and feathered blending, measured quality delta, 12 MP ≤ 30 s, no
OOM, cancellable. Before implementation:

- Staging candidates are still **not approved**: SCUNet license is ambiguous;
  smol NAFNet weights are missing `model.onnx_data` (371.93 MB) and are not
  mobile-viable.
- **Staged for evaluation 2026-12-17 (staging only — nothing in `app/`):**
  NAFNet-SIDD-width32 ONNX from `tomfl/obscura-models` (MIT, upstream
  `megvii-research/NAFNet` © 2022 megvii-model; upstream LICENSE also carries
  the Apache-2.0 BasicSR notice). FP32 117,085,438 B
  (`092dc378…74647a`) and FP16 58,957,563 B (`74bb136d…271f581`) downloaded to
  `NikonAIStudio-staging\models\candidates\nafnet-sidd-w32\`; both SHA-256
  match the host card. Graph: opset 17, self-contained (no external data),
  input `input` → output `output`, float32 NCHW RGB 0–1, H/W multiples of 16,
  output must be clipped to [0, 1]. Model card:
  `MODEL-CARD.md` in that folder; PC eval data:
  `NikonAIStudio-staging\logs\nafnet-w32-pc-eval.json`.
- **Speed risk (PC CPU EP, 4 threads, not an S25 Ultra measurement):** a 512²
  tile takes ~2.63 s (FP32) / ~2.95 s (FP16); 12 MP with 512 px tiles and
  32 px overlap needs ~63 tiles → ~166–186 s estimated on this PC, far above
  the 12 MP ≤ 30 s Phase 2 budget. FP16 is not faster on CPU EP (only halves
  asset size). Must be measured on the S25 Ultra before approval; if it misses
  30 s, evaluate lighter models or a documented alternative.
- **PC synthetic sanity check (staging only — NOT a real-photo quality claim):**
  on a procedural 512×512 image + Gaussian noise σ=25/255, PSNR vs clean rose
  20.36 → 26.88 dB (FP32) / 26.88 dB (FP16); FP16 vs FP32 = 88.5 dB PSNR, max
  abs diff 0.00048 (numerically equivalent). Output was finite everywhere;
  edges/stripes preserved. The synthetic high-frequency texture patch was
  visibly smoothed, so Phase 2 needs real-Nikon-JPEG quality measurement and
  likely a strength/blend control. Data:
  `NikonAIStudio-staging\logs\nafnet-w32-pc-sanity.json`.
- **PC tiling prototype (staging only):** the planned Phase 2 algorithm
  (512 px tiles, 32 px overlap / 480 px stride, cosine feather weights,
  normalize by weight sum, last tile clamped) was prototyped in Python:
  4000×3000 → 63 tiles; weights normalize exactly to 1.0; on a 1024×768
  synthetic noisy scene tiled (6 tiles) vs single full-image run = 40.65 dB
  PSNR, no visible seams, boundary gradient matches full run, tiled PSNR vs
  clean 25.88 dB vs full 26.26 dB (noisy 20.41 dB). PC only; real-photo and
  on-device seam tests still pending. Data:
  `NikonAIStudio-staging\logs\nafnet-w32-pc-tiling.json`.
- **ONNX Runtime dependency (audited in staging — NOT added to `app/`):**
  `com.microsoft.onnxruntime:onnxruntime-android:1.32.0` — MIT (+ Apache-2.0
  notice for the bundled 1DS telemetry client), AAR 59,335,382 B, SHA-256
  `8e8dbb41…bfad628`, published 2026-11-13, minSdk 24, no transitive deps;
  `onnxruntime-mobile` is discontinued at 1.18.0. With the app's
  `arm64-v8a` filter only the arm64 native libs are packaged
  (36,429,976 B, stored uncompressed); XNNPACK EP is present. Estimated
  release APK with FP16 model ≈ 93 MB (under 150 MB cap); FP32 would be
  ≈ 148–156 MB (borderline/over). Audit:
  `NikonAIStudio-staging\models\candidates\ort-audit\ORT-ANDROID-1.32.0-AUDIT.md`.
- **Blocking ORT finding for Phase 2:** the AAR manifest declares `INTERNET`
  + `ACCESS_NETWORK_STATE` and a startup provider `TelemetryInitializer`
  (Microsoft 1DS telemetry, on by default; same in 1.29.0–1.32.0). Adding ORT
  naively would break the offline-only guarantee. Required mitigations when
  ORT is added: remove both permissions and the provider via
  `tools:node="remove"`, call `Os.setenv("ORT_DISABLE_TELEMETRY", "1", false)`
  before ORT loads, call `OrtEnvironment.setTelemetry(false)`, and extend the
  CI offline check to fail on `INTERNET` or the telemetry provider.
- **Staging benchmark harness ready (not part of the app):**
  `NikonAIStudio-staging\bench-harness\` — separate Java Android project
  bundling ORT 1.32.0 + `nafnet-sidd-w32-fp16.onnx` to measure per-tile
  latency (128/256/512, 4/8 threads, default EP vs XNNPACK), a 63-tile 12 MP
  estimate, peak memory, cancel latency, and battery/thermal on the S25 Ultra.
  Debug APK: 93,052,229 B (88.74 MiB), SHA-256 `b35fe558…85ac42`,
  `arm64-v8a` only, **zero permissions** — validates the offline recipe
  (ORT's `INTERNET` / `ACCESS_NETWORK_STATE` and telemetry provider stripped
  via `tools:node="remove"`; `ORT_DISABLE_TELEMETRY=1` + `setTelemetry(false)`
  in code). Run with `NikonAIStudio-staging\tools\run_bench_harness.ps1`
  once the phone is connected. Pending device.
- **Staging R8 release check (harness, mirrors app):** `isMinifyEnabled = true`
  + no project keep rules → BUILD SUCCESSFUL in 19s; release APK 90,256,098 B
  (86.07 MiB), SHA-256 `93a7f658…d0b752`, zero permissions, no telemetry
  provider in manifest, v2-signed (debug key, staging only). ORT JNI classes
  survive R8 without keep rules. Residual: ORT's consumer `proguard.txt`
  force-keeps `TelemetryInitializer` / `HttpClient*` / `HttpClientRequest*`
  (inert classes remain in the 53 KB DEX; provider removed so nothing
  instantiates them, env latch stays the native control).
- **Staging benchmark harness v0.2.0 extended for MI-GAN + 2x (2026-12-20,
  staging only — nothing in `app/`):** one device session now collects all
  three candidates. Sections are isolated in try/catch and
  `bench-results.json` is rewritten after each section (NAFNet keys stay at
  root; new `migan` and `upscale2x` objects; logcat tag `NAFBench` unchanged;
  runner timeout 25 min).
  - **MI-GAN "Small Object Cleanup" ROI mode** (`migan-pipeline-v2.onnx`
    28,079,181 B, MIT): pure-Java `PlannerCore` port of the PC `plan_roi()`
    guardrails (draft limits: area ≤8% of 512² ROI, bbox side ≤224 px, empty
    mask rejected) with 6 self-tests + the 10 PC fixed guardrail cases
    (mask geometry only, plan-only) + 12 MP plan timing; 512×512 inference
    timings (uint8 image + mask, 1 warm-up + 5 runs) for default EP 4/8
    threads and XNNPACK 4 threads; cancel via `RunOptions.setTerminate`;
    synthetic 12 MP and 48 MP ARGB-bitmap end-to-end ROI run (crop → pad →
    infer → 3×3 Gaussian feather composite → paste back valid ROI only;
    outside-ROI checksum check, outside-mask changed px/max diff, `VmHWM`).
    PC JVM check of the same `PlannerCore`: **6/6 self-tests PASS, 10/10
    verdicts match** the PC eval (rect area/bbox exact; ellipse/polygon
    rasterisation within 1 px of PIL, far from thresholds).
  - **Real-ESRGAN 2x screen** (`realesr-general-x4v3.onnx`, 2,452,487 B):
    per-shape aligned-edge tile timings on the 8 exact 12 MP shapes for tile
    256 and 512 (default EP 4/8 threads, XNNPACK 4 threads; 1 warm-up +
    3 runs; output shape `[1,3,4H,4W]` float32 checked), a 12 MP
    inference-only projection (recomputed grid counts × per-shape medians ×
    1.04/1.05 overhead factor, compared with the 60,000 ms budget), and a
    cancel test on a 256² tile. This is a **screen, not a measured full
    streaming 12 MP run**.
  - **Build/APK evidence:** debug APK 120,119,888 B, SHA-256
    `2aa9e3ce…1ad4d4c0`; R8 release APK 117,113,723 B (111.69 MiB), SHA-256
    `f4275616…c6769c32`, `arm64-v8a` only, v2-signed with the debug key
    (staging only). `aapt2 dump permissions` → **zero permissions** on both;
    manifest xmltree has no `onnxruntime` / `INTERNET` / `NETWORK_STATE`
    entries; bundled asset hashes match staged files. Size math: release
    harness (ORT 1.32.0 + NAFNet + MI-GAN + Real-ESRGAN) = 117.1 MB, ~32.9 MB
    left under the 150 MB cap for app code/UI (currently v0.2.0 = 2.54 MB
    total). Caveat: still **not run on a phone**; all runtime timings,
    XNNPACK, 48 MP E2E memory and cancel latencies remain unmeasured.
    Docs: `NikonAIStudio-staging\bench-harness\README.md`,
    `logs\planner-jvm-check.log`, `logs\bench-harness-build-3.log`,
    `logs\bench-harness-verify-2.log`.
- **Staging benchmark harness v0.3.0 adds classical parity + ART timing
  (built 2026-12-20, recorded 2026-12-21, staging only — nothing in `app/`):**
  section 8 `classical` runs after `upscale2x` (own try/catch, partial
  `bench-results.json` write after `upscale2x` too; harness `0.3.0-bench`,
  versionCode 3; runner timeout 25 min unchanged). Pure CPU, no ORT/model.
  - **Code/asset:** `ClassicalCore.java` is the golden-verified staging
    reference (identical lines, only the package line added);
    `ClassicalBench.java` adds 3 sub-blocks: (1) **golden parity on ART** —
    parses bundled `classical-golden-v1.txt` (1,808,428 B, SHA-256
    `0aeb538b…3ea7e13`) and runs all 14 cases (2 deblock, 6 sharpen, 3 skin
    incl. expected masks, vignette, contrast, grain with injected noise
    plane), tolerances 0.02 u8 geometric / 0.01 u8 lens, 0 mask mismatches
    required (PC JVM expectation 14/14, max ~0.0001 u8); (2) **8 self-tests**
    (same as JVM check, incl. clamp5 ≤0.02 u8 vs naive ≥1 u8);
    (3) **ART timing sanity** — single-threaded 1280×960 (1.2288 MP, 8 ops,
    2 warm-up + 3 runs median) and 1600×1200 (1.920 MP, deblock / sharpen
    clamp5 / skin, 1 warm-up + 2 runs), reporting `msMedian`, `msPerMP` and
    a clearly-labelled **linear** `linear20MPProjectionSec` (not a measured
    20 MP run). Keys under `classical` (`golden`, `selfTests`, `timings`,
    `vm`, `maxHeapMB`).
  - **Build/APK evidence:** debug APK 120,672,434 B (115.08 MiB), SHA-256
    `b5fdecf3…ad7abe10`; R8 release APK **117,629,571 B (112.18 MiB)**,
    SHA-256 `007778d8…84502d57` (+515,848 B over v0.2.0: deflated golden
    499,329 B + DEX 104,596 B vs 85,660 B), v2-signed with the debug key
    (staging only), `arm64-v8a` only. `aapt2 dump permissions` → **zero
    permissions** on both; manifest forbidden hits = 0; all 4 bundled assets
    (NAFNet, MI-GAN, Real-ESRGAN, golden) match staged SHA-256; R8 DEX keeps
    `classical-golden-v1.txt` / `CLASSICAL-GOLDEN` / self-test strings. Size
    math: **32,370,429 B (~30.87 MiB)** left under the 150 MB cap.
  - **Desktop shim pre-check (2026-12-21):** exact harness `ClassicalCore` +
    `ClassicalBench` compiled unchanged against tiny stubs
    (`tools\classical_bench_shim\`) on JVM 17 with the real 1.8 MB asset →
    `golden` **14/14** (max diff 0.000124 u8, 0 mask mismatches,
    `parseRunMs=322`), `selfTests` **8/8** (clamp5 0.0000 vs naive 41.122 u8),
    no error keys; shim timings (PC only, 1280×960 ms/MP): deblock 22.0,
    sharpen a40/a80 clamp5 301.0/301.3, naive 210.2, skin 88.9, vignette
    129.9, grain 7.3, contrast 136.5 (scaling 1600×1200: deblock 20.9,
    sharpen a80 clamp5 305.0, skin 92.9). Proves parser/glue/self-tests only;
    ART/R8 runtime still unmeasured. Evidence: `logs\classical-bench-shim.json`
    (+ `.log`, `-console.log`), `tools\classical_bench_shim\README.md`.
  - Caveat: **not run on a phone**; ART golden/self-test results and timings
    are unmeasured. Build log `logs\bench-harness-build-4.log`, verify
    `logs\bench-harness-verify-3.log`; docs
    `NikonAIStudio-staging\bench-harness\README.md`.
- **Deterministic grain RNG + skin-masked grain reference (2026-12-21, staging
  only — nothing in `app/`; now bundled in bench-harness v0.4.0, not yet on a
  phone):** closes the "grain RNG/seeding policy" reference item.
  - **Policy:** counter-based SplitMix64 hash of `(x, y, seed)` + four
    XOR-domain uniform streams + 4-uniform CLT (no state, no
    `Math.log/sin/cos`; exact across JVM/ART floats). Default seed
    `SEED_V1 = 0x4E494B4F4E5F4752` ("NIKON_GR"); per-image seed optional but
    preview/export must share it. Noise depends only on global pixel
    coordinates → `filmGrainTiled` (tile 1/7/16/37/64/4096 and 256 at timing
    size) is **bit-identical** to full-plane application; 20 MP export can
    stream tiles without an 80 MB noise plane.
  - **Skin guardrail:** grain delta × `(1 - skinMask)`; mask=1 leaves every
    pixel exactly unchanged; mask=0/null is bit-identical to the frozen
    `ClassicalCore.filmGrain`. Noise distribution (256×256): mean 0.0032, std
    1.0006, min −3.223, max 3.158, bounded ±√12, excess kurtosis −0.2954,
    lag-1 correlation −0.0021/−0.0011.
  - **Files/evidence:** `tools\classical_check\ClassicalGrain.java`,
    `GrainCheck.java`, `tools\make_grain_golden.py`, golden
    `logs\classical-grain-golden-v1.txt` (121,284 B, SHA-256
    `7ffb60a570ba196ac4ba20ae76d349a4bdd5305674a45bac3ca0e4410822f7b4`),
    `logs\classical-grain-check.json` + `.log` + `-console.log`,
    `logs\classical-grain-golden-meta.json`. **Golden 4/4 PASS** (max noise
    diff 0.00000006, max grain diff 0.000053 u8, 0 over tolerance; 2 noise
    planes incl. seed high-bit case + 2 grain cases masked/unmasked), **10/10
    self-tests PASS** (determinism, seed change, tiling bit-exact, σ=0
    identity, mask=1 zero grain, mask=0 == ClassicalCore, linear attenuation,
    distribution, skin/non-skin/feather regions 0/192 vs 216/216 and 552/552,
    uniform range/mean).
  - **PC JVM timing sanity only** (1280×960 synthetic, single-thread, 2 warm-up
    + 3 runs median — NOT Android/ART, NOT a 20 MP run): noise plane
    8.62 ms (7.01 ms/MP; plane 4.69 MiB), apply with pre-generated plane
    17.84 ms (14.52 ms/MP), tiled 256 on-the-fly 26.85 ms (21.85 ms/MP,
    linear 20 MP projection 0.44 s), tiled+skin mask 25.12 ms (20.45 ms/MP,
    0.41 s).
  - **Still open (as of 2026-12-21):** Kotlin/Android port, ART parity on
    phone (bundled in harness v0.4.0 since 2026-12-21), real Nikon photos;
    the downscaled-preview display policy reference was added 2026-12-22
    (later preview-grain bullets below). Staging docs:
    `docs\DETAIL-FINISHING-PROTOTYPE.md` §8b,
    `docs\SCOPE-ADDITIONS-RESEARCH.md` §3b, `models\README.md`.
- **Staging benchmark harness v0.4.0 adds deterministic grain parity + ART
  timing (built 2026-12-21, staging only — nothing in `app/`):** extends
  section 8 `classical` after `timings` with three isolated sub-blocks (each
  own try/catch, `CLASSICAL-ERROR grain...` log line, error key
  `grainGoldenError` / `grainSelfTestsError` / `grainTimingsError` if failed;
  earlier results never erased). Harness `0.4.0-bench`, versionCode 4; runner
  timeout 25 min unchanged; pure CPU, no ORT/model.
  - **Code/asset:** new `ClassicalGrain.java` (identical lines to the staging
    reference + package line: 149 vs 147) and asset
    `classical-grain-golden-v1.txt` (121,284 B, SHA-256
    `7ffb60a5…0822f7b4`, matches `logs\`). No change to `ClassicalCore.java`.
  - **Sub-blocks:** (4) `grainGolden` — parses the 4-case grain golden and runs
    `gaussianPlane` / `filmGrainMasked` on ART (tolerances 0.0001 noise /
    0.01 u8 grain; `filmGrainTiled(tile=7)` must be bit-identical to full-plane
    for both grain cases); (5) `grainSelfTests` — 10 checks ported from
    `GrainCheck.java` (determinism, seed change, tiling 1/7/16/37/64/4096
    with/without mask, σ=0, mask=1 zero grain, mask=0/null ==
    `ClassicalCore.filmGrain`, linear mask attenuation, distribution on 256×256,
    skin/non-skin/feather region behaviour, uniform range/mean); (6)
    `grainTimings` — 320×240 masked `tiled256EqualsPlaneMasked` equivalence
    check, then 1280×960 single-thread 2 warm-up + 3 runs median for
    `noisePlaneGen`, `grainApplyPlaneNoMask`, `grainTiledNoMask_tile256`,
    `grainTiledMasked_tile256` with `msMedian`/`msPerMP`/`runsMs` and a
    clearly-labelled **linear** `linear20MPProjectionSec`. Keys under
    `classical.grainGolden` / `grainSelfTests` / `grainTimings`.
  - **Desktop shim pre-check of the v0.4.0 glue (2026-12-21, JVM 17):** exact
    harness `ClassicalCore` + `ClassicalGrain` + `ClassicalBench` compiled
    unchanged against tiny stubs with real assets
    (`logs\classical-bench-shim-v040.json`, `.log`, `-console.log`) → old
    `golden` **14/14** (max 0.000124 u8, `parseRunMs=165`), old `selfTests`
    **8/8**; `grainGolden` **4/4** (`parseRunMs=24`, max noise diff 0.00000006,
    max grain diff 0.000053 u8, both `tiledEqualsFull=true`);
    `grainSelfTests` **10/10**; no error keys;
    `tiled256EqualsPlaneMasked=true`. Shim grain timing sanity (PC only,
    1280×960 single-thread): noise plane 10.06 ms (8.19 ms/MP), plane apply
    no-mask 10.61 ms (8.63 ms/MP), tiled 256 no-mask 19.65 ms (15.99 ms/MP,
    linear 20 MP 0.32 s), tiled 256 masked 21.59 ms (17.57 ms/MP, 0.35 s).
    Proves parser/glue/self-tests only; ART/R8 runtime still unmeasured.
  - **Build/APK evidence:** `logs\bench-harness-build-5.log` → BUILD
    SUCCESSFUL in 1m 10s (80 tasks). Debug APK 120,738,816 B (115.15 MiB),
    SHA-256 `a1d8f57a…feb2612`; R8 release APK **117,691,097 B (112.24 MiB)**,
    SHA-256 `6e7a8f14…7898dffa` (+61,526 B vs v0.3.0), v2-signed with the
    staging debug key, `arm64-v8a` only, both verify
    (`logs\bench-harness-verify-4.log`). `aapt2 dump permissions` → **zero
    permissions**; manifest `INTERNET` / `NETWORK_STATE` / `onnxruntime` hits
    = 0; badging versionCode 4 / `0.4.0-bench`, minSdk 34, targetSdk 37. All 5
    assets (NAFNet 53,721,979 deflated / 58,957,563 stored; MI-GAN 24,543,306 /
    28,079,181; Real-ESRGAN 2,281,282 / 2,452,487; classical golden 499,329 /
    1,808,428; grain golden 44,993 / 121,284) match staged files; native libs
    stored uncompressed (36,307,784 + 122,192 B); release DEX 115,764 B
    (v0.3.0 104,596 B) contains grain asset/string keys. Size math:
    **32,308,903 B (~30.81 MiB)** left under the 150 MB cap.
  - Caveat: **not run on a phone** (no ADB). Docs:
    `NikonAIStudio-staging\bench-harness\README.md` (v0.4.0 section),
    `tools\classical_bench_shim\README.md`.
- **Classical 20.7 MP strip-streaming + parallel export prototype (2026-12-21,
  staging only — nothing in `app/`, no model):** pure-Java
  `tools\classical_check\ClassicalStream.java` + `StreamCheck.java` process
  the detail/finishing chain in horizontal strips (default 16 rows) with
  per-stage halos on a fixed thread pool, ping-ponging two 8-bit ARGB buffers
  (`detail` = deblock + sharpen80 clamp5 + skin 0.35; `finishing` = vignette
  0.15 + masked grain 1.2 + contrast 0.5; `all` = six ops).
  - **Parity:** 10 op/chain sets × strip rows {1, 7, 16, 32, 64, 4096} ×
    threads {1, 4} on a synthetic 256×176 image = **120/120 PASS, all 120
    bit-exact** vs the full-frame reference chain (strict sets bit-exact;
    skin/masked-grain tolerance ≤1 u8 on ≤n/1000 px never used; reference
    deterministic).
  - **20.67 MP benchmark** (synthetic 5568×3712, PC JVM 17 only,
    i5-10300H-class 4-core/8-thread laptop, stripRows 16, 1 warm-up + 2 runs
    median, run completed under `-Xmx384m`; 159 MB live heap after GC; two ARGB
    buffers 78.8 MB each): detail 1t 15,448.6 ms / 2t 9,778.3 / 4t 6,623.0 /
    8t 5,423.5; finishing 12,100.6 / 6,195.2 / 3,598.8 / 2,415.1; all 27,295.9
    / 15,245.7 / 9,791.3 / 7,783.5. Strip sensitivity (all, 4t) 8/16/32/64
    rows = 11,295.2 / 9,668.2 / 9,352.9 / 8,523.6 ms. Per-op 1t→4t: deblock
    2,396.6→1,412.4 ms, sharpen 8,844.7→2,581.0, skin 4,687.0→2,066.4,
    vignette 4,981.0→1,289.1, masked grain 1,824.2→584.6, unmasked grain
    756.2→202.7, contrast 5,120.2→1,756.4.
  - **Reading:** single-thread 20.7 MP misses the ≤15 s export budget on this
    PC (detail 15.4 s, all 27.3 s); strip-streaming + 4 threads fits on PC
    (6.6 s detail / 9.8 s all) within a 384 MB JVM heap. This excludes JPEG
    encode, Bitmap decode/I/O, UI, realistic photo content, process RSS and
    ART/phone timing, so the phone export budget stays unproven; a leaner/fused
    Kotlin port and S25 Ultra measurement remain required.
  - Evidence: `logs\classical-stream-check.json` (+ `.log`, `-console.log`);
    run commands `tools\classical_check\README.md`; staging docs
    `docs\DETAIL-FINISHING-PROTOTYPE.md` §8c/§9,
    `docs\SCOPE-ADDITIONS-RESEARCH.md` §3b, `models\README.md`.
- **Bench-harness v0.5.0 bundles the 20.7 MP strip-streaming chain (2026-12-21,
  staging only — nothing in `app/`):** `bench-harness 0.5.0-bench`
  (versionCode 5) adds `ClassicalStream.java` (copied from
  `tools\classical_check`, package line only, 284 vs 282 lines) and two
  isolated sub-blocks to section 8 `classical` (own try/catch; failures add
  `streamParityError` / `streamTimingsError`):
  - `streamParity`: 10 op/chain sets × strip rows {1, 7, 16, 32, 64, 4096} ×
    threads {1, 4} on a synthetic 256×176 image = **120/120 PASS, all 120
    bit-exact** vs the full-frame reference chain (strict sets bit-exact;
    skin/masked-grain tolerance ≤1 u8 on ≤max(2, n/1000) px never used;
    reference deterministic).
  - `streamTimings`: measured single run per thread count ({1, 4, 8} on an
    8-core device) of chain `all` on synthetic 5568×3712 (20.668 MP),
    stripRows 16, after a 512×512 JIT warm-up; two caller-provided ARGB
    buffers (78.84 MiB each); records `ms`, `msPerMP`, `within15sBudget`,
    `ratioTo15sBudget`, `maxHeapMB`, `vmRssKB`.
  - **Desktop shim pre-check of the exact v0.5.0 glue (JVM 17, `-Xmx512m`,
    staging only):** golden **14/14** (max 0.000124 u8), selfTests **8/8**,
    grainGolden **4/4**, grainSelfTests **10/10**, streamParity **120/120
    bit-exact** (1,715.9 ms), no `*Error` keys; 20.67 MP `all` chain 1 thread
    **17,828.2 ms** (1.19× budget, miss), 4 threads **7,018.9 ms** (0.47×,
    fit), 8 threads **7,828.9 ms** (0.52×, fit), maxHeapMB 512. PC JVM,
    synthetic, no ART/JPEG encode/Bitmap I/O/UI — **not** proof of a ≤15 s
    phone export. Evidence `logs\classical-bench-shim-v050.json` (+ `.log`).
  - **Build/APK evidence:** `logs\bench-harness-build-6.log` → BUILD
    SUCCESSFUL in 51s (80 tasks). Debug APK 120,771,584 B (115.18 MiB),
    SHA-256 `73b0817…0cf5c13d`; R8 release APK **117,691,097 B (112.24 MiB)**,
    SHA-256 `58024be…25951f64`, v2-signed with the staging debug key,
    `arm64-v8a` only, both verify (`logs\bench-harness-verify-5.log`).
    `aapt2 dump permissions` → **zero permissions**; manifest `INTERNET` /
    `NETWORK_STATE` / `onnxruntime` / `TelemetryInitializer` hits = 0;
    badging versionCode 5 / `0.5.0-bench`, minSdk 34, targetSdk 37; all 5
    assets match staged files; release DEX 127,344 B contains `streamParity`,
    `streamTimings`, `stripRows`, `bitExactCount`, `0.5.0`. Size math:
    **39,595,303 B (~37.76 MiB)** left under the 150 MB cap.
  - Caveat: **not run on a phone** (no ADB 2026-12-21 / 2026-12-22); ART/R8
    runtime, `VmHWM`, the 20.67 MP device timing and the real ≤15 s export
    budget remain unmeasured. Docs: `NikonAIStudio-staging\bench-harness\README.md`
    (v0.5.0 section), `tools\classical_bench_shim\README.md`,
    `docs\DETAIL-FINISHING-PROTOTYPE.md` §8c/§9.
- **Downscaled-preview grain display policy reference (2026-12-22, staging
  only — nothing in `app/`):** reference-level sigma proxy for the interactive
  preview (≤2048 px long edge). Files: `tools\eval_grain_preview.py` (48-case
  grid study at σ=1.2), `tools\eval_grain_preview_policy.py` (fixed-exponent
  comparison at σ=1.2), `tools\eval_grain_preview_sigma_sweep.py` (224-case
  BOX+LANCZOS export-σ sweep), `tools\eval_grain_preview_resampler_sweep.py`
  (224-case BILINEAR+BICUBIC follow-up), `tools\classical_check\ClassicalGrain.java`
  (`previewExponent`, `previewSigma`) and `GrainCheck.java` (updated
  `preview_sigma_policy` self-test). The earlier fixed p=0.55 law is superseded
  for general export σ by the adaptive law below; at default σ=1.2 it is
  effectively unchanged.
  - **Study A — 48 cases at export σ=1.2** (5 public non-Nikon stills × preview
    long edges 180–2048 px × BOX/BILINEAR/LANCZOS; target = downscaled full-res
    export grain delta; candidate = grain at preview resolution with
    preview-resolution YCbCr skin mask + `boxMean r=2` feather, same seed,
    non-skin pixels only). Exact RNG mirror check: 37×29 and 64×48 planes
    array-equal (max diff 0) to the scalar helper. Naive σ gives mean ratio
    1.539 (10/48 within ±20%, up to 2.45×); continuous σ/s collapses to 0.12×
    at 480×600 (mean 0.870, 34/48 within ±20%); fixed p=0.55 on BOX/LANCZOS
    (32 cases) is within ±25% for 32/32 (29/32 within ±20%, range 0.849–1.239,
    mean 1.05, abs log 0.067); BILINEAR target cases average 1.258× and are not
    the calibration baseline.
  - **Study B — 224 cases across export σ=0.2/0.4/0.6/0.8/1.0/1.2/1.5**
    (same 5 stills × 16 previews 180–2048 × BOX+LANCZOS; bilinear excluded).
    Fixed p=0.55 fails at low σ: at σ=0.2, 20/32 candidates change zero preview
    pixels while target RMS is 0.031–0.074 (ratio 0.0); at σ=0.4 two still zero
    (Obama 480×600); overall mean 0.802, 22 zero-ratio cases, 139/224 within
    ±20%. Fixed p=0.60 similar (22 zeros, 136/224). Reason: the integer preview
    grid only changes when |grain delta| ≥ 0.5, while the downscaled export
    can flip rounded values from sub-0.5 averaged deltas; extra downscale
    collapses low-σ preview grain to zero, so the best preview σ is identity
    for σ≤0.30.
  - **Chosen adaptive law:** `p(σ) = clamp(0.60 * (σ − 0.30), 0, 0.75)`,
    `sigma_preview = σ / s^p(σ)` for `s = sourceLongEdge / previewLongEdge > 1`,
    identity at `s ≤ 1` or `σ = 0`; `p=0` for `σ ≤ 0.30` (preview σ equals
    export σ even when downscaled). `p(1.2)=0.54`, `p(1.5)=0.72`, cap 0.75
    reached at σ=1.55.
  - **Study B results (non-skin RMS ratio candidate/target):** overall mean
    **1.023**, median 1.015, mean abs log **0.076**, 200/224 (89.3%) within
    ±20%, 223/224 (99.6%) within ±30%, range 0.716–1.352, **zero-ratio 0/224**.
    Per-σ means (σ 0.2→1.5): 0.976, 0.981, 1.016, 1.048, 1.062, 1.056, 1.020.
    Cases outside ±25% (5/224): Obama 480×600 σ=1.5 (box 0.716 / Lanczos
    0.727) and Flowers 200×150 box at σ=0.8/0.4/0.2 (1.257 / 1.273 / 1.352,
    target RMS only 0.038 at σ=0.2); only the last is outside ±30%.
    Alternative adaptive variants (slope 0.55/σ0 0.30/cap 0.80 and slope
    0.60/σ0 0.25/cap 0.80) gave mean 1.039 / 1.005, abs log 0.082 / 0.076,
    201 / 205 within ±20%; 0.60/0.30/0.75 chosen for flattest per-σ means and
    best high-σ tail. At default σ=1.2 adaptive BOX/LANCZOS 32 cases: mean
    1.056, 29/32 within ±20%, 32/32 within ±30%, range 0.870–1.242 (fixed
    p=0.55: mean 1.050, 29/32, range 0.849–1.239).
  - **Reference check:** `javac -Xlint:all` clean; `GrainCheck` → golden **4/4**,
    self-tests **11/11**, `overallPass=true` (`logs\classical-grain-check.json`
    4,246 B, SHA-256
    `b43c0204432c548440bc2bad36180830e4acf16cee7ff4218b53c5bd0854ee8b`;
    `.log` 2,397 B, SHA-256
    `8a693bd9bc3b02021a338e91c20249bfbc027ec67b4f0231cac65962b7713e8b`).
    `previewExponent` = 0/0/0.06/0.54/0.72/0.75 at σ=0.2/0.3/0.4/1.2/1.5/2.0;
    `previewSigma` at σ=1.2: 3356→2048 = 0.9190848, 3356→600 = 0.4736299,
    1000→500 = 0.8253251; σ=0.2 identity = 0.2; σ=0.4 1000→500 = 0.3837056;
    identity/upscale = 1.2; zero = 0.0; invalid inputs rejected. Evidence:
    `logs\grain-preview-policy-pc-eval.json` (174,219 B, SHA-256
    `7487c3fec70bbc3e3105f6264a12dc6be2337678bc97d599bfe15bca50cb41b6`),
    `logs\grain-preview-policy-fit.json` (164,363 B, SHA-256
    `efc24937ad0994767454dbc4334fe5bd9a20363cdf29863c7e206ac0adf9d781`),
    `logs\grain-preview-sigma-sweep.json` (389,339 B, SHA-256
    `068b81ae415d0d8ea40d8b7cb7e72ee450e916b5a78c7e833f8d549addc2885e`),
    `logs\grain-preview-sigma-sweep.log` (2,238 B, SHA-256
    `2decc99449ba7f034b2cc91de881b64793ad413a192f3ea3bea4b50c3d5a085b`) + `.log`s.
  - Caveats: PC numpy amplitude statistics only; 5 non-Nikon stills; synthetic
    preview grid; no Kotlin/Android preview pipeline, Bitmap resample/decode/
    display gamma, ART/phone run or real-photo visual verdict. Adaptive
    formula fitted and reported on the same 224-case grid (not independent
    validation); export σ outside 0.2–1.5 unvalidated; BILINEAR off-law
    (mean 1.199; BICUBIC close to law, mean 1.073, see Study C). Harness
    v0.5.0 snapshot was not rebuilt and does not include `previewSigma`
    (its grain self-tests stay 10/10). Docs:
    `docs\DETAIL-FINISHING-PROTOTYPE.md` §8b/§8d/§8e/§8f/§9,
    `docs\SCOPE-ADDITIONS-RESEARCH.md` §1/§3b, `models\README.md`,
    `tools\classical_check\README.md`.
  - **Study C — 224 BILINEAR+BICUBIC cases (resampler follow-up, §8f):**
    `tools\eval_grain_preview_resampler_sweep.py` (76.3 s) runs the two
    remaining PIL filters on the same 5 stills × 16 previews 180–2048 ×
    export σ 0.2–1.5; the channel-wise candidate RMS helper self-checks
    exactly against `q_u8` (diff 0.000e+00). BICUBIC is close to adaptive law
    A: mean 1.073, median 1.067, abs log 0.100, 96/112 within ±20%, 109/112
    within ±30%, range 0.756–1.318, zero-ratio 0/112 (naive mean 1.317 /
    abs log 0.266 / 53/112 ±20%; scaled mean 0.632 / abs log 0.487 /
    51/112 ±20%, 18 zero-ratio). BILINEAR remains off-law: mean 1.199,
    median 1.196, abs log 0.180, 57/112 within ±20%, 85/112 within ±30%,
    range 0.820–1.497, zero-ratio 0/112; per-σ means 1.13/1.12/1.16/1.21/
    1.25/1.27/1.26, worst on Flowers (image mean 1.368, 1.25–1.50). Stronger
    slopes 0.80/0.90/1.00 reduce BILINEAR mean to 1.127/1.099/1.075 and
    ±20% to 74/79/79 of 112, but collapse at Obama 480×600 s=5.59 σ=1.5
    (0.346/0.284/0.260 vs 0.820 for A) and cannot correct Flowers at
    s≈1–1.6; the law is left unchanged. Combined 4-filter (448 cases, shared
    policies): naive mean 1.323, abs log 0.270, 200/448 within ±20%; scaled
    mean 0.632, abs log 0.493, 72 zero-ratio, 195/448 within ±20%; adaptive
    A mean 1.080, median 1.055, abs log 0.108, 353/448 (78.8%) within ±20%,
    417/448 (93.1%) within ±30%, zero-ratio 0/448, range 0.716–1.497.
  - **Resampler sweep evidence:** `logs\grain-preview-resampler-sweep.json`
    (317,745 B, SHA-256
    `6047ad170059c2119f4f5a74feb14ad9eef9aa0884b04851ebb0bfd03af72836`),
    `.log` (2,865 B, SHA-256
    `e9025e1a3b240312fbf4df1827d36590d200662e8f8ac89c8cc4d6ae104c5283`).
    No reference code change (`ClassicalGrain`/`GrainCheck` unchanged: golden
    4/4, self-tests 11/11); harness v0.5.0 snapshot unchanged. Caveat: the
    current Phase 1 app uses platform `ImageDecoder.setTargetSize`, not a PIL
    filter, so the Android preview resampler must be pinned to an
    area/Lanczos-like path and calibrated on the S25 Ultra; PC numpy only.

- Reference-only lead (not downloaded): `litert-community/NAFNet-SIDD-width32-LiteRT`
  (MIT, LiteRT GPU/NPU). It is outside the pinned ONNX Runtime + XNNPACK
  architecture, so using it would need an explicit architecture decision.
- **Scope-additions staging research (2026-12-17, staging only — nothing in
  `app/`):**
  - Real-ESRGAN PC evaluation (`tools/eval_realesrgan.py`,
    `logs/realesrgan-pc-eval.json`; CPU EP 4 threads, synthetic): 2x upscale
    candidate `realesr-general-x4v3.onnx` (2.34 MiB, BSD-3) 128² 245.7 ms /
    256² 1,056.3 ms / 512² 4,528.3 ms → 12 MP 63-tile rough estimate ≈285 s
    (PC; 60 s budget, on-device unproven); 4x output downsampled 2×2 gave
    29.11 dB PSNR vs 27.40 dB bilinear on the 1024×768 synthetic scene.
    `RealESRGAN_x2plus.onnx` (64 MB) 256² 3,505 ms (≈883 s extrapolated),
    27.66 dB → not preferred. Per-tile 512 px input fp32 output = 48 MB (x4v3)
    → downsample to 2x (12 MB) immediately before blending.
  - Real-ESRGAN streaming tile/strip 2x prototype (2026-12-18:
    `tools/eval_upscale_streaming.py`, `logs/upscale-streaming-pc-eval.json`,
    log `logs/upscale-streaming-pc-eval.log`, design
    `docs/REALESRGAN-2X-PIPELINE.md`; staging only, no app change): uniform
    padded grid (tile 256 provisional / 512 alt, 32 px input overlap = 64 px
    output, replicate-padded edge tiles), each tile's 4x output clipped and
    2x2 box-averaged to 2x immediately, column-strip streaming with cosine
    feather blend and fixed carries; every pixel written once. Planner
    self-tests 17/17; fake-model exactness maxdiff 0. On a synthetic
    1024x768→2048x1536 scene (ORT 1.32.0 CPU 4 threads, model load 62.9 ms):
    tile 256 matches the full-image run at 63.305 dB PSNR / SSIM 0.99976
    (mean abs diff 0.027 u8, max 11, no visible seams), tile 512 64.119 dB /
    0.99982. Logical 12 MP input → 48 MP output buffers 256.9 MiB (tile 256,
    output bitmap 183.1 MiB) / 304.6 MiB (tile 512), excluding ORT overhead.
    PC 12 MP extrapolation ~323.6 s (tile 256) / ~343.3 s (tile 512), far
    over the 60 s budget; later measured 12 MP PC runs tile 256 349.0 s /
    629.4 s and tile 512 426.0 s (next bullets). Synthetic PC only - not on-device speed or
    real-photo quality; S25 Ultra benchmark (tile 256/512, default EP vs
    XNNPACK), real Nikon photo seam tests, 48 MP export/opt-in flow and APK
    size check pending. Evaluation-only; no app integration before Phase 3 DoD +
    benchmark.
  - Streaming 2x real-photo seam/consistency test (2026-12-18:
    `tools/eval_upscale_real.py`, `logs/upscale-real-pc-eval.json`,
    `logs/upscale-real-pc-eval.log`, contact sheet
    `logs/upscale-real-contact-sheet.jpg`, per-image detail/hotspot/zoom/diff
    panels; staging only, no app change): 5 non-Nikon stills (Obama face crop
    1024×768, Audrey 700×480, Flowers 500×375, Window 400×400, Lighthouse
    640×427), tile 256 vs full-image inference on the same photo (tile 512
    spot check on the Obama crop only; ORT 1.32.0 CPU EP 4 threads, model
    load 116.3 ms; no high-res ground truth → not a quality-improvement
    claim). PSNR 37.287–63.669 dB, SSIM 0.99403–0.99983, mean abs diff
    0.020–0.574 u8, max 12–181 u8 (Obama 60.242 dB / Audrey 63.669 / Flowers
    37.287 / Window 46.333 / Lighthouse 55.256; tile 512 Obama 61.003 dB /
    0.99976). **Inner (non-seam, non-edge) pixels bit-identical (0 diff) on
    all 5** — streaming/blending bookkeeping does not perturb interior pixels.
    Seam bands (64 output px): mean per-pixel max-channel diff 0.18–1.31 u8
    (portraits 0.18–0.20, Window 0.45, noisy Flowers 1.31 with 6.2% >2 u8 /
    1.64% >10 / 0.60% >25 / 0.13% >50); no visible seam line at 100% in these
    five detail/hotspot/zoom panels. Every max-diff pixel sits in the
    right/bottom 64 px replicate-padded edge band (mean 0.33–5.79 u8; Flowers
    16.4% >10 u8, Window 2.8%, others 0.003–0.24%) — a boundary-condition
    difference vs the zero-padded full-image graph, not seam blending; not
    visibly banded in these stills, but real-Nikon checking remains and a
    clamp-last-tile / aligned partial edge-tile variant is tested next
    (2026-12-18). Texture note (not a
    quality claim): tile-256 Laplacian variance 37.96–549.2 vs bilinear
    6.46–847.25; on noisy Flowers the model smooths grain into soft blobs
    (Laplacian 847.25 → 103.52) — real Nikon foliage/noise review needed.
    Limits: PC 4 threads, 5 small/medium non-Nikon stills, tile 512 on one
    crop only; real Nikon JPEGs, full 12 MP input, S25 Ultra timing and
    48 MP export pending. Design: staging `docs/REALESRGAN-2X-PIPELINE.md`
    §5b.
  - Streaming 2x aligned partial edge-tile variant (2026-12-18:
    `tools/eval_upscale_real_edge.py`, `logs/upscale-edge-pc-eval.json`,
    `logs/upscale-edge-pc-eval.log`, contact sheet
    `logs/upscale-edge-contact-sheet.jpg`, per-image
    `upscale-edge-<name>-{corner,aligned-hotspot,aligned256}.jpg` +
    `-aligned-diff-x16.png`; staging only, no app change): same uniform grid
    and 32 px overlap, but edge tiles run as the valid partial rectangle (no
    replicate padding, dynamic H/W). Planner 17/17; fake-model exactness
    10/10 (incl. 240×100, 100×500, 257×257, 768×1024; maxdiff 0). Same 5
    stills, tile 256 vs full-image ref: PSNR 57.235–67.907 dB, SSIM
    0.99960–0.99990, mean abs diff 0.010–0.086 u8, **max 2–9 u8** (replicate
    was 12–181), interior still bit-identical, seam bands 0.15–0.80 u8
    (Flowers 1.31 → 0.80), edge band 0.005–0.197 u8 with **0 pixels >10 u8
    on all 5** (replicate up to 16.4%). Tile-512 Obama crop: 71.091 dB /
    0.99993 / max 2 / edge 0.006 u8 / 0% >10 (replicate 61.003 dB / max 69 /
    0.51 u8 / 0.06%). Partial edge tiles are smaller → faster on these small
    images (tile 256 4.3–23.6 s vs 5.3–34.8 s; tile 512 19.5 s vs 36.6 s);
    12 MP PC run measured below (349.0 s / 629.4 s); on-device unmeasured.
    Corner/hotspot diff ×16: replicate edge band visibly bright, aligned
    almost black. Limits: PC 4 threads, 5 non-Nikon stills, no ground truth;
    Android ORT dynamic-shape edge tiles, real Nikon JPEGs, S25 Ultra timing
    and 48 MP export pending. Design: staging
    `docs/REALESRGAN-2X-PIPELINE.md` §5c.
  - Streaming 2x measured 12 MP PC run (2026-12-19:
    `tools/eval_upscale_full12.py`, `logs/upscale-full12-pc-eval.json` +
    `-run1.json`, logs `...log`/`-run1.log`, previews
    `logs/upscale-full12-aligned256-{preview,detail}.jpg`; staging only, no
    app change): lighthouse timing input fit to 4000×3000 → 8000×6000×3 u8
    (144,000,000 B, 48 MP), tile-256 aligned edge grid 18×14 = 252 tiles
    (221 full 256×256 + 13 192×256 + 17 256×88 + 1 192×88), coverage
    assertion passed (every pixel written once), ORT 1.32.0 CPU EP 4
    threads on shared 4-core i5-10300H laptop (Power saver, other apps
    active). **Run 2: 349.0 s** (5.8 min; inference 335.3 s, overhead 13.7 s,
    mean 1,330.6 ms/tile; peak working set 329.6 MiB, peak pagefile
    670.1 MiB): first ~30 tiles hit background contention (25 tiles >2 s,
    max 7,459.8 ms), blocks 2–6 steady 1,013–1,234 ms/tile (mean 1,125 ms →
    ~5.0 min projected without transient); post-run 256² tile 1,178/1,183 ms.
    By shape (run 2): 256² median 1,193.7 ms, 192×256 mean 847.0, 256×88
    median 317.2, 192×88 241.5 → dynamic partial shapes work on ORT CPU EP
    and cost roughly with area. **Run 1: 629.4 s** (10.5 min; mean
    2,346.9 ms/tile; peak working set 297.8 MiB, pagefile 669.0 MiB) under
    sustained contention. **Tile 512 (same day/input, `--tile 512`;
    `logs/upscale-full12-tile512-pc-eval.json` + `.log`, previews
    `upscale-full12-aligned512-{preview,detail}.jpg`): 426.0 s** (7.1 min;
    inference 404.7 s, overhead 21.2 s, mean 6,423.7 ms/tile; peak working
    set 458.7 MiB, peak pagefile 1,116.7 MiB; grid 9×7 = 63 tiles: 48 full
    512×512 + 8 512×120 + 6 160×512 + 1 160×120; coverage passed; sample
    mean 74.24). First 21-tile block heavily contended (mean 11,001.1 ms,
    max 20,596.5 ms), blocks 2–3 5,043.9 / 3,226.1 ms (last block projects
    ~203 s, so tile 512 may be faster in steady state, but memory >400 MB
    peak on PC); post-run 512² 4,785/4,601 ms. Old 343.3 s tile-512
    extrapolation vs measured +24.1%. Tile 256 stays provisional default.
    Old 323.6 s extrapolation vs measured: run 2 +7.8%, run 1 +94.5%,
    variance up to ~1.8×; all PC results ~5–10× over the 60 s budget.
    Logical 12 MP buffers unchanged 256.9 MiB (tile 256) / 304.6 MiB
    (tile 512). Single constructed timing input, on-device
    timing/memory/thermal/48 MP export pending — evaluation-only. Design:
    `docs/REALESRGAN-2X-PIPELINE.md` §5d.
  - Portrait blur staged + PC smoke test (`tools/stage_scope_models.py`,
    `tools/eval_portrait_models.py`, `logs/portrait-models-pc-smoke.json`):
    MediaPipe selfie segmentation ONNX (Apache-2.0, 0.25–0.46 MB, 3.5–6.4 ms
    PC) and MODNet ONNX (Apache-2.0, 25.9 MB fp32 / 13.0 MB fp16 / 6.6 MB
    quantized, 341.6 / 421.0 / 597.4 ms PC) staged in
    `models/candidates/portrait-blur/`, SHA-256 verified (16 files, 0
    mismatches). On one public-domain portrait (Obama official portrait) all
    models detected the head/torso (bbox ≈ [0.05, 0.02, 0.85, 1.0]); MediaPipe
    square vs MODNet masks IoU 0.984, MediaPipe fp32 = fp16 (1.0), MODNet
    fp32 = fp16 (1.0). Smoke test only — real Nikon portrait edge/hair/glasses
    quality + S25 Ultra timing still pending; not approved for app.
  - Portrait blur multi-portrait test (2026-12-18: `tools/eval_portrait_real.py`,
    `logs/portrait-real-pc-eval.json`, contact sheet
    `logs/portrait-real-contact-sheet.jpg`; local real stills + Obama portrait):
    MediaPipe square fp16 good on 3/5 (≈3–12 ms PC) but returned an **all-zero
    mask** on a face-obscured helmet close-up (would blur the whole photo) and
    missed accessories; MODNet fp16 (~0.4–0.7 s PC) failed one portrait (3.5%
    coverage) and left holes in the singer's dress; MODNet quantized
    inconsistent (movie 19%, singer 75% with holes). Neither is safe without
    guardrails — a future Tier 2 module needs mask sanity checks (empty/
    coverage/bbox/centre → "no subject found"), default OFF, manual toggle +
    strength, visible preview, plus real Nikon portrait tests and S25 Ultra
    timing. No new dependency, no app change.
  - Portrait blur mask-sanity guardrail prototype (2026-12-18:
    `tools/eval_portrait_guardrail.py`, `logs/portrait-guardrail-pc-eval.json`,
    log `logs/portrait-guardrail-pc-eval.log`; reads saved full-res alphas,
    192 px proxy, 4-connected components; staging only, no app change): hard
    rejects for empty mask or coverage <5%, coverage >85%, largest foreground
    component <80%, or bbox fill <35%; soft warnings for enclosed background
    holes >3% of foreground and coverage >70%. 7/7 synthetic self-tests pass.
    On 15 saved masks (5 stills × 3 models): **10 accepted (3 warnings), 5
    rejected**, matching the earlier visual-review classification 15/15:
    blocked the boy_helmet MediaPipe empty mask and the 4 fragmented MODNet
    masks (movie fp16/quantized, boy_helmet fp16/quantized); accepted MediaPipe
    on obama/audrey/movie/singer, MODNet fp16 on obama/audrey/singer (holes
    warning), quantized on obama/audrey (holes warning)/singer (coverage
    warning). Limitations: structural checks cannot catch semantic errors —
    singer/MODNet fp16 passes with a holes warning despite dress holes; singer
    quantized passes with a high-coverage warning despite a poor preview;
    audrey quantized's 5.3% hole warning may be a genuine arm/hair gap.
    Guardrail = safety net, not a quality guarantee; visible preview + manual
    toggle + default OFF still required; thresholds are draft from 5 stills;
    real Nikon portraits (glasses, group, full-body) + S25 Ultra timing still
    pending. Not approved for app.
  - People/Object Remover staged compact candidate: `Carve/LaMa-ONNX` 208 MB
    and `opencv/inpainting_lama` 92.6 MB still do not fit the 150 MB APK cap.
    **MI-GAN 512 pipeline** (`techycoder/migan-inpainting` mirror of
    `andraniksargsyan/migan`; upstream `Picsart-AI-Research/MI-GAN` MIT,
    `LICENSE` = `LICENSE-WEIGHTS` verified 2026-12-17) 28,079,181 B
    (`models/candidates/inpaint-small/migan-pipeline-v2.onnx`, SHA-256
    `6f1f3530…`) runs on ORT 1.32.0 (opset 17, uint8 image + mask → uint8
    result, dynamic H/W, ~1.4 s per 512² on PC). Synthetic 96×96 checker hole
    on two 512² crops: hole PSNR 6.35 → 19.37 dB and 5.83 → 21.40 dB,
    outside-mask diff ≤ 4 u8. Budget on paper: 90,256,098 + 28,079,181 =
    118,335,279 B vs 150 MB cap (~30 MiB left). DeepFill v2 quantized
    (24.59 MB) rejected: ORT cannot load (`ExtractImagePatches`). Still
    evaluation-only: `logs/inpaint-real-*-panel.png` visual checks,
    on-device benchmark, real release-APK size check and Generative Lab
    guardrails remain; deferred to post-Phase 5.
  - MI-GAN real-photo tests (2026-12-18: `tools/eval_inpaint_real.py`,
    `logs/inpaint-real-pc-eval.json`, previews `logs/inpaint-real-*-panel.png`,
    contact sheet `logs/inpaint-real-contact-sheet.jpg`; local real reference
    photos, hand-drawn masks, PC 4 threads, 1.2–1.8 s per crop): small objects
    on simple backgrounds work (statue removed cleanly from beige wall; logo
    text and mic largely removed but smeared/artifacted up close); **large or
    complex objects fail** (lighthouse partial mask mangled; full tower+lamp
    mask left a ghostly translucent tower + glow; walking woman left a
    translucent ghost/legs; 192 px central hole on a mountain smeared a
    rock-like blob). Outside-mask raw diff tiny (mean ≤0.0025 u8) → feasible to
    composite only masked pixels with feather. **Verdict: MI-GAN is not a
    reliable People/Object Remover (only small-object cleanup on simple
    backgrounds).** Scope decided by the user on 2026-12-20: option (a) —
    guardrailed "Small Object Cleanup" tool only (separate post-Phase 5
    Generative Lab; NOT a people remover; no LaMa-class package now). No app
    change.
  - TIER 3 SCOPE DECISION 2026-12-20: MI-GAN scoped strictly as a guardrailed
    "Small Object Cleanup" tool in a separate post-Phase 5 Generative Lab, not
    a People/Object Remover. Staging model card +
    design/benchmark/verification checklist written (staging only, no `app/`):
    `NikonAIStudio-staging\models\candidates\inpaint-small\MODEL-CARD.md` and
    `NikonAIStudio-staging\docs\SMALL-OBJECT-CLEANUP-SPEC.md` (scope,
    mandatory guardrails, ROI/mask rules, processing pipeline, UX flow, export
    metadata, 12-item S25 Ultra benchmark checklist, JVM test plan). Still
    pending: on-device benchmark, release-APK size check, real Nikon validation
    set, explicit implementation authorization after post-Phase 5 gates.
  - MI-GAN full-res ROI + paste-back prototype (2026-12-18:
    `tools/eval_inpaint_roi.py`, `logs/inpaint-roi-pc-eval.json`, panels
    `logs/inpaint-roi-*-panel.png`, contact sheet
    `logs/inpaint-roi-contact-sheet.jpg`; staging only, no app change):
    `plan_roi()` picks a 512×512 ROI centered on the mask bbox, clamped to the
    image; images under 512 on a side are edge-padded; draft guardrails reject
    empty masks, mask area > 8% of the ROI (20,971 px), or bbox max side >
    224 px. Planner self-tests 6/6 pass. Guardrail decisions matched all 10
    earlier visual verdicts: accepted + run `singer_mic`, `shoe_logo`,
    `facade_statue`, `hole_32/64/128` on native images; rejected (not run)
    `lighthouse_partial`, `lighthouse_full`, `blurry_person`, `hole_192`.
    PC CPU 4 threads: 1,419–1,613 ms per run, 1,467–1,653 ms total; outside-ROI
    pixels byte-identical by construction; after paste-back only a 1 px feather
    halo changes (≤449 px, max 2 u8). Visual: facade clean; 32/64 holes
    seamless; 128 hole plausible from normal distance but soft at ROI zoom;
    shoe logo removed with visible soft band at zoom; singer mic still becomes
    a pale smeared blob. Caveat: 10 hand-made masks on a few photos, not a
    validation set; guardrails are size safety only and do not guarantee
    quality. MI-GAN remains a **small-object cleanup** candidate at best, not
    a general People/Object Remover; scope decided 2026-12-20 (guardrailed
    Small Object Cleanup only, option a); on-device benchmark + release-APK
    size check + real validation set still pending.
  - **Classical Tier 1–2 extras PC prototype (2026-12-20, staging only —
    nothing in `app/`, no model):** `tools/eval_classical_finishing.py`
    (numpy + Pillow; 83.1 s; self-tests pass: CIEDE2000 6/6 Sharma pairs,
    YCbCr round trip 1e-5 u8, SSIM identity, guided-filter constant plane
    0.0, sharpen amount 0 identity 2e-6 u8) on 11 non-Nikon stills (400–1024
    px, 2 portraits).
    - **JPEG boundary deblock** (8×8 luma / 16×16 chroma boundaries, 2-pixel
      correction, fires only on moderate steps in locally flat areas,
      strength 0.5, limits 4.0/2.5): q55 4:2:0 mean ΔPSNR **+0.028 dB**
      (median +0.032; 9 gain/1 loss/11; 8×8 blockiness ratio drop mean
      **0.204**); q75 4:2:0 (10 images; `audrey` excluded as
      reference-contaminated — it is itself a q75 4:2:0 JPEG, re-encode PSNR
      67.18 dB) **+0.027 dB** (median +0.017; 8 gain/0 loss; ratio drop
      **0.129**); clean-image change ≤ **0.289 u8** mean. Safe but modest;
      cannot repair heavy 4:2:0 chroma loss (`flowers` q55 PSNR 13.5 dB is a
      stress case).
    - **Halo-controlled luminance-only sharpening** (linear-light luma, 5-tap
      Gaussian σ≈1.0 px, soft threshold 0.6 u8, gain 0.9·amount, **5×5 local
      min/max clamp**, delta added equally to RGB): naive unsharp puts 8.68%
      (amount 40) / 15.04% (amount 80) of pixels >1 u8 outside the original
      5×5 luma range (edge pixels 10.77% / 17.75%; max 110 / 140 u8); the
      clamp gives **0.00% / max 0.0 u8** while retaining **69.3% / 63.7%** of
      naive's added HF energy (HF ratio 1.237 / 1.415 vs naive 1.342 / 1.652);
      skin ΔE00 p95 ≤2.42 (amount 80 naive) / ≤1.97 clamped. Current Phase 1
      `ColorPipeline` is already luma-only but has no explicit clamp.
    - **Gentle skin smoothing** (self-guided filter r=4, ε=(0.04·255)², coarse
      YCbCr mask feathered r=2, luma-only delta; strict guardrail: HF luma
      retention ≥0.80 and every masked skin pixel ΔE00 ≤3.0): **default
      strength 0.35 passes both portraits** — HF retention 0.858 (Obama,
      mask coverage 79.8%) / 0.934 (Audrey, 30.5%), ΔE00 mean 0.237 / 0.194,
      p95 0.734 / 0.683, **max 2.978 / 1.979**, max |ΔC*ab| 0.57 / 0.36,
      non-skin mean change 0.029 / 0.013 u8; strength 0.5 fails strict on
      Obama (max ΔE00 4.41); 0.65/0.8 fail both. **Caveat:** coarse YCbCr
      mask leaks onto warm/red backgrounds (curtains, beige wall) →
      production needs portrait/skin analysis + feature protection; only 2
      portraits tested.
    - **Lens finishing (off by default):** vignette k=0.15 corner code drop
      mean 7.10 (mean abs change 2.77 u8); grain σ=1.5 code mean |ΔY| 0.99
      u8 / p99 3.45 (skin ΔE00 p95 ≤1.01; must be attenuated or off on skin
      — "no artificial skin texture added"); natural contrast k=0.5
      monotonic (min slope 0.8959), mean abs change 1.05 u8, no extra shadow
      clipping. All within the ≤0.1% extra highlight clipping guardrail
      (max −0.0004% / 0.0000%).
    - **JVM reference + golden vectors (2026-12-20, staging only):** pure-Java
      `tools\classical_check\ClassicalCore.java` (no Android/JSON deps) +
      `ClassicalCheck.java` + `tools\make_classical_golden.py` →
      `logs\classical-golden-v1.txt` (1,808,428 B, 14 cases),
      `logs\classical-golden-meta.json`. **14/14 golden cases PASS** (max abs
      diff 0.000124 u8 — golden rounding floor; 0 pixels >0.01 u8; 0 skin-mask
      mismatches on 3 skin cases) and **8/8 Java self-tests PASS** (amount-0
      identity 0.000031 u8; guided-filter constant plane 0.000000; no-skin
      identity 0; deblock smooth gradient 0.000038 / strong edge step 40
      untouched 0.000008; **clamp5 overshoot 0.0000 u8 vs naive 41.1 u8** on
      the same synthetic edge; zero-param identities ≤0.000031; skin mask
      classification). PC JVM timing sanity only (Java 17, single-threaded,
      1280×960 synthetic = 1.229 MP, 2 warm-up + 3 runs median, shared
      laptop): deblock 33.4 ms/MP, sharpen amount 40/80 clamp5 309.8/302.2,
      sharpen 80 naive 208.7, skin 0.35 145.4, vignette 0.15 148.3, grain 1.2
      21.3, natural contrast 0.5 173.8 → **warning:** linear 20 MP scaling is
      seconds per filter on this PC, so the 20 MP ≤15 s export budget will
      need parallel/fused passes or GPU/AGSL + real device measurement; grain
      is tested with an injected noise plane (NumPy RNG not reproduced; the
      production grain RNG/seed policy is now covered by `ClassicalGrain.java`
      — see the 2026-12-21 bullets above). Evidence: `logs\classical-jvm-check.json`
      (+ `.log`, `-console.log`). The same reference + golden file are bundled
      in staging bench-harness v0.3.0, and `ClassicalGrain` + grain golden in
      v0.4.0, for ART parity/timing (not yet run on a phone; see above).
    - PC Python timings ~86–88 ms/MP (deblock), ~250–323 ms/MP (sharpen),
      ~250–284 ms/MP (skin) are relative sanity only — no Android
      implementation exists. Evidence: `logs\classical-finishing-pc-eval.json`
      (+ `.log`, `.console.log`), panels
      `logs\classical-{jpeg,sharpen,skin,lens}-panel.jpg`, contact sheet
      `logs\classical-finishing-contact-sheet.jpg`; design
      `NikonAIStudio-staging\docs\DETAIL-FINISHING-PROTOTYPE.md`.
  - Full note: `NikonAIStudio-staging\docs\SCOPE-ADDITIONS-RESEARCH.md` §3–5c.

## Version pinning summary

| Component | Version | Notes |
|---|---|---|
| AGP | 9.5.3 | Stable, verified against Gradle 9.6.0 / API 37 |
| Gradle | 9.6.0 | Minimum + default for AGP 9.5; SHA-256 pinned |
| Kotlin | 2.5.0 | Via AGP built-in Kotlin; aligned by Compose plugin 2.5.0 |
| Compose compiler plugin | 2.5.0 | `org.jetbrains.kotlin.plugin.compose` |
| KSP | 2.3.15 | Room compiler processing |
| Compose BOM | 2026.12.00 | Compose UI 1.13.1, Material3 1.5.0 |
| core-ktx | 1.20.0 | Google Maven |
| lifecycle-runtime-ktx / lifecycle-viewmodel-compose | 2.11.1 | Google Maven |
| activity-compose | 1.13.0 | Google Maven |
| navigation-compose | 2.10.2 | Google Maven |
| exifinterface | 1.4.2 | Google Maven |
| room (runtime/ktx/compiler) | 2.8.5 | Compiler via KSP |
| junit | 4.13.2 | `testImplementation` only |
| compileSdk | 37 (minor API 2, SDK `android-37.2`) | Driven by Compose UI 1.13.1 AAR metadata |
| targetSdk | 37 | Latest stable API level |
| minSdk | 34 | Android 14+ |
| Build Tools | 37.0.0 | Local + CI |
| JDK | Temurin 17.0.21.1+2 | AGP 9.5 requires JDK 17 |
| ABI | `arm64-v8a` only | Verified in APK badging |
| ONNX Runtime / Room / WorkManager / ExifInterface | ONNX & WorkManager not added; Room + ExifInterface added in Phase 1 | Phase 2 adds ONNX Runtime after license/size audit |

## Phase 0 release (unchanged, verified 2026-12-16)

- Release `v0.1.0`: <https://github.com/DataLearn10X/NikonAIStudio/releases/tag/v0.1.0>
  — `NikonAIStudio-v0.1.0.apk` (1,428,359 bytes, SHA-256
  `a6c1ba03ff6ad1b6311f484f260c0f64eb33b2fafa5ccf98614dc51e06da409d`),
  signed with the personal keystore certificate (SHA-256
  `24cc27e1db720ff7a30132c038e160db90bb10352e9560aa000fad0263e1d7f3`).
- Build run `49868378752` and Release run `49869389791`: both green on
  attempt 2 (transient plugin resolution; rerun policy in `docs/DECISIONS.md`).
- Transient CI plugin-resolution failures: rerun the failed job first; do not
  change configuration without evidence.

## Next action

1. On the Galaxy S25 Ultra: enable **Developer options → USB debugging**
   (and Allow USB debugging on the PC) or Wireless debugging pairing, then
   install the signed `v0.2.0` Release APK and run
   `docs/PHASE-1-TESTING.md`; send back the screenshots (especially the export
   success dialog with the measured time and the Diagnostics encoder check),
   the shared `studio.log`, and the phone model + Android build number.
2. Also complete the still-pending Phase 0 device + keystore-backup proof.
3. Only after Phase 1 DoD evidence: run
   `NikonAIStudio-staging\tools\run_bench_harness.ps1` with
   `NikonAIStudio-staging\release-download\bench-harness-v0.5.0\bench-harness-v0.5.0-debug.apk`
   on the S25 Ultra (one session: NAFNet 12 MP estimate, MI-GAN ROI
   benchmark, Real-ESRGAN 2x tile timings + 12 MP projection, classical
   golden/self-tests/ART timing, grain golden/self-tests/ART timing, stream
   parity 120/120 + stream timings) before adding ONNX Runtime, any model,
   or MI-GAN/2x/classical/grain code to `app/`.
