package com.androidaccelerator.p16.r8

import com.android.tools.r8.CompilationFailedException
import com.android.tools.r8.CompilationMode
import com.android.tools.r8.Diagnostic
import com.android.tools.r8.DiagnosticsHandler
import com.android.tools.r8.JdkClassFileProvider
import com.android.tools.r8.OutputMode
import com.android.tools.r8.R8
import com.android.tools.r8.R8Command
import com.android.tools.r8.StringConsumer
import com.android.tools.r8.origin.Origin
import com.android.tools.r8.retrace.ProguardMapProducer
import com.android.tools.r8.retrace.Retrace
import com.android.tools.r8.retrace.RetraceCommand
import java.net.URLClassLoader
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipFile
import kotlin.io.path.extension
import kotlin.streams.asSequence

/**
 * Runs the real R8 on the classes of a module, in a unit test. It writes a normal JAR instead of a DEX file,
 * so the result can be started right here, without a phone.
 */
object Consultant {
    fun tidyUp(anyClassOfTheModule: Class<*>, rules: String): Tidied {
        val classes = Path.of(anyClassOfTheModule.protectionDomain.codeSource.location.toURI())
        val kotlin = Path.of(Unit::class.java.protectionDomain.codeSource.location.toURI())
        val jar = Files.createTempFile("tidied", ".jar")
        val mapping = StringBuilder()
        val usage = StringBuilder()
        val html = StringBuilder()
        val messages = mutableListOf<String>()
        val handler = object : DiagnosticsHandler {
            override fun info(info: Diagnostic) { messages += info.diagnosticMessage }
            override fun warning(warning: Diagnostic) { messages += warning.diagnosticMessage }
            override fun error(error: Diagnostic) { messages += error.diagnosticMessage }
        }
        val out = System.out
        val printed = java.io.ByteArrayOutputStream()
        val command = R8Command.builder(handler)
            .addProgramFiles(classFilesIn(classes))
            .addClasspathFiles(kotlin)
            .addLibraryResourceProvider(JdkClassFileProvider.fromSystemJdk())
            .addProguardConfiguration(rules.lines() + "-dontwarn org.jetbrains.annotations.**", Origin.unknown())
            .setProguardMapConsumer(StringConsumer { text, _ -> mapping.append(text) })
            .setProguardUsageConsumer(StringConsumer { text, _ -> usage.append(text) })
            .setConfigurationAnalysisHtmlReportConsumer(StringConsumer { text, _ -> html.append(text) })
            .enableLegacyFullModeForKeepRules(false) // Like AGP 9: keeping a class doesn't keep its constructor.
            .setMode(CompilationMode.RELEASE)
            .setOutput(jar, OutputMode.ClassFile)
            .build()
        synchronized(this) { // -whyareyoukeeping prints to the console. We'd like to read it.
            System.setOut(java.io.PrintStream(printed))
            try { R8.run(command) } catch (e: CompilationFailedException) {
                throw IllegalArgumentException(messages.joinToString("\n"), e)
            } finally { System.setOut(out) }
        }
        return Tidied(jar, mapping.toString(), usage.toString(), html.toString(), messages, printed.toString())
    }

    private fun classFilesIn(path: Path): List<Path> =
        if (Files.isDirectory(path)) Files.walk(path).use { all -> all.asSequence().filter { it.extension == "class" }.toList() }
        else listOf(path)
}

class Tidied(
    val jar: Path,
    val mapping: String,
    /** What was thrown away: the text of `-printusage`. */
    val usage: String,
    /** The report of the Configuration Analyzer. */
    val analysis: String,
    val messages: List<String>,
    val console: String,
) {
    /** The names after R8. */
    val classNames: List<String> = ZipFile(jar.toFile()).use { zip ->
        zip.entries().asSequence().map { it.name }.filter { it.endsWith(".class") }.map { it.removeSuffix(".class").replace('/', '.') }.sorted().toList()
    }

    val bytes: Long = Files.size(jar)

    /** Old name → new name. */
    val renamed: Map<String, String> = mapping.lines()
        .filter { !it.startsWith(" ") && !it.startsWith("#") && it.endsWith(":") }
        .associate { it.removeSuffix(":").split(" -> ").let { (old, new) -> old to new } }

    /** Is there anything left of this class, under any name? */
    fun contains(oldName: String) = (renamed[oldName] ?: oldName) in classNames

    private val loader = URLClassLoader(arrayOf(jar.toUri().toURL()), ChildFirst)

    /** Calls `public static String run(String)` in the tidied code. */
    fun start(className: String, argument: String): String =
        try {
            loader.loadClass(className).getMethod("run", String::class.java).invoke(null, argument) as String
        } catch (e: java.lang.reflect.InvocationTargetException) {
            throw e.targetException
        }

    fun retrace(stackTrace: String): String {
        var result = emptyList<String>()
        Retrace.run(
            RetraceCommand.builder()
                .setMappingSupplier(com.android.tools.r8.retrace.ProguardMappingSupplier.builder().setProguardMapProducer(ProguardMapProducer.fromString(mapping)).build())
                .setStackTrace(stackTrace.lines())
                .setRetracedStackTraceConsumer { result = it }
                .build(),
        )
        return result.joinToString("\n")
    }

    /** Only Kotlin and Java come from outside. Our own classes must come from the tidied JAR, or the test would lie. */
    private object ChildFirst : ClassLoader(ClassLoader.getPlatformClassLoader()) {
        override fun findClass(name: String): Class<*> =
            if (name.startsWith("kotlin.")) Consultant::class.java.classLoader.loadClass(name) else throw ClassNotFoundException(name)
    }
}
