plugins {
    alias(libs.plugins.android.application)
}

// One small app with all examples of part 11, for a phone or an emulator.
// The chapters show the adb commands that go with it.
android {
    namespace = "com.androidaccelerator.p11.playground"
    compileSdk { version = release(37) { minorApiLevel = 2 } }

    defaultConfig {
        applicationId = "com.androidaccelerator.p11.playground"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":part-11-background:ch01-examples"))
    implementation(project(":part-11-background:ch02-examples"))
    implementation(project(":part-11-background:ch03-examples"))
    implementation(project(":part-11-background:ch04-examples"))
    implementation(project(":part-11-background:ch05-examples"))
    implementation(libs.androidx.work)
    implementation(libs.androidx.core)
    implementation(libs.androidx.activity)
    implementation(libs.coroutines.android)
}
