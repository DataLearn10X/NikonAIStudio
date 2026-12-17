# Dependency inventory

**Audited:** 2026-12-17 (Phase 1)
**Scope:** app runtime + debug tooling + test dependencies declared in
`gradle/libs.versions.toml` and resolved by Gradle for Phase 1. No AI/ONNX/ML
libraries are present yet; Phase 2 adds ONNX Runtime only after its own
license/size/minSdk/date audit. Staged models remain outside `app/` and are not
dependencies.

## How this was measured

- Resolved artifacts were read from Gradle's `releaseRuntimeClasspath` (75
  artifacts) and `debugRuntimeClasspath` (2 additional debug-only artifacts)
  using `NikonAIStudio-staging\tools\list_resolved.gradle`.
- **Size** is the downloaded AAR/JAR file size in bytes, compared with the
  remote `Content-Length` on Google Maven / Maven Central (all matched).
- **minSdk** was read from each AAR's `AndroidManifest.xml`. Pure JARs have no
  Android minSdk (`n/a (JAR)`).
- **License** was read from each module's published POM. Every resolved
  runtime artifact in this audit is **Apache-2.0**.
- **Published (UTC)** is the artifact's HTTP `Last-Modified` date on Google
  Maven or Maven Central. It is the repository publication date, not
  necessarily the library's release-announcement date.

## Direct dependencies (declared in `gradle/libs.versions.toml`)

| Declaration | Resolved artifact(s) | Purpose | License | Artifact size | minSdk | Published (UTC) |
|---|---|---|---|---:|---:|---|
| `androidx.core:core-ktx:1.20.0` | `androidx.core:core-ktx:1.20.0` (AAR) | Kotlin extensions for AndroidX Core | Apache-2.0 | 5,538 B (5.4 KiB) | 24 | 2026-12-16 |
| `androidx.lifecycle:lifecycle-runtime-ktx:2.11.1` | `androidx.lifecycle:lifecycle-runtime-ktx-android:2.11.1` (AAR) | Lifecycle-aware coroutine scopes | Apache-2.0 | 5,166 B (5.0 KiB) | 23 | 2026-11-19 |
| `androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1` | `androidx.lifecycle:lifecycle-viewmodel-compose-android:2.11.1` (AAR) | `viewModel()` in Compose screens | Apache-2.0 | 83,664 B (81.7 KiB) | 23 | 2026-11-19 |
| `androidx.activity:activity-compose:1.13.0` | `androidx.activity:activity-compose:1.13.0` (AAR) | Compose `ComponentActivity` / `setContent` | Apache-2.0 | 144,321 B (140.9 KiB) | 23 | 2026-03-11 |
| `androidx.navigation:navigation-compose:2.10.2` | `navigation-compose-android:2.10.2`, `navigation-runtime-android:2.10.2`, `navigation-common-android:2.10.2` (AARs) | Home / Editor / Diagnostics navigation | Apache-2.0 | 177,391 B + 177,942 B + 350,078 B (705.4 KiB) | 24 | 2026-09-23 |
| `androidx.exifinterface:exifinterface:1.4.2` | `androidx.exifinterface:exifinterface:1.4.2` (AAR) | Read capture EXIF metadata from imports; write normalized EXIF on export | Apache-2.0 | 75,550 B (73.8 KiB) | 21 | 2025-12-03 |
| `androidx.room:room-runtime:2.8.5` | `room-runtime-android:2.8.5`, `room-common-jvm:2.8.5` | Persistent edit sessions + JSON operation history | Apache-2.0 | 572,156 B + 62,722 B (619.5 KiB) | 23 / JAR | 2026-09-09 |
| `androidx.room:room-ktx:2.8.5` | `androidx.room:room-ktx:2.8.5` (AAR) | Coroutine/Flow support for Room | Apache-2.0 | 6,061 B (5.9 KiB) | 23 | 2026-09-09 |
| `androidx.room:room-compiler:2.8.5` (**ksp**) | `androidx.room:room-compiler:2.8.5` (JAR) | Room code generation at build time (not in APK) | Apache-2.0 | 1,670,310 B (1.59 MiB) | n/a (JAR) | 2026-09-09 |
| `androidx.compose:compose-bom:2026.12.00` | `androidx.compose:compose-bom:2026.12.00` (BOM POM only) | Aligns Compose UI/Material versions | Apache-2.0 | 41,789 B (40.8 KiB) | n/a (BOM) | 2026-12-02 |
| `androidx.compose.ui:ui` | `androidx.compose.ui:ui-android:1.13.1` (AAR) | Core Compose UI runtime | Apache-2.0 | 4,152,476 B (3.96 MiB) | 24 | 2026-12-02 |
| `androidx.compose.ui:ui-graphics` | `androidx.compose.ui:ui-graphics-android:1.13.1` (AAR) | Compose graphics/color primitives | Apache-2.0 | 863,968 B (0.82 MiB) | 24 | 2026-12-02 |
| `androidx.compose.ui:ui-tooling-preview` | `androidx.compose.ui:ui-tooling-preview-android:1.13.1` (AAR) | Preview annotations/runtime | Apache-2.0 | 23,936 B (23.4 KiB) | 24 | 2026-12-02 |
| `androidx.compose.material3:material3` | `androidx.compose.material3:material3-android:1.5.0` (AAR) | Material 3 components and theming | Apache-2.0 | 4,771,450 B (4.55 MiB) | 24 | 2026-11-19 |
| `androidx.compose.ui:ui-tooling` (**debugImplementation**) | `ui-tooling-android:1.13.1` + `ui-tooling-data-android:1.13.1` (AAR) | Compose preview/Layout Inspector tooling (**not in release APK**) | Apache-2.0 | 209,968 B + 47,002 B (251.0 KiB) | 24 | 2026-12-02 |
| `junit:junit:4.13.2` (**testImplementation**) | `junit:junit:4.13.2` + `org.hamcrest:hamcrest-core:1.3` (JARs) | JVM unit tests only (**not in APK**) | JUnit: EPL-1.0; Hamcrest: BSD-3-Clause | 384,581 B + 45,024 B (419.5 KiB) | n/a (JAR) | 2021-02-13 / 2012-07-09 |

## Build toolchain / plugins (not packaged in the APK)

| Tool | Version | License | Size / notes | Last release / verified | Source |
|---|---|---|---|---|---|
| Android Gradle Plugin (`com.android.tools.build:gradle`) | 9.5.3 | Apache-2.0 | POM 9,034 B; full plugin jars are downloaded by Gradle at build time only | POM published 2026-11-25 | Google Maven |
| Kotlin Compose compiler Gradle plugin (`org.jetbrains.kotlin.plugin.compose`) | 2.5.0 | Apache-2.0 | POM 4,076 B; build-time only; aligns AGP built-in Kotlin to 2.5.0 | POM published 2026-12-02 | Maven Central |
| KSP Gradle plugin (`com.google.devtools.ksp`) | 2.3.15 | Apache-2.0 | `symbol-processing-gradle-plugin` 177,095 B, `symbol-processing-aa-embeddable` 81,029,384 B, `symbol-processing-api` 129,124 B; build-time only, runs Room compiler | Verified 2026-12-17; plugin JAR published 2026-12-02 | Maven Central |
| Room compiler (`androidx.room:room-compiler`) | 2.8.5 | Apache-2.0 | JAR 1,670,310 B; annotation processor run via KSP at build time only | Published 2026-09-09 | Google Maven |
| Kotlin stdlib | 2.5.0 | Apache-2.0 | Runtime artifact: 1,906,666 B (1.82 MiB), JAR, listed below | Published 2026-12-02 | Maven Central |
| Gradle | 9.6.0 | Apache-2.0 | Distribution zip 140,681,093 B (134.2 MiB); build-time only; wrapper SHA-256 pinned | GitHub release `v9.6.0` published 2026-06-19 | services.gradle.org |
| Eclipse Temurin JDK | 17.0.21.1+2 | GPLv2 with Classpath Exception | Build-time only | Installed locally 2026-12-16 | Adoptium |
| Android SDK Platform | 37.2 (`platforms;android-37.2`) | Android SDK License | Build-time only | Installed/verified 2026-12-16 | Google Android SDK |
| Android SDK Build-Tools | 37.0.0 | Android SDK License | Build-time only | Installed/verified 2026-12-16 | Google Android SDK |

## Full resolved runtime + debug artifact table

Totals: **75 runtime artifacts = 30,220,531 bytes (28.82 MiB)**; **2 debug-only
artifacts = 256,970 bytes (251.0 KiB)**. All 77 resolved runtime/debug artifacts
are Apache-2.0. Test-only JUnit 4.13.2 (EPL-1.0) and Hamcrest Core 1.3
(BSD-3-Clause) are not on the runtime classpath and are not shipped in the APK.
Changes since the Phase 0 audit (69 → 77 artifacts): added `exifinterface`,
`room-runtime`/`room-ktx`/`room-common`, `room`/`sqlite` support artifacts,
`navigation-compose`/`runtime`/`common`, `lifecycle-viewmodel-compose`;
`navigationevent` moved from 1.1.0/1.1.1 to 1.1.2 for all builds;
`annotation-experimental` moved from 1.4.1 to 1.5.0.
| Scope | Resolved artifact (group:artifact:version) | File | Download size | minSdk | License | Published (UTC) | Repository |
|---|---|---|---:|---:|---|---|---|
| runtime | `androidx.activity:activity-compose:1.13.0` | `activity-compose-1.13.0.aar` | 144,321 B (140.9 KiB) | 23 | Apache-2.0 | 2026-03-11 | Google Maven |
| runtime | `androidx.activity:activity-ktx:1.13.0` | `activity-ktx-1.13.0.aar` | 5,745 B (5.6 KiB) | 23 | Apache-2.0 | 2026-03-11 | Google Maven |
| runtime | `androidx.activity:activity:1.13.0` | `activity-1.13.0.aar` | 222,940 B (217.7 KiB) | 23 | Apache-2.0 | 2026-03-11 | Google Maven |
| runtime | `androidx.annotation:annotation-experimental:1.5.0` | `annotation-experimental-1.5.0.aar` | 45,139 B (44.1 KiB) | 21 | Apache-2.0 | 2025-05-07 | Google Maven |
| runtime | `androidx.annotation:annotation-jvm:1.10.0` | `annotation-jvm-1.10.0.jar` | 62,171 B (60.7 KiB) | n/a (JAR) | Apache-2.0 | 2026-04-08 | Google Maven |
| runtime | `androidx.arch.core:core-common:2.2.0` | `core-common-2.2.0.jar` | 11,657 B (11.4 KiB) | n/a (JAR) | Apache-2.0 | 2023-02-22 | Google Maven |
| runtime | `androidx.arch.core:core-runtime:2.2.0` | `core-runtime-2.2.0.aar` | 7,577 B (7.4 KiB) | 14 | Apache-2.0 | 2023-02-22 | Google Maven |
| runtime | `androidx.autofill:autofill:1.0.0` | `autofill-1.0.0.aar` | 4,280 B (4.2 KiB) | 14 | Apache-2.0 | 2019-12-04 | Google Maven |
| runtime | `androidx.collection:collection-jvm:1.6.0` | `collection-jvm-1.6.0.jar` | 914,238 B (892.8 KiB) | n/a (JAR) | Apache-2.0 | 2026-03-11 | Google Maven |
| runtime | `androidx.collection:collection-ktx:1.6.0` | `collection-ktx-1.6.0.jar` | 4,799 B (4.7 KiB) | n/a (JAR) | Apache-2.0 | 2026-03-11 | Google Maven |
| runtime | `androidx.compose.animation:animation-android:1.13.1` | `animation.aar` | 553,038 B (540.1 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.animation:animation-core-android:1.13.1` | `animation-core.aar` | 440,116 B (429.8 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.foundation:foundation-android:1.13.1` | `foundation.aar` | 4,863,928 B (4.64 MiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.foundation:foundation-layout-android:1.13.1` | `foundation-layout.aar` | 695,643 B (679.3 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.material3:material3-android:1.5.0` | `material3.aar` | 4,771,450 B (4.55 MiB) | 24 | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.compose.material3:material3-ripple-android:1.5.0` | `material3-ripple.aar` | 108,372 B (105.8 KiB) | 24 | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.compose.material:material-ripple-android:1.13.1` | `material-ripple.aar` | 96,350 B (94.1 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.runtime:runtime-android:1.13.1` | `runtime.aar` | 2,097,016 B (2.00 MiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.runtime:runtime-annotation-android:1.13.1` | `runtime-annotation.aar` | 8,953 B (8.7 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.runtime:runtime-retain-android:1.13.1` | `runtime-retain.aar` | 109,910 B (107.3 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.runtime:runtime-saveable-android:1.13.1` | `runtime-saveable.aar` | 108,610 B (106.1 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.ui:ui-android:1.13.1` | `ui.aar` | 4,152,476 B (3.96 MiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.ui:ui-geometry-android:1.13.1` | `ui-geometry.aar` | 59,318 B (57.9 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.ui:ui-graphics-android:1.13.1` | `ui-graphics.aar` | 863,968 B (843.7 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.ui:ui-text-android:1.13.1` | `ui-text.aar` | 838,452 B (818.8 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.ui:ui-tooling-preview-android:1.13.1` | `ui-tooling-preview.aar` | 23,936 B (23.4 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.ui:ui-unit-android:1.13.1` | `ui-unit.aar` | 100,565 B (98.2 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.compose.ui:ui-util-android:1.13.1` | `ui-util.aar` | 22,571 B (22.0 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| runtime | `androidx.concurrent:concurrent-futures:1.1.0` | `concurrent-futures-1.1.0.jar` | 25,987 B (25.4 KiB) | n/a (JAR) | Apache-2.0 | 2020-08-19 | Google Maven |
| runtime | `androidx.core:core-ktx:1.20.0` | `core-ktx-1.20.0.aar` | 5,538 B (5.4 KiB) | 24 | Apache-2.0 | 2026-12-16 | Google Maven |
| runtime | `androidx.core:core-viewtree:1.0.0` | `core-viewtree-1.0.0.aar` | 6,980 B (6.8 KiB) | 21 | Apache-2.0 | 2025-02-26 | Google Maven |
| runtime | `androidx.core:core:1.20.0` | `core-1.20.0.aar` | 1,666,457 B (1.59 MiB) | 24 | Apache-2.0 | 2026-12-16 | Google Maven |
| runtime | `androidx.customview:customview-poolingcontainer:1.0.0` | `customview-poolingcontainer-1.0.0.aar` | 6,608 B (6.5 KiB) | 14 | Apache-2.0 | 2022-07-27 | Google Maven |
| runtime | `androidx.emoji2:emoji2:1.7.0` | `emoji2-1.7.0.aar` | 160,251 B (156.5 KiB) | 24 | Apache-2.0 | 2026-09-23 | Google Maven |
| runtime | `androidx.exifinterface:exifinterface:1.4.2` | `exifinterface-1.4.2.aar` | 75,550 B (73.8 KiB) | 21 | Apache-2.0 | 2025-12-03 | Google Maven |
| runtime | `androidx.graphics:graphics-path:1.1.0` | `graphics-path-1.1.0.aar` | 49,094 B (47.9 KiB) | 23 | Apache-2.0 | 2026-05-06 | Google Maven |
| runtime | `androidx.graphics:graphics-shapes-android:1.0.1` | `graphics-shapes-release.aar` | 88,037 B (86.0 KiB) | 21 | Apache-2.0 | 2024-09-04 | Google Maven |
| runtime | `androidx.interpolator:interpolator:1.0.0` | `interpolator-1.0.0.aar` | 7,669 B (7.5 KiB) | 14 | Apache-2.0 | 2018-09-21 | Google Maven |
| runtime | `androidx.lifecycle:lifecycle-common-java8:2.11.1` | `lifecycle-common-java8-2.11.1.jar` | 4,452 B (4.3 KiB) | n/a (JAR) | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.lifecycle:lifecycle-common-jvm:2.11.1` | `lifecycle-common-jvm-2.11.1.jar` | 65,749 B (64.2 KiB) | n/a (JAR) | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.lifecycle:lifecycle-livedata-core:2.11.1` | `lifecycle-livedata-core-2.11.1.aar` | 34,157 B (33.4 KiB) | 23 | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.lifecycle:lifecycle-process:2.11.1` | `lifecycle-process-2.11.1.aar` | 19,824 B (19.4 KiB) | 23 | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.lifecycle:lifecycle-runtime-android:2.11.1` | `lifecycle-runtime.aar` | 85,308 B (83.3 KiB) | 23 | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.lifecycle:lifecycle-runtime-compose-android:2.11.1` | `lifecycle-runtime-compose.aar` | 95,484 B (93.2 KiB) | 23 | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.lifecycle:lifecycle-runtime-ktx-android:2.11.1` | `lifecycle-runtime-ktx.aar` | 5,166 B (5.0 KiB) | 23 | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.lifecycle:lifecycle-viewmodel-android:2.11.1` | `lifecycle-viewmodel.aar` | 68,784 B (67.2 KiB) | 23 | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.lifecycle:lifecycle-viewmodel-compose-android:2.11.1` | `lifecycle-viewmodel-compose.aar` | 83,664 B (81.7 KiB) | 23 | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.1` | `lifecycle-viewmodel-ktx-2.11.1.aar` | 5,641 B (5.5 KiB) | 23 | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.lifecycle:lifecycle-viewmodel-savedstate-android:2.11.1` | `lifecycle-viewmodel-savedstate.aar` | 81,632 B (79.7 KiB) | 23 | Apache-2.0 | 2026-11-19 | Google Maven |
| runtime | `androidx.navigation:navigation-common-android:2.10.2` | `navigation-common.aar` | 350,078 B (341.9 KiB) | 24 | Apache-2.0 | 2026-09-23 | Google Maven |
| runtime | `androidx.navigation:navigation-compose-android:2.10.2` | `navigation-compose.aar` | 177,391 B (173.2 KiB) | 24 | Apache-2.0 | 2026-09-23 | Google Maven |
| runtime | `androidx.navigation:navigation-runtime-android:2.10.2` | `navigation-runtime.aar` | 177,942 B (173.8 KiB) | 24 | Apache-2.0 | 2026-09-23 | Google Maven |
| runtime | `androidx.navigationevent:navigationevent-android:1.1.2` | `navigationevent.aar` | 49,044 B (47.9 KiB) | 23 | Apache-2.0 | 2026-06-17 | Google Maven |
| runtime | `androidx.navigationevent:navigationevent-compose-android:1.1.2` | `navigationevent-compose.aar` | 29,799 B (29.1 KiB) | 23 | Apache-2.0 | 2026-06-17 | Google Maven |
| runtime | `androidx.profileinstaller:profileinstaller:1.4.0` | `profileinstaller-1.4.0.aar` | 53,890 B (52.6 KiB) | 21 | Apache-2.0 | 2024-09-18 | Google Maven |
| runtime | `androidx.room:room-common-jvm:2.8.5` | `room-common-jvm-2.8.5.jar` | 62,722 B (61.3 KiB) | n/a (JAR) | Apache-2.0 | 2026-09-09 | Google Maven |
| runtime | `androidx.room:room-ktx:2.8.5` | `room-ktx-2.8.5.aar` | 6,061 B (5.9 KiB) | 23 | Apache-2.0 | 2026-09-09 | Google Maven |
| runtime | `androidx.room:room-runtime-android:2.8.5` | `room-runtime.aar` | 572,156 B (558.7 KiB) | 23 | Apache-2.0 | 2026-09-09 | Google Maven |
| runtime | `androidx.savedstate:savedstate-android:1.5.0` | `savedstate.aar` | 261,402 B (255.3 KiB) | 23 | Apache-2.0 | 2026-05-19 | Google Maven |
| runtime | `androidx.savedstate:savedstate-compose-android:1.5.0` | `savedstate-compose.aar` | 18,437 B (18.0 KiB) | 23 | Apache-2.0 | 2026-05-19 | Google Maven |
| runtime | `androidx.savedstate:savedstate-ktx:1.5.0` | `savedstate-ktx-1.5.0.aar` | 5,593 B (5.5 KiB) | 23 | Apache-2.0 | 2026-05-19 | Google Maven |
| runtime | `androidx.sqlite:sqlite-android:2.6.2` | `sqlite.aar` | 38,190 B (37.3 KiB) | 23 | Apache-2.0 | 2025-11-19 | Google Maven |
| runtime | `androidx.sqlite:sqlite-framework-android:2.6.2` | `sqlite-framework.aar` | 60,894 B (59.5 KiB) | 23 | Apache-2.0 | 2025-11-19 | Google Maven |
| runtime | `androidx.startup:startup-runtime:1.1.1` | `startup-runtime-1.1.1.aar` | 19,371 B (18.9 KiB) | 14 | Apache-2.0 | 2022-02-09 | Google Maven |
| runtime | `androidx.tracing:tracing:1.2.0` | `tracing-1.2.0.aar` | 6,060 B (5.9 KiB) | 14 | Apache-2.0 | 2023-11-29 | Google Maven |
| runtime | `androidx.versionedparcelable:versionedparcelable:1.1.1` | `versionedparcelable-1.1.1.aar` | 31,061 B (30.3 KiB) | 14 | Apache-2.0 | 2020-04-15 | Google Maven |
| runtime | `androidx.window:window-core-android:1.5.0` | `window-core.aar` | 18,779 B (18.3 KiB) | 23 | Apache-2.0 | 2025-09-24 | Google Maven |
| runtime | `androidx.window:window:1.5.0` | `window-1.5.0.aar` | 485,264 B (473.9 KiB) | 23 | Apache-2.0 | 2025-09-24 | Google Maven |
| runtime | `com.google.guava:listenablefuture:1.0` | `listenablefuture-1.0.jar` | 3,149 B (3.1 KiB) | n/a (JAR) | Apache-2.0 | 2018-09-11 | Maven Central |
| runtime | `org.jetbrains.kotlin:kotlin-stdlib:2.5.0` | `kotlin-stdlib-2.5.0.jar` | 1,906,666 B (1.82 MiB) | n/a (JAR) | Apache-2.0 | 2026-12-02 | Maven Central |
| runtime | `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0` | `kotlinx-coroutines-android-1.9.0.jar` | 19,247 B (18.8 KiB) | n/a (JAR) | Apache-2.0 | 2024-09-13 | Maven Central |
| runtime | `org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.9.0` | `kotlinx-coroutines-core-jvm-1.9.0.jar` | 1,463,587 B (1.40 MiB) | n/a (JAR) | Apache-2.0 | 2024-09-13 | Maven Central |
| runtime | `org.jetbrains.kotlinx:kotlinx-serialization-core-jvm:1.7.3` | `kotlinx-serialization-core-jvm-1.7.3.jar` | 390,987 B (381.8 KiB) | n/a (JAR) | Apache-2.0 | 2024-09-19 | Maven Central |
| runtime | `org.jetbrains:annotations:23.0.0` | `annotations-23.0.0.jar` | 29,371 B (28.7 KiB) | n/a (JAR) | Apache-2.0 | 2021-11-10 | Maven Central |
| runtime | `org.jspecify:jspecify:1.0.0` | `jspecify-1.0.0.jar` | 3,819 B (3.7 KiB) | n/a (JAR) | Apache-2.0 | 2024-07-16 | Maven Central |
| debug only | `androidx.compose.ui:ui-tooling-android:1.13.1` | `ui-tooling.aar` | 209,968 B (205.0 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |
| debug only | `androidx.compose.ui:ui-tooling-data-android:1.13.1` | `ui-tooling-data.aar` | 47,002 B (45.9 KiB) | 24 | Apache-2.0 | 2026-12-02 | Google Maven |

## Notes

- **No model assets or AI runtime:** Phase 1 still includes no ONNX Runtime,
  no WorkManager, no OpenCV, no models, and no network code. Staged models
  remain outside `app/` and are not dependencies.
- **Why `compileSdk` is 37.2 while `targetSdk` is 37:** Compose UI 1.13.1 AAR
  metadata requires `minCompileSdk=37` and recommends compiling against 37.1+;
  `compileSdk { version = release(37) { minorApiLevel = 2 } }` uses the latest
  stable Android 17 minor platform. `targetSdk` stays 37.
- **Offline manifest:** The APK declares no network permissions. The only
  permission in the built APK is the auto-generated signature-level
  `com.shubh.nikonaistudio.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` from
  AndroidX, not a network permission.
- **Debug-only additions:** `ui-tooling-android` and `ui-tooling-data-android`
  appear only in debug builds and are not shipped in release. `ui-tooling`
  is `debugImplementation`, `junit` is `testImplementation`; `ksp` and
  `room-compiler` run only at build time.
- **Manifest merger / FileProvider:** The app declares one non-exported
  `androidx.core.content.FileProvider` (`${applicationId}.fileprovider`) for
  sharing the diagnostics log; it needs no extra dependency beyond `core-ktx`.
- **Future phases:** adding ONNX Runtime or a bundled model requires a new
  license/size/minSdk/date audit and model card before use.

## Phase 2 candidate — audited, NOT a dependency yet

**Not declared in `gradle/libs.versions.toml` or `app/build.gradle.kts`; not in the APK.**
Staging-only audit (2026-12-17), full report:
`C:\Users\SHUBHAM S\Documents\NikonAIStudio-staging\models\candidates\ort-audit\ORT-ANDROID-1.32.0-AUDIT.md`.

| Candidate | License | Artifact size | minSdk | Published (UTC) | Notes |
|---|---|---:|---:|---|---|
| `com.microsoft.onnxruntime:onnxruntime-android:1.32.0` | MIT (POM) + Apache-2.0 notice for bundled 1DS telemetry client (`META-INF/LICENSE-1DS`) | AAR 59,335,382 B (56.59 MiB), SHA-256 `8e8dbb412ed4939675a157702f0c1e3621b436a645af7f7244536ac20bfad628` | 24 | 2026-11-13 | No transitive deps; arm64-v8a native libs 36,429,976 B; XNNPACK EP present; `onnxruntime-mobile` discontinued at 1.18.0. |

**Blocking finding (must be fixed before the dependency is added in Phase 2):**
the AAR manifest declares `android.permission.INTERNET` and
`android.permission.ACCESS_NETWORK_STATE` plus a startup provider
`ai.onnxruntime.TelemetryInitializer` (`${applicationId}.onnxruntime_telemetry_initializer`)
that initializes Microsoft 1DS telemetry; telemetry is on by default (present
since at least 1.29.0). Planned mitigation, to be verified in the built APK:
remove both permissions and the provider with `tools:node="remove"`, call
`Os.setenv("ORT_DISABLE_TELEMETRY", "1", false)` before ORT loads, call
`OrtEnvironment.setTelemetry(false)`, and extend the CI offline check to fail
on any `INTERNET` permission or telemetry provider. **Validated in a staging
harness only** (`NikonAIStudio-staging\bench-harness\`, not part of the app):
its debug APK with ORT 1.32.0 + the FP16 NAFNet model is 93,052,229 B
(88.74 MiB), SHA-256 `b35fe558…85ac42`, `arm64-v8a` only, zero permissions,
and no telemetry provider after manifest stripping. FP32 model would be
≈ 148–156 MB (borderline/over the cap). **R8 release check** (staging harness,
`isMinifyEnabled = true`, no keep rules): build succeeded; release APK
90,256,098 B (86.07 MiB), SHA-256 `93a7f658…d0b752`, zero permissions, no
telemetry provider, ORT JNI classes retained without app keep rules.
Residual: ORT's consumer `proguard.txt` force-keeps `TelemetryInitializer`,
`HttpClient*`, `HttpClientRequest*`, so inert telemetry classes remain in the
DEX; the removed provider + `ORT_DISABLE_TELEMETRY=1` make them unreachable.
