plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p15.ch05.porter"
    compileSdk { version = release(37) }
    defaultConfig { minSdk = 29 }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(libs.androidx.core)
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.withType<Test>().configureEach {
    enabled = gradle.startParameter.taskNames.any { "ch05-porter-start" in it && "test" in it }
}
