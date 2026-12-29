plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p04.ch07.nosy"
    compileSdk { version = release(37) }

    defaultConfig { minSdk = 29 }
}
