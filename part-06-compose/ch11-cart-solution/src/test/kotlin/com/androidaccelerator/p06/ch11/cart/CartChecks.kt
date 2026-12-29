package com.androidaccelerator.p06.ch11.cart

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick

/** Your test. It gets a cart, good or broken, and throws if something is wrong with it. */
fun checkCart(rule: ComposeContentTestRule, cart: Cart) {
    val state = CartState(count = 1)
    rule.mainClock.autoAdvance = false                                     // Undo is about time: we are the clock
    rule.setContent { cart(state) }
    fun tap(name: String) {
        rule.onNodeWithContentDescription(name).performClick()
        rule.mainClock.advanceTimeByFrame()
    }

    tap("More")
    rule.onNodeWithText("2 pizzas").assertIsDisplayed()

    repeat(3) { tap("Less") }                                              // once more than there are pizzas
    rule.onNodeWithText("0 pizzas").assertIsDisplayed()
    rule.onNodeWithText("Order").assertIsNotEnabled()

    rule.mainClock.advanceTimeBy(2_500)
    rule.onNodeWithText("Undo").assertIsDisplayed()                        // still there
    rule.mainClock.advanceTimeBy(1_000)
    rule.onNodeWithText("Undo").assertDoesNotExist()                       // and now it's gone
}
