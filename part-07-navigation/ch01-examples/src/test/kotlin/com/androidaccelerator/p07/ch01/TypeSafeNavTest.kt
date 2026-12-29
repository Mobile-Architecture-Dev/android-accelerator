package com.androidaccelerator.p07.ch01

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavDestination.Companion.hasRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TypeSafeNavTest {
    @get:Rule val rule = createComposeRule()
    private lateinit var nav: NavHostController

    @Before fun open() {
        CheckoutViewModel.log.clear()
        rule.setContent { nav = rememberNavController(); PizzaNavHost(nav) }
    }

    private fun tap(text: String) = rule.onNodeWithText(text).performClick()

    @Test fun `arguments are typed, and have default values`() {
        tap("Open pizza 2")
        rule.onNodeWithText("Pizza 2, 30 cm").assertIsDisplayed()
    }

    @Test fun `two screens of the checkout share a ViewModel`() {
        tap("Open pizza 2"); tap("Order"); tap("Deliver to Baker Street")
        rule.onNodeWithText("To: Baker Street 221b").assertIsDisplayed()
        assertEquals(emptyList<String>(), CheckoutViewModel.log)
    }

    @Test fun `after paying, back leads to the menu, and the checkout is gone`() {
        tap("Open pizza 2"); tap("Order"); tap("Deliver to Baker Street"); tap("Pay")
        rule.onNodeWithText("Your pizza is on its way").assertIsDisplayed()
        assertEquals(listOf("checkout cleared"), CheckoutViewModel.log)
        assertTrue(nav.previousBackStackEntry!!.destination.hasRoute<Menu>())
        rule.runOnIdle { nav.popBackStack() }
        rule.onNodeWithText("Menu").assertIsDisplayed()
    }

    @Test fun `singleTop makes one screen out of two calls`() {
        rule.runOnIdle { nav.navigate(Pizza(1)); nav.navigate(Pizza(1)) }
        rule.waitForIdle()
        assertTrue(nav.previousBackStackEntry!!.destination.hasRoute<Pizza>())
        rule.runOnIdle { nav.popBackStack<Menu>(inclusive = false) }
        rule.runOnIdle { repeat(2) { nav.navigate(Pizza(1)) { launchSingleTop = true } } }
        rule.waitForIdle()
        assertTrue(nav.previousBackStackEntry!!.destination.hasRoute<Menu>())
    }

    @Test fun `under the hood, a route is still a string`() {
        tap("Open pizza 2")
        assertEquals(
            "com.androidaccelerator.p07.ch01.Pizza/{id}?size={size}",
            nav.currentDestination!!.route,
        )
    }
}
