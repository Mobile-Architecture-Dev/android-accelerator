plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p10.ch06.prefs"
    compileSdk { version = release(37) { minorApiLevel = 2 } }

    defaultConfig {
        applicationId = "com.androidaccelerator.p10.ch06.prefs"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(libs.androidx.activity)
}
