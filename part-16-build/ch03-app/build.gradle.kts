plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p16.release"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p16.release"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization { enable = true } // R8 and resource shrinking. New in AGP 9.3
            signingConfig = signingConfigs.getByName("debug") // Only so that you can install it
        }
    }

    // The same app twice. `fixed` has a file in src/fixed/keepRules and a res/raw/keep.xml, and that's the whole difference.
    flavorDimensions += "rules"
    productFlavors {
        create("broken") { dimension = "rules"; applicationIdSuffix = ".broken" }
        create("fixed") { dimension = "rules"; applicationIdSuffix = ".fixed" }
    }
}
