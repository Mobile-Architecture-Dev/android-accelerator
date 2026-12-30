plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.pitest)
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }

// Changes the code in small ways, and checks whether a test notices.
// ./gradlew :part-13-testing:ch05-examples:pitest           with the good tests
// ./gradlew :part-13-testing:ch05-examples:pitest -Pweak    with the ones that check nothing
pitest {
    pitestVersion = libs.versions.pitest.core.get()
    junit5PluginVersion = libs.versions.pitest.junit5.get()
    targetClasses = listOf("com.androidaccelerator.p13.ch05.DiscountKt")
    val tests = if (providers.gradleProperty("weak").isPresent) "WeakDiscountTest" else "DiscountTest"
    targetTests = listOf("com.androidaccelerator.p13.ch05.$tests")
    outputFormats = listOf("CSV", "HTML")
    timestampedReports = false
}
