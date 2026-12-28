package com.androidaccelerator.p01.ch03

import com.androidaccelerator.p01.ch03.s1_functions.FieldValidator
import com.androidaccelerator.p01.ch03.s1_functions.byLambda
import com.androidaccelerator.p01.ch03.s1_functions.byReference
import com.androidaccelerator.p01.ch03.s1_functions.firstError
import com.androidaccelerator.p01.ch03.s1_functions.greet
import com.androidaccelerator.p01.ch03.s1_functions.maxLength
import com.androidaccelerator.p01.ch03.s1_functions.notBlank
import com.androidaccelerator.p01.ch03.s1_functions.retry
import com.androidaccelerator.p01.ch03.s2_lambdas.Ticker
import com.androidaccelerator.p01.ch03.s2_lambdas.constantLabel
import com.androidaccelerator.p01.ch03.s2_lambdas.labelFor
import com.androidaccelerator.p01.ch03.s2_lambdas.sum
import com.androidaccelerator.p01.ch03.s3_inline.Database
import com.androidaccelerator.p01.ch03.s3_inline.TaskQueue
import com.androidaccelerator.p01.ch03.s3_inline.Tracer
import com.androidaccelerator.p01.ch03.s3_inline.countNonNegative
import com.androidaccelerator.p01.ch03.s3_inline.firstNegative
import com.androidaccelerator.p01.ch03.s3_inline.loadProfile
import com.androidaccelerator.p01.ch03.s3_inline.postSafely
import com.androidaccelerator.p01.ch03.s4_delegation.AppSettings
import com.androidaccelerator.p01.ch03.s4_delegation.CachingOrderRepository
import com.androidaccelerator.p01.ch03.s4_delegation.DownloadState
import com.androidaccelerator.p01.ch03.s4_delegation.KeyValueStore
import com.androidaccelerator.p01.ch03.s4_delegation.RemoteOrderRepository
import com.androidaccelerator.p01.ch03.s5_bytecode.priceLabel
import com.androidaccelerator.p01.ch03.s5_bytecode.samePrice
import com.androidaccelerator.p01.ch03.s6_interop.ImageLoader
import com.androidaccelerator.p01.ch03.s6_interop.JavaCaller
import com.androidaccelerator.p01.ch03.s6_interop.PlainLoader
import java.io.IOException
import java.lang.reflect.Modifier
import kotlin.jvm.internal.Ref
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

private const val PKG = "com.androidaccelerator.p01.ch03"

/** Checks the outputs and the generated code that chapter 1.3 promises. */
class ClaimsTest {
    private fun methodsOf(name: String) = Class.forName("$PKG.$name").declaredMethods.toList()

    @Test
    fun `1_3_1 functions as values`() {
        val attempts = mutableListOf<Int>()
        val result = retry(times = 3) { attempt ->
            attempts += attempt
            if (attempt < 3) throw IOException("offline") else "ok"
        }
        assertEquals("ok", result)
        assertEquals(listOf(1, 2, 3), attempts)
        assertFailsWith<IOException> { retry(3, { it !is IOException }) { throw IOException() } }
        assertEquals(byLambda("kotlin"), byReference("kotlin"))
        assertEquals("Hello, Ana", greet("Ana"))
        val validators: List<FieldValidator> = listOf(notBlank, maxLength(3))
        assertEquals("At most 3 characters", firstError("kotlin", validators))
        assertNull(firstError("ok", validators))
    }

    @Test
    fun `1_3_2 a captured var lives in an IntRef`() {
        assertEquals(6, sum(listOf(1, 2, 3)))
        val lambda = methodsOf("s2_lambdas.CapturesKt").single { it.name.startsWith("sum\$lambda") }
        assertEquals(Ref.IntRef::class.java, lambda.parameterTypes.first())
    }

    @Test
    fun `1_3_2 a lambda that captures is a new object each time (on this JVM)`() {
        assertSame(constantLabel(), constantLabel())
        assertNotSame(labelFor("7"), labelFor("7"))
    }

    @Test
    fun `1_3_2 a function reference passed twice is two Runnables`() {
        val ticker = Ticker()
        com.androidaccelerator.p01.ch03.s2_lambdas.buggy.CountdownPresenter(ticker).apply { start(); stop() }
        assertEquals(1, ticker.size())                      // still ticking

        val clean = Ticker()
        com.androidaccelerator.p01.ch03.s2_lambdas.fixed.CountdownPresenter(clean).apply { start(); stop() }
        assertEquals(0, clean.size())
    }

    @Test
    fun `1_3_3 inline functions leave no lambda behind`() {
        assertEquals("Profile 7", loadProfile("7"))
        assertTrue(methodsOf("s3_inline.TracedKt").none { "lambda" in it.name })
        assertEquals(-2, firstNegative(listOf(1, -2, -3)))
        assertEquals(2, countNonNegative(listOf(1, -2, 3)))
    }

    @Test
    fun `1_3_3 crossinline work runs later`() {
        val queue = TaskQueue()
        val log = mutableListOf<String>()
        queue.postSafely(work = { log += "work"; error("boom") }, onError = { log += "${it.message}" })
        assertEquals(emptyList(), log)
        queue.runAll()
        assertEquals(listOf("work", "boom"), log)
    }

    @Test
    fun `1_3_3 a non-local return skips the commit`() {
        val broken = Database()
        com.androidaccelerator.p01.ch03.s3_inline.buggy.saveOrder(broken, emptyList())
        assertEquals(listOf("begin"), broken.log)           // never closed

        val fixed = Database()
        com.androidaccelerator.p01.ch03.s3_inline.fixed.saveOrder(fixed, emptyList())
        assertEquals(listOf("begin", "commit"), fixed.log)
    }

    @Test
    fun `1_3_3 the thin wrapper traces failures too`() {
        val log = mutableListOf<String>()
        assertFailsWith<IOException> { Tracer { log += it }.trace("save") { throw IOException() } }
        assertEquals(listOf("> save", "< save"), log)
    }

    @Test
    fun `1_3_4 class delegation forwards, it doesn't override the origin's own calls`() {
        val repository = CachingOrderRepository(RemoteOrderRepository())
        repository.findAll(listOf("1", "2"))
        assertEquals(emptySet(), repository.cachedIds)      // findAll never used our find
        repository.find("1")
        assertEquals(setOf("1"), repository.cachedIds)
    }

    @Test
    fun `1_3_4 property delegates`() {
        val state = DownloadState(mapOf("wifiOnly" to true))
        state.progress = 10
        state.progress = 10                                 // observable reports equal values too
        assertEquals(listOf("progress: 0 -> 10", "progress: 10 -> 10"), state.changes)
        state.maxParallel = 99
        assertEquals(2, state.maxParallel)
        assertTrue(state.wifiOnly)

        val saved = mutableMapOf<String, String>()
        val settings = AppSettings(object : KeyValueStore {
            override fun getString(key: String) = saved[key]
            override fun putString(key: String, value: String) { saved[key] = value }
        })
        assertEquals("system", settings.theme)
        settings.theme = "dark"
        assertEquals("dark", settings.theme)
        assertEquals(mapOf("theme" to "dark"), saved)
    }

    @Test
    fun `1_3_5 nullable Int is boxed, default arguments add a method`() {
        assertEquals("Free", priceLabel(null))
        assertEquals("5 EUR", priceLabel(5))
        assertTrue(samePrice(1_000, 1_000))
        val methods = methodsOf("s5_bytecode.PriceLabelKt")
        assertEquals(Integer::class.java, methods.single { it.name == "priceLabel" }.parameterTypes.first())
        assertEquals(1, methods.count { it.name == "priceLabel\$default" })
    }

    @Test
    fun `1_3_6 what Java sees`() {
        val loads = methodsOf("s6_interop.ImageLoader").filter { it.name == "load" }
        assertEquals(setOf(2, 3, 4), loads.map { it.parameterCount }.toSet())
        assertEquals(1, methodsOf("s6_interop.PlainLoader").count { it.name == "load" })
        assertTrue(Modifier.isStatic(ImageLoader::class.java.getMethod("create").modifiers))
        assertFalse(PlainLoader::class.java.methods.any { it.name == "create" })
        assertEquals(listOf(IOException::class.java), ImageLoader::class.java.getMethod("clearCache").exceptionTypes.toList())
        JavaCaller.withAnnotations()
        JavaCaller.withoutAnnotations()
    }
}
