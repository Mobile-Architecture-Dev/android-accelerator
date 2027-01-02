plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.skie)
}

kotlin {
    iosSimulatorArm64 {
        binaries.framework {
            baseName = "KitchenKit"
            isStatic = true
            binaryOption("bundleId", "com.androidaccelerator.kitchenkit")
        }
    }

    // The same Kotlin sources as in ch02-bridge. Only the plugin is new.
    sourceSets.commonMain { kotlin.srcDir("../ch02-bridge/src/commonMain/kotlin") }
    sourceSets.commonMain.dependencies { implementation(libs.coroutines.core) }
}
