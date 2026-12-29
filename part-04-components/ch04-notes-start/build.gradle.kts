plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p04.ch04.notes"
    compileSdk { version = release(37) }

    defaultConfig { minSdk = 26 }

    testOptions { unitTests.isIncludeAndroidResources = true }

    // Lint knows one of the bugs in this lab. It's silent here, so that you find it yourself.
    lint { disable += "FragmentLiveDataObserve" }
}

dependencies {
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.appcompat)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.withType<Test>().configureEach {
    enabled = gradle.startParameter.taskNames.any { "ch04-notes-start" in it && "test" in it }
}
