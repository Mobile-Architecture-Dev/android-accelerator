plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ksp)
}

dependencies {
    implementation(libs.dagger)
    ksp(libs.dagger.compiler)
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }
