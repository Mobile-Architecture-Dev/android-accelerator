plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p03.ch03.printer"
    compileSdk { version = release(37) }

    defaultConfig {
        minSdk = 27                          // SharedMemory
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures { aidl = true }
}

dependencies {
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
