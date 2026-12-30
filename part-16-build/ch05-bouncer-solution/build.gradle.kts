plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    compileOnly(libs.lint.api)
    testImplementation(libs.lint.api)
    testImplementation(libs.lint.cli)
    testImplementation(libs.lint.tests)
    testImplementation(libs.junit4)
}
