plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ksp)
}

dependencies {
    ksp(libs.room3.compiler)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.coroutines.core)
    implementation(libs.room3.runtime)
    implementation(libs.sqlite.bundled)
    testImplementation(kotlin("test"))
    testImplementation(libs.coroutines.test)
    testImplementation(libs.room3.testing)
    testImplementation(libs.turbine)
}

tasks.test { useJUnitPlatform() }

// One JSON file per version. The migration test builds the old database from it.
ksp { arg("room.schemaLocation", "$projectDir/schemas") }
