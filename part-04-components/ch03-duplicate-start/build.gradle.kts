plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p04.ch03.news"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p04.ch03.news"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

dependencies {
    implementation(libs.androidx.activity)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
