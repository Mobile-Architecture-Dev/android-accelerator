plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p15.bank"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p15.bank"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation("com.google.code.gson:gson:2.+")
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.withType<Test>().configureEach {
    enabled = gradle.startParameter.taskNames.any { "ch07-bank-start" in it && "test" in it }
}
