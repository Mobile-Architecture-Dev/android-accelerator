plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p11.ch04"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 29 }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(libs.androidx.core)
    implementation(libs.androidx.work)
    implementation(libs.firebase.messaging)
    implementation(libs.coroutines.android)
    testImplementation(libs.androidx.work.testing)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}
