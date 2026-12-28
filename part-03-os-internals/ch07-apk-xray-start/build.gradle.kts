plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

application { mainClass = "com.androidaccelerator.p03.ch07.xray.MainKt" }

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    // These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
    enabled = gradle.startParameter.taskNames.any { "ch07-apk-xray-start" in it }
}
