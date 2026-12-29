plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.coroutines.core)
    testImplementation(kotlin("test"))
    testImplementation(libs.coroutines.test)
}

tasks.test { useJUnitPlatform() }

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.withType<Test>().configureEach {
    enabled = gradle.startParameter.taskNames.any { "ch03-vending-start" in it && "test" in it }
}
