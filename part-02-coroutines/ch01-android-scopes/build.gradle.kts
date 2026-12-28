plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p02.ch01.scopes"
    compileSdk { version = release(37) }

    defaultConfig { minSdk = 26 }

    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.coroutines.android)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}
