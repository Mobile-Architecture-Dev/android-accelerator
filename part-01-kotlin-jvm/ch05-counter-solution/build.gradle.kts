plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }

// A rough comparison of the four fixes. It isn't a benchmark.
tasks.register<JavaExec>("compare") {
    mainClass = "com.androidaccelerator.p01.ch05.counter.CompareKt"
    classpath = sourceSets.main.get().runtimeClasspath
}
