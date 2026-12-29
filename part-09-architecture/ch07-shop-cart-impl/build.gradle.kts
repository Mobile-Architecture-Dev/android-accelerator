plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(project(":part-09-architecture:ch07-shop-cart-api"))
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }
