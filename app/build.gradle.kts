plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.serialization") version "2.1.0"
}

android {
    namespace  = "com.kpit.cockpit"
    compileSdk = 35

    defaultConfig {
        applicationId   = "com.kpit.cockpit"
        minSdk          = 29        // AAOS minimum SDK
        targetSdk       = 35
        versionCode     = 1
        versionName     = "0.1.0-mvp"
    }

    buildTypes {
        debug   { applicationIdSuffix = ".debug" }
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    buildFeatures { compose = true }
}

dependencies {
    // ── Compose BOM ──────────────────────────────────────────────────
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // ── Activity / Lifecycle ──────────────────────────────────────────
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // ── Navigation ────────────────────────────────────────────────────
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // ── Hilt DI ───────────────────────────────────────────────────────
    implementation("com.google.dagger:hilt-android:2.53.1")
    ksp("com.google.dagger:hilt-compiler:2.53.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // ── Room DB ───────────────────────────────────────────────────────
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // ── AAOS Car API ─────────────────────────────────────────────────
    // Provided at runtime by the AAOS platform; compileOnly so we don't
    // bundle the system library into the APK.
    compileOnly("androidx.car.app:app:1.4.0")
    compileOnly(files("/Users/chaitralikadam/Library/Android/sdk/platforms/android-35/optional/android.car.jar"))

    // ── Serialization ─────────────────────────────────────────────────
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // ── Coroutines ────────────────────────────────────────────────────
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // ── Lottie animations ─────────────────────────────────────────────
    implementation("com.airbnb.android:lottie-compose:6.6.2")

    // ── Charts (telemetry sparklines) ─────────────────────────────────
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // ── Logging ───────────────────────────────────────────────────────
    implementation("com.jakewharton.timber:timber:5.0.1")

    // ── OkHttp (future cloud telemetry upload) ────────────────────────
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
// This block is intentionally left empty - see below
