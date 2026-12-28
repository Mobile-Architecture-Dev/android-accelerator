plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }

// Prints the bytecode of the five snippets.
tasks.register<JavaExec>("showBytecode") {
    mainClass = "com.androidaccelerator.p01.ch03.bytecode.JavapKt"
    classpath = sourceSets.main.get().runtimeClasspath
}
