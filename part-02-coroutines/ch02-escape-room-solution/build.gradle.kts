plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.coroutines.core)

    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

// Runs all ten rooms and prints what happened: ./gradlew -q :part-02-coroutines:ch02-escape-room-solution:play
tasks.register<JavaExec>("play") {
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "com.androidaccelerator.p02.ch02.escape.PlayKt"
}
