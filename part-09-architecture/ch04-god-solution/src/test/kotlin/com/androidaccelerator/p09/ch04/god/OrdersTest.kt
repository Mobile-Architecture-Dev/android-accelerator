package com.androidaccelerator.p09.ch04.god

import android.os.Looper
import android.widget.Button
import android.widget.TextView
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController

/** These tests only see the screen and the server. That's why they fit before, during, and after the refactoring. */
@RunWith(RobolectricTestRunner::class)
class OrdersTest {
    private val calls = AtomicInteger()
    @Volatile private var onMain = false
    @Volatile private var answer: () -> String = { TWO }

    private fun start(): ActivityController<MainActivity> {
        MainActivity.server = OrderServer {
            calls.incrementAndGet(); if (Looper.myLooper() == Looper.getMainLooper()) onMain = true
            answer()
        }
        return Robolectric.buildActivity(MainActivity::class.java).setup()
    }
    private fun ActivityController<MainActivity>.text(tag: String): String =
        get().window.decorView.findViewWithTag<TextView>(tag).text.toString()
    private fun ActivityController<MainActivity>.waitFor(tag: String, part: String) {
        val end = System.nanoTime() + 3_000_000_000
        while (part !in text(tag)) {
            if (System.nanoTime() > end) throw AssertionError("'$tag' should contain '$part', but it says '${text(tag)}'")
            Thread.sleep(5); shadowOf(Looper.getMainLooper()).idle()
        }
    }
    private fun ActivityController<MainActivity>.refresh() { get().window.decorView.findViewWithTag<Button>("refresh").performClick() }

    @Test fun `1 shows the orders`() { val app = start(); app.waitFor("orders", "Lamp"); app.waitFor("orders", "on its way") }

    @Test fun `2 refresh asks again`() {
        val app = start(); app.waitFor("orders", "Lamp")
        answer = { """[{"id":3,"item":"Chair","cents":8000,"state":"DELIVERED"}]""" }
        app.refresh(); app.waitFor("orders", "Chair")
    }

    @Test fun `3 the network stays off the main thread`() { start().waitFor("orders", "Lamp"); assertFalse(onMain) }

    @Test fun `4 a rotation doesn't load again`() {
        val app = start(); app.waitFor("orders", "Lamp")
        app.recreate(); app.waitFor("orders", "Lamp")
        assertEquals(1, calls.get())
    }

    @Test fun `5 offline, the old orders stay, with a message`() {
        val app = start(); app.waitFor("orders", "Lamp")
        answer = { throw IOException("no network") }
        app.refresh(); app.waitFor("message", "You're offline")
        assertTrue("Lamp" in app.text("orders"))
        answer = { TWO }
        app.refresh(); app.waitFor("message", "")
    }

    @Test fun `6 one broken order doesn't take the others with it`() {
        answer = { """[{"id":1,"item":"Lamp","cents":4999,"state":"SHIPPED"},{"id":2,"item":"Broken"},{"id":3,"item":"Chair","cents":8000,"state":"BEAMED"}]""" }
        val app = start(); app.waitFor("orders", "Lamp"); app.waitFor("orders", "Chair")
        assertFalse("Broken" in app.text("orders"))
    }

    @Test fun `7 the price is right`() {
        answer = { """[{"id":1,"item":"Lamp","cents":4905,"state":"SHIPPED"}]""" }
        start().waitFor("orders", "49.05")
    }

    @Test fun `8 the fragment is only a screen`() {
        val code = File("src/main/kotlin").walk().first { it.name == "OrdersFragment.kt" }.readLines()
        val foreign = listOf("org.json", "OrderServer", "SharedPreferences", "cents").filter { word -> code.any { word in it } }
        assertEquals(emptyList<String>(), foreign)
        assertTrue("${code.size} lines", code.size <= 60)
    }

    private companion object {
        const val TWO = """[{"id":1,"item":"Lamp","cents":4999,"state":"SHIPPED"},{"id":2,"item":"Rug","cents":12000,"state":"DELIVERED"}]"""
    }
}
