plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.androidaccelerator.p16.wardrobe"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p16.wardrobe"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures { buildConfig = true }
    testOptions { unitTests.isIncludeAndroidResources = true }

    flavorDimensions += listOf("brand", "server")
    productFlavors {
        listOf("amber", "river").forEach { brand ->
            create(brand) {
                dimension = "brand"
                applicationIdSuffix = ".$brand"
                manifestPlaceholders["linkHost"] = "$brand.example"
            }
        }
        create("dev") { dimension = "server"; applicationIdSuffix = ".dev" }
        create("live") { dimension = "server" }
    }
}

androidComponents {
    beforeVariants(selector().withBuildType("release").withFlavor("server" to "dev")) { it.enable = false }

    // The address needs both dimensions. A single flavor only knows itself, a variant knows everything.
    onVariants { variant ->
        val flavors = variant.productFlavors.toMap()
        val prefix = if (flavors["server"] == "live") "api" else "dev"
        val server = "\"https://$prefix.${flavors["brand"]}.example\""
        variant.buildConfigFields!!.put("SERVER", com.android.build.api.variant.BuildConfigField("String", server, null))
    }
}

// For test 7. You don't have to change anything below this line.
val variantNames = mutableListOf<String>()
androidComponents { onVariants { variantNames += it.name } }
tasks.withType<Test>().configureEach {
    systemProperty("variants", variantNames.joinToString())
}

dependencies {
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}
