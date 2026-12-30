plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.coroutines.core)
    implementation(libs.okhttp)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(kotlin("test"))
    testImplementation(libs.coroutines.test)
}

// These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
tasks.test {
    useJUnitPlatform()
    enabled = gradle.startParameter.taskNames.any { "ch04-refresh-start" in it && "test" in it }
}
