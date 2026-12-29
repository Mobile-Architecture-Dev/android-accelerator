package com.androidaccelerator.p06.ch11.cart

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick

/** Your test. It gets a cart, good or broken, and throws if something is wrong with it. */
// TODO: it's green for the good cart, and for the five broken ones too. Four rules are missing.
//  Don't look into the state for what a user can see on the screen.
fun checkCart(rule: ComposeContentTestRule, cart: Cart) {
    val state = CartState(count = 1)
    rule.setContent { cart(state) }
    rule.onNodeWithContentDescription("More").performClick()
    rule.onNodeWithText("2 pizzas").assertIsDisplayed()
}
