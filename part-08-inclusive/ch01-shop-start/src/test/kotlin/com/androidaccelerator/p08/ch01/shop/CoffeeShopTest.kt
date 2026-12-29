package com.androidaccelerator.p08.ch01.shop

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CoffeeShopTest {
    @get:Rule val rule = createComposeRule()
    private val state = ShopState()
    private val opened = mutableListOf<String>()

    private fun shop(fontScale: Float = 1f) = rule.setContent {
        CompositionLocalProvider(LocalDensity provides Density(1f, fontScale)) { CoffeeShop(state) { opened += it.name } }
    }

    private fun card(id: Int) = rule.onNodeWithTag("card $id").fetchSemanticsNode().config
    private fun actions(id: Int) = card(id).getOrNull(SemanticsActions.CustomActions).orEmpty()
    private fun act(id: Int, label: String) =
        rule.runOnIdle { assertTrue("no action \"$label\"", actions(id).firstOrNull { it.label == label }?.action?.invoke() == true) }

    private fun stops(node: SemanticsNode = rule.onRoot().fetchSemanticsNode()): Int {
        val says = SemanticsProperties.Text in node.config || SemanticsProperties.ContentDescription in node.config
        return (if (says) 1 else 0) + node.children.sumOf(::stops)
    }

    @Test fun `1 the title is a heading`() {
        shop()
        rule.onNodeWithText("Today's coffee").assert(isHeading())
    }

    @Test fun `2 five stops - title, three cards, message`() {
        shop()
        assertEquals(5, stops())
    }

    @Test fun `3 a card says its name and its price, and opens`() {
        shop()
        rule.onNodeWithTag("card 1").assertTextContains("Flat white").assertTextContains("$4.20").performTouchInput { click(topCenter) }
        rule.waitForIdle()
        assertEquals(listOf("Flat white"), opened)
    }

    @Test fun `4 add and remove from the TalkBack menu`() {
        shop()
        act(1, "Add to cart"); act(1, "Add to cart"); act(1, "Remove one")
        rule.runOnIdle { assertEquals(1, state.count(MENU[0])) }
    }

    @Test fun `5 the card knows how many are in the cart, and offers only what works`() {
        shop()
        assertEquals("0 in the cart", card(1).getOrNull(SemanticsProperties.StateDescription))
        assertEquals(listOf("Add to cart"), actions(1).map { it.label })
        act(1, "Add to cart")
        rule.waitForIdle()
        assertEquals("1 in the cart", card(1).getOrNull(SemanticsProperties.StateDescription))
    }

    @Test fun `6 sold out is a word, not a shade of gray`() {
        shop()
        assertEquals("Sold out", card(3).getOrNull(SemanticsProperties.StateDescription))
        assertEquals(emptyList<String>(), actions(3).map { it.label })
        rule.onNodeWithText("Sold out").assertDoesNotExist() // said once, not twice
    }

    @Test fun `7 the message speaks by itself`() {
        shop()
        assertEquals(LiveRegionMode.Polite, rule.onNodeWithTag("message").fetchSemanticsNode().config.getOrNull(SemanticsProperties.LiveRegion))
    }

    @Test fun `8 at 200 percent, the card grows with its text`() {
        shop(fontScale = 2f)
        val card = rule.onNodeWithTag("card 1").getBoundsInRoot()
        assertTrue("the card is still ${card.height} high", card.height > 120.dp)
    }

    @Test fun `9 fingers can still use plus, and hit it`() {
        shop()
        val plus = rule.onAllNodesWithTag("+", useUnmergedTree = true)[0]
        assertTrue(plus.getBoundsInRoot().height >= 48.dp)
        plus.performClick()
        rule.runOnIdle { assertEquals(1, state.count(MENU[0])) }
    }
}
