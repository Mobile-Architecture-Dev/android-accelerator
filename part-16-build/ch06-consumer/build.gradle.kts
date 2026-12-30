plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ksp)
}

dependencies {
    compileOnly(project(":part-16-build:ch06-annotations"))
    ksp(project(":part-16-build:ch06-processor")) // A tool of the build. It never gets into the app.
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }
