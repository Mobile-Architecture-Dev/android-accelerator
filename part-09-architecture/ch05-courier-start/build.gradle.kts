plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.withType<Test>().configureEach {
    enabled = gradle.startParameter.taskNames.any { "ch05-courier-start" in it && "test" in it }
}
