package com.androidaccelerator.p06.ch09.ticker

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TickerTest {
    @get:Rule val rule = createComposeRule()
    private val model = TickerModel()

    @Before fun open() {
        rule.setContent { TickerScreen(model) }
        rule.runOnIdle { Runs.rows.clear(); Runs.header = 0; Runs.footer = 0; Runs.screen = 0 }
    }

    private fun tenSeconds() = (1..10).forEach { rule.runOnIdle { model.onServer(it) }; rule.waitForIdle() }

    @Test fun `the screen is up to date`() {
        tenSeconds()
        rule.onNodeWithText("S0 1010", substring = true).assertIsDisplayed()
        rule.onNodeWithText("second 10", substring = true).assertIsDisplayed()
    }

    @Test fun `only the row with the new price runs`() {
        tenSeconds()
        assertEquals(mapOf("S0" to 10), Runs.rows.groupingBy { it }.eachCount())
    }

    @Test fun `the footer sleeps, the header runs once per second`() {
        tenSeconds()
        assertEquals("header, footer", 10 to 0, Runs.header to Runs.footer)
    }

    @Test fun `the screen as a whole doesn't run`() {
        tenSeconds()
        assertEquals(0, Runs.screen)
    }

    @Test fun `a tap opens the quote, and no row runs`() {
        rule.onNodeWithText("S3", substring = true).performClick()
        rule.runOnIdle { assertEquals("S3", model.opened) }
        assertEquals(emptyList<String>(), Runs.rows)
    }
}
