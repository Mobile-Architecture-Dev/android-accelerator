plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.rx3)
    implementation(libs.rxjava)

    testImplementation(kotlin("test"))
    testImplementation(libs.coroutines.test)
}

tasks.test {
    useJUnitPlatform()
    // These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
    enabled = gradle.startParameter.taskNames.any { "ch08-strangler-start" in it && "test" in it }
}
