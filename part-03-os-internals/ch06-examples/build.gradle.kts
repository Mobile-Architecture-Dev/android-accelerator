plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p03.ch06"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p03.ch06"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

dependencies {
    implementation(libs.androidx.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
