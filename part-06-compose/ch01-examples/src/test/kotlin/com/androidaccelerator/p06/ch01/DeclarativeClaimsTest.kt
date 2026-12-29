package com.androidaccelerator.p06.ch01

import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private val runs = mutableListOf<String>()
@Composable private fun Page(name: State<String>) { runs += "Page"; Name(name); Footer() }
@Composable private fun Name(name: State<String>) { runs += "Name"; Text(name.value) }
@Composable private fun Footer() { runs += "Footer"; Text("Footer") }

@RunWith(RobolectricTestRunner::class)
class DeclarativeClaimsTest {
    @get:Rule val rule = createComposeRule()

    @Test fun `the screen follows the state, without a setter`() {
        var mails by mutableIntStateOf(0)
        rule.setContent { InboxTitle(mails) }
        rule.onNodeWithText("All done").assertIsDisplayed()
        mails = 3
        rule.onNodeWithText("3 new mails").assertIsDisplayed()
    }

    @Test fun `a side effect in the body runs as often as the function does`() {
        var runs = 0
        var tick by mutableIntStateOf(0)
        rule.setContent { runs++; Text("$tick") }
        rule.runOnIdle { assertEquals(1, runs) }
        repeat(5) { rule.runOnIdle { tick++ }; rule.waitForIdle() }
        assertEquals(6, runs)
    }

    @Test fun `only the part that reads the state runs again`() {
        val name = mutableStateOf("Ada")
        runs.clear()
        rule.setContent { Page(name) }
        rule.runOnIdle {
            assertEquals(listOf("Page", "Name", "Footer"), runs)
            runs.clear()
            name.value = "Grace"
        }
        rule.waitForIdle()
        assertEquals(listOf("Name"), runs)
    }

    private fun redPixels(content: @Composable () -> Unit): Int {
        rule.setContent(content)
        val map = rule.onNodeWithTag("box").captureToImage().toPixelMap()
        return (0 until map.width).sumOf { x -> (0 until map.height).count { y -> map[x, y] == Color.Red } }
    }

    @Test fun `padding first, then background - 60 by 60`() = assertEquals(60 * 60, redPixels { PaddingFirst() })
    @Test fun `background first, then padding - 100 by 100`() = assertEquals(100 * 100, redPixels { BackgroundFirst() })

    private fun tapsNearTheEdge(content: @Composable (() -> Unit) -> Unit): Int {
        var taps = 0
        rule.setContent { Box(Modifier.testTag("around")) { content { taps++ } } }
        rule.onNodeWithTag("around").performTouchInput { click(Offset(10f, 10f)) }
        rule.waitForIdle()
        return taps
    }

    @Test fun `padding before clickable shrinks the tap area`() = assertEquals(0, tapsNearTheEdge { SmallTapArea(it) })
    @Test fun `clickable before padding includes the padding`() = assertEquals(1, tapsNearTheEdge { LargeTapArea(it) })

    @Test fun `the first size wins`() {
        rule.setContent { TwoSizes() }
        assertEquals(100.dp, rule.onNodeWithTag("box").getUnclippedBoundsInRoot().width)
    }

    @Test fun `weight gets the rest`() {
        rule.setContent { MailRow("A very long sender name that does not fit in one single line of this row", "12:30") }
        val sender = rule.onNodeWithTag("sender").getUnclippedBoundsInRoot()
        val time = rule.onNodeWithTag("time").getUnclippedBoundsInRoot()
        assertEquals(400.dp, time.right)
        assertEquals(time.left - 8.dp, sender.right)
    }
}
