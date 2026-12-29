package com.androidaccelerator.p07.ch04.mail

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.width
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class LettersAppTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun window(width: Int, height: Int) {
        RuntimeEnvironment.setQualifiers("w${width}dp-h${height}dp-mdpi")
        rule.activityRule.scenario.recreate()
        rule.waitForIdle()
    }

    private fun panes(): List<String> {
        rule.waitForIdle()
        return listOf("list", "detail").filter { rule.onAllNodesWithTag(it).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun open(id: Int) = rule.onNodeWithText("Letter $id").performClick()
    private fun back() = rule.runOnIdle { rule.activity.onBackPressedDispatcher.onBackPressed() }
    private fun barIsAtTheBottom(height: Int) =
        rule.onNodeWithText("Stamps").getBoundsInRoot().top.value > height - 100

    @Test fun `1 phone - one pane, and a bar at the bottom`() {
        window(400, 800)
        open(2)
        assertEquals(listOf("detail"), panes())
        assertTrue(barIsAtTheBottom(800))
    }

    @Test fun `2 tablet - two panes, and a rail at the side`() {
        window(1000, 800)
        open(2)
        assertEquals(listOf("list", "detail"), panes())
        assertEquals(false, barIsAtTheBottom(800))
        rule.onNodeWithText("Letter 2").assertIsSelected()
    }

    @Test fun `3 tablet, nothing open - the right side isn't empty`() {
        window(1000, 800)
        rule.onNodeWithText("Pick a letter").assertIsDisplayed()
    }

    @Test fun `4 folding keeps the letter and the reply`() {
        window(900, 900)
        open(2)
        rule.onNodeWithTag("reply").performTextInput("Me too")
        window(400, 900)
        assertEquals(listOf("detail"), panes())
        rule.onNodeWithTag("reply").assertTextContains("Me too")
        window(900, 900)
        assertEquals(listOf("list", "detail"), panes())
        rule.onNodeWithTag("reply").assertTextContains("Me too")
    }

    @Test fun `5 after folding, back leads to the list, and not through all letters`() {
        window(1000, 800)
        open(1); open(2); open(3)
        window(400, 800)
        back()
        assertEquals(listOf("list"), panes())
    }

    @Test fun `6 a phone on its side - one pane, although it's 900 dp wide`() {
        window(900, 400)
        open(2)
        assertEquals(listOf("detail"), panes())
    }

    @Test fun `7 desktop - the lines stay readable`() {
        window(1900, 1000)
        open(2)
        assertTrue(rule.onNodeWithTag("text").getBoundsInRoot().width.value <= 640f)
    }

    @Test fun `8 desktop - the arrow keys walk through the letters`() {
        window(1900, 1000)
        open(2) // with a finger. Afterwards, somebody reaches for the keyboard
        rule.onNode(isFocused()).performKeyInput { pressKey(Key.DirectionDown) }
        rule.onNodeWithText("Letter 3").assertIsSelected()
        rule.onNodeWithText("Dear reader number 3", substring = true).assertIsDisplayed()
    }

    @Test fun `9 whoever is writing doesn't lose the letter by pressing an arrow key`() {
        window(1900, 1000)
        open(2)
        rule.onNodeWithTag("reply").performTextInput("Me too")
        rule.onNodeWithTag("reply").performKeyInput { pressKey(Key.DirectionDown); pressKey(Key.DirectionUp) }
        rule.onNodeWithText("Letter 2").assertIsSelected()
        rule.onNodeWithTag("reply").assertTextContains("Me too")
    }
}
