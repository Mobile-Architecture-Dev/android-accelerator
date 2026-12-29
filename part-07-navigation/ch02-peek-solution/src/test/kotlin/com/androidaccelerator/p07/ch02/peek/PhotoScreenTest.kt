package com.androidaccelerator.p07.ch02.peek

import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.width
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PhotoScreenTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val state = PhotoState()
    private val system get() = rule.activity.onBackPressedDispatcher

    @Before fun show() = rule.setContent { PhotoScreen(state) }

    private fun event(progress: Float) = BackEventCompat(0f, 0f, progress, BackEventCompat.EDGE_LEFT)
    private fun open(id: Int) = rule.runOnIdle { state.open(id) }
    private fun swipeTo(progress: Float) {
        rule.runOnIdle { system.dispatchOnBackStarted(event(0f)) }
        rule.runOnIdle { system.dispatchOnBackProgressed(event(progress)) }
    }
    private fun letGo() = rule.runOnIdle { system.onBackPressed() }
    private fun photoWidth() = rule.onNodeWithTag("photo").getBoundsInRoot().width.value

    @Test fun `1 back closes the photo`() {
        open(1); letGo()
        rule.runOnIdle { assertEquals(null, state.photo) }
    }

    @Test fun `2 in the album, the way home is free`() {
        rule.runOnIdle { assertFalse(system.hasEnabledCallbacks()) }
        open(1); letGo()
        rule.runOnIdle { assertFalse(system.hasEnabledCallbacks()) }
    }

    @Test fun `3 the photo shrinks with the finger`() {
        open(1); swipeTo(0.5f)
        assertEquals(340f, photoWidth(), 1f)
    }

    @Test fun `4 a cancelled swipe brings the photo back to its full size`() {
        open(1); swipeTo(0.5f)
        assertEquals(340f, photoWidth(), 1f)
        rule.runOnIdle { system.dispatchOnBackCancelled() }
        assertEquals(400f, photoWidth(), 1f)
        assertEquals(1, state.photo)
    }

    @Test fun `5 the next photo opens at its full size`() {
        open(1); swipeTo(0.5f); letGo()
        open(2)
        assertEquals(400f, photoWidth(), 1f)
    }

    @Test fun `6 with an unsaved caption, back asks first, and nothing shrinks`() {
        open(1)
        rule.runOnIdle { state.caption = "Me on the mountain" }
        swipeTo(0.5f)
        assertEquals(400f, photoWidth(), 1f)
        letGo()
        rule.onNodeWithText("Discard the caption?").assertIsDisplayed()
        assertEquals(1, state.photo)
    }
}
