package com.androidaccelerator.p07.ch03.link

import androidx.navigation3.runtime.NavBackStack
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class) // only because of android.net.Uri
class RouterTest {
    private val session = Session()
    private val stack = NavBackStack<Screen>(Home)
    private val router = Router(stack, session)
    private val site = "https://late.example.com"

    private fun logIn() { session.isLoggedIn = true; router.loggedIn() }

    @Test fun `1 with a login, the link leads to the order, and back to Home`() {
        session.isLoggedIn = true
        router.openLink("$site/orders/42")
        assertEquals(listOf(Home, Order(42)), stack.toList())
    }

    @Test fun `2 without one, the guest is asked first, and arrives afterwards`() {
        router.openLink("$site/orders/42")
        assertEquals(true, stack.last() is Login)
        logIn()
        assertEquals(listOf(Home, Order(42)), stack.toList())
    }

    @Test fun `3 a dish is for everyone`() {
        router.openLink("$site/dishes/7")
        assertEquals(listOf(Home, Dish(7)), stack.toList())
    }

    @Test fun `4 a guest who turns around isn't surprised later`() {
        router.openLink("$site/orders/42")
        router.back()
        router.open(Login())
        logIn()
        assertEquals(listOf<Screen>(Home), stack.toList())
    }

    @Test fun `5 the last link wins`() {
        router.openLink("$site/orders/42")
        router.openLink("$site/invoices")
        logIn()
        assertEquals(listOf(Home, Invoices), stack.toList())
    }

    @Test fun `6 an expired session leads through the login and back`() {
        session.isLoggedIn = true
        router.openLink("$site/orders/42")
        session.isLoggedIn = false; router.sessionExpired()
        assertEquals(true, stack.last() is Login)
        logIn()
        assertEquals(listOf(Home, Order(42)), stack.toList())
    }

    @Test fun `7 a strange link changes nothing`() {
        session.isLoggedIn = true
        router.open(Dish(1))
        router.openLink("https://late.example.com.evil.org/orders/42")
        router.openLink("$site/orders/drop-table")
        assertEquals(listOf(Home, Dish(1)), stack.toList())
    }
}
