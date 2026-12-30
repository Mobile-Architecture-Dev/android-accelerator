// What each module of this project has in common. One place, one owner.
plugins {
    `java-library`
}

version = "1.0"

tasks.withType<JavaCompile>().configureEach { options.compilerArgs.add("-Xlint:all") }

tasks.register("options") {
    val args = tasks.named<JavaCompile>("compileJava").map { it.options.compilerArgs }
    doLast { println(args.get()) }
}
