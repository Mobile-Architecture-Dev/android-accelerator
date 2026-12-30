plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(project(":part-16-build:ch03-consultant"))
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    inputs.file("rules.pro") // The tests read it. Without this line, Gradle wouldn't notice your changes (16.1.3).
}
