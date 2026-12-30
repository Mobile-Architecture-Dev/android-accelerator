plugins {
    id("snail.library")
    application
}

application { mainClass = "snail.app.App" }

dependencies {
    implementation(project(":checkout"))
    implementation(project(":profile"))
}

/** Support wants to know which build a customer has. The version is enough. A time would make each build a new one. */
@CacheableTask
abstract class BuildInfoTask : DefaultTask() {
    @get:Input abstract val version: Property<String>
    @get:OutputDirectory abstract val folder: DirectoryProperty
    @TaskAction fun write() = folder.file("build-info.properties").get().asFile.writeText("version=${version.get()}\n")
}

val buildInfo = tasks.register<BuildInfoTask>("buildInfo") {
    version = project.version.toString()
    folder = layout.buildDirectory.dir("info")
}
sourceSets.main { resources.srcDir(buildInfo) }
