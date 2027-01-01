import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.ZipFile

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p18.ch05.app"
    compileSdk { version = release(37) }
    defaultConfig {
        applicationId = "com.androidaccelerator.p18.ch05.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes { release { optimization { enable = true }; signingConfig = signingConfigs.getByName("debug") } }

    // One app, three times. The difference is the price of the SDK.
    flavorDimensions += "sdk"
    productFlavors {
        create("without") { dimension = "sdk" }
        create("with") { dimension = "sdk" }
        create("greedy") { dimension = "sdk" } // The same SDK, with one broad keep rule
    }
}

dependencies {
    "withImplementation"(project(":part-18-sdk:ch03-parcel"))
    "greedyImplementation"(project(":part-18-sdk:ch03-parcel"))
}

androidComponents {
    onVariants(selector().withFlavor("sdk" to "greedy")) { it.proguardFiles.add(layout.projectDirectory.file("greedy-rules.pro")) }
}

tasks.register<WeighTask>("weigh") {
    dependsOn("assembleWithoutRelease", "assembleWithRelease", "assembleGreedyRelease")
    listOf("without", "with", "greedy").forEach { apks.from(layout.buildDirectory.file("outputs/apk/$it/release/ch05-scale-$it-release.apk")) }
}

abstract class WeighTask : DefaultTask() {
    @get:InputFiles abstract val apks: ConfigurableFileCollection

    @TaskAction
    fun weigh() {
        var zero = 0L
        apks.files.forEach { apk ->
            val (dex, references) = ZipFile(apk).use { zip ->
                val all = zip.entries().asSequence().filter { it.name.endsWith(".dex") }.map { zip.getInputStream(it).readBytes() }.toList()
                all.sumOf { it.size } to all.sumOf { ByteBuffer.wrap(it).order(ByteOrder.LITTLE_ENDIAN).getInt(0x58) }
            }
            if (zero == 0L) zero = apk.length()
            println("%-40s %6.1f KB (%+.1f KB), dex %6.1f KB, %5d methods".format(apk.name, apk.length() / 1024.0, (apk.length() - zero) / 1024.0, dex / 1024.0, references))
        }
    }
}
