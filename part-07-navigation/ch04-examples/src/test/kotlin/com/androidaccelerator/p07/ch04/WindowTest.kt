@file:OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalTestApi::class)

package com.androidaccelerator.p07.ch04

import androidx.activity.ComponentActivity
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass.Companion.BREAKPOINTS_V1
import androidx.window.core.layout.WindowSizeClass.Companion.BREAKPOINTS_V2
import androidx.window.core.layout.computeWindowSizeClass
import androidx.window.layout.FoldingFeature
import androidx.window.testing.layout.FoldingFeature
import androidx.window.testing.layout.TestWindowLayoutInfo
import androidx.window.testing.layout.WindowLayoutInfoPublisherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WindowTest {
    @get:Rule(order = 0) val folds = WindowLayoutInfoPublisherRule()
    @get:Rule(order = 1) val rule = createAndroidComposeRule<ComponentActivity>()

    @Test fun `five classes for the width, three for the height`() {
        fun width(dp: Int) = BREAKPOINTS_V2.computeWindowSizeClass(dp, 800).minWidthDp
        assertEquals(listOf(0, 0, 600, 600, 840, 1200, 1600), listOf(360, 599, 600, 839, 840, 1200, 1920).map(::width))
        fun height(dp: Int) = BREAKPOINTS_V2.computeWindowSizeClass(800, dp).minHeightDp
        assertEquals(listOf(0, 480, 900), listOf(400, 480, 900).map(::height))
        // The old set stops at 840. A desktop is "expanded" there
        assertEquals(840, BREAKPOINTS_V1.computeWindowSizeClass(1920, 1080).minWidthDp)
    }

    @Test fun `how many panes Material recommends`() {
        fun panes(width: Int, height: Int): Int {
            val size = BREAKPOINTS_V2.computeWindowSizeClass(width, height)
            return calculatePaneScaffoldDirective(WindowAdaptiveInfo(size, Posture())).maxHorizontalPartitions
        }
        assertEquals(listOf(1, 1, 2, 3, 3), listOf(400, 700, 840, 1200, 1920).map { panes(it, 900) })
        assertEquals(2, panes(900, 400)) // the height doesn't count
    }

    private fun fold(orientation: FoldingFeature.Orientation, size: Int = 0) {
        val hinge = FoldingFeature(rule.activity, size = size, state = FoldingFeature.State.HALF_OPENED, orientation = orientation)
        folds.overrideWindowLayoutInfo(TestWindowLayoutInfo(listOf(hinge)))
        rule.waitForIdle()
    }

    @Test fun `on the table, the controls move below the hinge`() {
        rule.setContent { CookingScreen() }
        assertTrue(rule.onNodeWithText("Next step").getBoundsInRoot().top < 100.dp)
        fold(FoldingFeature.Orientation.HORIZONTAL)
        assertEquals(400f, rule.onNodeWithText("Next step").getBoundsInRoot().top.value, 10f)
    }

    @Test fun `like a book, they move to the right page`() {
        rule.setContent { CookingScreen() }
        fold(FoldingFeature.Orientation.VERTICAL, size = 20)
        assertEquals(210f, rule.onNodeWithText("Next step").getBoundsInRoot().left.value, 1f)
    }

    @Test fun `the arrow keys turn the pages`() {
        rule.setContent { CookingScreen() }
        rule.onNodeWithTag("cooking").performKeyInput { pressKey(Key.DirectionRight); pressKey(Key.Spacebar); pressKey(Key.DirectionLeft) }
        rule.onNodeWithText("Picture of step 2").assertIsDisplayed()
    }
}
