plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    jvm()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies { implementation(libs.coroutines.core) }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
        }
    }
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.withType<AbstractTestTask>().configureEach {
    enabled = gradle.startParameter.taskNames.any { "ch01-bill-start" in it && "Test" in it }
}
