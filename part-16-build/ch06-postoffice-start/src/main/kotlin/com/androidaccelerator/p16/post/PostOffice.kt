package com.androidaccelerator.p16.post

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration

class PostOfficeProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor =
        PostOffice(environment.codeGenerator, environment.logger)
}

/**
 * For `@Route("orders/{id}") data class OrderScreen(val id: String)` the post office writes
 * `fun OrderScreen.toPath(): String = "orders/${id}"`, and one list `allRoutes` with every address.
 *
 * This version was written on a Friday. Six of the eight tests are red.
 */
class PostOffice(private val files: CodeGenerator, private val log: KSPLogger) : SymbolProcessor {
    private val routes = mutableListOf<String>()

    override fun process(resolver: Resolver): List<KSAnnotated> {
        resolver.getSymbolsWithAnnotation(ANNOTATION).filterIsInstance<KSClassDeclaration>().forEach { screen ->
            val name = screen.simpleName.asString()
            val path = screen.annotations.first().arguments.first().value as String
            files.createNewFile(Dependencies.ALL_FILES, "routes", "${name}Route").writer().use {
                it.write("package routes\n\nfun ${screen.qualifiedName!!.asString()}.toPath(): String = \"$path\"\n")
            }
            routes += path
        }
        return emptyList()
    }

    private companion object {
        const val ANNOTATION = "com.androidaccelerator.p16.post.Route"
    }
}
