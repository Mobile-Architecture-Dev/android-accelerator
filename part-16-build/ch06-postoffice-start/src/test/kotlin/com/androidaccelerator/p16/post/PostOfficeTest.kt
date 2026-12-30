@file:OptIn(ExperimentalCompilerApi::class)

package com.androidaccelerator.p16.post

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider
import com.google.devtools.ksp.symbol.KSAnnotated
import com.tschuchort.compiletesting.JvmCompilationResult
import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.KotlinCompilation.ExitCode
import com.tschuchort.compiletesting.SourceFile
import com.tschuchort.compiletesting.configureKsp
import java.io.OutputStream
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi

/** Acceptance tests. Don't change them. Each one compiles a small shop with your processor. */
class PostOfficeTest {
    private class Promise(val aggregating: Boolean, val from: List<String>)

    private val promises = mutableMapOf<String, Promise>()
    private val order = mutableListOf<String>()

    /** Writes down what the processor promises for each file. */
    private inner class Listening(private val real: CodeGenerator) : CodeGenerator by real {
        override fun createNewFile(dependencies: Dependencies, packageName: String, fileName: String, extensionName: String): OutputStream {
            promises[fileName] = Promise(dependencies.aggregating, dependencies.originatingFiles.map { it.fileName })
            order += fileName
            return real.createNewFile(dependencies, packageName, fileName, extensionName)
        }
    }

    private fun compile(source: String, vararg others: SymbolProcessorProvider): JvmCompilationResult = KotlinCompilation().apply {
        sources = listOf(SourceFile.kotlin("Screens.kt", "package shop\nimport com.androidaccelerator.p16.post.Route\n$source"))
        configureKsp {
            symbolProcessorProviders += SymbolProcessorProvider { PostOffice(Listening(it.codeGenerator), it.logger) }
            symbolProcessorProviders += others
        }
        inheritClassPath = true
        verbose = false
    }.compile()

    private fun works(source: String, vararg others: SymbolProcessorProvider) =
        compile(source, *others).also { assertEquals(ExitCode.OK, it.exitCode, it.messages) }

    private fun JvmCompilationResult.pathOf(screen: String, vararg arguments: Any): Any? {
        val type = classLoader.loadClass("shop.$screen")
        val one = type.constructors.first { it.parameterCount == arguments.size }.newInstance(*arguments)
        return classLoader.loadClass("routes.${screen}RouteKt").getMethod("toPath", type).invoke(null, one)
    }

    @Test fun `1 a route without a placeholder`() {
        assertEquals("home", works("@Route(\"home\") class HomeScreen").pathOf("HomeScreen"))
    }

    @Test fun `2 a placeholder is replaced with the property`() {
        val result = works("@Route(\"orders/{id}\") data class OrderScreen(val id: String)")
        assertEquals("orders/42", result.pathOf("OrderScreen", "42"))
    }

    @Test fun `3 two placeholders, and other annotations around`() {
        val result = works("@Deprecated(\"old\") @Route(\"shops/{shop}/items/{item}\") data class ItemScreen(val shop: String, val item: Int)")
        assertEquals("shops/a/items/7", result.pathOf("ItemScreen", "a", 7))
    }

    @Test fun `4 a typo in a placeholder is an error that names it`() {
        val result = compile("@Route(\"orders/{idd}\") data class OrderScreen(val id: String)")
        assertEquals(ExitCode.COMPILATION_ERROR, result.exitCode)
        assertContains(result.messages, "OrderScreen has no property idd")
        assertContains(result.messages, "Screens.kt:3", message = "The message should lead to the line")
    }

    @Test fun `5 one list knows all routes, sorted`() {
        val result = works("@Route(\"orders\") class OrdersScreen\n@Route(\"home\") class HomeScreen")
        assertEquals(listOf("home", "orders"), result.classLoader.loadClass("routes.AllRoutesKt").getMethod("getAllRoutes").invoke(null))
    }

    @Test fun `6 a route file depends on one source file, the list depends on all`() {
        works("@Route(\"home\") class HomeScreen")
        val route = assertNotNull(promises["HomeScreenRoute"])
        assertEquals(false, route.aggregating, "The route file is isolating")
        assertEquals(listOf("Screens.kt"), route.from)
        assertEquals(true, assertNotNull(promises["AllRoutes"], "No list yet").aggregating, "The list is aggregating")
    }

    @Test fun `7 a screen that uses a class from another processor waits for it`() {
        val result = works("@Route(\"orders\") class OrdersScreen { val sorting: Sorting? = null }", LateSorting(order))
        assertEquals("orders", result.pathOf("OrdersScreen"))
        assertEquals(listOf("Sorting", "OrdersScreenRoute"), order.take(2), "Look at the screen when all its types exist")
    }

    @Test fun `8 without any route the shop still compiles`() {
        works("class Plain")
    }

    /** Another processor. It writes the class `Sorting` in the first round. */
    private class LateSorting(private val order: MutableList<String>) : SymbolProcessorProvider {
        override fun create(environment: SymbolProcessorEnvironment) = object : SymbolProcessor {
            private var done = false
            override fun process(resolver: Resolver): List<KSAnnotated> {
                if (done) return emptyList()
                done = true
                order += "Sorting"
                environment.codeGenerator.createNewFile(Dependencies(false), "shop", "Sorting")
                    .writer().use { it.write("package shop\nclass Sorting\n") }
                return emptyList()
            }
        }
    }
}
