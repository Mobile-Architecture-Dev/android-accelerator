plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.ksp.api)
    testImplementation(project(":part-16-build:ch06-postoffice-annotations"))
    testImplementation(libs.kctfork.ksp)
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    // These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
    enabled = gradle.startParameter.taskNames.any { "ch06-postoffice-start" in it && "test" in it }
}
