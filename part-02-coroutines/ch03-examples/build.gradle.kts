plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.coroutines.core)

    testImplementation(kotlin("test"))
    testImplementation(libs.coroutines.test)
}

tasks.test {
    useJUnitPlatform()
}

// Prints time and memory per call: ./gradlew -q :part-02-coroutines:ch03-examples:costDemo
tasks.register<JavaExec>("costDemo") {
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "com.androidaccelerator.p02.ch03.s7_cost.CostsKt"
}
