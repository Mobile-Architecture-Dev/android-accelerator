plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.shadow)
}

dependencies {
    implementation(libs.gson) { exclude(group = "com.google.errorprone") }
    testImplementation(kotlin("test"))
}

// Our own copy of Gson, under another name. Nobody outside can collide with it, and nobody can update it.
tasks.shadowJar {
    archiveClassifier = ""
    relocate("com.google.gson", "com.androidaccelerator.p18.stowaway.shaded.gson")
    dependencies { include(dependency("com.google.code.gson:gson:.*")) }
}

tasks.jar { archiveClassifier = "thin" }

tasks.test {
    useJUnitPlatform()
    testLogging { showStandardStreams = true }
    val fat = tasks.shadowJar.flatMap { it.archiveFile }
    val thin = tasks.jar.flatMap { it.archiveFile }
    inputs.files(fat, thin)
    jvmArgumentProviders.add(CommandLineArgumentProvider { listOf("-Dfat=${fat.get()}", "-Dthin=${thin.get()}") })
}
