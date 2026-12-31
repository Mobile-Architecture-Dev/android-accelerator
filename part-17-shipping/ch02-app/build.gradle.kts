plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p17.ch02.app"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig {
        applicationId = "com.androidaccelerator.p17.ch02.app"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures { buildConfig = true }
    // This module knows the name of the other one. But it can't use its code.
    dynamicFeatures += ":part-17-shipping:ch02_scanner"
}

dependencies {
    implementation(libs.androidx.activity)
    implementation(libs.coroutines.android)
    implementation(libs.play.feature.delivery)
}

// Installs the app the way the Play Store does it, in pieces. The store itself isn't needed:
// `--local-testing` puts the pieces on the phone, and the library takes them from there.
val bundletool = configurations.create("bundletool")

dependencies {
    "bundletool"("com.android.tools.build:bundletool:1.18.3")
    "bundletool"("org.jetbrains.kotlin:kotlin-stdlib:${libs.versions.kotlin.get()}")
}

val apks = layout.buildDirectory.file("shop.apks")
val adb = androidComponents.sdkComponents.adb
val aapt2 = androidComponents.sdkComponents.aapt2.flatMap { it.executable }

val buildApks = tasks.register<JavaExec>("buildApks") {
    dependsOn("bundleDebug")
    classpath = bundletool
    mainClass = "com.android.tools.build.bundletool.BundleToolMain"
    val bundle = layout.buildDirectory.file("outputs/bundle/debug/ch02-app-debug.aab")
    inputs.file(bundle)
    outputs.file(apks)
    args("build-apks", "--aapt2=${aapt2.get()}", "--local-testing", "--overwrite", "--bundle=${bundle.get()}", "--output=${apks.get()}")
}

tasks.register<JavaExec>("installLikePlay") {
    dependsOn(buildApks)
    classpath = bundletool
    mainClass = "com.android.tools.build.bundletool.BundleToolMain"
    args("install-apks", "--apks=${apks.get()}", "--adb=${adb.get()}")
}
