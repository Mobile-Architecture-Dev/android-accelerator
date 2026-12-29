package com.androidaccelerator.p08.ch02.receipt

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.test.core.app.ApplicationProvider
import java.math.BigDecimal
import java.util.Locale
import java.util.TimeZone
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class ReceiptTest {
    @get:Rule val rule = createComposeRule()
    private val before = Locale.getDefault() to TimeZone.getDefault()

    @After fun restore() { Locale.setDefault(before.first); TimeZone.setDefault(before.second) }

    /** Like a phone in this language, somewhere in the world. */
    private fun text(tag: String, zone: String = "America/New_York"): ReceiptText {
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale); TimeZone.setDefault(TimeZone.getTimeZone(zone))
        val app = ApplicationProvider.getApplicationContext<Context>()
        return ReceiptText(app.createConfigurationContext(Configuration().apply { setLocale(locale) }).resources)
    }

    private fun coffees(n: Int) = DEMO.copy(items = List(n) { DEMO.items.first() })
    private fun String.plain() = replace(Regex("[\\u00A0\\u202F]"), " ")

    @Test fun `1 English still reads the same`() {
        assertEquals("Thank you for your 2 coffees, Mia!", text("en-US").thanks(DEMO))
        assertEquals("Thank you for your coffee, Mia!", text("en-US").thanks(coffees(1)))
    }

    @Test fun `2 Polish has three forms, and puts the name first`() {
        val polish = listOf(1, 2, 5, 22).map { text("pl").thanks(coffees(it)) }
        assertEquals(
            listOf("Mia, dziękujemy za kawę!", "Mia, dziękujemy za 2 kawy!", "Mia, dziękujemy za 5 kaw!", "Mia, dziękujemy za 22 kawy!"),
            polish,
        )
    }

    @Test fun `3 euros stay euros`() {
        assertEquals("Total: €7.00", text("en-US").total(DEMO))
        assertEquals("Razem: 7,00 €", text("pl").total(DEMO).plain())
    }

    @Test fun `4 yen have no cents`() =
        assertEquals("¥450", text("en-US").price(BigDecimal("450"), "JPY"))

    @Test fun `5 the coffee is ready in the time of the café, not of the phone`() {
        assertEquals("Ready: Dec 29, 2026, 3:05 PM", text("en-US").ready(DEMO).plain())
        assertEquals("Gotowe: 29 gru 2026, 15:05", text("pl", zone = "Asia/Tokyo").ready(DEMO).plain())
    }

    @Test fun `6 the server gets the same price from every phone`() =
        assertEquals(listOf("7.00", "7.00", "7.00"), listOf("en-US", "pl", "ar-EG").map { text(it).priceForServer(DEMO.total) })

    @Test fun `7 in Arabic, the phone number stays in one piece`() {
        val call = text("ar").call(DEMO)
        assertTrue(call, "\u202A+48 22 555 01 23\u202C" in call)
    }

    @Test @Config(qualifiers = "+en-rXA")
    fun `8 every word on the screen went through the resources`() {
        rule.setContent { ReceiptScreen(DEMO) }
        val words = rule.onAllNodesWithTag("words").fetchSemanticsNodes().map { it.config[SemanticsProperties.Text].single().text }
        assertEquals(5, words.size)
        assertEquals(emptyList<String>(), words.filterNot { it.startsWith("[") && it.endsWith("]") })
    }

    @Test @Config(qualifiers = "+ar")
    fun `9 in Arabic, the name is on the right, and the price on the left`() {
        rule.setContent { ReceiptScreen(DEMO) }
        val name = rule.onAllNodesWithTag("name").onFirst().getBoundsInRoot()
        val price = rule.onAllNodesWithTag("price").onFirst().getBoundsInRoot()
        assertTrue("name $name, price $price", name.left > price.right)
        assertEquals(400f - 16 - 24, name.right.value, 1f)
    }
}
