plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p17.ch02"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 29 }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(libs.androidx.activity)
    implementation(libs.coroutines.android)
    implementation(libs.play.app.update)
    implementation(libs.play.review)
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.coroutines.test)
}
