package com.androidaccelerator.p16.wardrobe

import android.content.Context
import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Runs once for each debug variant. In the finished lab, that's four times. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WardrobeTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    /** By reflection, so that the starter compiles before there are any dimensions. */
    private fun config(field: String) = runCatching { BuildConfig::class.java.getField(field).get(null) as String }.getOrDefault("(no $field)")
    private val brand = config("FLAVOR_brand")
    private val server = config("FLAVOR_server")

    @Test fun `1 two brands, two servers`() {
        assertTrue(brand, brand in listOf("amber", "river"))
        assertTrue(server, server in listOf("dev", "live"))
    }

    @Test fun `2 both apps fit on one phone, and QA's version next to them`() =
        assertEquals("com.androidaccelerator.p16.wardrobe.$brand" + (if (server == "dev") ".dev" else ""), context.packageName)

    @Test fun `3 the name comes from a resource, not from an if`() =
        assertEquals(if (brand == "amber") "Amber Tickets" else "River Tickets", context.getString(R.string.app_name))

    @Test fun `4 the flavor chooses the server, and not the command line`() =
        assertEquals(if (server == "live") "https://api.$brand.example" else "https://dev.$brand.example", BuildConfig.SERVER)

    @Test fun `5 each brand opens its own links, and only those`() {
        fun handlers(host: String) = context.packageManager
            .queryIntentActivities(Intent(Intent.ACTION_VIEW, Uri.parse("https://$host/ticket/7")).addCategory(Intent.CATEGORY_BROWSABLE), 0).size
        assertEquals(1, handlers("$brand.example"))
        assertEquals(0, handlers(if (brand == "amber") "river.example" else "amber.example"))
    }

    @Test fun `6 the secret menu isn't in the live app, not even switched off`() {
        val menu = runCatching { Class.forName("com.androidaccelerator.p16.wardrobe.DevMenu") }
        assertEquals(server == "dev", menu.isSuccess)
        assertEquals(if (server == "dev") listOf("Buy", "Crash now") else listOf("Buy"), menuEntries())
    }

    @Test fun `7 nobody can build a release against the dev server`() =
        assertEquals(
            listOf("amberDevDebug", "amberLiveDebug", "amberLiveRelease", "riverDevDebug", "riverLiveDebug", "riverLiveRelease"),
            System.getProperty("variants")!!.split(", ").sorted(),
        )
}
