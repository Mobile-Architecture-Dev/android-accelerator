package com.androidaccelerator.p06.ch11

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** No screen, no rule, no clock: a state holder is a plain class. */
class LoginStateTest {
    @Test fun `only four digits`() {
        val state = LoginState { true }
        state.type("12a345")
        assertEquals("1234", state.pin)
        assertTrue(state.canLogIn)
    }

    @Test fun `a wrong PIN`() = runBlocking {
        val state = LoginState { it == "1234" }
        state.type("9999")
        state.logIn()
        assertEquals("Wrong PIN" to false, state.message to state.busy)
    }
}

@RunWith(RobolectricTestRunner::class)
class LoginScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test fun `log in`() {
        val answer = CompletableDeferred<Boolean>()                 // the test decides when the server answers
        val state = LoginState { answer.await() }
        rule.setContent { LoginScreen(state) }

        rule.onNodeWithText("Log in").assertIsNotEnabled()
        rule.onNodeWithText("PIN").performTextInput("1234")
        rule.onNodeWithText("Log in").assertIsEnabled().performClick()

        rule.mainClock.autoAdvance = false                          // a spinner never becomes idle
        rule.mainClock.advanceTimeByFrame()
        rule.onNodeWithContentDescription("Checking").assertIsDisplayed()
        rule.mainClock.autoAdvance = true
        answer.complete(true)
        rule.onNodeWithText("Welcome").assertIsDisplayed()
        rule.onNodeWithContentDescription("Checking").assertDoesNotExist()
    }

    @Test fun `a clickable row merges its texts`() {
        rule.setContent { Row(Modifier.testTag("row").clickable { }) { Text("Pizza"); Text("12.30") } }
        rule.onNodeWithTag("row").assertTextEquals("Pizza", "12.30").assertHasClickAction()
        assertEquals(1, rule.onAllNodes(hasText("Pizza")).fetchSemanticsNodes().size)
        rule.onNodeWithText("Pizza").assertTextEquals("Pizza", "12.30")             // the row, not the text
        rule.onNodeWithText("Pizza", useUnmergedTree = true).assertTextEquals("Pizza")
        println(rule.onRoot().printToString().lines().joinToString("\n") { "> $it" })
    }

    @Test fun `you are the clock`() {
        var seconds by mutableIntStateOf(0)
        rule.mainClock.autoAdvance = false
        rule.setContent { LaunchedEffect(Unit) { while (true) { delay(1_000); seconds++ } }; Text("$seconds s") }
        rule.mainClock.advanceTimeBy(3_100)
        rule.onNodeWithText("3 s").assertIsDisplayed()
    }

    @Test fun `with v2, a launched coroutine waits in the queue`() {
        val log = mutableListOf<String>()
        lateinit var scope: CoroutineScope
        rule.setContent { scope = rememberCoroutineScope() }
        rule.mainClock.autoAdvance = false
        rule.runOnUiThread {
            scope.launch { log += "coroutine" }
            log += "after launch"
        }
        assertEquals(listOf("after launch"), log)
        rule.mainClock.advanceTimeByFrame()
        assertEquals(listOf("after launch", "coroutine"), log)
    }
}
