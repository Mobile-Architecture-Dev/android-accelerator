plugins {
    alias(libs.plugins.android.library)
}

// The real libraries behind chapter 20.1. The tests run on a phone or an emulator.
android {
    namespace = "com.androidaccelerator.p20.ch01"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

dependencies {
    implementation(libs.coroutines.android)
    implementation(libs.coroutines.play.services)
    implementation(libs.mlkit.text)
    implementation(libs.mlkit.genai.prompt)
    implementation(libs.firebase.ai)
    implementation(libs.firebase.ai.ondevice)
    implementation(libs.litertlm)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
