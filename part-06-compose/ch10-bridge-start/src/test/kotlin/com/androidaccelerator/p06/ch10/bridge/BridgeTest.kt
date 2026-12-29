package com.androidaccelerator.p06.ch10.bridge

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BridgeTest {
    @get:Rule val rule = createAndroidComposeRule<SettingsActivity>()
    private val activity get() = rule.activity

    @Before fun start() { rule.waitForIdle(); VolumeDial.created = 0; activity.calls.clear() }

    private fun dial(): VolumeDial = rule.runOnIdle { find(activity.root)!! }
    private fun find(view: View): VolumeDial? = when (view) {
        is VolumeDial -> view
        is ViewGroup -> (0 until view.childCount).firstNotNullOfOrNull { find(view.getChildAt(it)) }
        else -> null
    }

    @Test fun `the dial shows the state`() {
        assertEquals(30, dial().volume)
        rule.runOnIdle { activity.volume = 70 }
        assertEquals(70, dial().volume)
    }

    @Test fun `a tap changes the state`() {
        val dial = dial()
        rule.runOnIdle { dial.performClick() }
        rule.runOnIdle { assertEquals(40, activity.volume) }
    }

    @Test fun `one dial for the whole life`() {
        for (v in 1..5) rule.runOnIdle { activity.volume = v * 10 }
        rule.waitForIdle()
        assertEquals(0, VolumeDial.created)
    }

    @Test fun `only the user calls the listener`() {
        rule.runOnIdle { activity.volume = 0 }
        rule.onNodeWithText("Muted").assertIsDisplayed()
        assertEquals(emptyList<Int>(), activity.calls)
    }

    @Test fun `the panel survives a move to another parent`() {
        val log = mutableListOf<String>()
        rule.runOnUiThread {
            activity.panel.bind { DisposableEffect(Unit) { log += "start"; onDispose { log += "stop" } } }
        }
        rule.waitForIdle()
        rule.runOnUiThread {
            activity.root.removeView(activity.panel)
            activity.root.addView(FrameLayout(activity).apply { addView(activity.panel) })
        }
        rule.waitForIdle()
        assertEquals(listOf("start"), log)
    }
}
