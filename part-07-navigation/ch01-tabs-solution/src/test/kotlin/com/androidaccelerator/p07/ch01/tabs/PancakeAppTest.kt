package com.androidaccelerator.p07.ch01.tabs

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PancakeAppTest {
    @get:Rule val rule = createComposeRule()

    private fun tap(text: String) = rule.onNodeWithText(text).performClick()

    @Test fun `8 the syrup is still there after a look at the profile`() {
        rule.setContent { PancakeApp() }
        tap("Pancake 2"); tap("More syrup")
        tap("Profile")
        rule.onNodeWithText("Your profile").assertIsDisplayed()
        tap("Menu")
        rule.onNodeWithText("Pancake 2, syrup: 1").assertIsDisplayed()
    }

    @Test fun `9 tab, stacks and syrup survive process death`() {
        val tester = StateRestorationTester(rule)
        tester.setContent { PancakeApp() }
        tap("Pancake 2"); tap("More syrup"); tap("Orders")
        tester.emulateSavedInstanceStateRestore()
        rule.onNodeWithText("Your orders").assertIsDisplayed()
        tap("Menu")
        rule.onNodeWithText("Pancake 2, syrup: 1").assertIsDisplayed()
    }
}
