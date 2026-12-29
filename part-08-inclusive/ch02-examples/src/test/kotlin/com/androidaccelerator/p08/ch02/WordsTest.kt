package com.androidaccelerator.p08.ch02

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.view.View
import androidx.test.core.app.ApplicationProvider
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WordsTest {
    private fun res(tag: String): Resources = ApplicationProvider.getApplicationContext<Context>()
        .createConfigurationContext(Configuration().apply { setLocale(Locale.forLanguageTag(tag)) }).resources

    @Test fun `Polish has more forms than one and many`() {
        assertEquals(listOf("1 list", "3 listy", "5 listów", "22 listy"), listOf(1, 3, 5, 22).map { res("pl").letters(it) })
    }

    @Test fun `Arabic has six forms, and its own digits`() {
        val forms = listOf(0, 1, 2, 3, 11, 100).map { res("ar").letters(it) }
        assertEquals(listOf("لا رسائل", "رسالة واحدة", "رسالتان", "٣ رسائل", "١١ رسالة", "١٠٠ رسالة"), forms)
    }

    @Test fun `quantity zero is a question of grammar, not of the number`() =
        assertEquals("0 letters", res("en").letters(0)) // an item with quantity="zero" would never be used in English

    @Test fun `ICU decides twice in one sentence`() {
        assertEquals("She shared 3 photos.", res("en").shared("female", 3))
        assertEquals("They shared a photo.", res("en").shared("unknown", 1))
        assertEquals("Udostępniono 5 zdjęć.", res("pl").shared("female", 5))
    }

    @Test fun `a phone number is wrapped only where it is needed`() {
        assertEquals("Call +48 22 555", res("en").call("+48 22 555"))
        val arabic = res("ar").call("+48 22 555")
        assertEquals("اتصل بـ \u200F\u202A+48 22 555\u202C\u200F", arabic) // invisible, but they hold the number together
    }

    @Test fun `Arabic turns the layout around, and Turkish has its own i`() {
        assertEquals(View.LAYOUT_DIRECTION_RTL, res("ar").configuration.layoutDirection)
        assertEquals("TİTLE", "title".uppercase(Locale.forLanguageTag("tr")))
        assertEquals("TITLE", "title".uppercase(Locale.ROOT))
    }

    @Test fun `a language without translations falls back to the default`() {
        assertEquals("5 letters", res("fr").letters(5))
    }

    @Test fun `the pseudolocale makes everything longer, and leaves placeholders alone`() {
        assertEquals("[Ĥéļļö, »Mia«¡ Ýöûŕ þåŕçéļ çöḿéš öñ »Tuesday«. one two three four]", res("en-XA").getString(R.string.greeting, "Mia", "Tuesday"))
    }
}
