package com.androidaccelerator.p16.testdata

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFile
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSValueParameter
import com.google.devtools.ksp.symbol.Modifier
import com.google.devtools.ksp.validate

/** KSP finds this class by its name in META-INF/services. */
class TestDataProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor =
        TestDataProcessor(environment.codeGenerator, environment.logger, withList = environment.options["testdata.list"] != "false")
}

class TestDataProcessor(
    private val files: CodeGenerator,
    private val log: KSPLogger,
    private val withList: Boolean,
) : SymbolProcessor {
    private class Written(val name: String, val source: KSFile) // Text, no symbols: those die with their round.

    private val written = mutableListOf<Written>()

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val (ready, later) = resolver.getSymbolsWithAnnotation(ANNOTATION).partition { it.validate() }
        ready.filterIsInstance<KSClassDeclaration>().forEach { type ->
            if (Modifier.DATA in type.modifiers) write(type) else log.error("@TestData needs a data class", type)
        }
        return later // Something they use doesn't exist yet. KSP gives them back in the next round.
    }

    private fun write(type: KSClassDeclaration) {
        log.info("TestData looks at ${type.simpleName.asString()}")
        val name = type.simpleName.asString()
        val parameters = type.primaryConstructor!!.parameters
        val signature = parameters.joinToString("\n") { "    ${it.name!!.asString()}: ${it.source()}${it.default()}," }
        val arguments = parameters.joinToString { "${it.name!!.asString()} = ${it.name!!.asString()}" }

        // Isolating: this file depends on one source file. Nothing else can change it.
        files.createNewFile(Dependencies(aggregating = false, type.containingFile!!), type.packageName.asString(), "Test$name")
            .writer().use { it.write("package ${type.packageName.asString()}\n\nfun test$name(\n$signature\n) = $name($arguments)\n") }
        written += Written(name, type.containingFile!!)
    }

    /** Aggregating: this list depends on all files, also on those that somebody writes tomorrow. */
    override fun finish() {
        if (written.isEmpty() || !withList) return
        val sources = written.map { it.source }.distinct().toTypedArray()
        val names = written.map { it.name }.sorted()
        files.createNewFile(Dependencies(aggregating = true, *sources), PACKAGE, "AllTestData")
            .writer().use { it.write("package $PACKAGE\n\nval allTestData = listOf(${names.joinToString { name -> "\"$name\"" }})\n") }
    }

    private fun KSValueParameter.source(): String = type.resolve().source()

    private fun KSType.source(): String {
        val generics = if (arguments.isEmpty()) "" else arguments.joinToString(prefix = "<", postfix = ">") { it.type!!.resolve().source() }
        return declaration.qualifiedName!!.asString() + generics + if (isMarkedNullable) "?" else ""
    }

    private fun KSValueParameter.default(): String {
        val type = type.resolve()
        val value = when {
            type.isMarkedNullable -> "null"
            type.declaration.annotations.any { it.shortName.asString() == "TestData" } ->
                "${type.declaration.packageName.asString()}.test${type.declaration.simpleName.asString()}()"
            else -> DEFAULTS[type.declaration.qualifiedName!!.asString()]?.replace("%", name!!.asString())
        }
        return if (value == null) "" else " = $value" // No idea? Then the test has to say it.
    }

    private companion object {
        const val PACKAGE = "com.androidaccelerator.p16.testdata"
        const val ANNOTATION = "$PACKAGE.TestData"
        val DEFAULTS = mapOf(
            "kotlin.String" to "\"%\"", "kotlin.Int" to "1", "kotlin.Long" to "1L", "kotlin.Boolean" to "false",
            "kotlin.collections.List" to "emptyList()",
        )
    }
}
