@file:OptIn(ExperimentalCompilerApi::class)

package com.androidaccelerator.p16.testdata

import com.tschuchort.compiletesting.JvmCompilationResult
import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.KotlinCompilation.ExitCode
import com.tschuchort.compiletesting.SourceFile
import com.tschuchort.compiletesting.configureKsp
import com.tschuchort.compiletesting.kspSourcesDir
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi

/** A processor is a function from source text to source text. So we test it like one. */
class TestDataProcessorTest {
    private lateinit var compilation: KotlinCompilation

    private fun compile(source: String): JvmCompilationResult {
        compilation = KotlinCompilation().apply {
            sources = listOf(SourceFile.kotlin("Shop.kt", "package shop\nimport com.androidaccelerator.p16.testdata.TestData\n$source"))
            configureKsp { symbolProcessorProviders += TestDataProvider() }
            inheritClassPath = true
            verbose = false
        }
        return compilation.compile()
    }

    private fun generated(name: String) = compilation.kspSourcesDir.walk().single { it.name == name }.readText()

    @Test fun `every parameter gets a default`() {
        val result = compile("@TestData data class Order(val id: String, val items: Int, val note: String?, val tags: List<String>)")
        assertEquals(ExitCode.OK, result.exitCode, result.messages)
        println(generated("TestOrder.kt"))
        assertContains(generated("TestOrder.kt"), "id: kotlin.String = \"id\"")
        assertContains(generated("TestOrder.kt"), "tags: kotlin.collections.List<kotlin.String> = emptyList()")
    }

    @Test fun `data in data`() {
        val result = compile("@TestData data class Order(val buyer: Buyer)\n@TestData data class Buyer(val name: String)")
        assertEquals(ExitCode.OK, result.exitCode, result.messages)
        assertContains(generated("TestOrder.kt"), "buyer: shop.Buyer = shop.testBuyer()")
    }

    @Test fun `a type that the processor does not know stays required`() {
        val result = compile("class Money\n@TestData data class Order(val price: Money)")
        assertEquals(ExitCode.OK, result.exitCode, result.messages)
        assertContains(generated("TestOrder.kt"), "price: shop.Money,")
    }

    @Test fun `a wrong use gets a message with a place, and not a crash`() {
        val result = compile("@TestData class Order(val id: String)")
        assertEquals(ExitCode.COMPILATION_ERROR, result.exitCode)
        println(result.messages.lines().first { "@TestData needs" in it }.substringAfterLast("/"))
        assertContains(result.messages, "@TestData needs a data class")
    }
}
