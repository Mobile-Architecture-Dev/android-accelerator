import java.time.Instant

plugins { application }

application { mainClass = "snail.app.App" }

dependencies {
    api(project(":checkout"))
    api(project(":profile"))
}

tasks.withType<JavaCompile> { options.compilerArgs.add("-Xlint:all") }

// Support wants to know which build a customer has.
val buildInfo = tasks.create("buildInfo") {
    val file = file("build/info/build-info.properties")
    outputs.file(file)
    outputs.upToDateWhen { false }
    doLast { file.writeText("version=${project.version}\ntime=${Instant.now()}\n") }
}
sourceSets.main { resources.srcDir(files("build/info").builtBy(buildInfo)) }
