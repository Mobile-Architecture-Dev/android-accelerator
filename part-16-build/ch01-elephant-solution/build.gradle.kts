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

tasks.test { useJUnitPlatform() }
