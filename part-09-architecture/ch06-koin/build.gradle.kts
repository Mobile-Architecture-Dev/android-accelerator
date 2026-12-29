plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.koin.core)
    testImplementation(kotlin("test"))
    testImplementation(libs.koin.test)
}

tasks.test { useJUnitPlatform() }
