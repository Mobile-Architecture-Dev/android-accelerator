plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p03.ch05"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p03.ch05"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

dependencies {
    implementation(kotlin("reflect"))
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
