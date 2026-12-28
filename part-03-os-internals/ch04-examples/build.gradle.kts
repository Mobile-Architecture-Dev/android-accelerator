plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p03.ch04"
    compileSdk { version = release(37) }

    defaultConfig { minSdk = 26 }

    buildFeatures { viewBinding = true }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.coroutines.android)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}
