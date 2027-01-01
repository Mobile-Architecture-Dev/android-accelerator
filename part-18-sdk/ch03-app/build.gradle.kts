plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p18.ch03.app"
    compileSdk { version = release(37) }
    defaultConfig {
        applicationId = "com.androidaccelerator.p18.ch03.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
    // The same app twice: one takes what comes, the other one reads the manifest first.
    flavorDimensions += "host"
    productFlavors {
        create("trusting") { dimension = "host" }
        create("careful") { dimension = "host" }
    }
}

dependencies { implementation(project(":part-18-sdk:ch03-parcel")) }
