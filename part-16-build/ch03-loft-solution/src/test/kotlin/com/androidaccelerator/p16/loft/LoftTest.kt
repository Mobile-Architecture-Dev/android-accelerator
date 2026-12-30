package com.androidaccelerator.p16.loft

import com.androidaccelerator.p16.r8.Consultant
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

private const val LOFT = "com.androidaccelerator.p16.loft"

/** Runs the real R8 with your `rules.pro`, and then uses what's left. */
class LoftTest {
    private companion object { // Once for all tests: R8 needs a moment.
        val rules = File("rules.pro").readText()
        val tidied by lazy { Consultant.tidyUp(Loft::class.java, rules) }
    }

    private fun run(what: String) = tidied.start("$LOFT.Loft", what)

    @Test
    fun `1 both payment methods work, although only the server knows their names`() {
        assertEquals("card 1999", run("pay Card"))
        assertEquals("invoice 1999", run("pay Invoice"))
    }

    @Test
    fun `2 the server gets the field names that it knows`() {
        assertEquals("""{"note":"please ring twice","orderId":"A-17","totalCents":"1999"}""", run("order"))
    }

    @Test
    fun `3 the badge hears the event`() = assertEquals("1 in basket", run("event"))

    @Test
    fun `4 the attic is empty`() {
        listOf("FaxExporter", "ToolbarV1", "SnowEffect").forEach { assertFalse(tidied.contains("$LOFT.attic.$it"), "$it is still there") }
        assertContains(tidied.usage, "neverUsed") // Also a single method in a class that we need
    }

    @Test
    fun `5 names that nobody looks up are short`() {
        listOf("Order", "EventBus", "CheckoutController").forEach {
            assertNotEquals("$LOFT.$it", tidied.renamed["$LOFT.$it"], "$it has kept its name")
        }
    }

    @Test
    fun `6 no debug log in the release`() {
        assertEquals("ok", run("log"))
        assertFalse(tidied.contains("$LOFT.DebugLog"))
    }

    @Test
    fun `7 a crash report can be read again, with line numbers`() {
        val crash = assertFailsWith<IllegalArgumentException> { run("checkout") }.stackTraceToString().lines().take(5).joinToString("\n")
        assertFalse("OrderValidator" in crash)
        assertTrue(Regex("""OrderValidator\.validate\(Loft\.kt:\d+\)""").containsMatchIn(tidied.retrace(crash)), tidied.retrace(crash))
    }

    @Test
    fun `8 no rule keeps a whole package with everything in it`() {
        val broad = rules.lines().filter { !it.trim().startsWith("#") }.filter { Regex("""-keep\s+class\s+\S*\*\*\s*\{\s*\*;""").containsMatchIn(it) }
        assertEquals(emptyList(), broad)
        assertFalse("-dont" in rules, "-dontshrink, -dontoptimize, and -dontobfuscate aren't solutions")
    }
}
