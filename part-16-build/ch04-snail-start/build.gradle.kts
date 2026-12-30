plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(project(":part-16-build:testkit"))
    testImplementation(kotlin("test"))
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.test {
    useJUnitPlatform()
    inputs.dir("snail") // The build that the tests examine
    enabled = gradle.startParameter.taskNames.any { "ch04-snail-start" in it && "test" in it }
}
