plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p05.ch04.cards"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p05.ch04.cards"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(libs.androidx.recyclerview)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}
