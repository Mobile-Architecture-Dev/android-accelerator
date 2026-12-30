plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(project(":part-16-build:testkit"))
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    inputs.dir("snail") // The build that the tests examine
}
