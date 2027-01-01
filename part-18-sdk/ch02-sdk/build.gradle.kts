plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    explicitApi() // Public things must say that they're public, and which type they return.

    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation() // ./gradlew checkKotlinAbi compares with the file in api/
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }
