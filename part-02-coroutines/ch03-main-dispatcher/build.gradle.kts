plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p02.ch03.main"
    compileSdk { version = release(37) }

    defaultConfig { minSdk = 28 }

    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(libs.coroutines.android)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}
