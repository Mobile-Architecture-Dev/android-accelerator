plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }

// Prints what the collector does while two kinds of code run (1.6.4).
tasks.register<JavaExec>("generationsDemo") {
    mainClass = "com.androidaccelerator.p01.ch06.s4_generations.GenerationsDemoKt"
    classpath = sourceSets.main.get().runtimeClasspath
    jvmArgs("-Xmx256m", "-XX:+UseSerialGC")
}
