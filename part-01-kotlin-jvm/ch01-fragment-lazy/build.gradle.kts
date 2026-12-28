plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p01.ch01.fragment"
    compileSdk { version = release(37) }

    defaultConfig { minSdk = 26 }

    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.appcompat)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}
