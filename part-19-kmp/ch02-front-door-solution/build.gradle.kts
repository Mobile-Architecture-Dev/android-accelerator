plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    jvm() // Here only so that you can run the tests without a Mac.
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies { implementation(libs.coroutines.core) }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
        }
    }
}
