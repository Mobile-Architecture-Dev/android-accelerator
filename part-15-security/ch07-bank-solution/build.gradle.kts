plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p15.bank"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p15.bank"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(libs.gson)
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}
