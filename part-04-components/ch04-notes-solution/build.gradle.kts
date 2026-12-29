plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p04.ch04.notes"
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
