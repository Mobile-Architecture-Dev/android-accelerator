package com.androidaccelerator.p06.ch08.radar

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.concurrent.thread

@RunWith(RobolectricTestRunner::class)
class RadarTest {
    @get:Rule val rule = createComposeRule()
    private val radar = Radar()

    @Before fun open() {
        rule.setContent { RadarScreen(radar) }
        rule.runOnIdle { Runs.screen = 0; Runs.plane = 0; Runs.warning = 0 }
    }

    private fun frames(n: Int, change: (Int) -> Unit) = repeat(n) { rule.runOnIdle { change(it) }; rule.waitForIdle() }

    @Test fun `the plane still flies`() {
        frames(1) { radar.x = 0.5f }
        assertEquals(150.dp, rule.onNodeWithTag("plane").getUnclippedBoundsInRoot().left)
    }

    @Test fun `60 frames of flight, and nothing is composed`() {
        frames(60) { radar.x = it / 60f }
        assertEquals("screen, plane", 0 to 0, Runs.screen to Runs.plane)
    }

    @Test fun `the warning runs once when it appears`() {
        frames(60) { radar.fuel = 1f - it / 60f }
        rule.onNodeWithText("Low fuel").assertIsDisplayed()
        assertEquals("screen, warning", 0 to 1, Runs.screen to Runs.warning)
    }

    @Test fun `no contact gets lost`() {
        List(2) { thread { repeat(20_000) { radar.onContact() } } }.forEach { it.join() }
        assertEquals(40_000, radar.contacts)
    }
}
