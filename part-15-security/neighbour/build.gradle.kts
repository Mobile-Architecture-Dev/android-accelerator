plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p15.neighbour"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p15.neighbour"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
}
