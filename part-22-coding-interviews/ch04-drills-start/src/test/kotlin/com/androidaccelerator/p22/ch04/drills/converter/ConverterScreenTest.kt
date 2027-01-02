package com.androidaccelerator.p22.ch04.drills.converter

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ConverterScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test fun `tapping a currency selects it, and old rates have a note`() {
        val selected = mutableListOf<String>()
        rule.setContent { ConverterScreen(ConverterState(listOf(Row("EUR", "100"), Row("USD", "200.00")), isOld = true), {}, { selected += it }) }
        rule.onNodeWithText("USD").performClick()
        assertEquals(listOf("USD"), selected)
        rule.onNodeWithText("No connection. These rates may be old").assertIsDisplayed()
    }
}
