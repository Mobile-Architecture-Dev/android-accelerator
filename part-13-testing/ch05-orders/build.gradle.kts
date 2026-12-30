plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p13.ch05.orders"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 29 }
    testFixtures { enable = true } // 👈 a third source set, next to main and test
}

dependencies {
    testImplementation(testFixtures(project(":part-13-testing:ch05-orders")))
    testImplementation(libs.junit4)
}
