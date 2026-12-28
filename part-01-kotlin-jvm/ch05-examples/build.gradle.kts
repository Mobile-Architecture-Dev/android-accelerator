plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    jvmArgs("--add-opens=java.base/java.util=ALL-UNNAMED")     // the tests look inside HashMap
}

// Counts how often two threads both read the old value (1.5.6).
tasks.register<JavaExec>("reorderingDemo") {
    mainClass = "com.androidaccelerator.p01.ch05.s6_memorymodel.ReorderingDemoKt"
    classpath = sourceSets.main.get().runtimeClasspath
}
