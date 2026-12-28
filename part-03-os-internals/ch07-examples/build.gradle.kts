plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p03.ch07"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p03.ch07"
        minSdk = 26
        targetSdk = 37
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true          // R8
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName("debug")      // only for the experiment
        }
    }

    // The same app twice. Only the alignment of libbaggage.so is different (see native/build.sh).
    flavorDimensions += "pages"
    productFlavors {
        create("align4k") { dimension = "pages"; versionCode = 1; versionName = "1.0" }
        create("align16k") { dimension = "pages"; versionCode = 2; versionName = "2.0" }
    }
}

dependencies {
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
