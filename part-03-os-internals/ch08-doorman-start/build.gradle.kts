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

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.withType<Test>().configureEach {
    enabled = gradle.startParameter.taskNames.any { "ch08-doorman-start" in it && "test" in it }
}
