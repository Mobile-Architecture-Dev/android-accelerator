package com.androidaccelerator.p07.ch04

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.width
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class RecipeAppTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    /** What happens on unfolding, rotating, or dragging a window edge: a new size, and a new activity. */
    private fun resizeTo(width: Int, height: Int) {
        RuntimeEnvironment.setQualifiers("w${width}dp-h${height}dp-mdpi")
        rule.activityRule.scenario.recreate()
        rule.waitForIdle()
    }

    private fun visible(tag: String) = rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    private fun panes() = listOf("list", "detail").filter(::visible)

    @Test fun `two panes from 840 dp`() {
        rule.onNodeWithText("Recipe 2").performClick()
        fun panesAt(width: Int, height: Int): List<String> { resizeTo(width, height); return panes() }
        assertEquals(listOf("detail"), panesAt(400, 800))
        assertEquals(listOf("detail"), panesAt(839, 900))
        assertEquals(listOf("list", "detail"), panesAt(840, 900))
        assertEquals(listOf("list", "detail"), panesAt(1300, 900)) // and not three: we've only got two
        assertEquals(listOf("list", "detail"), panesAt(900, 400)) // a phone on its side!
    }

    @Test fun `a bar at the bottom, or a rail at the side`() {
        fun barAt(width: Int, height: Int): Boolean {
            resizeTo(width, height)
            return rule.onNodeWithText("Shopping").getBoundsInRoot().top.value > height - 100
        }
        assertEquals(true, barAt(400, 800))
        assertEquals(false, barAt(600, 900))
        assertEquals(false, barAt(840, 900))
        assertEquals(true, barAt(840, 400)) // hardly any height, so no rail
    }

    @Test fun `folding keeps the open recipe, unfolding brings the list back`() {
        resizeTo(900, 900)
        rule.onNodeWithText("Hungry?").assertIsDisplayed()
        rule.onNodeWithText("Recipe 2").performClick()
        assertEquals(listOf("list", "detail"), panes())
        resizeTo(400, 900)
        rule.onNodeWithText("How to cook number 2").assertIsDisplayed()
        assertEquals(listOf("detail"), panes())
        rule.runOnIdle { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        assertEquals(listOf("list"), panes())
    }

    @Test fun `text stays readable in a huge window`() {
        resizeTo(1800, 1000)
        rule.onNodeWithText("Recipe 2").performClick()
        assertEquals(1284f, rule.onNodeWithTag("detail").getBoundsInRoot().width.value, 1f)
        assertTrue(rule.onNodeWithText("How to cook number 2").getBoundsInRoot().width.value <= 640f)
    }
}
