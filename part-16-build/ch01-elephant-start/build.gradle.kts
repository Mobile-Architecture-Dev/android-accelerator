plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-gradle-plugin`
}

gradlePlugin {
    plugins.create("releaseNotes") {
        id = "com.androidaccelerator.release-notes"
        implementationClass = "com.androidaccelerator.p16.elephant.ReleaseNotesPlugin"
    }
}

dependencies {
    testImplementation(project(":part-16-build:testkit"))
    testImplementation(kotlin("test"))
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.test {
    useJUnitPlatform()
    enabled = gradle.startParameter.taskNames.any { "ch01-elephant-start" in it && "test" in it }
}
