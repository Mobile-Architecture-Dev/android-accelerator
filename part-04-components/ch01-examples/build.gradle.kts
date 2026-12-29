plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p04.ch01"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p04.ch01"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

dependencies {
    implementation(libs.androidx.activity)
    implementation(libs.androidx.lifecycle.runtime)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
