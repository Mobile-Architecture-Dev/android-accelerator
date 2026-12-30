plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(project(":part-16-build:ch03-consultant"))
    testImplementation(kotlin("test"))
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.test {
    useJUnitPlatform()
    inputs.file("rules.pro") // The tests read it. Without this line, Gradle wouldn't notice your changes (16.1.3).
    enabled = gradle.startParameter.taskNames.any { "ch03-loft-start" in it && "test" in it }
}
