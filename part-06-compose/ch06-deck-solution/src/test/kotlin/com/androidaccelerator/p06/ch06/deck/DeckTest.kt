package com.androidaccelerator.p06.ch06.deck

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DeckTest {
    @get:Rule val rule = createComposeRule()
    private val swiped = mutableListOf<Pair<String, Side>>()

    private fun open() = rule.setContent { DeckScreen(menu, onSwiped = { pizza, side -> swiped += pizza.name to side }) }
    private fun drag(name: String, by: Float, ms: Long = 600) {
        rule.onNodeWithTag(name).performTouchInput { swipe(center, center.copy(x = center.x + by), ms) }
        rule.waitForIdle()
    }

    @Test fun `the stack has room for the peeks`() {
        rule.setContent { CardStack(Modifier.testTag("stack")) { repeat(3) { Box(Modifier.size(200.dp, 100.dp)) } } }
        val stack = rule.onNodeWithTag("stack").getUnclippedBoundsInRoot()
        assertEquals(200.dp to 132.dp, stack.width to stack.height)
    }

    @Test fun `the first card is on top, the others peek out below`() {
        rule.setContent {
            CardStack(Modifier.testTag("stack")) {
                Box(Modifier.size(200.dp, 100.dp).background(Color.Red))
                Box(Modifier.size(200.dp, 100.dp).background(Color.Blue))
            }
        }
        val pixels = rule.onNodeWithTag("stack").captureToImage().toPixelMap()
        assertEquals(Color.Red, pixels[100, 50])
        assertEquals(Color.Blue, pixels[100, pixels.height - 5])
    }

    @Test fun `swipe to the right, and the next card is on top`() {
        open()
        drag("Margherita", 330f)
        assertEquals(listOf("Margherita" to Side.Yes), swiped)
        drag("Funghi", -330f)
        assertEquals(listOf("Margherita" to Side.Yes, "Funghi" to Side.No), swiped)
        rule.onNodeWithTag("Margherita").assertDoesNotExist()
    }

    @Test fun `a short, slow drag comes back`() {
        open()
        val before = rule.onNodeWithTag("Margherita").getUnclippedBoundsInRoot().left
        drag("Margherita", 100f, ms = 2000)
        assertEquals(emptyList<Pair<String, Side>>(), swiped)
        assertEquals(before, rule.onNodeWithTag("Margherita").getUnclippedBoundsInRoot().left)
    }

    @Test fun `the color grows from the card to the details`() {
        open()
        rule.mainClock.autoAdvance = false
        rule.onNodeWithTag("Margherita").performClick()
        val heights = (1..40).map {
            rule.mainClock.advanceTimeByFrame()
            colorHeight()
        }
        assertTrue("no steps between 200 and 300: ${heights.distinct()}", heights.any { it in 210..290 })
        rule.mainClock.autoAdvance = true
        rule.onNodeWithText("Tomato, mozzarella, basil.").assertExists()
    }

    /** Counts the red pixels in one column of the screen. */
    private fun colorHeight(): Int {
        val pixels = rule.onRoot().captureToImage().toPixelMap()
        return (0 until pixels.height).count { pixels[40, it] == menu.first().color }
    }
}
