plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler) // for Molecule: it uses the Compose compiler, but no Compose UI
}

android {
    namespace = "com.androidaccelerator.p09.ch03"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig { minSdk = 29 }
    testOptions { unitTests.isReturnDefaultValues = true } // 👈 the Compose runtime calls android.os.Trace
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.runtime)
    implementation(libs.molecule.runtime)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.coroutines.android)
    testImplementation(libs.junit4)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.turbine)
}
