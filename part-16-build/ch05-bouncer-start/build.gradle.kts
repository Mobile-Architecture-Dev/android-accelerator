plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    compileOnly(libs.lint.api)
    testImplementation(libs.lint.api)
    testImplementation(libs.lint.cli)
    testImplementation(libs.lint.tests)
    testImplementation(libs.junit4)
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.test { enabled = gradle.startParameter.taskNames.any { "ch05-bouncer-start" in it && "test" in it } }
