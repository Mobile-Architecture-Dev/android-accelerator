plugins {
    alias(libs.plugins.kotlin.jvm)
}

// No kotlinx.coroutines here: that's the point of the lab.
dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
