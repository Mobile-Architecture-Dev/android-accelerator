plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.coroutines.core)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.gson)
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }
