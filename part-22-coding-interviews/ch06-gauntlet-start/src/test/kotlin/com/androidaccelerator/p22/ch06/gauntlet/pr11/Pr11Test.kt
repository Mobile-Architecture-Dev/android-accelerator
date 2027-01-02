package com.androidaccelerator.p22.ch06.gauntlet.pr11

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Pr11Test {
    @get:Rule val rule = createComposeRule()

    @Test fun `a new price is shown`() {
        var cents by mutableLongStateOf(1999)
        rule.setContent { Price(cents) }
        cents = 1499
        rule.onNodeWithText("14.99").assertIsDisplayed()
    }
}
