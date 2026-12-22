# Decisions

Format follows the master prompt (Appendix B). Newest decisions are appended at
the bottom.

---

## 2026-12-16 — Primary workflow: GitHub + Actions + Releases

**Context:** Phase 0 needs a phone-only path to build, sign, and install the app.
The master prompt requires a verified workflow table and one primary
recommendation.

**Options considered:**
1. GitHub website + Actions + Releases, managed from Android Chrome.
2. GitHub Codespaces as primary editor.
3. On-device IDEs (AndroidIDE, CodeAssist, AIDE).
4. Firebase Studio or Google Cloud Shell.

**Decision:** Use GitHub + Actions + Releases as the primary workflow, with the
repository created as **Public** for free standard-hosted runners. Codespaces is
optional for browser terminal tasks; Google Cloud Shell is the fallback.
AndroidIDE, AIDE, and Firebase Studio are not used.

**Reason:** Verified on 2026-12-16: AndroidIDE is archived (last push
2024-10-18); AIDE's Play listing returns 404; Firebase Studio no longer supports
new workspace signup; CodeAssist is active but is an unproven on-device editor
for this project. Public repos get free standard GitHub-hosted runners, and
Releases give direct APK downloads with no bandwidth limit.

**Trade-offs:** Initial multi-folder upload is easiest from this PC once; after
that, edits, secrets, workflow monitoring, and APK downloads work in Android
Chrome. Public source code is visible to everyone (no secrets or personal photos
are in the repo). A private repo is possible but draws on the $12 USD/month
included compute usage on GitHub Free.

**Revisit if:** Repository must be private, GitHub policies change, or CodeAssist
proves reliable for full Android builds.

**Details:** `docs/WORKFLOW-VERIFICATION.md`, `docs/PHONE-SETUP.md`.

---

## 2026-12-16 — Keep the project separate from staging; no models in Phase 0

**Context:** Staged references and models live in
`C:\Users\SHUBHAM S\Documents\NikonAIStudio-staging`. Phase 0 is only an
offline shell, CI, and signing proof.

**Options considered:**
1. Copy staged models/assets into `app/src/main/assets` now.
2. Keep staging separate and add only app source in Phase 0.

**Decision:** Keep `C:\Users\SHUBHAM S\Documents\NikonAIStudio` as the clean
project. Add no ONNX Runtime, models, reference repos, or temp toolchains.

**Reason:** Master prompt says not to integrate AI models yet. SCUNet's license
is inconsistent between sources (candidate only), and smol NAFNet weights are
incomplete. Shipping unreviewed blobs would bloat the APK and violate product
rules.

**Trade-offs:** Phase 2 must later add dependencies and a vetted denoiser.

**Revisit if:** Phase 2 begins after Phase 1 DoD is verified and a model passes
license/quality/size review.

---

## 2026-12-16 — Toolchain versions pinned

**Context:** Phase 0 requires Kotlin 2.x + Compose compiler plugin, Compose BOM +
Material 3, a stable AGP compatible with them, minSdk 34, and latest stable
compile/target SDK.

**Options considered:** Verify each version against official docs and Maven
metadata before compiling, or use floating/latest versions.

**Decision:** Pin exact versions in `gradle/libs.versions.toml` and the wrapper:

| Component | Version | Verified on | Source |
|---|---|---|---|
| AGP | 9.5.3 | 2026-12-16 | Google Maven (`com.android.tools.build:gradle:9.5.3`, POM published 2026-11-25) |
| Gradle | 9.6.0 (min + default for AGP 9.5) | 2026-12-16 | AGP 9.5 compatibility table; GitHub release `v9.6.0` published 2026-06-19 |
| Kotlin | 2.5.0 via AGP built-in Kotlin; Compose compiler plugin 2.5.0 aligns KGP | 2026-12-16 | Official AGP built-in Kotlin docs; Maven Central POMs dated 2026-12-02 |
| Compose BOM | 2026.12.00 | 2026-12-16 | Google Maven; resolves Compose UI 1.13.1, Material3 1.5.0 |
| Compose compiler plugin | 2.5.0 | 2026-12-16 | Maven Central (`org.jetbrains.kotlin.plugin.compose`) |
| core-ktx | 1.20.0 | 2026-12-16 | Google Maven (published 2026-12-16) |
| lifecycle-runtime-ktx | 2.11.1 | 2026-12-16 | Google Maven (published 2026-11-19) |
| activity-compose | 1.13.0 | 2026-12-16 | Google Maven (published 2026-03-11) |
| compileSdk | 37 with `minorApiLevel = 2` (platform `android-37.2`) | 2026-12-16 | Android 17 minor API docs; Compose 1.13.1 AAR metadata requires compileSdk 37.1+ |
| targetSdk | 37 | 2026-12-16 | Android 17 stable API level |
| minSdk | 34 | 2026-12-16 | Master prompt (Android 14+) |
| Build Tools | 37.0.0 | 2026-12-16 | Installed and used locally |
| JDK | Temurin 17.0.21.1+2 | 2026-12-16 | AGP 9.5 requires JDK 17 |
| ONNX Runtime | Not added in Phase 0 | — | Candidate: 1.32.0 for Phase 2 evaluation |
| Room | Not added in Phase 0 | — | Deferred to a later phase if needed |
| WorkManager | Not added in Phase 0 | — | Deferred to a later phase if needed |
| ExifInterface | Not added in Phase 0 | — | Planned for Phase 1 |

**Reason:** AGP 9.5 officially supports Gradle 9.6.0 and API 37. AGP 9.0–9.5
uses built-in Kotlin with default KGP 2.2.10; declaring the Compose plugin
2.5.0 (≥ 2.2.10) makes Gradle align KGP to 2.5.0 automatically. The
`org.jetbrains.kotlin.android` plugin is intentionally not applied. Gradle
wrapper checksum is pinned to
`bbaeb2fef8710818cf0e261201dab964c572f92b942812df0c3620d62a529a01`.

**Trade-offs:** Build uses a newer Compose BOM than the original master-prompt
appendix; compileSdk 37.2 is needed because Compose UI 1.13.1 declares
`minCompileSdk=37` and its AAR metadata requires 37.1+. `targetSdk` remains 37,
so runtime behavior opt-in does not change. Gradle 9.9.4 exists according to
lint's update check, but AGP 9.5.3's verified minimum/default is 9.6.0; lint's
version warning is intentionally disabled with a comment in `app/build.gradle.kts`.

**Revisit if:** AGP 9.6+ is adopted or a dependency raises its compileSdk
requirement again.

---

## 2026-12-16 — Offline-only manifest enforced by CI

**Context:** Product rule: first version is offline, no cloud APIs, no account.

**Options considered:** Rely on UI behavior only, or remove network permissions
and verify built APKs automatically.

**Decision:**
- `AndroidManifest.xml` declares **no** `INTERNET` or `ACCESS_NETWORK_STATE`
  permission.
- `android:usesCleartextTraffic="false"`, `android:allowBackup="false"`, and
  explicit backup/device-transfer exclusion rules in `res/xml/data_extraction_rules.xml`.
- Both workflows dump APK permissions with `aapt2 dump permissions` and fail if
  `android.permission.INTERNET` appears.
- Both workflows check `aapt2 dump badging` for `native-code: 'arm64-v8a'`.
- Release workflow also checks `minSdkVersion:'34'`, `targetSdkVersion:'37'`,
  `versionCode`, and `versionName`.

**Reason:** A manifest with no network permission is stronger proof than a
promise not to call the network. The auto-generated
`com.shubh.nikonaistudio.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` is an
app-signature protection permission added by AndroidX, not a network permission.

**Trade-offs:** Any future feature needing downloads/cloud must be rejected or
explicitly redesigned; updates happen only by installing a new APK.

**Revisit if:** Never for v1; generative/cloud features require a separate
explicit product decision.

---

## 2026-12-16 — Signing: persistent personal keystore outside the repo

**Context:** CI debug keystores change every run and cannot sign updates. Phase 0
DoD requires the keystore in GitHub secrets and backed up offline.

**Options considered:**
1. Let each CI run use a fresh debug keystore (rejected — breaks updates).
2. Store a persistent keystore in the repository (rejected — secret leak).
3. Generate one persistent keystore outside the repo, pass it to CI via base64
   in GitHub Actions secrets, and back it up offline.

**Decision:** Option 3.
- Generated PKCS12 keystore: RSA 4096, validity 10,000 days, alias
  `nikonaistudio`, at
  `C:\Users\SHUBHAM S\Documents\NikonAIStudio-signing\release.keystore`.
  The password was randomly generated and written only to the local secrets
  file; it is never printed in logs or committed.
- `app/build.gradle.kts` reads `ANDROID_KEYSTORE_PATH`,
  `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD`.
  Release signing is configured only when all four are present; debug builds
  never need them. Missing keystore path fails with a clear error.
- `release.yml` expects GitHub repository secrets `ANDROID_KEYSTORE_BASE64`,
  `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`,
  validates they exist without printing values, decodes the keystore to
  `$RUNNER_TEMP/release.keystore`, and builds.
- A throwaway test keystore was used only for local signing verification and
  deleted; the local signed preview uses the personal keystore.

**Reason:** Same key across local preview and CI releases; secrets never enter
the repo or build logs; base64 encoding avoids binary secret issues.

**Trade-offs:** Losing the keystore or password makes updates impossible without
uninstalling. Offline backup and actual GitHub secret entry are still pending
user actions.

**Revisit if:** Key rotation is ever needed (requires new application ID or
uninstall path), or GitHub adds native keystore secret support.

---

## 2026-12-16 — Versioning and applicationId

**Context:** CI must set versionCode from the workflow run number and versionName
from the tag; a signed release should replace debug installs.

**Options considered:** Hard-code versions in Gradle, or inject Gradle
properties from workflows.

**Decision:**
- `applicationId = "com.shubh.nikonaistudio"` for both debug and release (no
  debug suffix).
- `app/build.gradle.kts` reads `-PappVersionCode` (default 1) and
  `-PappVersionName` (default `0.1.0-dev`).
- `build.yml`: `versionCode = github.run_number`, `versionName = 0.1.0-dev.<run_number>`.
- `release.yml`: `versionCode = github.run_number`, `versionName = tag without leading v`
  (for example `v0.1.0` → `0.1.0`). Workflow checks the built APK's values with
  `aapt2`.
- Output file naming in Releases: `NikonAIStudio-v0.1.0.apk` + `.sha256`.

**Reason:** Matches master prompt and gives every release a monotonically
increasing versionCode (GitHub run numbers only increase per workflow).

**Trade-offs:** Build and Release workflows have separate run-number counters.
A debug APK versionName is not compared against release versionName; only
versionCode and signature matter for updates. Pushing more tags increments
versionCode.

**Revisit if:** Release cadence needs a versionCode scheme shared across
workflows (for example deriving from tag or a single workflow).

---

## 2026-12-16 — CI workflow design and action pinning

**Context:** Every push/PR must build; tags `v*` must produce a signed GitHub
Release; dependencies must be cached; secrets must never be printed.

**Options considered:** Single workflow vs two; third-party caching vs built-in.

**Decision:** Two workflows:
- `.github/workflows/build.yml` — triggers on push to any branch, pull requests,
  and manual dispatch; `contents: read`; runs `lintDebug assembleDebug`,
  verifies offline permissions and arm64-v8a, uploads debug APK and lint report
  as workflow artifacts (14-day retention).
- `.github/workflows/release.yml` — triggers on pushed tags `v*`;
  `contents: write`; validates secrets, decodes keystore to runner temp, builds
  signed release via `assembleRelease`, verifies with `apksigner` + `aapt2`,
  publishes via `softprops/action-gh-release` with `fail_on_unmatched_files: true`.
- `gradle/actions/setup-gradle@v6.5.0` explicitly uses `cache-provider: basic`
  (MIT-licensed `actions/cache` wrapper, free for public and private repos)
  instead of the default proprietary `enhanced` provider.
- Action versions verified via GitHub API on 2026-12-16:
  `actions/checkout@v7.0.1`, `actions/setup-java@v6.3.0`,
  `actions/upload-artifact@v7.0.2`, `gradle/actions@v6.5.0`,
  `android-actions/setup-android@v4.0.4`,
  `softprops/action-gh-release@v3.0.6`.
- Workflows checked locally with `actionlint` 1.7.12 (exit 0) and YAML parsing.

**Reason:** Separate workflows keep release permissions off normal builds and
avoid building releases on every branch push. Basic caching avoids adding a
proprietary cache component and is free on all repo visibilities.

**Trade-offs:** Action versions are pinned by tag, not commit SHA. Tags can be
moved upstream; revisit if stricter supply-chain hardening is needed. Release
and debug APK share the same signing key (personal keystore) for local preview.

**Revisit if:** Actions require SHA pinning, cache storage limits become tight,
or Build needs release-signing verification too.

---

## 2026-12-16 — Dark charcoal + gold UI, no dynamic color

**Context:** Phase 0 needs a dark home screen that proves Compose, Material 3,
resources, and theme setup on the S25 Ultra.

**Options considered:** Material You dynamic color vs fixed brand palette.

**Decision:**
- Dark-only theme with charcoal (`Charcoal950/900/850/800`), gold accent
  (`Gold500`, `Gold300`), warm white text, muted sand secondary text, success
  green offline badge.
- No dynamic color, no custom font files (system typography only).
- Home screen shows brand, OFFLINE badge, hero copy, lens-mark preview card,
  foundation card, next-milestone card, and version footer.
- Launcher icon: vector adaptive icon with foreground, background color, round
  variant, and monochrome layer for themed icons.

**Reason:** Charcoal + subtle gold gives a calm, photo-focused studio feel and
keeps Phase 0 resource size tiny. Fixed palette ensures the intended look on the
S25 Ultra regardless of wallpaper.

**Trade-offs:** No user-selectable themes yet. Launcher adaptive icons live in
`res/mipmap-anydpi-v26/` with lint `ObsoleteSdkInt` disabled: during local
testing AGP 9.5.3 did not merge a plain `mipmap-anydpi` folder, causing AAPT
"resource mipmap/ic_launcher not found"; `mipmap-anydpi-v26` works and `minSdk`
is 34, so the v26 qualifier is harmless.

**Revisit if:** Brand redesign or accessibility contrast audit requires palette
changes.

---

## 2026-12-16 — Minimal dependency footprint for Phase 0

**Context:** Every dependency needs license, size, minSdk, and last release date
documented. Unused libraries bloat the APK.

**Options considered:** Add Room/WorkManager/ONNX/ExifInterface/test libraries
early vs add only what Phase 0 uses.

**Decision:** Only `core-ktx`, `lifecycle-runtime-ktx`, `activity-compose`,
Compose BOM + UI + ui-graphics + ui-tooling-preview + Material3, plus debug-only
ui-tooling. No test libraries, DI, Room, WorkManager, ONNX Runtime, ExifInterface,
Coil, or navigation yet. Full audited list is in `docs/DEPENDENCIES.md`.

**Reason:** Phase 0 is a shell; 65 resolved runtime artifacts (27.29 MiB of
AAR/JAR downloads before R8 shrinking), all Apache-2.0, with max declared
artifact minSdk 24 (below our minSdk 34). Signed release preview after R8 is
about 1.36 MiB.

**Trade-offs:** Phase 1/2 must add and document their own dependencies (and
verify SDK compile requirements).

**Revisit if:** Phase 1 introduces image decoding/EXIF/storage libraries.

---

## 2026-12-16 — Build performance flags

**Context:** Gradle builds should be reproducible and reasonably fast on CI and
local machines.

**Options considered:** Default Gradle flags vs enable build cache and
configuration cache.

**Decision:** `gradle.properties` sets `org.gradle.caching=true` and
`org.gradle.configuration-cache=true`; workflows use `--no-daemon` on clean
runners. `gradle.properties` fixes JVM memory at 2048m and UTF-8.

**Reason:** Configuration cache sped up repeated local tasks; clean CI runners
do not benefit from a persistent daemon but `setup-gradle` caches dependencies.

**Trade-offs:** Configuration cache requires build scripts to be compatible;
the current scripts pass. If future plugins break configuration cache, disable
it with a documented decision.

**Revisit if:** A Phase 1/2 plugin is incompatible with configuration cache.

---

## 2026-12-16 — Transient CI plugin-resolution failure: rerun, no config change

**Context:** The first GitHub Actions attempt of both `build.yml` (run
49868378752) and `release.yml` (run 49869389791) failed with `Plugin [id:
'org.jetbrains.kotlin.plugin.compose', version: '2.5.0', apply: false] was not
found in any of the following sources` (Google, MavenRepo, Gradle Central Plugin
Repository).

**Options considered:**
1. Change `settings.gradle.kts` plugin repositories or plugin version.
2. Rerun the failed job and verify clean resolution locally.

**Decision:** Option 2. No workflow or build configuration change was made.
- Local HTTP checks on 2026-12-16 confirmed the plugin marker POM (Maven
  Central, 1,432 B; Gradle Plugin Portal, 703 B) and
  `compose-compiler-gradle-plugin:2.5.0` POM are served with HTTP 200.
- A clean-cache local test with empty `GRADLE_USER_HOME` (`gradlew --no-daemon
  help`) passed: BUILD SUCCESSFUL in 2m 24s.
- `gh run rerun --failed` succeeded on attempt 2 for both workflows; the
  Release workflow validated the secrets, built and signed the APK, verified
  it, and published Release `v0.1.0`.

**Reason:** The failure was transient repository/network resolution, not a
project configuration error. Changing pinned versions or repositories without
evidence would add risk.

**Trade-offs:** Future runs may occasionally hit the same transient error;
rerun the failed job first. If it becomes persistent, capture `--info` logs and
add a fallback plugin repository / explicit resolution strategy.

**Revisit if:** The same resolution error repeats on reruns.

---

## 2026-12-17 — Phase 1 dependencies: Room, Navigation, ExifInterface, KSP, JUnit

**Context:** Phase 1 needs a persistent edit history, navigation between Home /
Editor / Diagnostics, EXIF metadata preservation, and JVM unit tests for the
pure-Kotlin logic.

**Options considered:**
1. Hand-rolled raw SQLite + manual `Bundle` navigation.
2. Jetpack Room 2.8.5 (via KSP 2.3.15), Navigation Compose 2.10.2,
   `androidx.exifinterface:exifinterface:1.4.2`, `lifecycle-viewmodel-compose`
   2.11.1, and JUnit 4.13.2.

**Decision:** Option 2, added to `gradle/libs.versions.toml`:
`ksp = 2.3.15`, `navigation-compose = 2.10.2`, `exifinterface = 1.4.2`,
`room = 2.8.5` (runtime, ktx, compiler via KSP), `lifecycle-viewmodel-compose`
(shared `lifecycle = 2.11.1`), `junit = 4.13.2` (`testImplementation` only).
No serialization library was added: history JSON uses a small dependency-free
`MiniJson` codec so JVM unit tests run without Android or extra artifacts.

**Reason:** These are the standard AndroidX libraries for the job, all
Apache-2.0 (JUnit is EPL-1.0), all with declared minSdk below our 34. Room's
KSP processor keeps schema code generation compile-time and R8-friendly.

**Trade-offs:** More resolved artifacts and a larger release APK than Phase 0.
Every new dependency is listed with license, size, minSdk and publication date
in `docs/DEPENDENCIES.md`.

**Revisit if:** A future Room version requires a different KSP line, or the
APK size budget (150 MB) gets tight.

---

## 2026-12-17 — Preview: AGSL RuntimeShader with a CPU mirror

**Context:** The editor needs real-time slider preview on a ≤2048 px proxy
without native C++ code, and the export path must produce matching edits on
the full-resolution image.

**Options considered:**
1. Re-run the CPU pipeline on every slider change.
2. AGSL `RuntimeShader` drawing a `BitmapShader` for the preview, plus a
   matching Kotlin CPU pipeline (`ColorPipeline`) for export.

**Decision:** Option 2.
- Operation order is fixed: white balance → exposure → highlights/shadows →
  contrast → colour (saturation/vibrance) → detail (texture/clarity/
  sharpening). Tone/exposure math runs in linear light and is encoded back to
  sRGB; the 8-bit sRGB bitmap stays the working space.
- AGSL's working colour space is the destination's. `MainActivity` sets
  `window.colorMode = ActivityInfo.COLOR_MODE_DEFAULT` (sRGB) for Android
  14–16, and API 37+ additionally forces `RuntimeShader.setWorkingColorSpace`
  to sRGB behind a `Build.VERSION.SDK_INT >= 37` guard (lint `NewApi` passes,
  minSdk stays 34).
- If the shader fails to compile on a device, the preview falls back to the
  plain proxy bitmap with a visible notice and a `SHADER` log entry; export
  still applies all edits on the CPU.
- The shader has not yet been compile-tested on a real device; that is part of
  Phase 1 phone evidence.

**Reason:** GPU preview gives smooth dragging; a pure-Kotlin CPU pipeline is
deterministic, easy to unit-test on the JVM, and avoids adding RenderScript,
OpenCV, or native code.

**Trade-offs:** Two implementations of the same maths (`PreviewShader.kt` and
`ColorPipeline.kt`) must be kept in sync by hand. GPU preview and CPU export
may differ by rounding/float precision.

**Revisit if:** The shader fails on the S25 Ultra GPU, or preview/export drift
becomes visible.

---

## 2026-12-17 — Editor state, history and 11 sliders

**Context:** The master prompt Phase 1 DoD says "10 sliders", while its
parameter list names 11. Undo/redo, reset, and persistence are required, and
leaving the editor must not lose the last history write.

**Options considered:**
1. Keep history only in memory.
2. Persist a JSON operation stack per imported photo in Room, one entry per
   slider gesture, capped at 100 states.

**Decision:** Option 2.
- `EditParameter` defines 11 sliders in 3 groups: Light (Exposure, Contrast,
  Highlights, Shadows), Colour (Temperature, Tint, Saturation, Vibrance),
  Detail (Texture, Clarity, Sharpening). This satisfies the fuller parameter
  list in the master prompt.
- One slider gesture = one undo/redo history commit; `Reset` returns to neutral.
- History saves go through a conflated `Channel` drained on a dedicated
  `saveScope` (not `viewModelScope`) so closing the editor still flushes the
  last write; the scope is cancelled after the channel loop exits.
- Material3 1.5.0 deprecates the value-based `Slider(value = …)` overload; it
  is kept with `@Suppress("DEPRECATION")` so the slider automatically follows
  undo/redo/reset state without a manual `SliderState` sync loop.

**Reason:** A JSON operation stack is auditable, schema-light, unit-testable
and matches the master prompt architecture. Using the full 11-parameter list
avoids dropping a named control to hit the number "10".

**Trade-offs:** 11 sliders instead of 10; a deprecated Slider overload is used
until the `SliderState` migration is worthwhile.

**Revisit if:** Material3 removes the value-based Slider overload, or a future
history schema migration is needed.

---

## 2026-12-17 — Decode, export and metadata policy (Phase 1)

**Context:** Phase 1 must import real Nikon JPEGs with correct orientation,
never modify the original, export JPEG 95 (plus 90/100), preserve capture
metadata, and stay inside memory budgets without a foreground service yet.

**Options considered:**
1. `BitmapFactory` + manual EXIF rotation; `MediaStore` direct write without a
   pending flag.
2. `ImageDecoder` (EXIF orientation auto-applied, ICC-aware) + software
   allocator + sRGB target; `MediaStore` insert with `IS_PENDING = 1`.

**Decision:** Option 2.
- `PhotoDecoder` uses `ImageDecoder` with the software allocator and sRGB
  target colour space; the preview proxy is capped at 2048 px on the long edge.
- `JpegExporter` re-decodes the original, applies `ColorPipeline`, writes to
  `Pictures/NikonAIStudio` with `IS_PENDING`, clears the pending flag only
  after a successful write, and deletes the pending row on cancel/failure/hash
  mismatch.
- Export filename is `<sanitized original base>_NikonAIStudio_q<quality>_<yyyyMMdd_HHmmss>.jpg`.
- Export is capped at `EXPORT_MAX_PIXELS = 24_000_000` (the master prompt's
  24 MP default); a Z50 II 20.9 MP JPEG exports at full resolution without
  scaling. The 50 MP hard cap is deferred to a later phase.
- Original integrity is verified by comparing the original's SHA-256 before
  and after export; the success dialog reports the verification.
- EXIF orientation is normalized to 1, curated capture tags are copied through
  a temporary JPEG via `ExifInterface`, and `Software` is set to
  `Nikon AI Studio`. `TAG_PHOTOGRAPHIC_SENSITIVITY` is read for ISO (the
  deprecated `TAG_ISO_SPEED_RATINGS` is not used).
- Export progress is cancellable; OOM/storage errors are caught and shown with
  clear messages and log entries.

**Reason:** `ImageDecoder` handles EXIF orientation and ICC profiles correctly
without a manual rotation matrix, and `IS_PENDING` prevents half-written files
from appearing in Gallery.

**Trade-offs:** No foreground service yet, so the user should keep the app open
during export. Phase 1 supports JPEG imports only (HEIC/RAW/PNG are rejected
with a clear message). 24 MP cap is lower than the 50 MP hard cap.

**Revisit if:** Phase 4 adds advanced export controls/50 MP support, or exports
need to survive backgrounding.

---

## 2026-12-17 — In-app Diagnostics instead of adb-only checks

**Context:** There is no adb/desktop phone workflow, and Phase 1 needs device
evidence (encoder subsampling, logs, memory/thermal info, export timing).

**Options considered:**
1. Rely on `adb logcat` / desktop tooling only.
2. Add an in-app Diagnostics screen with a shareable log, device/memory/thermal
   summary, and a JPEG encoder check.

**Decision:** Option 2. Diagnostics shows device/Android build, memory and
thermal info, lets the user run a JPEG encoder check at quality 90/95/100 with
a SOF sampling-factor parser (`4:2:0`, `4:4:4`, …), and shares the last 20,000
characters of the log as text plus the log file via `FileProvider` (wrapped in
try/catch with a Toast fallback).

**Reason:** The phone is the only test device; in-app diagnostics produce the
evidence needed for `docs/BENCHMARKS.md` without adb.

**Trade-offs:** Diagnostics UI and `FileProvider` add a bit of code and one
non-exported provider; sharing depends on Android's share sheet.

**Revisit if:** A desktop/adb workflow becomes available; diagnostics can stay
as a support tool.

---

## 2026-12-17 — Phase 1 CI workflows

**Context:** Phase 1 adds JVM unit tests and moves the dev version to `0.2.x`.

**Decision:** `build.yml` runs
`testDebugUnitTest lintDebug assembleDebug` with
`-PappVersionName="0.2.0-dev.${GITHUB_RUN_NUMBER}"`; `release.yml` adds
`testDebugUnitTest` before `assembleRelease`. Local default versionName
fallback is `0.2.0-dev`. Lint keeps the three intentional Phase 0 disables
(`AndroidGradlePluginVersion`, `ChromeOsAbiSupport`, `ObsoleteSdkInt`); the
`NewApi` error for `RuntimeShader#setWorkingColorSpace` was fixed in code with
an API 37 guard, not by disabling the check.

**Reason:** Tests must gate both CI and releases; no lint rule was silenced
for a real API-level problem.

**Revisit if:** Unit tests need Android resources (would move to Robolectric or
instrumented tests).

---

## 2026-12-17 — Phase 1 release v0.2.0 and lint `NewApi` fix

**Context:** First full Phase 1 local build failed `:app:lintDebug` with one
error (`NewApi`: `RuntimeShader#setWorkingColorSpace` requires API 37, minSdk
34) and three warnings (`EmptySuperCall` on `super.onCleared()`, a string used
for a plural count, and proxy badge wording).

**Options considered:**
1. Suppress or disable the `NewApi` lint check, or raise minSdk to 37.
2. Gate the call in code with `Build.VERSION.SDK_INT >= 37`, keep
   `minSdk = 34`, and keep the window in default sRGB colour mode on API 34–36.

**Decision:** Option 2. `PreviewShader` calls
`setWorkingColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))` only on API 37+;
`MainActivity` sets `window.colorMode = ActivityInfo.COLOR_MODE_DEFAULT` so the
AGSL working colour space is sRGB on Android 14–16 as well. Fixed all three
warnings: removed the empty `super.onCleared()`, converted `recent_count` to a
`<plurals>` resource, and reworded the proxy badge
(`Proxy %1$d × %2$d`). No lint rule was disabled.

**Result (verified 2026-12-17):**
- Local clean `testDebugUnitTest lintDebug assembleDebug assembleRelease`:
  BUILD SUCCESSFUL in 4m 10s; lint "No issues found"; 49/49 JVM tests pass;
  debug APK 35,503,702 bytes; unsigned release 2,525,175 bytes (R8 passed with
  Room, Navigation Compose, ExifInterface; no extra keep rules needed).
- Build run 49976719310 green on attempt 1 (3m51s); tag `v0.2.0` →
  Release run 49977270828 green on attempt 1 (2m16s); Release published
  2026-12-17T04:40:42Z.
- Downloaded Release APK re-verified: 2,537,455 bytes (2.42 MiB), SHA-256
  `ff08bd193fa0d85fdc83df23825aa93ae7a2aa535a3d904770cce6fd54d79bb3`
  (matches `.sha256` + GitHub digest), v2 signature verifies with the personal
  keystore cert (`24cc27e1…`), versionCode 2, versionName `0.2.0`, minSdk 34,
  targetSdk 37, `arm64-v8a` only, no `INTERNET` permission.
- On-device Phase 1 checks remain pending (see `docs/PHASE-1-TESTING.md`).

**Revisit if:** A device on Android 14–16 shows preview/export colour drift
caused by the window colour space.

---

## 2026-12-17 — Phase 2 gate: staging-only model evaluation while device proof is pending

**Context:** After the v0.2.0 release the user asked to proceed to the next
phase. The master prompt says each phase starts only after the previous
phase's DoD is verified with evidence; Phase 1 DoD still needs Galaxy S25
Ultra evidence (export time ≤ 15 s, orientation, slider feel, etc.), and
Phase 2 requires a licensed, mobile-viable denoiser passing an on-device
12 MP ≤ 30 s benchmark.

**Options considered:**
1. Add ONNX Runtime + a bundled model to `app/` immediately.
2. Do only staging evaluation work (download, license verification, graph and
   PC smoke tests, model card, dependency metadata) until Phase 1 device
   evidence and an on-device benchmark exist.

**Decision:** Option 2. Staged NAFNet-SIDD-width32 ONNX (FP32 + FP16) from
`tomfl/obscura-models` under
`NikonAIStudio-staging\models\candidates\nafnet-sidd-w32\` with a model card,
verified SHA-256, upstream MIT/BasicSR-Apache-2.0 license copy, and PC CPU
evaluation. Checked ONNX Runtime Android 1.32.0 metadata (MIT, 59.3 MB AAR).
**No ONNX Runtime dependency or model asset was added to `app/`.**

**Reason:** The model's license is clear, but the PC CPU estimate (512² tile
≈ 2.63 s FP32 → ~166 s for 63 tiles at 12 MP) suggests it may miss the 30 s
budget; shipping it before on-device measurement would violate the "never
pretend a feature works before testing" rule and the phase gate.

**Trade-offs:** Phase 2 implementation waits for phone evidence; staging now
has a concrete, license-clean candidate to benchmark the moment the phone is
available (and a clear fallback path: lighter denoiser or explicit
architecture decision if ORT CPU EP is too slow).

**Revisit if:** Phase 1 DoD evidence arrives (then benchmark on the S25 Ultra)
or the user explicitly approves an architecture change (for example a
GPU/NPU LiteRT path) before device proof.

---

## 2026-12-17 — ONNX Runtime Android 1.32.0 candidate audit (staging only)

**Context:** While the phone is still unavailable, the Phase 2 runtime
dependency was audited in staging without adding it to `app/`.

**Audit facts (`ort-audit/ORT-ANDROID-1.32.0-AUDIT.md`):**
- `com.microsoft.onnxruntime:onnxruntime-android:1.32.0`: MIT (+ Apache-2.0
  notice for bundled 1DS telemetry client), AAR 59,335,382 B, SHA-256
  `8e8dbb41…bfad628`, published 2026-11-13, minSdk 24, no transitive deps.
  `onnxruntime-mobile` discontinued at 1.18.0.
- arm64-v8a native libs 36,429,976 B; XNNPACK EP compiled in.
- **AAR manifest declares `INTERNET` + `ACCESS_NETWORK_STATE` and a startup
  ContentProvider `ai.onnxruntime.TelemetryInitializer`** that initializes the
  Microsoft 1DS telemetry HttpClient; telemetry is on by default (same in
  1.29.0, 1.30.0, 1.31.0, 1.31.1). Collector URL:
  `https://mobile.events.data.microsoft.com/OneCollector/1.0`.
- Native code checks `ORT_DISABLE_TELEMETRY` (`1/true/yes/on/y`) for an
  irreversible full opt-out before creating the uploader/device id.

**Options considered:**
1. Add ORT 1.32.0 as-is — rejected: breaks the offline-only promise and the
   CI no-`INTERNET` check.
2. Pin an older ORT version — rejected: 1.29.0–1.31.1 all carry the same
   permissions and provider.
3. Keep staging-only for now and plan to strip the manifest entries, set
   `ORT_DISABLE_TELEMETRY=1` before ORT loads, call `setTelemetry(false)`,
   and verify the built APK.

**Decision:** Option 3. **No change to `app/` or Gradle.** Recorded the audit
facts in `docs/DEPENDENCIES.md`, `docs/STATUS.md`, and staging license docs.

**Revisit if:** Phase 2 starts (after Phase 1 device evidence + on-device
NAFNet benchmark); then implement the four mitigations and extend the CI
offline check to fail on `INTERNET` or `onnxruntime_telemetry_initializer`.

---

## 2026-12-17 — Staging benchmark harness for NAFNet on the S25 Ultra

**Context:** The phone is still unavailable, but the Phase 2 model decision
depends on a real-device measurement (PC estimate ~166 s for 12 MP vs the 30 s
budget). To make the phone session one-click and to validate the ORT offline
recipe early, a throwaway benchmark harness was built entirely in staging.

**Decision:** Create `NikonAIStudio-staging\bench-harness\` — a separate Java
Android project (NOT `NikonAIStudio/app`, never shipped) with ORT 1.32.0 +
`nafnet-sidd-w32-fp16.onnx`. It removes ORT's `INTERNET`,
`ACCESS_NETWORK_STATE`, and `TelemetryInitializer` via `tools:node="remove"`,
calls `Os.setenv("ORT_DISABLE_TELEMETRY", "1", false)` and
`OrtEnvironment.setTelemetry(false)`, then benchmarks tile sizes 128/256/512,
4/8 threads, default EP vs explicit XNNPACK, a 63-tile 12 MP-equivalent grid,
cancel latency, memory (`VmHWM`/`VmRSS`), and battery temperature.

**Result (verified 2026-12-17):** debug APK built in 1m 46s —
93,052,229 B (88.74 MiB), SHA-256 `b35fe558…85ac42`, `arm64-v8a` only,
minSdk 34 / targetSdk 37, **zero permissions**, no telemetry provider in
merged manifest or APK. Confirms the ~93 MB APK size estimate and the
manifest-stripping recipe. Runner:
`NikonAIStudio-staging\tools\run_bench_harness.ps1`. Device run pending.

**Revisit if:** On-device results show NAFNet misses the 12 MP ≤ 30 s budget
(then evaluate lighter denoisers or an approved alternative) or the harness
fails at runtime on the phone (fix before app integration).

---

## 2026-12-17 — R8 release check of ONNX Runtime in the staging harness

**Context:** The app's release build uses R8 (`isMinifyEnabled = true`,
`isShrinkResources = true`) with no keep rules in `proguard-rules.pro`. Before
Phase 2 adds ORT, we need to know whether R8 keeps the ORT JNI classes and
whether the stripped telemetry stays stripped in a minified build.

**Test:** staging harness `release` type set to `isMinifyEnabled = true`,
`proguard-android-optimize.txt` + a comment-only `proguard-rules.pro`
(mirrors the app), signed with the default debug key only for staging
installability. Built with `gradlew.bat -p NikonAIStudio-staging\bench-harness
assembleRelease` → BUILD SUCCESSFUL in 19s.

**Results:**
- APK 90,256,098 B (86.07 MiB), SHA-256 `93a7f658…d0b752`, minSdk 34 /
  targetSdk 37, `arm64-v8a`, v2-signed.
- `aapt2 dump permissions`: zero permissions; manifest has no telemetry
  provider. Asset compressed (58,957,563 → 53,721,979 B); native libs
  uncompressed (36,307,784 + 122,192 B).
- DEX 53,076 B; ORT JNI classes present (`OrtEnvironment`, `OrtSession`,
  `$SessionOptions`, `$RunOptions`, `OnnxTensor`, `OnnxValue`, `NodeInfo`,
  `OrtAllocator`, `OnnxRuntime`) — no app keep rules needed.
- Residual: the AAR consumer `proguard.txt` force-keeps
  `TelemetryInitializer`, `HttpClient*`, `HttpClientRequest*`, so inert
  telemetry classes remain in the DEX even with the provider removed.

**Options considered:**
1. Add ORT keep rules to the app — rejected: not needed, R8 retains JNI classes.
2. Try to strip the force-kept telemetry classes — rejected for now: they are
   dead code (provider removed, nothing instantiates them) and fighting the
   AAR's consumer rules adds risk for no offline benefit.

**Decision:** Accept the inert telemetry classes in DEX; rely on (a) manifest
`tools:node="remove"` for `INTERNET`, `ACCESS_NETWORK_STATE` and the
`TelemetryInitializer` provider, (b) `ORT_DISABLE_TELEMETRY=1` set before ORT
loads, (c) `OrtEnvironment.setTelemetry(false)`, (d) CI manifest/permission
checks when Phase 2 starts. Recorded in `docs/DEPENDENCIES.md`,
`docs/STATUS.md`, and staging docs.

**Revisit if:** the built APK ever shows `INTERNET`/`ACCESS_NETWORK_STATE` or
`onnxruntime_telemetry_initializer` in its manifest (CI must fail), or a
future ORT version changes its consumer keep rules.

---

## 2026-12-17 — User-approved scope additions (Tier 1–3) and staging findings

**Context:** The user asked for AI blur/softening, face/people removal, and a
DSLR-like look. After an explanation of what is in scope, the user approved
adding the suggested Tier 1–3 features (2026-12-17) and asked for a
running/pending update after every session.

**Scope recorded (full map: `docs/ROADMAP.md`):**
- Tier 1 (fits existing phases): AI denoise (Phase 2), AI 2x upscale (Phase 4),
  rule-based Director (Phase 3), 5 natural presets + Portrait Soft look
  (Phase 4), skin-tone protection + highlight/shadow recovery (Phase 3), JPEG
  artifact reduction + luminance-only sharpening (Phase 2/3 detail engine).
- Tier 2 (small models/classical): AI portrait background blur, gentle skin
  smoothing, lens finishing (vignette/grain/contrast).
- Tier 3 (generative, explicitly approved by the user): People/Object Remover
  (mask-brush inpainting) in a separate post-Phase 5 "Generative Lab"; sky
  replacement/generative expand only if requested later.

**Constraints kept:** phases sequential; gate unchanged (Phase 1 device proof
first, then S25 Ultra NAFNet benchmark before Phase 2 app integration). No
Phase 2+ code/deps/assets in `app/` yet. Generative features must be a separate
UI/code section, default OFF, explicit opt-in per action, UI "AI-generated"
label + metadata tag, never overwrite the original, and stay inside the 150 MB
APK / memory budgets.

**Staging findings (2026-12-17, no downloads into app):**
- Real-ESRGAN 2x PC eval: `realesr-general-x4v3` (2.34 MiB, BSD-3) is the
  leading 2x candidate: 512² tile 4,528 ms on PC CPU (12 MP 63-tile rough
  estimate ≈285 s vs 60 s budget — on-device unproven); synthetic PSNR
  29.11 dB vs 27.40 dB bilinear after 4x→2x downsample. `RealESRGAN_x2plus`
  (64 MB) is ~3.3× slower and did not beat bilinear on the synthetic test →
  not preferred. 512 px input x4 tile output = 48 MB fp32 → downsample to 2x
  per tile before blending; 12 MP 2x = 48 MP (> 24 MP default cap, ≤ 50 MP
  hard cap) needs explicit opt-in.
- Portrait blur: MediaPipe selfie segmentation ONNX (Apache-2.0, 0.25–0.46 MB)
  and MODNet ONNX (Apache-2.0, 6.6–25.9 MB) are viable ORT-only candidates;
  real-portrait edge quality still to be tested.
- Object removal: LaMa 208 MB (Apache-2.0) / OpenCV LaMa 92.6 MB (license not
  declared) / other copies unlicensed or 183–207 MB — none fits the ~57 MB
  APK headroom beside ORT + NAFNet. Deferred; needs a compact licensed model
  (<~40 MB) or a separate optional offline package decision.

**Recorded:** `docs/ROADMAP.md` (new), `docs/STATUS.md` (progress dashboard +
staging bullets), `NikonAIStudio-staging/docs/SCOPE-ADDITIONS-RESEARCH.md`,
`NikonAIStudio-staging/models/README.md`, `logs/realesrgan-pc-eval.json`,
`logs/scope-model-screen.json`.

**Revisit if:** a compact licensed inpainting model is found; the user chooses
a separate optional model package; or on-device benchmarks change which
upscaler/denoiser is viable.

---

## 2026-12-17 - Scope-additions staging: portrait models + MI-GAN staged and smoke-tested

**Context:** While the phone is still absent, the compact Tier 2 (portrait
background blur) and Tier 3 (People/Object Remover) candidates from the
metadata screen were downloaded into `NikonAIStudio-staging/models/candidates/`,
SHA-256 verified against HF LFS metadata, and PC smoke-tested. Staging only -
nothing added to `NikonAIStudio/app`.

**Done (2026-12-17):**
- Portrait blur (`models/candidates/portrait-blur/`, 16 files, 0 hash
  mismatches): MediaPipe selfie segmentation (Apache-2.0, ONNX fp32 0.46 MB /
  fp16 0.25 MB) and MODNet (Apache-2.0, fp32 25.9 MB / fp16 13.0 MB /
  quantized 6.6 MB). PC smoke test on one public-domain portrait (official
  Obama portrait): MediaPipe 3.5-6.4 ms/run, MODNet 341.6/421.0/597.4 ms;
  MediaPipe square vs MODNet mask IoU 0.984, fp32 = fp16 equality; blurred
  previews plausible. Smoke only - real Nikon portrait edge quality + S25
  Ultra timing still untested; evaluation-only.
- People/Object Remover: compact **MI-GAN 512 pipeline** staged
  (`models/candidates/inpaint-small/migan-pipeline-v2.onnx`, 28,079,181 B,
  SHA-256 `6f1f3530a1a2324b19752018ce756088b07973cda8d7d890034ace5c8a48c40b`,
  mirror `techycoder/migan-inpainting` of `andraniksargsyan/migan`). **License
  verified:** upstream `Picsart-AI-Research/MI-GAN` is MIT and both `LICENSE`
  and `LICENSE-WEIGHTS` are MIT; HF `andraniksargsyan/migan` is MIT and its
  pipeline hash matches. Graph: IR 8, opset 17, no contrib ops, `image` uint8
  RGB + `mask` uint8 (255 keep / 0 fill) -> `result` uint8, dynamic H/W
  (~1.4 s per run on PC CPU 4 threads). Synthetic 96x96 checker-hole test on
  two 512x512 crops: hole PSNR 6.35 -> 19.37 dB and 5.83 -> 21.40 dB,
  outside-mask mean diff <= 0.001 (max 4 u8). **Budget on paper:** release
  harness (ORT + NAFNet FP16) 90,256,098 B + 28,079,181 B = 118,335,279 B
  (112.86 MiB) vs 150,000,000 B cap, ~30.2 MiB left for app code/resources.
- DeepFill v2 quantized (24.59 MB) staged then rejected: ORT 1.32.0 cannot
  load it (`INVALID_GRAPH`, op `ExtractImagePatches` unimplemented).
- Tools added in staging: `tools/stage_scope_models.py`,
  `tools/eval_portrait_models.py`, `tools/eval_inpaint_small.py`; data in
  `logs/portrait-models-pc-smoke.json`, `logs/inpaint-small-pc-smoke.json`,
  `logs/eval-portrait-source.json`; write-up in
  `NikonAIStudio-staging/docs/SCOPE-ADDITIONS-RESEARCH.md` section 4-5.

**Decision:** MI-GAN is now the leading evaluation candidate for the Tier 3
Generative Lab (it replaces the earlier "no screened model fits" status), but
it is **not approved for app use**. Before any approval: real-photo
object/person removal tests, full-resolution 512x512 ROI workflow design,
S25 Ultra timing/memory, and a real release-APK build including all assets.
Portrait models remain evaluation-only pending real Nikon portrait tests and
device timing. All generative guardrails are unchanged (separate Generative
Lab UI/code, default OFF, explicit opt-in per action, "AI-generated" label +
metadata tag, original never overwritten, offline, hard budgets).

**Revisit if:** MI-GAN performs poorly on real photos, the release APK with
ORT + NAFNet + MI-GAN (+ optional portrait model) approaches the 150 MB cap,
or on-device benchmarks fail the phase budgets.

---

## 2026-12-18 - Real-photo staging tests: MI-GAN limits and portrait-blur failures

**Context:** Phone still absent (`adb devices` empty on 2026-12-18), so staging
evaluation continued with local real photographs (RNI15 research stills, SCUNet
`real9`, glfx lighthouse, NAFNet blurry street photo, public-domain Obama
portrait). No app change; no new dependencies. These are visual smoke tests on
a few photos, not benchmarks or quality claims.

**MI-GAN real-photo results (`tools/eval_inpaint_real.py`,
`logs/inpaint-real-pc-eval.json`, `logs/inpaint-real-*-panel.png`):**
- PC CPU 4 threads: 1.22-1.82 s per crop; output outside the mask differs from
  the input by mean <= 0.0025 u8 (max 4-14 u8) -> compositing only masked
  pixels with a 1 px feather keeps the original outside the mask.
- Small objects on simple backgrounds: facade statue on a beige wall removed
  cleanly (7.6% hole); "MISSION" logo removed but black fabric/piping smeared
  up close (5.0%); hand+mic replaced by a smeared hand-like blob, passable
  only as a thumbnail (6.9%).
- Large/complex objects: partial lighthouse mask produced a mangled
  tower/rock; a full lighthouse mask still left a ghostly translucent tower +
  lamp glow (16.4%); walking woman on the blurry street photo left a
  translucent ghost/legs (8.4%); 192 px central hole on a mountain crop
  smeared a rock-like patch (14.2%) while 32/64/128 px holes looked plausible.

**Portrait-blur multi-portrait results (`tools/eval_portrait_real.py`,
`logs/portrait-real-pc-eval.json`, `logs/portrait-real-contact-sheet.jpg`):**
- MediaPipe square fp16: 3-12 ms PC, good on 3/5, but returned an **all-zero
  mask** on a face-obscured helmet close-up (unguarded it blurs the whole
  photo); missed some accessories.
- MODNet fp16: ~0.4-0.7 s PC; failed one portrait (3.5% coverage) and left
  holes in the singer's dress; quantized was inconsistent (movie 19%, singer
  75% with holes).
- Neither model is safe to ship without guardrails.

**Decision:**
- MI-GAN is **not** a reliable People/Object Remover; it is only a
  small-object (<= ~5-8% of a 512² crop) cleanup candidate on simple/textured
  backgrounds. Tier 3 stays evaluation-only and deferred to post-Phase 5;
  before any app work, present the user with: (a) small-object cleanup tool
  with size guardrail + preview + "AI-generated" tag, (b) separate optional
  offline package for a stronger LaMa-class model (92-208 MB, needs explicit
  approval), or (c) deferral. Generative guardrails unchanged.
- Portrait background blur stays evaluation-only. A future Tier 2 module needs
  mask sanity checks (empty/coverage/bbox/centre -> "no subject found"),
  default OFF, manual toggle + strength, visible preview, real Nikon portrait
  tests and S25 Ultra timing. Consider a face/person detector or better matting
  model before release. No new runtime dependency (existing ORT).
- Everything remains staging-only; Phase 1 device proof + NAFNet on-device
  benchmark are still the gate.

**Recorded:** `NikonAIStudio-staging/docs/SCOPE-ADDITIONS-RESEARCH.md` §4, §5b;
`NikonAIStudio-staging/models/README.md`; `docs/ROADMAP.md`; `docs/STATUS.md`.

**Revisit if:** phone connects (run Phase 1 proof + NAFNet benchmark first), a
better compact portrait-matting or inpainting model is found, or the user
chooses one of the Tier 3 scope options.

---

## 2026-12-18 - MI-GAN full-resolution ROI + paste-back prototype and draft guardrails

**Context:** Phone still absent on 2026-12-18 (`adb devices` empty). Staging
continued the Tier 3 evaluation with a PC prototype of the full-resolution
workflow (no app change, no dependency, no model approval), using the same
real photos as the earlier MI-GAN real-photo tests.

**Prototype (`NikonAIStudio-staging/tools/eval_inpaint_roi.py`,
`logs/inpaint-roi-pc-eval.json`, panels `logs/inpaint-roi-*-panel.png`,
contact sheet `logs/inpaint-roi-contact-sheet.jpg`):**
- `plan_roi(mask)`: picks a 512x512 ROI centered on the mask bbox, clamped to
  the image; edge-pads right/bottom when an image side is <512 (padded area is
  never pasted back). Draft guardrails reject an empty mask, mask area >8% of
  the 512x512 ROI (20,972 px), or mask bbox max side >224 px.
- Planner self-tests passed 6/6 (ROI clamping on 4000x3000, small-image
  padding on 300x480, empty-mask reject, 192^2 area reject, 256x80 bbox-side
  reject, centered ROI on 1280x960).
- Guardrail decisions matched the earlier visual verdicts on 10/10 hand-made
  masks: accepted + run singer_mic, shoe_logo (borderline), facade_statue,
  hole_32/64/128 at native resolution; rejected (not run) lighthouse_partial,
  lighthouse_full, blurry_person, hole_192.
- PC CPU 4 threads: 1,419-1,613 ms per run, 1,467-1,653 ms total. Paste-back
  changes only the ROI; within it, a 1 px feather halo around the hole changes
  <=449 px by at most 2 u8; raw model output outside the mask had mean diff
  <=0.0025 u8. Every pixel outside the ROI is byte-identical by construction.
- Visual review of native-resolution results: facade clean; 32/64 px holes
  seamless; 128 px hole plausible from normal distance, slightly soft at ROI
  zoom; shoe logo removed but fabric/piping becomes a soft band visible at
  zoom; singer mic still turns into a pale smeared hand/blob (thumbnail-only).
  The ROI/padding plumbing works, but the quality ceiling is unchanged.

**Decision:**
- MI-GAN remains **evaluation-only** and is at best a **"Small Object
  Cleanup"** candidate: one hand-masked small object per 512x512 ROI, mask
  <=~6-8% of the ROI, never a general People/Object Remover.
- Draft guardrails (8% area, 224 px bbox side) are a UX safety limit derived
  from only 10 hand-made masks on a few photos; they are not a validation set
  and do not predict quality (accepted cases can still smear). Any later
  proposal needs more real photos, the S25 Ultra benchmark, a real release-APK
  size check, and the user's scope choice among: (a) small-object cleanup tool
  only, (b) separate optional offline package for a stronger LaMa-class model
  (92-208 MB), or (c) deferral.
- No Phase 2+ / Tier 3 app work; generative guardrails unchanged. Phase 1
  device proof + NAFNet on-device benchmark remain the gate.

**Recorded:** `NikonAIStudio-staging/docs/SCOPE-ADDITIONS-RESEARCH.md` §5c, §6;
`NikonAIStudio-staging/models/README.md`; `docs/ROADMAP.md`; `docs/STATUS.md`.

**Revisit if:** phone connects (do Phase 1 proof + NAFNet benchmark first),
more real-photo tests are available for threshold tuning, or the user picks a
Tier 3 scope option.

---

## 2026-12-18 - Portrait blur mask-sanity guardrail prototype (staging only)

**Context:** Phone still absent on 2026-12-18 (`adb devices` empty). The
multi-portrait test showed MediaPipe can return an empty mask (helmet close-up)
and MODNet can return fragmented masks (movie, helmet) that would blur the whole
photo if unguarded. Prototype a structural guardrail for Tier 2 portrait blur
using the saved alpha masks; no app code or dependency.

**Prototype (`NikonAIStudio-staging/tools/eval_portrait_guardrail.py`,
`logs/portrait-guardrail-pc-eval.json`, `logs/portrait-guardrail-pc-eval.log`):**
- Reads saved full-res alpha PNGs from `tools/eval_portrait_real.py`; computes
  structural metrics on a <=192 px proxy with 4-connected components.
- Hard reject: empty mask or coverage <5%; coverage >85%; largest foreground
  component <80% of foreground; bbox fill (foreground/bbox area) <35%.
- Soft warnings (not blocking): enclosed background holes >3% of foreground;
  coverage >70%.
- 7/7 synthetic self-tests pass.
- On 15 saved masks (5 real stills x 3 models): 10 accepted (3 with warnings),
  5 rejected, matching the earlier visual-review classification 15/15.
  Rejected: boy_helmet MediaPipe empty mask; movie MODNet fp16 (coverage 3.5%,
  largest 0.606, fill 0.064); movie MODNet quantized (largest 0.769, fill
  0.237); boy_helmet MODNet fp16 (largest 0.531, fill 0.168); boy_helmet MODNet
  quantized (largest 0.485, fill 0.119). Accepted with warnings: audrey
  quantized (holes 5.3% — may be a genuine arm/hair gap), singer MODNet fp16
  (holes 4.3% — dress holes remain, quality miss), singer quantized (coverage
  75% — preview still poor, background leftovers).

**Decision:**
- Treat the structural guardrail as a **safety net** (block catastrophic masks
  and show "no subject found"), **not a quality guarantee**. Semantic failures
  (holes inside a subject, background leftovers) can still pass.
- Future Tier 2 module still needs: default OFF, manual toggle + strength,
  visible preview, warnings surfaced to the user ("check mask edges"), real
  Nikon portrait validation (glasses, groups, full-body, hair), S25 Ultra
  timing, and model choice. Thresholds are draft from 5 stills only. Portrait
  blur remains evaluation-only; not approved for app.
- No Phase 2+ / Tier 2 app work; Phase 1 device proof + NAFNet on-device
  benchmark remain the gate.

**Recorded:** `NikonAIStudio-staging/docs/SCOPE-ADDITIONS-RESEARCH.md` §4, §6;
`NikonAIStudio-staging/models/README.md`; `docs/ROADMAP.md`; `docs/STATUS.md`.

**Revisit if:** phone connects (Phase 1 proof + NAFNet benchmark first), more
real Nikon portraits are available to tune thresholds, or a better
matting/person-detection model is evaluated.

---

## 2026-12-18 - AI 2x upscale streaming tile/strip pipeline prototype (staging only)

**Context:** Phone still absent on 2026-12-18 (`adb devices` empty). The
earlier Real-ESRGAN PC eval left the 12 MP 2x path with a 12 MB tile-256 /
48 MB tile-512 fp32 output and a 48 MP result that cannot be held as a float
plane; design and prototype the streaming tile/strip pipeline with feather
blending before any Phase 4 app work.

**Prototype (`NikonAIStudio-staging/tools/eval_upscale_streaming.py`,
`logs/upscale-streaming-pc-eval.json`, `logs/upscale-streaming-pc-eval.log`,
design `docs/REALESRGAN-2X-PIPELINE.md`, previews
`logs/upscale-streaming-{fullref,tile256,tile512,seam-panel}.png`):**
- Uniform padded tile grid: tile 256 (provisional) or 512, 32 px input
  overlap = 64 px output, stride `tile - 32`, starts `0, stride, ...` until
  the last tile covers the image, replicate-pad the edge tile instead of
  clamping, write only valid output pixels. 4000×3000 input: 252 tiles
  (tile 256) or 63 tiles (tile 512).
- Each tile: `realesr-general-x4v3` 4x output clipped to [0, 1] and 2×2
  box-averaged to 2x immediately; column-strip streaming left→right /
  top→bottom with fixed vertical and horizontal carries and separable cosine
  feather weights `(i + 0.5) / 64` normalized by weight sum; no full float
  output plane; every output pixel written exactly once.
- Planner self-tests 17/17 pass; a fake 4x-nearest model reproduced exact 2x
  nearest output (`maxdiff = 0`) on 300×200, 513×300, 512×512 and 517×389
  images.
- Real model on a synthetic 1024×768 → 2048×1536 scene (procedural scene
  box-downsampled 2x), ORT 1.32.0 CPU EP 4 threads, model load 62.9 ms:
  full-image reference 14,376.0 ms (native 4096×3072 fp32 = 151 MB).
  - tile 256: 20 tiles (5×4), 25,686.4 ms total (mean 1,284.3 ms/tile,
    636.9 ms overhead), PSNR vs full-image ref **63.305 dB**, SSIM 0.99976,
    mean abs diff 0.027 u8, max 11 u8; no visible seams (diff ×16 black).
  - tile 512: 6 tiles (3×2), 32,693.2 ms total, PSNR 64.119 dB, SSIM 0.99982,
    mean abs diff 0.022 u8, max 11 u8.
  - Overlap-band mean abs diff vs reference ~0.056–0.069 u8 vs interior
    0.020–0.023 u8 (2.4–3.5× relative, < 0.1 u8 absolute).
- Logical live buffers for 4000×3000 input → 8000×6000 output: **256.9 MiB**
  (tile 256; includes 183.1 MiB output bitmap + 45.8 MiB input bitmap) /
  **304.6 MiB** (tile 512); excludes ORT runtime/workspace/allocator overhead,
  not measured on device. A full native 4x fp32 plane would be ~2.3 GB.
- PC 12 MP extrapolation from measured mean total per tile: **~323.6 s**
  (tile 256, 252 tiles) / **~343.3 s** (tile 512, 63 tiles) — far over the
  **60 s** budget and not a measured 12 MP run.

**Decision:**
- Tile 256 is the provisional default (lower memory, slightly faster on this
  synthetic run; both reproduce full-image inference > 63 dB). Design keeps
  the 32 px overlap / cosine feather / immediate 2×2 downsample / streaming
  carries; cancellation discards partial output and `RunOptions` terminate
  covers a running tile.
- **Not validated for app:** synthetic PC scene only, not on-device speed or
  real-photo quality. Before any Phase 4 work: Phase 3 DoD, S25 Ultra
  benchmark (tile 256/512, default EP vs XNNPACK) within 60 s with margin,
  real-photo seam/hair/texture quality review, 48 MP export path/time/thermal
  (explicit >24 MP opt-in, 50 MP hard cap), and APK size check. If the device
  also misses 60 s, evaluate a lighter/quantized model or propose a lower
  input cap — do not ship unverified.
- No Phase 2+/Phase 4 app work or new dependency; model remains
  evaluation-only.

**Recorded:** `NikonAIStudio-staging/docs/REALESRGAN-2X-PIPELINE.md`;
`SCOPE-ADDITIONS-RESEARCH.md` §3, §6; `models/README.md`; `docs/ROADMAP.md`;
`docs/STATUS.md`.

**Revisit if:** phone connects (Phase 1 proof + NAFNet benchmark first), or
when starting Phase 4 / testing real-photo 2x quality and on-device timing.

---

## 2026-12-18 - Streaming 2x real-photo seam/consistency test (staging only)

**Context:** Phone still absent on 2026-12-18 (`adb devices` empty). The
streaming tile/strip 2x prototype had only been checked on one synthetic
scene; real-photo behaviour (seams on hair/foliage/edges, texture smoothing,
boundary handling) was unknown before any Phase 4 work.

**Prototype (`NikonAIStudio-staging/tools/eval_upscale_real.py`,
`logs/upscale-real-pc-eval.json`, `logs/upscale-real-pc-eval.log`, contact
sheet `logs/upscale-real-contact-sheet.jpg`, per-image
`logs/upscale-real-<name>-{detail,hotspot,hotspot-zoom,zoom}.jpg` and
`-diff-x16.png`; staging only, no app change):**
- Five non-Nikon real stills: Obama face crop 1024×768 (public-domain
  portrait), Audrey 700×480, Flowers 500×375, Window 400×400, Lighthouse
  640×427 (RNI15 research stills + glfx sample). Each compares streamed tile
  256 (`realesr-general-x4v3`, ORT 1.32.0 CPU EP 4 threads, model load
  116.3 ms) against full-image inference on the same photo; tile 512 run on
  the Obama crop only. No high-resolution ground truth exists for these
  photos, so this is a seam/consistency check, **not** a quality-improvement
  claim.
- Runtime (PC): full-image reference 2.8–16.5 s; streamed tile 256
  5.1–26.5 s (mean 1.12–1.42 s/tile, 4–20 tiles); tile 512 Obama crop
  34.8 s (6 tiles).
- Tile 256 vs full-image reference: PSNR **37.287–63.669 dB**, SSIM
  **0.99403–0.99983**, mean abs diff **0.020–0.574 u8**, max **12–181 u8**
  (Obama 60.242 dB / 0.99967 / max 69; Audrey 63.669 / 0.99983 / max 12;
  Flowers 37.287 / 0.99403 / max 181; Window 46.333 / 0.99920 / max 106;
  Lighthouse 55.256 / 0.99939 / max 70). Tile 512 Obama crop: 61.003 dB /
  0.99976 / max 69.
- **Interior pixels are bit-identical (0 diff) on all five photos:** every
  pixel outside the 64 px seam bands and the right/bottom 64 px edge band is
  unchanged from full-image inference. The streaming/blending bookkeeping
  itself does not perturb interior pixels.
- Seam bands (64 output px): mean per-pixel max-channel diff **0.18–1.31 u8**
  (portraits 0.18–0.20, Window 0.45, noisy Flowers 1.31 with 6.2% >2 u8 /
  1.64% >10 / 0.60% >25 / 0.13% >50). Detail, hotspot and ×2 zoom panels show
  **no visible seam line at 100%** in these five stills.
- **Edge band dominates the big numbers:** every max-difference pixel lies
  in the right/bottom 64 px zone where the last tile is replicate-padded
  (Obama y=1533 bottom edge, Flowers x=997, Window x=799, Lighthouse
  x=1279, Audrey x=1398) — mean 0.33–5.79 u8, Flowers 16.4% >10 u8, Window
  2.8%, others 0.003–0.24%. This is a boundary-condition difference versus
  the zero-padded full-image graph, not seam blending; it was not visibly
  banded in these stills, but real-Nikon checking remains and a
  clamp-last-tile edge variant is an open option.
- Texture note (not a quality claim): tile-256 Laplacian variance
  37.96–549.2 vs bilinear 6.46–847.25. On the noisy Flowers photo the model
  smooths grain into soft blobs (Laplacian 847.25 → 103.52). Real Nikon
  foliage/noise behaviour needs review before claiming a benefit.
- Limits: PC CPU 4 threads, five small/medium non-Nikon stills, tile 512 on
  one crop only, no high-res ground truth; real Nikon JPEGs, full 12 MP
  inputs, S25 Ultra timing and 48 MP export remain untested.

**Decision:**
- Streaming pipeline architecture (tile 256 provisional, 32 px overlap,
  cosine feather blend, immediate 2×2 downsample, streaming carries) is
  **consistent with full-image inference on these five stills** and stays
  evaluation-only; no change to the provisional tile-256 default.
- Before any Phase 4 app work: real Nikon JPEG quality review (hair,
  foliage, noise/grain, skin) and edge-band check against bilinear/straight
  resize; if edge banding shows up, test a clamp-last-tile edge variant in
  staging and record it here. Synthetic +1.3–1.7 dB PSNR is not a real-photo
  quality claim.
- Still gated on Phase 1 device evidence, NAFNet on-device benchmark, S25
  Ultra 2x timing ≤ 60 s with margin (PC extrapolation ~323.6 s), 48 MP
  export/opt-in flow and APK ≤ 150 MB check. No `app/` change, no new
  dependency.

**Recorded:** `NikonAIStudio-staging/docs/REALESRGAN-2X-PIPELINE.md` §5b, §6;
`SCOPE-ADDITIONS-RESEARCH.md` §3, §6; `models/README.md`; `docs/ROADMAP.md`;
`docs/STATUS.md`.

**Revisit if:** phone connects (Phase 1 proof + NAFNet benchmark first), or
when starting Phase 4 / testing real Nikon 2x quality and edge handling.

---

## 2026-12-19 - Streaming 2x aligned partial edge-tile variant (staging only)

**Context:** The 2026-12-18 real-photo seam test (`eval_upscale_real.py`) showed
interior pixels bit-identical but all largest tiled-vs-full differences in the
right/bottom 64 px band where the last tile/column/row was replicate-padded.
Prototype an edge-tile variant that keeps the same uniform grid and 32 px
overlap but runs the edge tile as the valid partial rectangle only (no
padding, dynamic H/W), so the image-edge boundary matches full-image
inference.

**Prototype (`NikonAIStudio-staging/tools/eval_upscale_real_edge.py`,
`logs/upscale-edge-pc-eval.json`, `logs/upscale-edge-pc-eval.log`, contact
sheet `logs/upscale-edge-contact-sheet.jpg`, per-image
`logs/upscale-edge-<name>-{corner,aligned-hotspot,aligned256}.jpg` +
`-aligned-diff-x16.png`; staging only, no app change):**
- Same 5 non-Nikon stills and tile 256 (tile 512 on the Obama crop); ORT
  1.32.0 CPU EP 4 threads, model load 144.0 ms. Planner self-tests 17/17;
  fake 4x-nearest exactness 10/10 (200×300, 300×513, 389×517, 375×500,
  480×700, 256×256, 257×257, 240×100, 100×500, 768×1024; maxdiff 0).
- Aligned vs full-image reference (tile 256): PSNR **57.235–67.907 dB** (was
  37.287–63.669), SSIM **0.99960–0.99990**, mean abs diff **0.010–0.086 u8**,
  **max 2–9 u8** (was 12–181), inner zone still bit-identical (0 diff),
  seam bands mean **0.15–0.80 u8** (Flowers 1.31 → 0.80), edge band mean
  **0.005–0.197 u8** with **0 pixels >10 u8 on all five** (replicate-pad was
  up to 16.4%). No pixels >10 u8 anywhere on the aligned tile-256 runs.
- Tile 512 Obama crop: **71.091 dB / SSIM 0.99993 / mean 0.005 / max 2 /
  edge mean 0.006 u8 / 0% >10** (replicate 61.003 dB / max 69 / edge 0.511 /
  0.06%); 4 of 6 tiles partial, 19.5 s vs 36.6 s replicate.
- Partial edge tiles are smaller, so PC runtime improved on these small
  images: tile 256 23.6/7.6/4.3/3.6/5.7 s vs 34.8/7.8/7.0/5.3/8.1 s;
  tile 512 19.5 s vs 36.6 s. 12 MP extrapolation remains ~5.4–5.7 min
  (edge-tile area is a small share of 12 MP) and on-device timing is
  unmeasured.
- Corner/hotspot diff ×16 panels: replicate edge band visibly bright,
  aligned almost black; full-frame contact sheet shows no obvious artifacts.
  Texture note unchanged: the model still smooths noisy flower grain
  (aligned tile-256 Laplacian 93.99 vs bilinear 847.25; not a quality claim).

**Decision:**
- Use **aligned partial edge tiles (no replicate padding)** as the preferred
  edge-handling design for the next streaming 2x prototype/app design; keep
  tile 256 provisional, 32 px overlap, cosine feather, fixed 64 px output
  carries. Replicate padding is retained only as the first-prototype
  comparison and is rejected for edge-tile handling.
- Still evaluation-only: PC, five non-Nikon stills, no ground truth; before
  Phase 4 app work need real Nikon JPEG quality review, Android ORT
  dynamic-shape edge-tile verification (small rectangles), S25 Ultra
  12 MP ≤ 60 s benchmark, 48 MP export/time/thermal and APK size checks.
  No `app/` change, no new dependency.

**Recorded:** `NikonAIStudio-staging/docs/REALESRGAN-2X-PIPELINE.md` §2/§5c/§6;
`SCOPE-ADDITIONS-RESEARCH.md` §3/§6; `models/README.md`; `docs/ROADMAP.md`;
`docs/STATUS.md`.

**Revisit if:** phone connects (Phase 1 proof + NAFNet benchmark first), or
when starting Phase 4 / testing real Nikon 2x quality and Android dynamic
shapes.

---

## 2026-12-19 - Measured 12 MP aligned-edge streaming 2x PC run (staging only)

**Context:** All previous 12 MP 2x timings were extrapolations from small runs
(323.6 s tile 256 / 343.3 s tile 512). Run the aligned partial edge-tile
pipeline on an actual 4000×3000 input → 8000×6000 output on this PC to replace
the extrapolation and sanity-check the full-size streaming path.

**Prototype (`NikonAIStudio-staging/tools/eval_upscale_full12.py`, data
`logs/upscale-full12-pc-eval.json` + `-run1.json`, logs `.log` / `-run1.log`,
previews `logs/upscale-full12-aligned256-{preview,detail}.jpg`; staging only,
no app change):**
- lighthouse timing input fit to 4000×3000; tile-256 aligned edge grid
  18×14 = 252 tiles (221 full 256×256 + 13 192×256 + 17 256×88 + 1 192×88);
  output 8000×6000×3 uint8 144,000,000 B; coverage assertion passed; sample
  mean 74.24, not blank. ORT 1.32.0 CPU EP 4 threads; shared 4-core
  i5-10300H laptop (7.8 GB RAM, Windows Power saver, other apps active).
- **Run 2: 349.0 s** (5.8 min; inference 335.3 s, overhead 13.7 s, mean
  1,330.6 ms/tile; peak working set 329.6 MiB, peak pagefile 670.1 MiB).
  First ~30 tiles hit background contention (25 tiles >2 s, max 7,459.8 ms);
  blocks 2–6 steady 1,013–1,234 ms/tile (mean 1,125.0 ms → ~5.0 min projected
  for 252 tiles without the transient). Post-run 256² tile 1,178/1,183 ms.
  By shape (run 2): 256² median 1,193.7 ms; 192×256 mean 847.0 ms; 256×88
  median 317.2 ms; 192×88 241.5 ms.
- **Run 1: 629.4 s** (10.5 min; inference 591.4 s, overhead 37.8 s, mean
  2,346.9 ms/tile; peak working set 297.8 MiB, pagefile 669.0 MiB) under
  sustained background contention.
- Old 323.6 s extrapolation vs measured: run 2 +7.8%, run 1 +94.5%; run-to-run
  variance up to ~1.8×. All observed PC results (and the ~5 min steady
  projection) are ~5–10× over the 60 s budget; logical 12 MP buffers unchanged
  at 256.9 MiB.

**Decision:**
- Replace the "12 MP PC extrapolation ~5.4–5.7 min" wording with the measured
  range: **349.0 s / 629.4 s (5.8 / 10.5 min; steady blocks ~5.0 min
  projected)** for tile-256 aligned-edge streaming on this PC; still far over
  the 60 s budget. Do not integrate or claim the 2x feature from PC numbers;
  the S25 Ultra on-device benchmark remains the gate.
- ORT 1.32.0 CPU EP accepts the dynamic partial edge-tile shapes (192×256,
  256×88, 192×88) and inference cost scales roughly with area; Android ORT
  dynamic-shape performance still needs on-device verification.
- Still evaluation-only: constructed timing input (not a quality test), two
  runs on a shared memory-constrained laptop, tile 512 at 12 MP not run in this
  entry (measured separately below), 48 MP JPEG export / MediaStore / thermal /
  cancellation unmeasured, no app change.

**Recorded:** `NikonAIStudio-staging/docs/REALESRGAN-2X-PIPELINE.md`
§4/§5a/§5c/§5d/§6; `SCOPE-ADDITIONS-RESEARCH.md` §3/§6; `models/README.md`;
`docs/STATUS.md`; `docs/ROADMAP.md`.

**Revisit if:** phone connects (Phase 1 proof + NAFNet benchmark first), or
when starting Phase 4 / benchmarking 2x on the S25 Ultra (include tile 512 and
48 MP export timing).

---

## 2026-12-19 — Measured tile-512 12 MP aligned-edge streaming 2x PC run (staging only)

**Context:** Follow-up to the tile-256 measured run above; tile-512 12 MP had
been extrapolation-only (~343.3 s). Extended `tools/eval_upscale_full12.py`
with `--tile 256|512`.

- Tile 512, same lighthouse timing input 4000×3000 → 8000×6000 (48 MP): grid
  9×7 = 63 tiles (48 full 512×512 + 8 512×120 + 6 160×512 + 1 160×120),
  coverage assertion passed, sample mean 74.24. ORT 1.32.0 CPU EP 4 threads on
  the same shared laptop.
- **Wall 426.0 s** (7.1 min): inference 404.7 s, overhead 21.2 s, mean
  6,423.7 ms/tile; peak working set 458.7 MiB, peak pagefile 1,116.7 MiB;
  logical 12 MP buffers 304.6 MiB (vs 256.9 MiB tile 256).
- First 21-tile block heavily contended (mean 11,001.1 ms, max 20,596.5 ms);
  block 2 5,043.9 ms; block 3 3,226.1 ms (projects ~203 s for 63 tiles vs
  ~284 s steady for 252 tile-256 tiles). Post-run 512² tile 4,785/4,601 ms.
- Earlier 343.3 s extrapolation vs measured: +24.1%; 426.0 s is ~7× over the
  60 s budget. Data: `logs/upscale-full12-tile512-pc-eval.json` + `.log`,
  previews `logs/upscale-full12-aligned512-{preview,detail}.jpg`.

**Decision:** keep **tile 256 as the provisional default**; tile 512 stays a
benchmark candidate only if the S25 Ultra memory headroom allows (PC peak
working set 458.7 MiB exceeds the ~400 MB app peak target before Android/UI
overhead). No app change; PC results remain 5–10× over budget and the
on-device benchmark is still the gate.

**Recorded:** `NikonAIStudio-staging/docs/REALESRGAN-2X-PIPELINE.md`;
`SCOPE-ADDITIONS-RESEARCH.md`; `models/README.md`; `docs/STATUS.md`;
`docs/ROADMAP.md`.

**Revisit if:** phone connects (Phase 1 proof + NAFNet benchmark first), or when
benchmarking 2x on the S25 Ultra (tile 256/512, `VmHWM`, thermal, 48 MP export).

---

## 2026-12-20 — Tier 3 scoped to guardrailed MI-GAN "Small Object Cleanup"

**Context:** The user was presented with the three Tier 3 options from the
MI-GAN evaluation (which showed MI-GAN fails on people and large/complex
objects). On 2026-12-20 the user chose **option (a)**.

**Decision:**
- Tier 3 generative removal is scoped strictly as a **"Small Object Cleanup"**
  tool, built on MI-GAN (28.08 MB, MIT, ORT-loadable), inside a separate
  post-Phase 5 **"Generative Lab"** — explicitly **not** a people remover.
  Large/complex objects and people are out of scope for this tool.
- No separate optional offline LaMa-class package now (option b not chosen).
- Mandatory guardrails stay: separate code package and UI, default OFF,
  explicit per-action opt-in with before/after preview at ROI scale (one small
  object per 512×512 ROI; draft limits mask area ≤8% of the ROI and bbox side
  ≤224 px), "AI-generated" label + metadata tag on export, original file never
  overwritten, offline only, ≤150 MB APK / memory / thermal budgets.
- Still evaluation-only and post-Phase 5: no `app/` work now; Phase 2 gates
  (Phase 1 device proof + NAFNet on-device benchmark) and Phase 4 gates come
  first. Pending before any integration: S25 Ultra benchmark, real release-APK
  size check (ORT + NAFNet + MI-GAN ~118 MB on paper), real validation set.
- Quality claim limit: PC tests cover 10 hand-made masks on a handful of
  non-Nikon photos; guardrail thresholds are draft and structural only. Do not
  market this as general object or people removal.

**Recorded:** `docs/ROADMAP.md` (Tier 3 row + priority 7), `docs/STATUS.md`;
`NikonAIStudio-staging/docs/SCOPE-ADDITIONS-RESEARCH.md` §5/§6;
`NikonAIStudio-staging/docs/SMALL-OBJECT-CLEANUP-SPEC.md` (design, guardrails,
UX, export metadata, 12-item device benchmark checklist, JVM test plan);
`NikonAIStudio-staging/models/candidates/inpaint-small/MODEL-CARD.md`;
`NikonAIStudio-staging/models/README.md`.

**Revisit if:** the user later needs real people/large-object removal (then
evaluate a separate optional offline LaMa-class package), or when Phase 5 /
post-Phase 5 work begins and on-device benchmarks are available.

---

## 2026-12-20 — Staging benchmark harness v0.2.0 extended: MI-GAN ROI mode + Real-ESRGAN 2x tile screen

**Context:** The S25 Ultra is still absent (Phase 1/Phase 2 device evidence
blocked). The staged benchmark harness (v0.1.0, NAFNet only) was extended so
one future phone session collects all three on-device benchmarks instead of
three separate builds/sessions. Staging only; no `app/` change.

**Decision:**
- Keep one harness app (logcat tag `NAFBench`, existing NAFNet root JSON keys
  `configs` / `fullGrid` unchanged), add sections `migan` and `upscale2x`; each
  section has its own try/catch (`SECTION-ERROR ...`), partial results are
  written to `bench-results.json` after every section, runner timeout raised
  to 25 min, harness version `0.2.0-bench` (versionCode 2).
- **MI-GAN ROI mode** (evaluation only, post-Phase 5 "Small Object Cleanup"
  scope): port the draft guardrail/ROI planner to pure Java (`PlannerCore`,
  no Android/JSON deps) so the exact same class is JVM-tested on the PC and
  run on the phone. On device: 6 self-tests + 10 fixed PC guardrail cases
  (mask geometry only, plan-only) + 12 MP plan timing; 512² uint8 inference
  timings (1 warm-up + 5 runs) for default EP 4/8 threads and XNNPACK 4
  threads; `RunOptions.setTerminate` cancel test on the best config;
  synthetic 12 MP (4000×3000) and 48 MP (8000×6000) ARGB-bitmap E2E ROI flow
  (plan → crop/edge-pad → run → 3×3 Gaussian feather composite → paste valid
  ROI only; outside-ROI checksum unchanged; outside-mask changed px/max diff;
  `VmHWM`). 48 MP case is allowed to fail with OOM and is recorded per case.
- **Real-ESRGAN 2x screen** (evaluation only): per-shape aligned-edge tile
  timings on the 8 exact 12 MP grid shapes for tile 256 (256×256, 192×256,
  256×88, 192×88) and tile 512 (512×512, 160×512, 512×120, 160×120), default
  EP 4/8 threads + XNNPACK 4 threads, 1 warm-up + 3 runs, runtime output shape
  `[1,3,4H,4W]` float32 verified via `TensorInfo`; 12 MP inference-only
  projection = recomputed grid counts (252 / 63 tiles; 221+13+17+1 and
  48+8+6+1) × per-shape medians × overhead factor 1.04 (tile 256) / 1.05
  (tile 512), compared with 60,000 ms; cancel test on a 256² tile. This is a
  screen only — a projected pass does **not** satisfy the 12 MP ≤ 60 s budget;
  a full streaming run + 48 MP export test follow if the projection is near
  or under budget.
- **PC verification before any phone claim:** `PlannerCheck.java` (JDK 17)
  → 6/6 self-tests PASS; 10/10 fixed guardrail verdicts match
  `logs/inpaint-roi-pc-eval.json`; rect area/bbox exact, ellipse/polygon
  rasterisation within 1 px of PIL. Harness debug + R8 release builds
  succeed; both APKs have **zero permissions**, no manifest `onnxruntime` /
  `INTERNET` / `NETWORK_STATE` entries, `arm64-v8a` only; bundled asset
  SHA-256 hashes match staged files.
- **Size math:** release harness APK (ORT 1.32.0 + NAFNet + MI-GAN +
  Real-ESRGAN) = **117,113,723 B (111.69 MiB)** → ~32.9 MB left under the
  150 MB cap for app code/UI (v0.2.0 app release APK is 2.54 MB total).
  Still not a real-app release APK check.

**Not claimed:** no on-device timing, XNNPACK behavior, 48 MP memory, cancel
latency, or quality result exists yet; MI-GAN guardrail thresholds remain
draft; 2x projection is not a measured streaming run.

**Recorded:** `NikonAIStudio-staging\bench-harness\README.md`; staging source
`MainActivity.java`, `BenchUtil.java`, `MiganBench.java`, `PlannerCore.java`,
`UpscaleBench.java`; `tools\planner_check\PlannerCheck.java`; logs
`planner-jvm-check.log`, `bench-harness-build-3.log`,
`bench-harness-verify-2.log`; `docs\STATUS.md`.

**Revisit if:** the S25 Ultra connects (run `run_bench_harness.ps1` once for
all three sections), a section errors on device, or the 2x projection lands
near/under 60 s (then build a measured full streaming 12 MP harness run).

---

## 2026-12-20 - Classical finishing: pure-Java reference + golden vectors (staging only)

**Context:** The classical detail/finishing prototype (deblock, clamped
sharpen, skin smoothing, lens finishing) existed only as a numpy evaluation
script. The S25 Ultra is still absent (`adb devices` empty; re-checked
2026-12-20; one unknown USB device with "Device Descriptor Request Failed" was
present, possibly cable/port). Before any future Kotlin/Android port, a
language-neutral reference and golden vectors de-risk parity.

**Options considered:**
1. Wait for the phase gate and port straight from Python to Kotlin — no
   independent parity check and harder to separate algorithm bugs from
   Android/AGSL bugs.
2. Pure-Java reference (`ClassicalCore`, no Android/JSON deps) + Python
   golden vectors + JVM check/timing (chosen; mirrors the PlannerCore
   pattern).
3. Add a classical section to the Android bench harness now — premature: no
   app gate open, harness is already built/verified, and Kotlin/AGSL
   implementation does not exist yet.

**Decision:**
- Add staging `tools\classical_check\ClassicalCore.java` (interleaved
  `float[]` RGB 0–255; `deblock`, `sharpen` naive/clamp5, `smoothSkin` +
  `guidedFilter` + `skinMask`, `vignette`, `filmGrain`, `naturalContrast`,
  `linearLumaCode`), `ClassicalCheck.java`, and `tools\make_classical_golden.py`
  (14 golden cases → `logs\classical-golden-v1.txt`, 1,808,428 B).
- Keep `ClassicalCore` as the reference for the future Kotlin port. Result:
  **14/14 golden cases PASS** (max abs diff 0.000124 u8 = text rounding floor;
  0 pixels >0.01 u8; 0 skin-mask mismatches), **8/8 self-tests PASS** (clamp5
  overshoot 0.0000 u8 vs naive 41.1 u8 on the same synthetic edge; amount-0
  identity; constant-plane guided filter; skin no-skin identity; deblock
  smooth-gradient and strong-edge safety; zero-parameter identities; mask
  classification).
- **Grain:** `filmGrain` takes an injected standard-normal noise plane; golden
  grain checks the weighting math only. NumPy's RNG stream is not reproduced —
  production needs a documented deterministic PRNG/seed policy so preview and
  export match, plus skin attenuation/skip (no artificial skin texture).
- **Timing warning (PC JVM sanity only, NOT phone):** single-threaded 1280×960
  synthetic, 1.229 MP, 2 warm-up + 3 runs median on the shared laptop: deblock
  33.4 ms/MP, sharpen clamp5 309.8/302.2 (amount 40/80), sharpen 80 naive
  208.7, skin 145.4, vignette 148.3, grain 21.3, contrast 173.8. Linear 20 MP
  scaling is seconds per filter, so the 20 MP ≤ 15 s export budget will need
  parallel/fused passes or GPU/AGSL plus real device measurement before these
  extras enter the pipeline. No optimization attempted yet.
- Staging only: nothing added to `app/`, no model/dependency/asset change;
  phase gates unchanged.

**Recorded:** `NikonAIStudio-staging/tools/classical_check/ClassicalCore.java`,
`ClassicalCheck.java`, `tools\make_classical_golden.py`, `logs\classical-golden-v1.txt`,
`logs\classical-golden-meta.json`, `logs\classical-jvm-check.json` (+ `.log`,
`-console.log`), `docs\DETAIL-FINISHING-PROTOTYPE.md` §8,
`SCOPE-ADDITIONS-RESEARCH.md` §3b/§6, `models/README.md`; project
`docs\STATUS.md`, `docs\ROADMAP.md`.

**Revisit if:** the phase gate opens (port to Kotlin using these golden
vectors, add Android/AGSL parity + performance work), real Nikon JPEGs are
available, or a device timing run shows the filters threaten the 20 MP ≤ 15 s
export budget.

---

## 2026-12-20 - Classical Tier 1–2 extras: PC prototype + guardrail defaults (staging only)

**Context:** The S25 Ultra is still absent (`adb devices` empty, re-checked
2026-12-20), so Phase 1 device proof and all on-device benchmarks remain
blocked. While waiting, the four "Not started" classical extras were
prototyped and evaluated on the PC: JPEG artifact reduction, luminance-only
sharpening, gentle skin smoothing, lens finishing. Pure numpy/Pillow, staging
only; no model, no dependency, no asset, no code change in `app/`.

**Options considered:**
1. AI-model approach for detail/skin (small ORT models) — adds APK size and
   another model/license/device-benchmark burden before the core denoiser is
   even proven; not needed for these mild adjustments.
2. Classical deterministic algorithms with explicit measurable guardrails
   from master prompt §11 (chosen).
3. Wait for the phone and do nothing — leaves unknown design/guardrail gaps.

**Decision (prototype defaults + guardrails for a future detail/finishing
engine; NOT app code and NOT a quality claim):**
- **JPEG artifact reduction:** conservative boundary-only 2-pixel deblock on
  the 8×8 luma / 16×16 chroma grids, firing only on moderate steps in
  locally flat areas (strength 0.5, limits 4.0 / 2.5). On 11 non-Nikon stills:
  q55 4:2:0 mean ΔPSNR +0.028 dB (median +0.032, 9 gain / 1 loss), q75 with
  reference-contaminated `audrey` excluded (it is itself a q75 4:2:0 JPEG;
  raw re-encode PSNR 67.18 dB) +0.027 dB (median +0.017, 8 gain / 0 loss);
  8×8 blockiness ratio drops 0.204 / 0.129; clean-image change ≤0.289 u8.
  Safe but modest; cannot repair heavy 4:2:0 chroma loss (`flowers`); propose
  it only as an optional pre-step for JPEG sources, not a restoration feature.
- **Luminance-only sharpening with 5×5 local clamp:** linear-light luma,
  5-tap Gaussian σ≈1.0 px (`[1 4 6 4 1]/16`, inside the 0.8–1.2 px rule),
  soft threshold 0.6 u8, gain 0.9·amount, delta added equally to RGB, output
  luma clamped to the original 5×5 local min/max. Naive unsharp produced
  8.68% (amount 40) / 15.04% (amount 80) of pixels with >1 u8 overshoot
  beyond the local range (max 110 / 140 u8); the clamp produces 0.00% / max
  0.0 u8 while keeping 69.3% / 63.7% of naive's added HF energy (HF ratio
  1.237 / 1.415 vs naive 1.342 / 1.652); skin ΔE00 p95 ≤1.97 clamped.
  Adopt clamp5 as the recommended halo guardrail for the future detail engine
  (current Phase 1 `ColorPipeline` is luma-only but has no explicit clamp;
  do not change it before the phase gate).
- **Gentle skin smoothing:** self-guided filter r=4, ε=(0.04·255)², coarse
  YCbCr mask feathered r=2, luma-only delta. Strict guardrail = skin HF luma
  retention ≥0.80 and **every** masked skin pixel ΔE00 ≤3.0. Default strength
  **0.35** passes on both test portraits (HF 0.858 / 0.934, ΔE00 max 2.978 /
  1.979, mean 0.237 / 0.194, max |ΔC*ab| 0.57 / 0.36, non-skin change
  ≤0.029 u8); strength 0.5 fails strict on Obama (max 4.41) and 0.65/0.8 fail
  both. The coarse mask leaks onto warm/red backgrounds (curtains, beige
  wall) — production must use portrait/skin analysis with protection for
  hair/eyes/lips/teeth/glasses; only 2 portraits were tested.
- **Lens finishing:** off by default, never auto-applied. Tested limits within
  the ≤0.1% extra highlight clipping guardrail: vignette k ≤0.15 (corner drop
  mean 7.1 code), grain σ ≤1.5 code (mean |ΔY| 0.99, p99 3.45; skin ΔE00 p95
  ≤1.01) and natural contrast k ≤0.5 (monotonic, min slope 0.8959, no extra
  shadow clipping). Grain adds luma noise globally, so production must skip
  or attenuate it on detected skin to honor "no artificial skin texture
  added".
- **Pipeline order proposed for the future detail/finishing engine:** white
  balance → exposure → highlights/shadows → contrast → colour → detail
  (optional deblock → clamped sharpening) → skin smoothing → lens finishing.
- **Evidence/limits:** all results are on 11 non-Nikon stills (400–1024 px,
  2 portraits), Python/numpy timings on the shared laptop (~86–88 ms/MP
  deblock, ~250–323 ms/MP sharpen, ~250–284 ms/MP skin) are sanity only.
  Self-tests passed (CIEDE2000 6/6 Sharma pairs, YCbCr round trip 1e-5 u8,
  SSIM identity, guided-filter constant plane 0.0, sharpen amount 0 → 2e-6
  u8). No JVM/Android implementation exists yet.

**Recorded:** `NikonAIStudio-staging/tools/eval_classical_finishing.py`;
`logs/classical-finishing-pc-eval.json` (+ `.log`, `.console.log`), panels
`logs/classical-{jpeg,sharpen,skin,lens}-panel.jpg` + contact sheet;
`NikonAIStudio-staging/docs/DETAIL-FINISHING-PROTOTYPE.md`;
`SCOPE-ADDITIONS-RESEARCH.md` §1/§3b/§6; `models/README.md`; project
`docs/STATUS.md`, `docs/ROADMAP.md`.

**Revisit if:** real Nikon JPEGs/portraits are available (fix deblock
strength, skin mask, grain-on-skin policy), the phase gate opens (port to
Kotlin with JVM golden vectors + preview/export parity + S25 Ultra timing),
or test portraits exceed the 2-image sample. Phase 2 gate and
`app/` untouched.

---

## 2026-12-21 - Staging benchmark harness v0.3.0: classical golden parity + ART timing section (staging only)

**Context:** The pure-Java classical reference (`ClassicalCore`) had only been
verified on the desktop JVM (`ClassicalCheck`: 14/14 golden cases, 8/8
self-tests), and the phone benchmark harness v0.2.0 already collected NAFNet,
MI-GAN and Real-ESRGAN 2x sections in one device session. The Galaxy S25 Ultra
is still absent (re-checked 2026-12-21: `adb devices` empty; no Samsung/ADB
device and no unknown USB error device in `Get-PnpDevice` this time), so the
next best step was to bundle the classical parity + timing check into the
existing harness rather than build another app.

**Options considered:**
1. Wait for the phone/phase gate and port straight to Kotlin — leaves ART
   runtime parity and per-megapixel ART cost unknown until much later.
2. Create a separate classical-only harness APK — another build/install and
   device session; the existing harness already has the offline/zero-permission
   recipe and a one-session flow.
3. Add section 8 `classical` to the existing staging harness (v0.3.0) —
   chosen; pure CPU, no ORT/model dependency, one phone run still covers
   everything.

**Decision:**
- Harness `0.3.0-bench` (versionCode 3), staging only, `app/` untouched.
  `ClassicalCore.java` copied from the verified reference (identical lines
  plus the `com.shubh.benchharness` package line, diff count 0); new
  `ClassicalBench.java`; asset `classical-golden-v1.txt` (1,808,428 B,
  SHA-256 `0aeb538bbd42743d6a21cee124278fbad97b30705c1c4d905363c738a3ea7e13`).
- Section 8 runs after `upscale2x` with its own try/catch (`classicalError`);
  `bench-results.json` is now also written right after `upscale2x`. Inside
  `ClassicalBench`, three sub-blocks each have their own try/catch
  (`CLASSICAL-ERROR ...`):
  1. **Golden parity on ART** — byte-tokenizer parses the bundled golden file
     and runs all 14 cases (2 deblock, 6 sharpen, 3 skin incl. expected mask,
     vignette, contrast, grain with injected noise plane); tolerances 0.02 u8
     (deblock/sharpen/skin) / 0.01 u8 (lens); 0 skin-mask mismatches required.
     Key `classical.golden`.
  2. **8 self-tests** — same checks as `ClassicalCheck` (amount-0 identity,
     constant-plane guided filter, skin no-skin identity, deblock smooth
     gradient / strong edge safety, clamp5 ≤0.02 u8 vs naive ≥1 u8 overshoot,
     zero-parameter identities, skin-mask classification). Key
     `classical.selfTests`.
  3. **ART timing sanity** (single-threaded, synthetic) — primary 1280×960
     (1.2288 MP, 8 ops, 2 warm-up + 3 runs median) and scaling 1600×1200
     (1.920 MP, deblock / sharpen clamp5 / skin, 1 warm-up + 2 runs); reports
     `msMedian`, `msPerMP`, `linear20MPProjectionSec` (explicitly a **linear
     projection, not a measured 20 MP run**). Key `classical.timings`.
- **Build/verification (no phone run):**
  - Build `BUILD SUCCESSFUL in 17s` (`logs\bench-harness-build-4.log`).
  - Debug APK: 120,672,434 B (115.08 MiB), SHA-256
    `b5fdecf31c4c3556d3766bcf1795aea1aa8fff0318652d1be6959962ad7abe10`.
  - R8 release APK: **117,629,571 B (112.18 MiB)**, SHA-256
    `007778d82191b3958603a279ff67f3d97402fadabb083d3bdb2118b484502d57`
    (+515,848 B over v0.2.0; deflated golden asset 499,329 B, DEX 104,596 B vs
    85,660 B); v2-signed with the staging debug key, `arm64-v8a` only.
  - Both APKs: **zero permissions**; manifest `INTERNET` / `NETWORK_STATE` /
    `onnxruntime` hits = 0; all 4 bundled assets match staged SHA-256; R8 DEX
    retains `classical-golden-v1.txt`, `CLASSICAL-GOLDEN`,
    `clamp5NoLocalOvershoot` (helper class names obfuscated as expected).
  - Size math: **32,370,429 B (~30.87 MiB)** left under the 150 MB cap.
    `SCOPE-ADDITIONS-RESEARCH.md` budget table/§5 corrected from the old "not
    yet built" size-sum row to the actual v0.2.0/v0.3.0 release harness sizes.
- **Desktop shim pre-check (2026-12-21):** because `ClassicalBench` is Android
  code (assets/Log/org.json), its unmodified source was compiled against tiny
  desktop stubs (`tools\classical_bench_shim\src`: `android.content.Context`/
  `AssetManager`, `android.util.Log`, `BenchUtil.LogSink`/`fmt`/`vm`, minimal
  `org.json`) together with the real `ClassicalCore.java`, and run on JVM 17
  with the real 1.8 MB golden asset. Result: **`golden` 14/14 PASS** (max
  0.000124 u8, 0 mask mismatches, `parseRunMs=322`), **`selfTests` 8/8 PASS**
  (clamp5 0.0000 vs naive 41.122 u8), no `goldenError`/`selfTestsError`/
  `timingsError`. Shim timings (PC only, sanity): primary 1280×960 ms/MP —
  deblock 22.0, sharpen a40/a80 clamp5 301.0/301.3, a80 naive 210.2, skin 0.35
  88.9, vignette 0.15 129.9, grain 1.2 7.3, contrast 0.5 136.5; scaling
  1600×1200 ms/MP — deblock 20.9, sharpen a80 clamp5 305.0, skin 92.9. This
  validates the parser, case dispatch, self-test assertions and JSON assembly
  without a phone; it does not test ART, R8-minified runtime, Android asset
  loading or device timing.
- **Not claimed:** no ART golden/self-test result or device timing exists yet;
  timings on the phone could be much slower than the PC JVM reference, and the
  20 MP projection is not a measured export. RNG/seeding policy for grain,
  Kotlin/Android port, fused/parallel/GPU optimization and real Nikon photos
  all remain open and gated.

**Recorded:** `NikonAIStudio-staging\bench-harness\app\src\main\java\com\shubh\benchharness\ClassicalBench.java`,
`ClassicalCore.java`, asset `classical-golden-v1.txt`, `MainActivity.java`
(section 8), `app\build.gradle.kts` (versionCode 3), `tools\run_bench_harness.ps1`
(comment); `tools\classical_bench_shim\` (src + README); `bench-harness\README.md`;
`docs\DETAIL-FINISHING-PROTOTYPE.md` §8, `SCOPE-ADDITIONS-RESEARCH.md`
§2/§3b/§5/§6, `models\README.md`; logs
`bench-harness-build-4.log`, `bench-harness-verify-3.log`,
`classical-bench-shim.json`, `classical-bench-shim.log`,
`classical-bench-shim-console.log`; project `docs\STATUS.md`, `docs\ROADMAP.md`.

**Revisit if:** the S25 Ultra connects (run `run_bench_harness.ps1` v0.3.0;
expect `classical.golden.allPass=true` 14/14 + `classical.selfTests.allPass=true`
8/8; inspect ART `msPerMP`/projection vs the ≤15 s export budget), the
classical section errors/OOMs on device, or the phase gate opens (use these
golden vectors for the Kotlin port parity tests).

---

## 2026-12-21 - Grain RNG/seeding policy: counter-based SplitMix64 + 4-uniform CLT, skin-masked, tile-exact (staging only)

**Context:** The classical prototype passed `filmGrain` an injected NumPy
noise plane, so the production grain RNG/seed policy was still open. Grain runs
at 20 MP export time, must be deterministic across preview/export and JVM/ART,
must not depend on tile/thread order, and must add zero texture on skin
("no artificial skin texture added"). The S25 Ultra is connected only as
MTP + Modem (USB debugging not active), so no phone work was possible.

**Options considered:**
1. Stateful PRNG seeded per tile or per pass - output depends on tile split and
   traversal order; preview/export drift. Rejected.
2. True Gaussian via Box-Muller/`Math.log`/`cos` - transcendental functions can
   differ by 1 ulp between JVM and ART; slower. Rejected for the reference.
3. Counter-based SplitMix64 hash of `(x, y, seed)` + 4 XOR-domain uniform
   streams + 4-uniform CLT (variance 1, bounded +-sqrt(12), excess kurtosis
   -0.3) - chosen: integer/float-only, stateless, bit-reproducible, no plane
   needed for tiled export.

**Decision:**
- New staging reference `tools\classical_check\ClassicalGrain.java`; default
  seed `SEED_V1 = 0x4E494B4F4E5F4752` ("NIKON_GR"); per-image seed optional,
  preview and export must share it.
- `filmGrainTiled` uses global pixel coordinates; `filmGrainMasked`/tiled
  multiply the grain delta by `(1 - skinMask)` (mask=1 -> exactly zero change;
  mask=0/null -> bit-identical to frozen `ClassicalCore.filmGrain`).
- Independent numpy mirror `tools\make_grain_golden.py` ->
  `logs\classical-grain-golden-v1.txt` (121,284 B, 4 cases, SHA-256
  `7ffb60a570ba196ac4ba20ae76d349a4bdd5305674a45bac3ca0e4410822f7b4`);
  verifier `GrainCheck.java`.
- Results (JVM 17, staging only): golden **4/4 PASS** (max noise diff
  0.00000006, max grain diff 0.000053 u8); self-tests **10/10 PASS** (tiling
  tiles 1/7/16/37/64/4096 bit-exact with/without mask; distribution on
  256x256 mean 0.0032, std 1.0006, min -3.223, max 3.158, excess kurtosis
  -0.2954, lag-1 -0.0021/-0.0011; mask=1 region 0/192 changed vs non-skin
  216/216 and feather 552/552).
- PC JVM timing sanity (1280x960 single-thread, 2 warm-up + 3 median; NOT
  ART, NOT 20 MP): noise plane 8.62 ms (7.01 ms/MP; 4.69 MiB plane), apply
  with plane 17.84 ms (14.52 ms/MP), tiled 256 on-the-fly 26.85 ms
  (21.85 ms/MP, linear 20 MP projection 0.44 s), tiled+mask 25.12 ms
  (20.45 ms/MP, 0.41 s). Tiled(256) equals plane output bit-exactly.
- Preview note: a downscaled preview (<=2048 px) has different pixel
  coordinates -> statistically similar grain, not pixel-identical; how preview
  displays grain is still a product decision.

**Not claimed:** no ART/phone parity or timing, no 20 MP measurement, no
Kotlin/Android implementation, no real Nikon photos, no `app/` change, gate
unchanged. Preview-display policy, fused/parallel optimization, Kotlin port
and phone verification remain open/gated.

**Recorded:** `NikonAIStudio-staging\tools\classical_check\ClassicalGrain.java`,
`GrainCheck.java`, `tools\make_grain_golden.py`; logs
`classical-grain-golden-v1.txt`, `classical-grain-golden-meta.json`,
`classical-grain-check.json` (+ `.log`, `-console.log`), `make-grain-golden.log`;
staging docs `DETAIL-FINISHING-PROTOTYPE.md` §8b,
`SCOPE-ADDITIONS-RESEARCH.md` §3b, `models\README.md`; project `STATUS.md`,
`ROADMAP.md`.

**Revisit if:** the harness/phone is updated to verify ART parity for
`ClassicalGrain`, a real Nikon grain amount/seed policy is chosen, a reviewer
wants true-Gaussian tails instead of bounded CLT-4, or the Kotlin detail engine
port begins.

---

## 2026-12-21 - Staging benchmark harness v0.4.0: deterministic grain golden + self-tests + ART timing (staging only)

**Context:** The deterministic grain policy (`ClassicalGrain`, 2026-12-21) was
verified only on the desktop JVM; bench-harness v0.3.0 bundled `ClassicalCore`
+ the 14-case classical golden, but grain was not in the harness, so no ART
parity or timing could be collected on the phone. The Galaxy S25 Ultra is
connected at most as MTP + Modem (no ADB interface; re-checked 2026-12-21
11:43, phone disconnected, `adb devices -l` empty), so no phone run was
possible.

**Decision:** extend section 8 `classical` in the staging bench-harness to
v0.4.0 (versionCode 4, `0.4.0-bench`) with three isolated sub-blocks after
`timings`:
- `grainGolden` - parses bundled `classical-grain-golden-v1.txt` (121,284 B,
  SHA-256 `7ffb60a570ba196ac4ba20ae76d349a4bdd5305674a45bac3ca0e4410822f7b4`)
  and runs all 4 cases on ART (noise 37x29 / 64x48, grain 40x24 sigma 1.2
  masked/unmasked; tolerance 0.0001 noise / 0.01 u8 grain; each grain case also
  checks `filmGrainTiled(tile=7)` is bit-identical to full-plane output).
- `grainSelfTests` - 10 checks ported from `GrainCheck.java` (determinism, seed
  change, tiling 1/7/16/37/64/4096 with/without mask, sigma=0, mask=1 zero
  grain, mask=0/null == `ClassicalCore.filmGrain`, linear attenuation,
  distribution 256x256, skin/non-skin/feather behaviour, uniform range/mean).
- `grainTimings` - 320x240 masked tiled-256 vs plane equivalence check, then
  1280x960 single-thread 2 warm-up + 3 timed runs (median) for
  `noisePlaneGen`, `grainApplyPlaneNoMask`, `grainTiledNoMask_tile256`,
  `grainTiledMasked_tile256` with `msPerMP` and a clearly-labelled linear
  `linear20MPProjectionSec` (not a 20 MP measurement).
New harness file `ClassicalGrain.java` is the staging reference + package line
(149 vs 147 lines); `ClassicalCore.java` unchanged; runner timeout stays 25
min.

**Results (staging only):**
- Desktop shim pre-check of the exact v0.4.0 glue (JVM 17,
  `tools\classical_bench_shim\`): old golden 14/14 (max 0.000124 u8,
  `parseRunMs=165`), old self-tests 8/8; `grainGolden` 4/4 (`parseRunMs=24`,
  max noise diff 0.00000006, max grain diff 0.000053406 u8, both
  `tiledEqualsFull=true`); `grainSelfTests` 10/10; `tiled256EqualsPlaneMasked`
  = true; no `*Error` keys. Shim grain timing sanity (PC only, 1280x960):
  noise plane 10.06 ms (8.19 ms/MP), plane apply no-mask 10.61 ms
  (8.63 ms/MP), tiled 256 no-mask 19.65 ms (15.99 ms/MP, linear 20 MP 0.32 s),
  tiled 256 masked 21.59 ms (17.57 ms/MP, 0.35 s). Evidence
  `logs\classical-bench-shim-v040.json` (+ `.log`, `-console.log`).
- Build `logs\bench-harness-build-5.log`: BUILD SUCCESSFUL in 1m 10s (80
  tasks). Debug APK 120,738,816 B (115.15 MiB), SHA-256
  `a1d8f57a91561cf0a109bfff6d77b1ad515e58937ffea8b5a570dd23afeb2612`.
  R8 release APK 117,691,097 B (112.24 MiB), SHA-256
  `6e7a8f145d7b86f6e6b6eb1bbcde707e573080abea824760c5c4ec0f7898dffa`
  (+61,526 B vs v0.3.0), v2-signed (staging debug key), `arm64-v8a` only.
- Offline checks (`logs\bench-harness-verify-4.log`): zero permissions on both
  APKs, manifest INTERNET / NETWORK_STATE / onnxruntime hits = 0, badging
  versionCode 4 / `0.4.0-bench`, minSdk 34, targetSdk 37; all 5 assets match
  staged SHA-256; release DEX 115,764 B (v0.3.0 104,596 B) contains the grain
  asset/string keys.
- Size math: release harness 117.69 MB -> 32,308,903 B (~30.81 MiB) left under
  the 150 MB cap.

**Not claimed:** no ART/phone result, R8-minified runtime check, Android asset
loading check, `VmHWM` or device timing exists yet; PC shim results are glue
and parser checks only. No `app/` change; gate unchanged. Android 20 MP timing
still requires optimization and real Nikon photos.

**Recorded:** `NikonAIStudio-staging\bench-harness\app\src\main\java\com\shubh\benchharness\ClassicalGrain.java`,
`ClassicalBench.java` (grain sub-blocks + helpers), `MainActivity.java`
(harness string 0.4.0), `app\build.gradle.kts` (versionCode 4);
`app\src\main\assets\classical-grain-golden-v1.txt`; `tools\run_bench_harness.ps1` (comment); `bench-harness\README.md` (v0.4.0 section),
`tools\classical_bench_shim\README.md`; logs `bench-harness-build-5.log`,
`bench-harness-verify-4.log`, `classical-bench-shim-v040.json` (+ `.log`,
`-console.log`); staging docs `DETAIL-FINISHING-PROTOTYPE.md` §8,
`SCOPE-ADDITIONS-RESEARCH.md` §2/§3b/§5, `models\README.md`; project `STATUS.md`,
`ROADMAP.md`.

**Revisit if:** a phone ADB connection becomes available (run the harness and
replace PC expectations with ART results), the grain preview-display policy
changes the golden, or real Nikon photos require a different grain amplitude /
seed policy.


---

## 2026-12-21 - 20.7 MP classical export feasibility: strip-streaming + parallel prototype (staging only)

**Context:** The classical detail/finishing reference (`ClassicalCore` +
`ClassicalGrain`) is full-frame float RGB (12 B/px → 248 MB per buffer at
20.7 MP) and single-threaded. PC JVM timings extrapolated to seconds per
filter at 20 MP, so the non-AI full-res export budget (20 MP ≤ 15 s, ~400 MB
peak process memory) was unproven even as a PC sanity check. The S25 Ultra has
no ADB interface (re-checked 2026-12-21 12:10: `adb devices -l` empty, no
present Samsung/ADB PnP device, phone disconnected), so no phone run was
possible.

**Options considered:**
1. Wait for the phone/phase gate and tune the full-frame reference later —
   leaves the 20 MP memory/time feasibility unknown.
2. Optimise the full-frame code in place (fuse passes, parallel loops) — still
   needs 248 MB float RGB plus temporaries, exceeding the ~400 MB process
   target before Bitmap/UI/JPEG overhead.
3. Strip-streaming + fixed thread pool (chosen): process horizontal output
   strips with the halo each stage needs, ping-ponging two 8-bit ARGB buffers,
   reusing the frozen `ClassicalCore` ops on padded strip windows.

**Decision / prototype (staging only, PC JVM 17, no `app/` change):**
- `NikonAIStudio-staging\tools\classical_check\ClassicalStream.java`:
  `chain(ops, src, dst, w, h, stripRows, pool)` with `detail` = deblock +
  sharpen (amount 80, clamp5, threshold 0.6) + skin (0.35, r 4, eps 0.04);
  `finishing` = vignette 0.15 + masked grain 1.2 (`SEED_V1`) + contrast 0.5;
  `all` = six ops. Halos: deblock ±2 rows on a 16-px-aligned window (8/16
  block phases preserved), sharpen ±2, skin ±8 (= 2·r), masked grain ±2 for
  the feathered skin mask. Stages read/write 8-bit ARGB (round + clamp; the
  reference chain quantises identically between stages). Only two full-image
  ARGB buffers + per-strip float working sets are live.
- `StreamCheck.java` + `tools\classical_check\README.md`: parity against the
  full-frame reference chain on a synthetic 256×176 image — 10 sets (7 single
  ops + 3 chains) × strip rows {1, 7, 16, 32, 64, 4096} × threads {1, 4} =
  **120/120 PASS, all 120 bit-exact** (maxDiff 0 u8, 0 differing
  channels/pixels; reference deterministic). Strict sets must be bit-exact;
  skin/masked-grain sets allow ≤1 u8 on ≤n/1000 px as a float-rounding safety
  net (none needed).
- **20.67 MP benchmark** (synthetic 5568×3712, shared 4-core/8-thread
  i5-10300H-class laptop, PC JVM 17 only, warm-up 1 + 2 timed runs median,
  stripRows 16, run completed under `-Xmx384m`; 159 MB live heap after GC;
  two ARGB buffers 78.8 MB each):
  - detail: 1t 15,448.6 ms | 2t 9,778.3 | 4t 6,623.0 | 8t 5,423.5
  - finishing: 1t 12,100.6 | 2t 6,195.2 | 4t 3,598.8 | 8t 2,415.1
  - all: 1t 27,295.9 | 2t 15,245.7 | 4t 9,791.3 | 8t 7,783.5
  - strip-height sensitivity (all, 4t): 8/16/32/64 rows = 11,295.2 / 9,668.2
    / 9,352.9 / 8,523.6 ms (larger strips cut task overhead, raise per-worker
    peak memory).
  - per-op medians (stripRows 16, 1t → 4t): deblock 2,396.6 → 1,412.4 ms;
    sharpen 8,844.7 → 2,581.0; skin 4,687.0 → 2,066.4; vignette 4,981.0 →
    1,289.1; masked grain 1,824.2 → 584.6; unmasked grain 756.2 → 202.7;
    contrast 5,120.2 → 1,756.4.
- Evidence: `logs\classical-stream-check.json` (21,800 B, SHA-256
  `916e89cfcd7599ccaf78dde37a3391404d6635cd2fc7aa5780d05913d7ea37a3`), `.log`,
  `-console.log`; staging docs `docs\DETAIL-FINISHING-PROTOTYPE.md` §8c/§9,
  `docs\SCOPE-ADDITIONS-RESEARCH.md` §3b, `models\README.md`.

**Not claimed:** PC JVM only, synthetic input, no ART/Android, no JPEG encode
or Bitmap decode/I/O, no real-photo content, no thermal/cancellation test; it
does not prove the phone 20 MP ≤ 15 s budget or the ~400 MB process peak (the
benchmark is JVM heap, not process RSS). Single-thread misses ≤ 15 s even on
PC; 4-thread strip streaming fits only on PC. A leaner/fused Kotlin port,
memory/speed tuning (bigger strips, fusion, parallel deblock/sharpen rows),
ART measurement on the S25 Ultra and possibly AGSL/GPU remain required. No
`app/` change; Phase 2 gate unchanged.

**Recorded:** `NikonAIStudio-staging\tools\classical_check\ClassicalStream.java`,
`StreamCheck.java`, `README.md`, `tools\classical_check\out\`, logs
`classical-stream-check.json` (+ `.log`, `-console.log`); staging docs
`docs\DETAIL-FINISHING-PROTOTYPE.md` §8c/§9,
`docs\SCOPE-ADDITIONS-RESEARCH.md` §3b, `models\README.md`; project
`docs\STATUS.md`, `docs\ROADMAP.md`.

**Revisit if:** the phone connects (Phase 1 proof + harness v0.4.0 first), or
when implementing the Kotlin detail/finishing engine once the phase gate opens
(use the `ClassicalStream` parity cases + strip timings as the baseline), or
if 20 MP export budgets require GPU/AGSL or fused passes.


---

## 2026-12-21 - Bench-harness v0.5.0: 20.7 MP strip-streaming parity + measured synthetic timing (staging only)

**Context:** The 20.7 MP strip-streaming prototype (`ClassicalStream` /
`StreamCheck`) proved 120/120 bit-exact parity and fit a synthetic 20.67 MP run
into a 384 MB PC JVM heap, but it lived only in `tools\classical_check`. The
phone was still absent on 2026-12-21/22 (no ADB interface, `adb devices -l`
empty), so the next useful step was to put the same chain into the staging
bench-harness and pre-check the exact Android glue on the desktop before the
first phone session.

**Decision:** Bundle `ClassicalStream.java` in `bench-harness 0.5.0-bench`
(versionCode 5) as two isolated section-8 sub-blocks:
- `streamParity`: 10 op/chain sets × strip rows {1, 7, 16, 32, 64, 4096} ×
  threads {1, 4} on a synthetic 256×176 image (120 cases) against the
  full-frame reference chain; strict sets must be bit-exact, sets containing
  skin or masked grain allow ≤1 u8 on ≤max(2, n/1000) px.
- `streamTimings`: one measured run per thread count ({1, 4, 8} on an 8-core
  device) of chain `all` on synthetic 5568×3712 (20.668 MP), stripRows 16,
  after a 512×512 JIT warm-up; two caller-provided ARGB buffers (78.84 MiB
  each); records `ms`, `msPerMP`, `within15sBudget`, `ratioTo15sBudget`,
  `maxHeapMB`, `vmRssKB`.
Each sub-block has its own try/catch (`CLASSICAL-ERROR stream...`, keys
`streamParityError` / `streamTimingsError`); the runner timeout stays 25 min.
`MainActivity` harness string is `0.5.0`; `app\build.gradle.kts` versionCode 5 /
`0.5.0-bench`; runner comment updated. No `app/` change.

**Desktop shim pre-check (JVM 17, `-Xmx512m`, staging only):** the exact
harness `ClassicalCore` + `ClassicalGrain` + `ClassicalStream` +
`ClassicalBench` compiled against the tiny stubs and run with the real assets:
- golden **14/14** (max 0.000124 u8), selfTests **8/8**;
- grainGolden **4/4**, grainSelfTests **10/10**;
- streamParity **120/120 PASS, 120/120 bit-exact** (maxDiff 0, 0 differing
  pixels, reference deterministic; 1,715.9 ms);
- 20.67 MP `all` chain: 1 thread **17,828.2 ms** (1.19× the 15 s budget,
  miss), 4 threads **7,018.9 ms** (0.47×, fit), 8 threads **7,828.9 ms**
  (0.52×, fit); maxHeapMB 512; no `*Error` keys.
- Evidence: `logs\classical-bench-shim-v050.json` (21,398 B) and `.log`
  (6,781 B).

**Build/APK evidence (staging):** build `logs\bench-harness-build-6.log` →
BUILD SUCCESSFUL in 51s (80 tasks). Debug APK 120,771,584 B, SHA-256
`73b08179624da99b94d007a0915dbfda9de7f7573fb3d68069306a2e0cf5c13d`; R8 release
APK **117,691,097 B (112.24 MiB)**, SHA-256
`58024bed42e2913155bed9e8aa9a003e55a4e9ec13191767da78d60225951f64`,
v2-signed with the staging debug key, `arm64-v8a` only, both verify
(`logs\bench-harness-verify-5.log`). `aapt2 dump permissions` → **zero
permissions**; manifest `INTERNET` / `NETWORK_STATE` / `onnxruntime` /
`TelemetryInitializer` hits = 0; badging versionCode 5 / `0.5.0-bench`,
minSdk 34, targetSdk 37; all 5 assets match staged files; release DEX
127,344 B contains `streamParity`, `streamTimings`, `stripRows`,
`bitExactCount`, `0.5.0` (class names obfuscated by R8). Size math:
**39,595,303 B (~37.76 MiB)** left under the 150 MB cap.

**Not claimed:** PC JVM shim only, synthetic content, no ART/Android, no R8
runtime execution, no JPEG encode/Bitmap decode/I/O/UI, no real-photo content,
no thermal/cancellation test; it does not prove the phone 20 MP ≤ 15 s budget
or the ~400 MB process peak (shim heap is not process RSS). The phone session
must still measure `streamParity` / `streamTimings` on the S25 Ultra together
with the existing classical/grain sub-blocks, and the production engine still
needs a leaner/fused Kotlin port and device measurement. No `app/` change;
Phase 2 gate unchanged.

**Recorded:** `NikonAIStudio-staging\bench-harness\app\src\main\java\com\shubh\benchharness\ClassicalStream.java`,
`ClassicalBench.java`, `MainActivity.java`, `app\build.gradle.kts`,
`tools\run_bench_harness.ps1`, `tools\classical_bench_shim\src` + `README.md`,
`logs\bench-harness-build-6.log`, `logs\bench-harness-verify-5.log`,
`logs\classical-bench-shim-v050.json` (+ `.log`); staging docs
`bench-harness\README.md` (v0.5.0 section),
`docs\DETAIL-FINISHING-PROTOTYPE.md` §8c/§9,
`docs\SCOPE-ADDITIONS-RESEARCH.md` §3b, `models\README.md`; project
`docs\STATUS.md`, `docs\ROADMAP.md`.

**Revisit if:** the phone connects (run harness v0.5.0 after Phase 1 proof),
or when implementing the Kotlin detail/finishing engine once the phase gate
opens (use the `streamParity` cases + `streamTimings` numbers as the baseline),
or if 20 MP export budgets require GPU/AGSL or fused passes.


---

## 2026-12-22 - Downscaled-preview grain display sigma law (PC study + reference, staging only)

**Context:** The deterministic export grain policy (2026-12-21 entry) left the
downscaled-preview display policy open. A ≤2048 px preview has different pixel
coordinates, so grain cannot be pixel-identical. Keeping export sigma at
preview resolution makes grain look ~scale× too strong; plain continuous
σ/s scaling gets erased by 8-bit rounding at high downscale. Once the harness
v0.5.0 was built (phone still absent at 2026-12-22 11:57; `adb devices -l`
empty, no present Samsung/ADB device), a real preview proxy was needed at
reference level without touching `app/`.

**Study:** `tools\eval_grain_preview.py` + `tools\eval_grain_preview_policy.py`
(PC numpy, staging only): 5 public non-Nikon stills (Obama 2687×3356; RNI15
Audrey 700×480, Flowers 500×375, Window 400×400, Singer 300×480) × preview
long edges 180–2048 (clamped) × BOX/BILINEAR/LANCZOS = **48 cases**, export
sigma 1.2. Target = `uint8(downscale(full-res grained export)) -
uint8(downscale(full-res ungrained export))`; candidate = grain added at
preview resolution to downscaled base with preview-resolution YCbCr skin mask
(`boxMean r=2` feather), same seed, non-skin pixels only, `floor(x+0.5)` 8-bit
rounding. RNG vector mirror equals the scalar helper exactly on both check
planes (max diff 0).

**Decision:** Adopt the reference law `sigma_preview = exportSigma * s^-0.55`
for `s = sourceLongEdge / previewLongEdge > 1`, identity when preview ≥
source (never upscale-grain). `ClassicalGrain.PREVIEW_SIGMA_EXPONENT = 0.55`
and `ClassicalGrain.previewSigma(...)` validate finite non-negative sigma and
long edges ≥1. Same seed (`SEED_V1` by default) and preview-resolution skin
mask remain mandatory; skin-core pixels still get zero grain. Preview
downscaling should be area/Lanczos-like; BILINEAR-target cases run lower and
are not the calibration baseline.

**Numbers (RMS ratio candidate/target on non-skin, 48 cases):**
- naive σ: mean 1.539, range 1.00–2.45, 10/48 within ±20%, mean abs log 0.403;
- σ/s: mean 0.870, range 0.12–1.38, 34/48 within ±20% but collapses at high
  scale (Obama 480×600 = 0.12×) because sub-0.5 deltas round away; mean abs
  log 0.288;
- grid-best sigma averages 1.30× (box) / 1.25× (Lanczos) / 1.06× (bilinear)
  the σ/s prediction;
- sqrt (p=0.50): mean 1.152, mean abs log 0.138, 31/48 within ±20%;
- **chosen p=0.55:** mean 1.119, mean abs log 0.121, 33/48 within ±20%,
  42/48 within ±30%, range 0.85–1.44 overall; BOX mean 1.031, LANCZOS 1.070,
  BILINEAR 1.258; BOX+LANCZOS 32/32 within ±25% (range 0.849–1.239, 29/32
  within ±20%);
- p=0.60 gave box 1.001 / Lanczos 1.039 / bilinear 1.223, mean abs log 0.115,
  but under-scales the highest preview (Obama 600 box/Lanczos ~0.75). p=0.55
  keeps box+Lanczos all within ±25% and is the chosen simple exponent.

**Reference verification:** `GrainCheck` recompiled clean with
`-Xlint:all`; golden **4/4**, self-tests **11/11** (new
`preview_sigma_policy`: 3356→2048 = 0.9145567, 3356→600 = 0.4655458,
1000→500 = 0.8196242, identity/upscale = 1.2, zero = 0.0, invalid inputs
rejected), overallPass=true. Evidence:
`logs\grain-preview-policy-pc-eval.json` (174,219 B, SHA-256
`7487c3fec70bbc3e3105f6264a12dc6be2337678bc97d599bfe15bca50cb41b6`),
`logs\grain-preview-policy-fit.json` (164,363 B, SHA-256
`efc24937ad0994767454dbc4334fe5bd9a20363cdf29863c7e206ac0adf9d781`),
`logs\classical-grain-check.json` (4,134 B, SHA-256
`2f0a05b1bc4ff92d389feea37c9bfeb055b9b6e9f06c8fefb6e03bb2f339b811`) + `.log`s.

**Not claimed:** PC numpy amplitude statistics only; 5 non-Nikon stills; single
export sigma 1.2; no Kotlin/Android preview pipeline, Bitmap decode/resample/
display gamma, ART/phone timing, or real Nikon visual verdict. Low export-sigma
slider values, bilinear preview resampling and the final lens-finishing
preset/UI are open. No `app/` change; Phase 2 gate unchanged. The already-built
staging harness v0.5.0 APK bundles the earlier `ClassicalGrain` snapshot without
`previewSigma` (grain self-tests remain 10/10) and was not rebuilt.

**Recorded:** `NikonAIStudio-staging\tools\eval_grain_preview.py`,
`tools\eval_grain_preview_policy.py`, `tools\classical_check\ClassicalGrain.java`,
`tools\classical_check\GrainCheck.java`, `tools\classical_check\README.md`,
`logs\grain-preview-policy-pc-eval.json` (+ `.log`),
`logs\grain-preview-policy-fit.json` (+ `.log`),
`logs\classical-grain-check.json` (+ `.log`);
`docs\DETAIL-FINISHING-PROTOTYPE.md` §8b/§8d/§9,
`docs\SCOPE-ADDITIONS-RESEARCH.md` §1/§3b, `models\README.md`; project
`docs\STATUS.md`, `docs\ROADMAP.md`.

**Revisit if:** the phone connects (run harness v0.5.0; preview law not yet in
that APK), or when implementing the Kotlin/Android preview/grain engine after
the phase gate (pin the Android preview resampler, test bilinear/low-sigma
presets, real Nikon photos), or if lens-finishing presets expose arbitrary
sigma values.

---

## 2026-12-22 - Adaptive preview grain exponent across export sigma (sweep + reference update, staging only)

**Context:** The earlier 2026-12-22 preview grain entry adopted a fixed exponent
`p=0.55` calibrated only at export σ=1.2, with low export-sigma values left
open. Since the phone is still absent (re-checked 2026-12-22 12:59; `adb
devices -l` / `adb mdns services` empty), the 48-case grid was extended across
export σ to 0.2–1.5 on the same 5 public non-Nikon stills, BOX+LANCZOS
calibration filters, 16 preview long edges 180–2048 → **224 cases**.

**Finding:** fixed p>0 collapses low-σ preview grain. At σ=0.2, 20/32
candidates change zero preview pixels while the downscaled export target still
has RMS 0.031–0.074 (ratio 0.0); fixed p=0.55 overall mean 0.802, 22 zero-ratio
cases, 139/224 within ±20%. At σ=0.4 two candidates remain zero (Obama
480×600). The integer preview grid only changes when |grain delta| ≥ 0.5,
whereas the downscaled export can flip rounded values from sub-0.5 averaged
deltas; extra downscale collapses preview grain toward zero, so the best
preview σ at σ≤0.30 is identity. Exploratory best-sigma sweeps on Obama
1640×2048 / 480×600 and Audrey 320×219 (box filter) imply the optimal exponent
rises from ≈0 at σ≤0.3 to ≈0.5–0.65 at σ=1.2 and ≈0.6–0.75 at σ=1.5.

**Decision:** Replace the fixed exponent for general export σ with the adaptive
reference law:
`p(σ) = clamp(0.60 × (σ − 0.30), 0, 0.75)`,
`sigma_preview = σ / s^p(σ)` for `s = sourceLongEdge / previewLongEdge > 1`,
identity at `s ≤ 1` or `σ = 0`; for `σ ≤ 0.30`, `p = 0` so preview sigma equals
export sigma even when downscaled. `p(1.2)=0.54` (effectively the previous
0.55), `p(1.5)=0.72`, cap 0.75 (reached at σ=1.55). Reference API:
`ClassicalGrain.PREVIEW_EXPONENT_SLOPE = 0.60`,
`PREVIEW_EXPONENT_SIGMA0 = 0.30`, `PREVIEW_EXPONENT_MAX = 0.75`,
`previewExponent(double)` and `previewSigma(...)`; same seed and
preview-resolution skin mask remain mandatory. `PREVIEW_SIGMA_EXPONENT` from
the earlier entry is removed. BILINEAR remains off-law (excluded from the
sweep; mean 1.258× at σ=1.2 in the earlier study); the preview resampler
should be area/Lanczos-like.

**Numbers (224 cases, non-skin RMS ratio candidate/downscaled export target):**
- Chosen adaptive law: mean 1.023, median 1.015, mean abs log 0.076,
  200/224 (89.3%) within ±20%, 223/224 (99.6%) within ±30%, range 0.716–1.352,
  zero-ratio 0/224. Per-σ means at 0.2/0.4/0.6/0.8/1.0/1.2/1.5:
  0.976 / 0.981 / 1.016 / 1.048 / 1.062 / 1.056 / 1.020.
- Cases outside ±25% (5/224): Obama 480×600 σ=1.5 (box 0.716 / Lanczos
  0.727) and Flowers 200×150 box at σ=0.8/0.4/0.2 (1.257 / 1.273 / 1.352;
  target RMS only 0.038 at σ=0.2); only the last is outside ±30%.
- Alternatives: slope 0.55/σ0 0.30/cap 0.80 mean 1.039, abs log 0.082,
  201/224 within ±20%; slope 0.60/σ0 0.25/cap 0.80 mean 1.005, abs log 0.076,
  205/224 within ±20% but worse high-σ tail (Obama 600 σ=1.5 = 0.659 vs 0.716).
  Chosen 0.60/0.30/0.75 for flattest per-σ means and best high-σ tail.
- Baselines: naive mean 1.253, abs log 0.231, 116/224 within ±20%; scaled σ/s
  mean 0.595, 36 zero-ratio cases, 96/224 within ±20%; fixed p=0.55 mean
  0.802, 22 zero-ratio cases, 139/224 within ±20%; fixed p=0.60 mean 0.775,
  22 zero-ratio cases, 136/224 within ±20%.
- At default σ=1.2 adaptive BOX/LANCZOS 32 cases: mean 1.056, 29/32 within
  ±20%, 32/32 within ±30%, range 0.870–1.242 (fixed p=0.55: mean 1.050,
  29/32, range 0.849–1.239). The earlier 48-case σ=1.2 study remains the
  default-sigma baseline (all 48 mean 1.119, abs log 0.121; BOX/LANCZOS 32/32
  within ±25%; bilinear off-baseline 1.258×).

**Reference verification:** `javac -Xlint:all` clean; `GrainCheck` → golden
**4/4**, self-tests **11/11**, `overallPass=true`. Updated
`preview_sigma_policy` self-test: `previewExponent` = 0/0/0.06/0.54/0.72/0.75
at σ=0.2/0.3/0.4/1.2/1.5/2.0; `previewSigma` at σ=1.2 3356→2048 = 0.9190848,
3356→600 = 0.4736299, 1000→500 = 0.8253251; σ=0.2 identity = 0.2; σ=0.4
1000→500 = 0.3837056; identity/upscale = 1.2; zero = 0.0; invalid inputs
rejected. Evidence: `logs\grain-preview-sigma-sweep.json` (389,339 B, SHA-256
`068b81ae415d0d8ea40d8b7cb7e72ee450e916b5a78c7e833f8d549addc2885e`) and
`.log` (2,238 B, SHA-256
`2decc99449ba7f034b2cc91de881b64793ad413a192f3ea3bea4b50c3d5a085b`);
`logs\classical-grain-check.json` (4,246 B, SHA-256
`b43c0204432c548440bc2bad36180830e4acf16cee7ff4218b53c5bd0854ee8b`) and
`.log` (2,397 B, SHA-256
`8a693bd9bc3b02021a338e91c20249bfbc027ec67b4f0231cac65962b7713e8b`);
earlier 48-case evidence files unchanged.

**Not claimed:** PC numpy amplitude statistics only; 5 public non-Nikon stills;
synthetic preview grid; single seed; no Kotlin/Android preview pipeline,
Bitmap decode/resample/display gamma, ART/phone timing, or real Nikon
visual-quality verdict. The formula parameters were selected on and reported
against the same 224-case grid (no independent validation set); export σ
outside 0.2–1.5 is not validated (cap 0.75 is a guardrail); bilinear preview
downscaling remains off-law. No `app/` change; Phase 2 gate unchanged. The
already-built harness v0.5.0 APK bundles the earlier `ClassicalGrain` snapshot
(no `previewSigma`, grain self-tests 10/10) and was not rebuilt.

**Recorded:** `NikonAIStudio-staging\tools\eval_grain_preview_sigma_sweep.py`,
`tools\classical_check\ClassicalGrain.java`, `tools\classical_check\GrainCheck.java`,
`tools\classical_check\README.md`, `logs\grain-preview-sigma-sweep.json` (+ `.log`),
`logs\classical-grain-check.json` (+ `.log`); `docs\DETAIL-FINISHING-PROTOTYPE.md`
§8b/§8d/§8e/§9, `docs\SCOPE-ADDITIONS-RESEARCH.md` §1/§3b, `models\README.md`;
project `docs\STATUS.md`, `docs\ROADMAP.md`.

**Revisit if:** the phone connects and harness v0.5.0 is run (the adaptive law is
not in that APK), or when implementing the Kotlin/Android preview resampler/grain
engine after the gate (pin the Android resampler, validate bilinear and export
σ outside 0.2–1.5, test real Nikon photos), or if lens-finishing presets change
the grain slider range.


---

## 2026-12-22 - Preview grain resampler-sensitivity sweep: BILINEAR + BICUBIC (staging only; law unchanged)

**Context:** The adaptive preview grain law from the previous 2026-12-22 entry
was calibrated on BOX + LANCZOS downscale targets, with BILINEAR excluded as
off-law. Phone still absent (re-checked 2026-12-22 23:11; `adb devices -l` /
`adb mdns services` empty, no present Samsung/ADB USB device). To decide
whether the law needed resampler-specific handling, the two remaining PIL
filters were swept on the same 5 public non-Nikon stills, 16 preview long
edges 180–2048, export σ 0.2–1.5 → 224 cases (112 per filter).

**Finding:** BICUBIC is close to the adaptive law (mean 1.073, abs log 0.100,
96/112 within ±20%, 109/112 within ±30%, range 0.756–1.318). BILINEAR remains
off-law (mean 1.199, abs log 0.180, 57/112 within ±20%, 85/112 within ±30%,
range 0.820–1.497; per-σ means 1.13–1.27), consistent with a separable
triangle downscale carrying ≈1.22× more noise std than a box (Σw² ≈ 2/(3s) vs
1/s). Stronger adaptive slopes (0.80/0.90/1.00, cap 1.00) reduce BILINEAR mean
to 1.127/1.099/1.075 and ±20% to 74/79/79 of 112 but collapse at large scale
factors because preview grain drops below the 8-bit change threshold (Obama
480×600 s=5.59 σ=1.5: 0.346/0.284/0.260 vs 0.820 for the current law) and
cannot fix Flowers at s≈1–1.6.

**Decision:** Keep the adaptive reference law unchanged:
`p(σ)=clamp(0.60*(σ−0.30),0,0.75)`, `sigma_preview=σ/s^p(σ)` (identity at
s≤1 or σ≤0.30). Keep BILINEAR documented as off-law; pin the planned Android
preview resampler to an area/Lanczos-like path (or recalibrate on device) and
calibrate against the actual S25 Ultra resampler. No `ClassicalGrain` /
`GrainCheck` change; no `app/` change.

**Numbers:** BICUBIC adaptive A mean 1.073, abs log 0.100, 96/112 ±20%,
109/112 ±30%, range 0.756–1.318; baselines naive 1.317/0.266/53/112 ±20%,
scaled 0.632/0.487/51/112 ±20% with 18 zero-ratio. BILINEAR adaptive A mean
1.199, abs log 0.180, 57/112 ±20%, 85/112 ±30%, range 0.820–1.497; naive
1.469/0.354/31/112 ±20%, scaled 0.705/0.454/48/112 ±20% with 18 zero-ratio.
Combined 4-filter 448 cases (shared policies): naive mean 1.323, abs log
0.270, 200/448 ±20%; scaled mean 0.632, abs log 0.493, 72 zero-ratio,
195/448 ±20%; adaptive A mean 1.080, median 1.055, abs log 0.108, 353/448
(78.8%) ±20%, 417/448 (93.1%) ±30%, zero-ratio 0/448, range 0.716–1.497.
Candidate RMS helper self-check diff 0.000e+00 against `q_u8`.

**Evidence:** `logs\grain-preview-resampler-sweep.json` (317,745 B, SHA-256
`6047ad170059c2119f4f5a74feb14ad9eef9aa0884b04851ebb0bfd03af72836`), `.log`
(2,865 B, SHA-256
`e9025e1a3b240312fbf4df1827d36590d200662e8f8ac89c8cc4d6ae104c5283`);
script `tools\eval_grain_preview_resampler_sweep.py` (76.3 s). Companion
BOX+LANCZOS evidence from the previous entry unchanged.

**Not claimed:** PC numpy amplitude statistics only; 5 public non-Nikon stills;
synthetic preview grid; single seed; no Kotlin/Android preview pipeline, no
ImageDecoder/Skia resampler, no Bitmap decode/display gamma, no ART/phone
timing, no real-photo visual verdict. Image-level spread is systematic
(Flowers high for every filter, Obama 480×600 low at σ=1.5). Export σ outside
0.2–1.5 and an independent validation set remain open. Harness v0.5.0 snapshot
unchanged (no `previewSigma`, grain self-tests 10/10). No `app/` change;
Phase 2 gate unchanged.

**Recorded:** `NikonAIStudio-staging\tools\eval_grain_preview_resampler_sweep.py`,
`logs\grain-preview-resampler-sweep.json` (+ `.log`),
`docs\DETAIL-FINISHING-PROTOTYPE.md` §8b/§8e/§8f/§9,
`docs\SCOPE-ADDITIONS-RESEARCH.md` §3b, `models\README.md`,
`tools\classical_check\README.md`; project `docs\STATUS.md`, `docs\ROADMAP.md`.

**Revisit if:** the phone connects (harness v0.5.0 does not include
`previewSigma`), or when implementing the Android preview resampler/grain
engine after the gate (pin area/Lanczos-like resampling, measure the platform
`ImageDecoder` output, validate export σ outside 0.2–1.5 on real Nikon photos).
