plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.coroutines.core)

    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    // These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
    enabled = gradle.startParameter.taskNames.any { "ch02-escape-room-start" in it && "test" in it }
}

// Runs all ten rooms and prints what happened: ./gradlew -q :part-02-coroutines:ch02-escape-room-start:play
tasks.register<JavaExec>("play") {
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "com.androidaccelerator.p02.ch02.escape.PlayKt"
}
