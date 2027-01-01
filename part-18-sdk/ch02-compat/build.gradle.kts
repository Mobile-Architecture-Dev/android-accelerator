plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(libs.kotlin.compiler)
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform(); testLogging { showStandardStreams = true }; maxHeapSize = "2g" }
