plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.metro)
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }
