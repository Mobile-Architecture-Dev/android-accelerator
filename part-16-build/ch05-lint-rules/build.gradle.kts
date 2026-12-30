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

// Lint finds our rules by this line in the JAR. (Or by a file in META-INF/services.)
tasks.jar { manifest { attributes("Lint-Registry-v2" to "com.androidaccelerator.p16.lint.TeamRegistry") } }
