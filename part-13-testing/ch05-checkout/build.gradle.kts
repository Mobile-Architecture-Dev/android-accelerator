plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p13.ch05.checkout"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 29 }
}

dependencies {
    implementation(project(":part-13-testing:ch05-orders"))
    testImplementation(testFixtures(project(":part-13-testing:ch05-orders")))
    testImplementation(libs.junit4)
}
