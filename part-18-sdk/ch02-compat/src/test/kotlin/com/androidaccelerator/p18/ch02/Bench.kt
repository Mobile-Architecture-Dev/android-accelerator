package com.androidaccelerator.p18.ch02

import org.jetbrains.kotlin.cli.common.ExitCode
import org.jetbrains.kotlin.cli.jvm.K2JVMCompiler
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import java.lang.reflect.InvocationTargetException
import java.net.URLClassLoader
import java.nio.file.Files

/**
 * Plays an update of a library, with the real compiler.
 * The app is compiled against version 1. Then version 2 comes in, once with a new compilation, and once without.
 */
object Bench {
    private val stdlib = Unit::class.java.protectionDomain.codeSource.location.toURI().let(::File).path

    data class Outcome(val before: String, val binary: String, val source: String)

    fun update(from: String, to: String, app: String): Outcome {
        val v1 = compile(mapOf("Lib.kt" to from)).getOrThrow()
        val v2 = compile(files(to)).getOrThrow()
        val oldApp = compile(mapOf("App.kt" to app), v1).getOrThrow()
        return Outcome(
            before = run(oldApp, v1),
            binary = run(oldApp, v2),                                                       // 👈 nobody compiles the app again
            source = compile(mapOf("App.kt" to app), v2).fold({ run(it, v2) }, { "doesn't compile" }),
        )
    }

    /** `//// Name.kt` starts another file. */
    private fun files(text: String): Map<String, String> =
        if (!text.contains("//// ")) mapOf("Lib.kt" to text)
        else text.split("//// ").filter { it.isNotBlank() }.associate { it.lines().first().trim() to it.lines().drop(1).joinToString("\n") }

    private fun compile(sources: Map<String, String>, library: File? = null): Result<File> {
        val dir = Files.createTempDirectory("bench").toFile()
        val out = File(dir, "out")
        sources.forEach { (name, text) -> File(dir, name).writeText(text) }
        val log = ByteArrayOutputStream()
        val code = K2JVMCompiler().exec(
            PrintStream(log), "-d", out.path, "-no-stdlib", "-no-reflect", "-nowarn", "-opt-in=kotlin.ExperimentalVersionOverloading",
            "-cp", listOfNotNull(stdlib, library?.path).joinToString(File.pathSeparator), *sources.keys.map { File(dir, it).path }.toTypedArray(),
        )
        return if (code == ExitCode.OK) Result.success(out) else Result.failure(IllegalStateException(log.toString()))
    }

    private fun run(app: File, library: File): String =
        URLClassLoader(arrayOf(app.toURI().toURL(), library.toURI().toURL()), Unit::class.java.classLoader).use { loader ->
            try {
                loader.loadClass("AppKt").getMethod("app").invoke(null).toString()
            } catch (e: InvocationTargetException) {
                e.targetException.javaClass.simpleName
            }
        }
}
