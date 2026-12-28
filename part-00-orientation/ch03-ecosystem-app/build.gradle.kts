plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    // no kotlin-android plugin: AGP 9 has Kotlin built in
}

android {
    namespace = "com.androidaccelerator.p00.ch03"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2          // Compose BOM 2026.12.00 needs 37.1 or later
        }
    }

    defaultConfig {
        applicationId = "com.androidaccelerator.p00.ch03"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures { compose = true }
}

dependencies {
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)

    implementation(libs.compose.ui)          // no version here: the BOM decides
    implementation(libs.compose.material3)
    implementation(libs.androidx.activity.compose)
}
