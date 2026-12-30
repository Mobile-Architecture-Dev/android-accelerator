// Everybody gets everything. That's simple!
subprojects {
    apply(plugin = "java-library")
    version = "1.0"

    if (name != "core" && name != "network") {
        dependencies {
            "api"(project(":core"))
            "api"(project(":network"))
        }
    }

    tasks.create("options") {
        doLast { println(project.tasks.getByName<JavaCompile>("compileJava").options.compilerArgs) }
    }
}
