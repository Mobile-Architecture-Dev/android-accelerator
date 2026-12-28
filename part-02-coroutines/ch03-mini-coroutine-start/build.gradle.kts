plugins {
    alias(libs.plugins.kotlin.jvm)
}

// No kotlinx.coroutines here: that's the point of the lab.
dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    // These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
    enabled = gradle.startParameter.taskNames.any { "ch03-mini-coroutine-start" in it && "test" in it }
}
