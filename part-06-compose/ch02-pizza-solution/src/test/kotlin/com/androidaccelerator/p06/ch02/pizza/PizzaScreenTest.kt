package com.androidaccelerator.p06.ch02.pizza

import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PizzaScreenTest {
    @get:Rule val rule = createComposeRule()
    private val restoration = StateRestorationTester(rule)
    private val orders = mutableListOf<Int>()

    @Before fun open() = restoration.setContent { PizzaScreen(onOrder = { orders += it }) }
    private fun tap(text: String, times: Int = 1) = repeat(times) { rule.onNodeWithText(text).performClick() }
    private fun toggle(topping: Topping) = rule.onNodeWithTag(topping.name).performClick()

    @Test fun `more pizzas cost more`() {
        tap("More")
        rule.onNodeWithTag("order").assertTextEquals("Order for 14.00")
    }

    @Test fun `the count stays between 1 and 5`() {
        tap("Less", 3)
        rule.onNodeWithTag("count").assertTextEquals("1")
        tap("More", 9)
        rule.onNodeWithTag("count").assertTextEquals("5")
    }

    @Test fun `a checkbox shows what was tapped`() {
        toggle(Topping.Olives).assertIsOn()
        toggle(Topping.Olives).assertIsOff()
    }

    @Test fun `toppings change the price at once`() {
        toggle(Topping.Truffle)
        rule.onNodeWithTag("order").assertTextEquals("Order for 11.50")
    }

    @Test fun `the order has the price that's on the button`() {
        tap("More")
        toggle(Topping.Cheese)
        rule.onNodeWithTag("order").assertTextEquals("Order for 16.00").performClick()
        rule.runOnIdle { assertEquals(listOf(1600), orders) }
    }

    @Test fun `nothing is lost when the process dies`() {
        tap("More", 2)
        toggle(Topping.Truffle)
        restoration.emulateSavedInstanceStateRestore()
        rule.onNodeWithTag("count").assertTextEquals("3")
        rule.onNodeWithTag("Truffle").assertIsOn()
        rule.onNodeWithTag("order").assertTextEquals("Order for 34.50")
    }
}
