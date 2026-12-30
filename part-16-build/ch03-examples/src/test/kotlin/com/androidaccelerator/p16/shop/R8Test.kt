package com.androidaccelerator.p16.shop

import com.androidaccelerator.p16.r8.Consultant
import com.androidaccelerator.p16.r8.Tidied
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

private const val PACKAGE = "com.androidaccelerator.p16.shop"
private const val ENTRY = "-keep class $PACKAGE.Shop { public static java.lang.String run(java.lang.String); }"

/** 16.3: each test is one sentence of the chapter, checked by the real R8. */
class R8Test {
    private companion object { val finished = mutableMapOf<String, Tidied>() } // R8 needs a moment, so don't ask twice.

    private fun tidy(vararg rules: String) = (listOf(ENTRY) + rules).joinToString("\n")
        .let { all -> finished.getOrPut(all) { Consultant.tidyUp(Shop::class.java, all) } }
    private fun Tidied.run(what: String) = start("$PACKAGE.Shop", what)

    @Test
    fun `what nobody reaches is gone, and so is an interface with one implementation`() {
        val result = tidy()
        assertFalse(result.contains("$PACKAGE.ChristmasSale2019"))
        assertContains(result.usage, "$PACKAGE.ChristmasSale2019")
        assertFalse(result.contains("$PACKAGE.Prices")) // Only LocalPrices implements it, so R8 calls that one directly.
        assertEquals("EUR 19.99", result.run("price"))
    }

    @Test
    fun `a name that's put together at run time breaks`() {
        val error = assertFailsWith<ClassNotFoundException> { tidy().run("pay") }
        assertContains(error.message!!, "CardPayment")
    }

    @Test
    fun `a constant name is understood by R8`() {
        assertEquals("cash 1999", tidy().run("pay-constant"))
        assertNotEquals("$PACKAGE.CashPayment", tidy().renamed["$PACKAGE.CashPayment"]) // Renamed, and the text in the code too.
    }

    @Test
    fun `keep the class, but the constructor is a question of its own`() {
        val withoutConstructor = tidy("-keep class * implements $PACKAGE.Payment")
        assertTrue(withoutConstructor.contains("$PACKAGE.CardPayment"))
        assertFailsWith<NoSuchMethodException> { withoutConstructor.run("pay") }
        assertEquals("card 1999", tidy("-keep class * implements $PACKAGE.Payment { <init>(); }").run("pay"))
    }

    @Test
    fun `reflection on fields doesn't crash, it lies`() {
        assertEquals("{}", tidy().run("json"))
        assertEquals("""{"age":"36","name":"Ada"}""", tidy("-keep class $PACKAGE.Customer { <fields>; }").run("json"))
        val members = tidy("-keepclassmembers class $PACKAGE.Customer { <fields>; }")
        assertEquals("""{"age":"36","name":"Ada"}""", members.run("json"))
        assertNotEquals("$PACKAGE.Customer", members.renamed["$PACKAGE.Customer"]) // The class may have a new name.
    }

    @Test
    fun `valueOf and name of an enum survive without a rule`() {
        assertEquals("LARGE", tidy().run("size"))
        assertEquals("SMALL, LARGE", tidy().run("size-server"))
    }

    @Test
    fun `assumenosideeffects removes the call, but not always its text`() {
        fun texts(result: Tidied) = java.util.zip.ZipFile(result.jar.toFile()).use { zip ->
            zip.entries().asSequence().joinToString("") { String(zip.getInputStream(it).readBytes(), Charsets.ISO_8859_1) }
        }
        assertTrue("Somebody bought" in texts(tidy()))
        val quiet = tidy("-assumenosideeffects class $PACKAGE.Log { public static void d(java.lang.String); }")
        assertFalse(quiet.contains("$PACKAGE.Log"))
        assertTrue("Somebody bought" in texts(quiet)) // The text is built with System.nanoTime(), and R8 can't rule out an effect.
        assertEquals("ok", quiet.run("log"))
    }

    @Test
    fun `retrace turns letters back into names`() {
        val result = tidy("-keepattributes SourceFile,LineNumberTable")
        val crash = assertFailsWith<IllegalStateException> { result.run("crash") }.stackTraceToString().lines().take(3).joinToString("\n")
        assertFalse("Checkout" in crash)
        assertContains(result.retrace(crash), "Checkout.confirm(Shop.kt")
    }

    @Test
    fun `whyareyoukeeping names the culprit`() {
        val result = tidy("-keep class $PACKAGE.** { *; }", "-whyareyoukeeping class $PACKAGE.ChristmasSale2019")
        assertContains(result.console, "-keep class $PACKAGE.** { *; }")
    }

    @Test
    fun `one broad rule switches the consultant off`() {
        val narrow = tidy("-keep class * implements $PACKAGE.Payment { <init>(); }", "-keepclassmembers class $PACKAGE.Customer { <fields>; }")
        val broad = tidy("-keep class $PACKAGE.** { *; }")
        assertTrue(narrow.bytes < broad.bytes * 0.8)
        assertTrue(broad.contains("$PACKAGE.ChristmasSale2019"))
        assertTrue(broad.renamed.none { (old, new) -> old.startsWith(PACKAGE) && "$" !in old && old != new }) // Nothing is renamed.
    }
}
