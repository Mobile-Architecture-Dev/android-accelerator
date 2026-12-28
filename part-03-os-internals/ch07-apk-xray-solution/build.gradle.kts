plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

application { mainClass = "com.androidaccelerator.p03.ch07.xray.MainKt" }

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }
