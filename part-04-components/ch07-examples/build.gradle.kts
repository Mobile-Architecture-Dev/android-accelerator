plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p04.ch07"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p04.ch07"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

dependencies {
    implementation(project(":part-04-components:ch07-nosy-sdk"))
    implementation(libs.androidx.activity)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
