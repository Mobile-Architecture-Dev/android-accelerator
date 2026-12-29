plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.androidaccelerator.p08.ch02.receipt"
    compileSdk { version = release(37) { minorApiLevel = 2 } }

    defaultConfig {
        applicationId = "com.androidaccelerator.p08.ch02.receipt"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    androidResources { generateLocaleConfig = true } // 👈 the languages for the system settings
    buildTypes { debug { isPseudoLocalesEnabled = true } } // 👈 en-XA and ar-XB
    buildFeatures { compose = true }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core)
    implementation(libs.androidx.appcompat)
    debugImplementation(libs.compose.ui.test.manifest)

    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.compose.ui.test.junit4)
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.withType<Test>().configureEach {
    enabled = gradle.startParameter.taskNames.any { "ch02-receipt-start" in it && "test" in it }
}
