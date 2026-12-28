plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    // These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
    enabled = gradle.startParameter.taskNames.any { "ch03-bytecode-start" in it && "test" in it }
}

// Prints the bytecode of the five snippets. Look only after you've written your predictions.
tasks.register<JavaExec>("showBytecode") {
    mainClass = "com.androidaccelerator.p01.ch03.bytecode.JavapKt"
    classpath = sourceSets.main.get().runtimeClasspath
}
