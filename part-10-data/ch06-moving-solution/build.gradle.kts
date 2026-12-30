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

tasks.test { useJUnitPlatform() }

// One JSON file per version. Check them in: migration tests need the old ones.
ksp { arg("room.schemaLocation", "$projectDir/schemas") }
