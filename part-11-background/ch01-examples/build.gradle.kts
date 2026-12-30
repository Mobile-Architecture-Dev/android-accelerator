plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p11.ch01"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 29 }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(libs.androidx.core)
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}
