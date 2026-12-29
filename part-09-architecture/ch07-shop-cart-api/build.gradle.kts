plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    api(libs.coroutines.core) // 👈 `api`, because Flow is in our public interface
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }
