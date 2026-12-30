plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.androidaccelerator.p16.guarded"
    compileSdk { version = release(37) }
    defaultConfig { minSdk = 31 }

    lint {
        baseline = file("lint-baseline.xml") // The old sins. This file may only get smaller.
        abortOnError = true
        warningsAsErrors = false
        error += "ExportedWithoutReason"     // A warning by default. This team is stricter.
    }
}

dependencies {
    implementation(libs.coroutines.core)
    lintChecks(project(":part-16-build:ch05-lint-rules"))
}
