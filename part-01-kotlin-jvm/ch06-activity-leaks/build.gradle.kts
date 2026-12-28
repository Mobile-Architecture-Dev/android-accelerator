plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p01.ch06.leaks"
    compileSdk { version = release(37) }

    defaultConfig { minSdk = 26 }

    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}
