package com.androidaccelerator.p07.ch03

import android.content.ComponentName
import android.content.Intent
import androidx.core.net.toUri
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LinksTest {
    private fun open(uri: String) = backStackFor(DeepLinkRequest(uri = uri))
    private val site = "https://pizza.example.com"

    @Test fun `a link becomes a back stack with Home at the bottom`() {
        assertEquals(listOf(HomeKey, OrderKey(42)), open("$site/orders/42"))
        assertEquals(listOf(HomeKey, PizzaKey(7, "SUMMER26")), open("$site/pizzas/7?coupon=SUMMER26"))
        assertEquals(listOf(HomeKey, PizzaKey(7)), open("$site/pizzas/7"))
        assertEquals(listOf(HomeKey, PizzaKey(7)), open("$site/pizzas/7?utm_source=mail"))
    }

    @Test fun `types are checked by the library`() {
        assertEquals(null, open("$site/orders/abc"))
        assertEquals(null, open("$site/orders/99999999999999"))
        assertEquals(null, open("$site/orders"))
        assertEquals(null, open("$site/orders/42/delete"))
    }

    @Test fun `values are checked by us`() {
        assertEquals(null, open("$site/orders/-1"))
        assertEquals(null, open("$site/pizzas/7?coupon=<script>"))
    }

    @Test fun `other hosts don't match`() {
        assertEquals(null, open("https://pizza.example.com.evil.org/orders/42"))
        assertEquals(null, open("https://evil.org/orders/42"))
        assertEquals(null, open("https://pizza.example.com@evil.org/orders/42"))
        assertEquals(null, open("http://pizza.example.com/orders/42"))
        assertEquals(null, open("pizza://open/orders/42"))
    }

    @Test fun `small differences that you should know`() {
        assertEquals(listOf(HomeKey, OrderKey(42)), open("https://PIZZA.example.com/orders/42"))
        assertEquals(listOf(HomeKey, OrderKey(42)), open("$site/orders/%34%32"))
        assertEquals(null, open("$site/orders/42/")) // the slash at the end!
        assertEquals(null, open("$site/pizzas/7?coupon=")) // "" isn't null
    }

    @Test fun `startsWith isn't a check`() {
        val evil = "https://pizza.example.com.evil.org/orders/42"
        val sneaky = "https://pizza.example.com@evil.org/orders/42"
        assertTrue(isOursNaive(evil)); assertTrue(isOursNaive(sneaky))
        assertFalse(isOurs(evil)); assertFalse(isOurs(sneaky))
        assertTrue(isOurs("$site/orders/42"))
    }

    @Test fun `the referrer carries the link through the installation`() {
        val referrer = "utm_source=mail&link=https%3A%2F%2Fpizza.example.com%2Forders%2F42"
        assertEquals("$site/orders/42".toUri(), linkFromReferrer(referrer))
        assertEquals(listOf(HomeKey, OrderKey(42)), open(linkFromReferrer(referrer).toString()))
        assertEquals(null, linkFromReferrer("utm_source=google-play&utm_medium=organic"))
    }

    @Test fun `a nested intent only gets through if it's on the list`() {
        val pkg = "com.androidaccelerator.p07.ch03"
        val good = Intent(Intent.ACTION_VIEW, "$site/orders/42".toUri())
            .setComponent(ComponentName(pkg, "$pkg.MainActivity"))
        assertEquals(good.data, forwardable(good, pkg).data)
        val stealsFiles = Intent(good).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val e = assertThrows(SecurityException::class.java) { forwardable(stealsFiles, pkg) }
        println("SANITIZER ${e.message}")
        val elsewhere = Intent(Intent.ACTION_VIEW).setComponent(ComponentName("org.evil", "org.evil.Trap"))
        assertThrows(SecurityException::class.java) { forwardable(elsewhere, pkg) }
    }
}
