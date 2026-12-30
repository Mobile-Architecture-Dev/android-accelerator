plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p10.ch04.signin"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 29 }
}

dependencies {
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play)
    implementation(libs.googleid)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.fragment)
    implementation(libs.coroutines.android)
}
