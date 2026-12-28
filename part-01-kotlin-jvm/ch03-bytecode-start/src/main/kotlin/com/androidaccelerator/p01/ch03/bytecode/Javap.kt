package com.androidaccelerator.p01.ch03.bytecode

import java.io.PrintWriter
import java.io.StringWriter
import java.util.spi.ToolProvider

val snippetClasses = listOf("Snippet1CounterKt", "Snippet2TimingKt", "Snippet3BannerKt", "Settings", "Snippet5LimitsKt")

private const val PACKAGE = "com.androidaccelerator.p01.ch03.bytecode"

/** The output of `javap -p -c` for one compiled class of this package. */
fun javap(className: String): String {
    val tool = ToolProvider.findFirst("javap").orElseThrow { IllegalStateException("Run this with a JDK, not a JRE") }
    val classes = Settings::class.java.protectionDomain.codeSource.location.path
    val out = StringWriter()
    tool.run(PrintWriter(out), PrintWriter(out), "-p", "-c", "-cp", classes, "$PACKAGE.$className")
    return out.toString()
}

/** The part of the output that belongs to one method. */
fun javapMethod(className: String, method: String): String =
    javap(className).split("\n\n").single { Regex("""^.* $method\(.*\);$""", RegexOption.MULTILINE).containsMatchIn(it) }

fun main() = snippetClasses.forEach { println(javap(it)) }
