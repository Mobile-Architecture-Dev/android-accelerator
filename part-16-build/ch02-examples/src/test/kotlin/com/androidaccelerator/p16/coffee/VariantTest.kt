package com.androidaccelerator.p16.coffee

import android.content.Context
import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The same tests run in each debug variant: freeFake, freeLive, proFake, proLive. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VariantTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val pro = BuildConfig.FLAVOR_tier == "pro"

    @Test fun `each flavor brings its values`() {
        assertEquals(if (pro) 99 else 3, BuildConfig.CUPS_PER_DAY)
        assertEquals(if (BuildConfig.FLAVOR_server == "fake") "http://10.0.2.2:8080" else "https://api.coffee.example", BuildConfig.SERVER)
    }

    @Test fun `suffixes add up, flavor first, then build type`() =
        assertEquals("com.androidaccelerator.p16.coffee" + (if (pro) ".pro" else "") + ".debug", context.packageName)

    @Test fun `resources from the flavor win against main`() =
        assertEquals(if (pro) "Coffee Pro" else "Coffee", context.getString(R.string.app_name))

    @Test fun `code comes from the flavor's folder`() = assertEquals(pro, greeting() == "Your coffee is ready.")

    @Test fun `the placeholder is in the manifest`() {
        val link = Intent(Intent.ACTION_VIEW, Uri.parse("https://coffee.example/menu")).addCategory(Intent.CATEGORY_BROWSABLE)
        assertEquals(1, context.packageManager.queryIntentActivities(link, 0).size)
    }

    @Test fun `the variant API has written an asset`() =
        assertTrue(context.assets.open("build-label.txt").bufferedReader().readText().endsWith(context.packageName))

    @Test fun `2 x 2 x 3 minus the four that nobody needs`() {
        val variants = System.getProperty("variants")!!.split(", ")
        assertEquals(8, variants.size)
        assertTrue("proFakeDebug" in variants)
        assertFalse("proFakeRelease" in variants)
    }
}
