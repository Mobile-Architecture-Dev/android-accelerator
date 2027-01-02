plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.androidaccelerator.p22.ch04.drills"
    compileSdk { version = release(37) { minorApiLevel = 2 } }

    defaultConfig {
        applicationId = "com.androidaccelerator.p22.ch04.drills.start"
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        minSdk = 29
    }

    buildFeatures { compose = true }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.viewmodel.savedstate)
    implementation(libs.coroutines.android)
    debugImplementation(libs.compose.ui.test.manifest)

    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.compose.ui.test.junit4)
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.withType<Test>().configureEach {
    enabled = gradle.startParameter.taskNames.any { "ch04-drills-start" in it && "test" in it }
}
