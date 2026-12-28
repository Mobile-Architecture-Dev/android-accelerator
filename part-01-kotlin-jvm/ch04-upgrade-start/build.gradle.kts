plugins {
    alias(libs.plugins.kotlin.jvm)
}

// Lab step 1: turn on the policy here (explicit API mode, warnings as errors,
// the return value checker), and let the compiler tell you what's wrong.

dependencies {
    implementation(libs.coroutines.core)
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    // These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
    enabled = gradle.startParameter.taskNames.any { "ch04-upgrade-start" in it && "test" in it }
}
