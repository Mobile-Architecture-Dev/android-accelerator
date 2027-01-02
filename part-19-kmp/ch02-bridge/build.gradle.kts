import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    val kitchen = XCFramework("KitchenKit")
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "KitchenKit"
            isStatic = true
            binaryOption("bundleId", "com.androidaccelerator.kitchenkit")
            kitchen.add(this)
        }
    }
    sourceSets.commonMain.dependencies { implementation(libs.coroutines.core) }
}
