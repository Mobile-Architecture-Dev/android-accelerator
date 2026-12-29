package com.androidaccelerator.p07.ch02

import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.width
import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackHandlersTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val dispatcher get() = rule.activity.onBackPressedDispatcher
    private val log = mutableListOf<String>()

    private fun finger(progress: Float) = BackEventCompat(0f, 0f, progress, BackEventCompat.EDGE_LEFT)
    private fun back() = rule.runOnIdle { dispatcher.onBackPressed() }
    private fun cardWidth() = rule.onNodeWithTag("card").getBoundsInRoot().width.value

    @Test fun `the last enabled handler answers, and only that one`() {
        var search by mutableStateOf(true)
        var selection by mutableStateOf(true)
        rule.setContent { ThreeHandlers(search, selection, log::add) }
        back(); selection = false
        back(); search = false
        back()
        assertEquals(listOf("clear selection", "close search", "screen"), log)
    }

    @Test fun `an enabled handler hides the way home from the system`() {
        var enabled by mutableStateOf(true)
        rule.setContent { BackHandler(enabled) { } }
        rule.runOnIdle { assertTrue(dispatcher.hasEnabledCallbacks()) }
        enabled = false
        rule.runOnIdle { assertFalse(dispatcher.hasEnabledCallbacks()) }
    }

    @Test fun `the card follows the finger, and closes when it lets go`() {
        rule.setContent { PeekCard(onClose = { log += "closed" }) }
        assertEquals(400f, cardWidth(), 1f)
        rule.runOnIdle { dispatcher.dispatchOnBackStarted(finger(0f)) }
        rule.runOnIdle { dispatcher.dispatchOnBackProgressed(finger(0.5f)) }
        assertEquals(360f, cardWidth(), 1f)
        assertEquals(emptyList<String>(), log)
        back()
        rule.waitForIdle()
        assertEquals(listOf("closed"), log)
    }

    @Test fun `the card springs back when the finger changes its mind`() {
        rule.setContent { PeekCard(onClose = { log += "closed" }) }
        rule.runOnIdle { dispatcher.dispatchOnBackStarted(finger(0f)) }
        rule.runOnIdle { dispatcher.dispatchOnBackProgressed(finger(0.8f)) }
        assertEquals(336f, cardWidth(), 1f)
        rule.runOnIdle { dispatcher.dispatchOnBackCancelled() }
        assertEquals(400f, cardWidth(), 1f)
        assertEquals(emptyList<String>(), log)
    }

    @Test fun `in the cancelled coroutine, no animation runs any more`() {
        val progress = Animatable(0f)
        rule.setContent {
            PredictiveBackHandler { events ->
                try {
                    events.collect { progress.snapTo(it.progress) }
                } catch (e: CancellationException) {
                    progress.animateTo(0f) // looks right, does nothing
                }
            }
        }
        rule.runOnIdle { dispatcher.dispatchOnBackStarted(finger(0f)) }
        rule.runOnIdle { dispatcher.dispatchOnBackProgressed(finger(0.8f)) }
        rule.runOnIdle { dispatcher.dispatchOnBackCancelled() }
        rule.runOnIdle { assertEquals(0.8f, progress.value, 0f) }
    }

    @Test fun `a plain back press has no progress`() {
        rule.setContent {
            PredictiveBackHandler { events -> events.collect { log += "progress" }; log += "back" }
        }
        back()
        rule.runOnIdle { assertEquals(listOf("back"), log) }
    }
}
