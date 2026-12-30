plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// One small app with examples of part 12, for a phone or an emulator.
// Every line in Logcat starts with "P12".
android {
    namespace = "com.androidaccelerator.p12.playground"
    compileSdk { version = release(37) { minorApiLevel = 2 } }

    defaultConfig {
        applicationId = "com.androidaccelerator.p12.playground"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures { compose = true }
}

dependencies {
    implementation(project(":part-12-device:ch01-examples"))
    implementation(project(":part-12-device:ch02-examples"))
    implementation(project(":part-12-device:ch03-examples"))
    implementation(project(":part-12-device:ch04-examples"))
    implementation(project(":part-12-device:ch05-examples"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.fragment) // the wallet library brings a very old one
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.play.location)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.media3.session)
    implementation(libs.coroutines.android)
}
