package com.androidaccelerator.p06.ch06

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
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
class CustomClaimsTest {
    @get:Rule val rule = createComposeRule()
    private fun bounds(tag: String) = rule.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    @Test fun `the third tag goes to the next line`() {
        rule.setContent { TagFlow { repeat(3) { Box(Modifier.size(180.dp, 40.dp).testTag("t$it")) } } }
        assertEquals(188.dp to 0.dp, bounds("t1").let { it.left to it.top })
        assertEquals(0.dp to 48.dp, bounds("t2").let { it.left to it.top })
    }

    @Test fun `measuring twice is an error`() {
        val error = runCatching {
            rule.setContent {
                Layout({ Text("Hi") }) { m, c -> m[0].measure(c); val p = m[0].measure(c); layout(p.width, p.height) { p.place(0, 0) } }
            }
            rule.waitForIdle()
        }.exceptionOrNull()
        println("> measured twice: ${error?.message?.lineSequence()?.first()}")
        assertTrue(error is IllegalStateException)
    }

    @Test fun `intrinsics ask before they measure`() {
        rule.setContent {
            Row(Modifier.height(IntrinsicSize.Min)) {
                Box(Modifier.size(50.dp, 120.dp))
                Box(Modifier.testTag("divider").width(1.dp).fillMaxHeight())
            }
        }
        assertEquals(120.dp, bounds("divider").height)
    }

    @Test fun `SubcomposeLayout composes during the measurement`() {
        var seen = 0
        rule.setContent {
            SubcomposeLayout { constraints ->
                val first = subcompose("first") { Box(Modifier.size(70.dp)) }.map { it.measure(constraints) }
                val second = subcompose("second") { seen = first[0].width; Text("next to ${first[0].width}") }.map { it.measure(constraints) }
                layout(400, 100) { second.forEach { it.place(first[0].width, 0) } }
            }
        }
        rule.runOnIdle { assertEquals(70, seen) }
    }

    @Test fun `a new progress only draws`() {
        val progress = mutableFloatStateOf(0f)
        var runs = 0
        rule.setContent { runs++; ProgressRing({ progress.floatValue }) }
        repeat(10) { rule.runOnIdle { progress.floatValue += 0.1f }; rule.waitForIdle() }
        assertEquals(1, runs)
    }

    @Test fun `an animation that is turned around keeps its position`() {
        var large by mutableStateOf(false)
        rule.mainClock.autoAdvance = false
        rule.setContent { GrowingBox(large) }
        rule.runOnIdle { large = true }
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(100)
        val before = bounds("box").width.value
        rule.runOnIdle { large = false }
        rule.waitForIdle()
        rule.mainClock.advanceTimeByFrame()
        val after = bounds("box").width.value
        println("> turned around: $before -> $after")
        assertTrue(before > 105f)
        assertEquals(before, after, 10f)
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        assertEquals(100.dp, bounds("box").width)
    }

    @Test fun `AnimatedContent has both for a while`() {
        var count by mutableIntStateOf(1)
        rule.mainClock.autoAdvance = false
        rule.setContent { Cart(count, showHint = true) }
        rule.runOnIdle { count = 2 }
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(100)
        rule.onNodeWithText("1 items").assertExists()
        rule.onNodeWithText("2 items").assertExists()
        rule.mainClock.advanceTimeBy(2_000)
        rule.onNodeWithText("1 items").assertDoesNotExist()
    }

    private fun drag(by: Float, ms: Long = 1000) {
        rule.onNodeWithTag("card").performTouchInput { swipe(center, center.copy(x = center.x + by), ms) }
        rule.waitForIdle()
    }

    @Test fun `a slow drag over half of the way opens`() {
        rule.setContent { RevealRow {} }
        drag(-80f)
        assertEquals(-96f, bounds("card").left.value, 0.5f)
    }

    @Test fun `a short drag springs back`() {
        rule.setContent { RevealRow {} }
        drag(-40f)
        assertEquals(0f, bounds("card").left.value, 0.5f)
    }

    @Test fun `up - the header first, then the list`() {
        rule.setContent { CollapsingHeader() }
        rule.onNodeWithTag("list").performTouchInput { swipe(center, center.copy(y = center.y - 100f), 1000) }
        rule.waitForIdle()
        val header = bounds("header").height
        println("> after 100 up: header $header")
        rule.onNodeWithText("Row 0").assertIsDisplayed()
        assertTrue(header < 130.dp)
    }

    @Test fun `one node, many descriptions`() {
        created = 0; updated = 0
        var color by mutableStateOf(Color.Red)
        var other by mutableIntStateOf(0)
        rule.setContent { Text("$other", Modifier.dashedBorder(color, 2.dp)) }
        rule.runOnIdle { other++ }                          // an equal element: no update
        rule.runOnIdle { color = Color.Blue }
        rule.runOnIdle { assertEquals(1 to 1, created to updated) }
    }
}
