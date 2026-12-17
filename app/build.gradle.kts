import org.gradle.api.GradleException

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Version is injected by GitHub Actions:
//   - build.yml:   0.2.0-dev.<run_number>
//   - release.yml: tag name without the leading "v" (for example v0.2.0 -> 0.2.0)
val appVersionCode: Int = providers.gradleProperty("appVersionCode")
    .orNull
    ?.toIntOrNull()
    ?: 1
val appVersionName: String = providers.gradleProperty("appVersionName")
    .orNull
    ?.takeIf { it.isNotBlank() }
    ?: "0.2.0-dev"

// Release signing is configured only when all four CI secrets are present.
// Debug builds never need a keystore. Secret values are never logged.
val releaseKeystorePath = providers.environmentVariable("ANDROID_KEYSTORE_PATH").orNull
val releaseKeystorePassword = providers.environmentVariable("ANDROID_KEYSTORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("ANDROID_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("ANDROID_KEY_PASSWORD").orNull
val hasReleaseSigning = listOf(
    releaseKeystorePath,
    releaseKeystorePassword,
    releaseKeyAlias,
    releaseKeyPassword,
).all { !it.isNullOrBlank() }

android {
    namespace = "com.shubh.nikonaistudio"

    // Compose BOM 2026.12.00 requires compileSdk 37.1+; compile against the
    // latest stable Android 17 minor platform (37.2). targetSdk stays 37.
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.shubh.nikonaistudio"
        minSdk = 34
        targetSdk = 37
        versionCode = appVersionCode
        versionName = appVersionName

        // v1 supports only 64-bit ARM devices (Samsung Galaxy S25 Ultra).
        ndk {
            abiFilters += "arm64-v8a"
        }
    }

    signingConfigs {
        if (hasReleaseSigning) {
            val keystoreFile = file(releaseKeystorePath!!)
            if (!keystoreFile.exists()) {
                throw GradleException(
                    "ANDROID_KEYSTORE_PATH points to a file that does not exist.",
                )
            }
            create("release") {
                storeFile = keystoreFile
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            // No applicationIdSuffix: debug and release use the same package so
            // a signed release can replace a debug install without data loss.
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        // AGP 9 built-in Kotlin derives the Kotlin jvmTarget from this value.
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        // Intentional decisions for this project — do not flag as warnings:
        // 1. Gradle 9.6.0 is the default and minimum for AGP 9.5.3.
        disable += "AndroidGradlePluginVersion"
        // 2. v1 targets Galaxy S25 Ultra only and ships arm64-v8a exclusively.
        disable += "ChromeOsAbiSupport"
        // 3. Adaptive icons live in mipmap-anydpi-v26; AGP 9.5 did not merge a
        //    plain mipmap-anydpi folder, so the v26 qualifier stays.
        disable += "ObsoleteSdkInt"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.exifinterface)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
}
