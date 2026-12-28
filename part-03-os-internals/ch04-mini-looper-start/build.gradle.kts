plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    // These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
    enabled = gradle.startParameter.taskNames.any { "ch04-mini-looper-start" in it }
}
