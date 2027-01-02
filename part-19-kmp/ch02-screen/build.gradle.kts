plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    android {
        namespace = "com.androidaccelerator.p19.ch02.screen"
        compileSdk { version = release(37) { minorApiLevel = 2 } } // Compose Multiplatform 1.13 wants 37.1 or newer.
        minSdk = 26
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "MenuScreen"
            isStatic = true
            binaryOption("bundleId", "com.androidaccelerator.menuscreen")
        }
    }

    sourceSets.commonMain.dependencies {
        implementation(libs.cmp.ui)
        implementation(libs.cmp.foundation)
        implementation(libs.cmp.material3)
    }
    sourceSets.commonTest.dependencies {
        implementation(kotlin("test"))
        implementation(libs.cmp.ui.test)
    }
}
