plugins {
    alias(libs.plugins.kotlin.jvm)
}

val tools = configurations.create("tools")

dependencies {
    tools(project(":part-16-build:ch06-annotations"))
    tools(project(":part-16-build:ch06-processor"))
    testImplementation(project(":part-16-build:testkit"))
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
    inputs.files(tools).withNormalizer(ClasspathNormalizer::class)
    val path = tools.elements.map { files -> files.joinToString(File.pathSeparator) { it.asFile.path } }
    val kotlin = libs.versions.kotlin.get()
    val ksp = libs.versions.ksp.get()
    doFirst {
        systemProperty("tools", path.get())
        systemProperty("kotlinVersion", kotlin)
        systemProperty("kspVersion", ksp)
    }
}
