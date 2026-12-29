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

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.withType<Test>().configureEach {
    enabled = gradle.startParameter.taskNames.any { "ch04-card-stack-start" in it && "test" in it }
}
