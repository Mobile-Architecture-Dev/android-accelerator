package com.androidaccelerator.p06.ch03.quiz

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class QuizScreenTest {
    @get:Rule val rule = createComposeRule()
    private val log = mutableListOf<String>()
    private var question by mutableIntStateOf(1)
    private var player by mutableStateOf("Ada")
    private var visible by mutableStateOf(true)

    private val sound = object : TickSound {
        override fun start() { log += "start" }
        override fun release() { log += "release" }
    }

    @Before fun open() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            val name = player
            if (visible) QuizScreen(question, sound, onAnswer = {}, onTimeUp = { log += "$name lost question $it" })
        }
        rule.mainClock.advanceTimeBy(100)
    }

    private fun change(block: () -> Unit) {
        rule.runOnIdle(block)
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(100)
    }

    /** In small steps, so that each second is a frame of its own. */
    private fun seconds(n: Int) = repeat(n) { rule.mainClock.advanceTimeBy(1_000) }
    private fun lost() = log.filter { "lost" in it }

    @Test fun `the clock counts down`() {
        seconds(3)
        rule.onNodeWithText("7 s left").assertIsDisplayed()
    }

    @Test fun `time's up is reported once`() {
        seconds(15)
        assertEquals(listOf("Ada lost question 1"), lost())
    }

    @Test fun `a new question gets a full clock`() {
        seconds(6)
        change { question = 2 }
        seconds(1)
        rule.onNodeWithText("9 s left").assertIsDisplayed()
        seconds(12)
        assertEquals(listOf("Ada lost question 2"), lost())
    }

    @Test fun `a new callback is used, and doesn't touch the clock`() {
        seconds(6)
        change { player = "Grace" }
        seconds(1)
        rule.onNodeWithText("3 s left").assertIsDisplayed()
        seconds(5)
        assertEquals(listOf("Grace lost question 1"), lost())
    }

    @Test fun `the sound starts once, and stops when the quiz is closed`() {
        seconds(4)
        assertEquals(listOf("start"), log)
        change { visible = false }
        seconds(1)
        assertEquals(listOf("start", "release"), log)
    }
}
