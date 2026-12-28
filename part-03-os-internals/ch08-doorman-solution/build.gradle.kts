plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p03.ch08.doorman"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p03.ch08.doorman"
        minSdk = 28
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures { aidl = true }

    testOptions { unitTests.isReturnDefaultValues = true }      // the Binder class is only a shell on the computer
}

dependencies {
    testImplementation(libs.junit4)
}
