plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(project(":part-16-build:testkit"))
    testImplementation(libs.konsist)
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    // Konsist reads source files. Gradle has to know that, or it skips the test after a change in them.
    inputs.dir("shops").withPathSensitivity(PathSensitivity.RELATIVE)
}
