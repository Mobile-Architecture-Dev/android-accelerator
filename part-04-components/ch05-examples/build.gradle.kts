plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p04.ch05"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p04.ch05"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Two services and one registration are wrong on purpose. The chapter shows what Android says about them.
    lint { disable += setOf("ForegroundServiceType", "ForegroundServicePermission", "UnspecifiedRegisterReceiverFlag") }
}

dependencies {
    implementation(libs.androidx.core)
    implementation(libs.androidx.startup)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
