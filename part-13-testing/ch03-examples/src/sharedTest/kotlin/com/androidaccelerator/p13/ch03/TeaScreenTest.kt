package com.androidaccelerator.p13.ch03

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Runs on the JVM and on a device. The code is the same. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class TeaScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test fun findsWhatPeopleSeeAndHear() {
        rule.setContent { TeaScreen(kettle = {}) }
        rule.onNodeWithContentDescription("More sugar").performClick().performClick()
        rule.onNodeWithText("Sugar: 2").assertIsDisplayed()
    }

    @Test fun theTestHoldsTheKettle() {
        val boiled = CompletableDeferred<Unit>()
        rule.setContent { TeaScreen(kettle = { boiled.await() }) }

        rule.onNodeWithText("Brew").performClick().assertIsNotEnabled()
        rule.onNodeWithText("Brewing").assertIsDisplayed()

        boiled.complete(Unit)
        rule.onNodeWithText("Your tea is ready").assertIsDisplayed()
        rule.onNodeWithText("Brew").assertIsEnabled()
        rule.onNodeWithTag("steam").assertExists() // no text and no description, so a tag
    }

    @Test fun aRealThreadNeedsWaitUntil() {
        rule.setContent { TeaScreen(kettle = { withContext(Dispatchers.IO) { delay(300) } }) }
        rule.onNodeWithText("Brew").performClick()
        rule.waitUntilExactlyOneExists(hasText("Your tea is ready"), timeoutMillis = 5_000)
    }
}
