plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ksp)
}

dependencies {
    ksp(libs.room3.compiler)
    implementation(libs.room3.runtime)
    implementation(libs.sqlite.bundled)
    implementation(libs.coroutines.core)
    testImplementation(libs.room3.testing)
    testImplementation(kotlin("test"))
    testImplementation(libs.coroutines.test)
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.test {
    useJUnitPlatform()
    enabled = gradle.startParameter.taskNames.any { "ch06-moving-start" in it && "test" in it }
}

// One JSON file per version. Check them in: migration tests need the old ones.
ksp { arg("room.schemaLocation", "$projectDir/schemas") }
