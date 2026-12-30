plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p15.ch05.porter"
    compileSdk { version = release(37) }
    defaultConfig { minSdk = 29 }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(libs.androidx.core)
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}
