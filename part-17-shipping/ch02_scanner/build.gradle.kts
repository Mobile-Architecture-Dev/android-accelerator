plugins {
    alias(libs.plugins.android.dynamic.feature)
}

android {
    namespace = "com.androidaccelerator.p17.ch02.scanner"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 29 }
}

dependencies {
    // The other way round than usual: the feature knows the app, and the app doesn't know the feature.
    implementation(project(":part-17-shipping:ch02-app"))
}
