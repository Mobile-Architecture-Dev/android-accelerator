import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p16.coffee"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p16.coffee"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "2.0"
        manifestPlaceholders["linkHost"] = "coffee.example"
    }

    buildFeatures { buildConfig = true } // Off by default since AGP 8

    buildTypes {
        debug { applicationIdSuffix = ".debug" }
        release { isMinifyEnabled = true }
        create("staging") { // Like release, but QA can install it next to the real app.
            initWith(getByName("release"))
            applicationIdSuffix = ".staging"
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    // The order matters: the first dimension wins if both set the same thing.
    flavorDimensions += listOf("tier", "server")
    productFlavors {
        create("free") { dimension = "tier"; buildConfigField("int", "CUPS_PER_DAY", "3") }
        create("pro") { dimension = "tier"; buildConfigField("int", "CUPS_PER_DAY", "99"); applicationIdSuffix = ".pro" }
        create("fake") { dimension = "server"; buildConfigField("String", "SERVER", "\"http://10.0.2.2:8080\"") }
        create("live") { dimension = "server"; buildConfigField("String", "SERVER", "\"https://api.coffee.example\"") }
    }

    testOptions { unitTests.isIncludeAndroidResources = true }
}

/** Writes a small file into the assets of a variant. QA can see there which build they have. */
abstract class BuildLabelTask : DefaultTask() {
    @get:Input abstract val label: Property<String>
    @get:OutputDirectory abstract val folder: DirectoryProperty
    @TaskAction fun write() = folder.file("build-label.txt").get().asFile.writeText(label.get())
}

val variantNames = mutableListOf<String>()

androidComponents {
    // First: which variants should exist at all? Nobody needs a release that talks to a fake server.
    beforeVariants(selector().withFlavor("server" to "fake")) { it.enable = it.buildType == "debug" }

    // Then: change those that exist. Everything's a Property, so nothing is calculated too early.
    onVariants { variant ->
        variantNames += variant.name
        val label = tasks.register<BuildLabelTask>("${variant.name}BuildLabel") {
            label = variant.applicationId.map { id -> "${variant.name} · $id" }
        }
        variant.sources.assets?.addGeneratedSourceDirectory(label, BuildLabelTask::folder)
    }
}

dependencies {
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}

tasks.withType<Test>().configureEach { systemProperty("variants", variantNames.joinToString()) }
