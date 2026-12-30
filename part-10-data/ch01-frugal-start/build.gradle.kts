plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(libs.coroutines.test)
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.test {
    useJUnitPlatform()
    enabled = gradle.startParameter.taskNames.any { "ch01-frugal-start" in it && "test" in it }
}
