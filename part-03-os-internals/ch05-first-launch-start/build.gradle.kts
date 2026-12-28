plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p03.ch05.menu"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p03.ch05.menu"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            // Like a real release: not debuggable. Signed with the debug key, so that you can install it.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.withType<Test>().configureEach {
    enabled = gradle.startParameter.taskNames.any { "ch05-first-launch-start" in it && "test" in it }
}
