plugins {
    alias(libs.plugins.android.application)
}

// "We build river with -Pbrand=river. And the server depends on what you type." It has worked for years. Mostly.
val brand = providers.gradleProperty("brand").getOrElse("amber")
val server = if (gradle.startParameter.taskNames.any { "Release" in it }) "https://api.$brand.example" else "https://dev.$brand.example"

android {
    namespace = "com.androidaccelerator.p16.wardrobe"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.androidaccelerator.p16.wardrobe"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "BRAND", "\"$brand\"")
        buildConfigField("String", "SERVER", "\"$server\"")
    }
    buildFeatures { buildConfig = true }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

// For test 7. You don't have to change anything below this line.
val variantNames = mutableListOf<String>()
androidComponents { onVariants { variantNames += it.name } }
tasks.withType<Test>().configureEach {
    systemProperty("variants", variantNames.joinToString())
    // These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
    enabled = gradle.startParameter.taskNames.any { "ch02-wardrobe-start" in it && "test" in it }
}

dependencies {
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
}
