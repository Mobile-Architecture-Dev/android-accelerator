plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

application { mainClass = "com.androidaccelerator.p03.ch01.tree.MainKt" }

dependencies { testImplementation(kotlin("test")) }

tasks.test {
    useJUnitPlatform()
}
