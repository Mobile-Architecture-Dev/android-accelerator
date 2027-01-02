package com.androidaccelerator.p22.ch04.drills.cart

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class CartScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test fun `each button says what it does`() {
        val added = mutableListOf<String>()
        rule.setContent { CartScreen(CartState(shelf.map { Line(it, 1) }, Bill(4348, 348)), { added += it }, {}, {}) }
        rule.onNodeWithContentDescription("One more Tea").performClick()
        assertEquals(listOf("tea"), added)
        rule.onNodeWithText("40.00").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w800dp-h300dp-land") fun `in landscape, the total can be reached`() {
        rule.setContent { CartScreen(CartState(shelf.map { Line(it, 1) }, Bill(4348, 348)), {}, {}, {}) }
        rule.onNodeWithText("40.00").performScrollTo().assertIsDisplayed()
    }
}
