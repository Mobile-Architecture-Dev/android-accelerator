plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(project(":part-16-build:ch03-consultant"))
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }
