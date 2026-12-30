plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ksp)
}

dependencies {
    ksp(libs.room3.compiler)
    implementation(libs.room3.runtime)
    implementation(libs.sqlite.bundled)
    implementation(libs.coroutines.core)
    implementation(libs.room3.paging)
    implementation(libs.androidx.paging.common)
    testImplementation(libs.androidx.paging.testing)
    testImplementation(kotlin("test"))
    testImplementation(libs.coroutines.test)
}

tasks.test { useJUnitPlatform() }
