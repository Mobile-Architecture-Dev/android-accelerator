plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.coroutines.core)
    implementation(libs.androidx.lifecycle.viewmodel)

    testImplementation(kotlin("test"))
    testImplementation(libs.coroutines.test)
    testImplementation(libs.turbine)
}

tasks.test {
    useJUnitPlatform()
    // These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
    enabled = gradle.startParameter.taskNames.any { "ch07-search-tests-start" in it && "test" in it }
}
