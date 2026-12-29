plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(project(":part-09-architecture:ch07-shop-cart-api"))
    implementation(project(":part-09-architecture:ch07-shop-cart-impl"))
    implementation(project(":part-09-architecture:ch07-shop-product"))
    testImplementation(kotlin("test"))
    testImplementation(libs.coroutines.test)
    testImplementation(libs.konsist)
}

tasks.test { useJUnitPlatform() }
