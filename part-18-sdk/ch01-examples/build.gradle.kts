plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

// Each candidate gets its own list of files, so that we can weigh exactly what it brings along.
val candidates = mapOf(
    "gson" to libs.gson,
    "moshi" to libs.moshi.kotlin,
    "serialization" to libs.kotlinx.serialization.json,
    "okhttp" to libs.okhttp,
    "ktor" to libs.ktor.client.okhttp,
)
val files = candidates.map { (name, library) ->
    val bag = configurations.create("candidate-$name") {
        attributes { attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME)) }
    }
    dependencies.add(bag.name, library)
    name to bag
}

dependencies {
    implementation(libs.gson)
    implementation(libs.moshi.kotlin)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.r8)
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    testLogging { showStandardStreams = true }
    maxHeapSize = "2g"
    files.forEach { (name, bag) ->
        inputs.files(bag)
        val paths: FileCollection = bag
        jvmArgumentProviders.add(CommandLineArgumentProvider { listOf("-Dcandidate.$name=${paths.asPath}") })
    }
}
