plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

application { mainClass = "com.androidaccelerator.p03.ch01.tree.MainKt" }

dependencies { testImplementation(kotlin("test")) }

tasks.test {
    useJUnitPlatform()
    // These tests fail until you finish the lab, so a plain `./gradlew build` skips them.
    enabled = gradle.startParameter.taskNames.any { "ch01-process-tree-start" in it && "test" in it }
}
