package com.androidaccelerator.p16.post

import com.google.devtools.ksp.getDeclaredProperties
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
import com.google.devtools.ksp.validate

class PostOfficeProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor =
        PostOffice(environment.codeGenerator, environment.logger)
}

/**
 * For `@Route("orders/{id}") data class OrderScreen(val id: String)` the post office writes
 * `fun OrderScreen.toPath(): String = "orders/${id}"`, and one list `allRoutes` with every address.
 */
class PostOffice(private val files: CodeGenerator, private val log: KSPLogger) : SymbolProcessor {
    private class Address(val path: String, val file: KSFile)

    private val addresses = mutableListOf<Address>()

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val (ready, later) = resolver.getSymbolsWithAnnotation(ANNOTATION).partition { it.validate() }
        ready.filterIsInstance<KSClassDeclaration>().forEach(::deliver)
        return later
    }

    private fun deliver(screen: KSClassDeclaration) {
        val route = screen.annotations.first { it.shortName.asString() == "Route" }
        val path = route.arguments.first { it.name?.asString() == "path" }.value as String
        val properties = screen.getDeclaredProperties().map { it.simpleName.asString() }.toSet()
        val lost = PLACEHOLDER.findAll(path).map { it.groupValues[1] }.filter { it !in properties }.toList()
        if (lost.isNotEmpty()) return log.error("@Route(\"$path\"): ${screen.simpleName.asString()} has no property ${lost.joinToString()}", screen)

        val file = screen.containingFile!!
        val body = PLACEHOLDER.replace(path) { "\${${it.groupValues[1]}}" }
        files.createNewFile(Dependencies(aggregating = false, file), "routes", "${screen.simpleName.asString()}Route").writer().use {
            it.write("package routes\n\nfun ${screen.qualifiedName!!.asString()}.toPath(): String = \"$body\"\n")
        }
        addresses += Address(path, file)
    }

    override fun finish() {
        val sources = addresses.map { it.file }.distinct().toTypedArray()
        val list = addresses.map { it.path }.sorted().joinToString { "\"$it\"" }
        files.createNewFile(Dependencies(aggregating = true, *sources), "routes", "AllRoutes").writer().use {
            it.write("package routes\n\nval allRoutes: List<String> = listOf($list)\n")
        }
    }

    private companion object {
        const val ANNOTATION = "com.androidaccelerator.p16.post.Route"
        val PLACEHOLDER = Regex("""\{(\w+)}""")
    }
}
