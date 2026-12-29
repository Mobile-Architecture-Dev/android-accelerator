package com.androidaccelerator.p06.ch03

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EffectClaimsTest {
    @get:Rule val rule = createComposeRule()
    private val log = mutableListOf<String>()

    /** 2 s with the first callback, then a new one, then time enough for everybody. */
    private fun timer(content: @androidx.compose.runtime.Composable (() -> Unit) -> Unit): Pair<List<String>, List<String>> {
        var user by mutableStateOf("Ada")
        rule.mainClock.autoAdvance = false
        rule.setContent { val name = user; content { log += "bye $name" } }
        rule.mainClock.advanceTimeBy(2_000)
        rule.runOnIdle { user = "Grace" }
        rule.waitForIdle()                                 // without it, nobody hears about the new state
        rule.mainClock.advanceTimeBy(1_500)
        val after3500 = log.toList()
        rule.mainClock.advanceTimeBy(5_000)
        return after3500 to log.toList()
    }

    @Test fun `Unit as a key keeps the old callback`() =
        assertEquals(listOf("bye Ada") to listOf("bye Ada"), timer { StaleTimer(it) })

    @Test fun `the callback as a key starts again`() =
        assertEquals(emptyList<String>() to listOf("bye Grace"), timer { RestartingTimer(it) })

    @Test fun `rememberUpdatedState - on time, and with the new callback`() =
        assertEquals(listOf("bye Grace") to listOf("bye Grace"), timer { Timer(it) })

    @Test fun `a new key cancels the old effect first`() {
        var id by mutableIntStateOf(1)
        rule.setContent {
            LaunchedEffect(id) {
                val mine = id
                log += "start $mine"
                try { awaitCancellation() } finally { log += "cancel $mine" }
            }
        }
        rule.runOnIdle { id = 2 }
        rule.runOnIdle { assertEquals(listOf("start 1", "cancel 1", "start 2"), log) }
    }

    @Test fun `the order of the effects`() {
        var tick by mutableIntStateOf(0)
        rule.setContent {
            log += "body $tick"
            LaunchedEffect(tick) { log += "launched $tick" }
            DisposableEffect(tick) { val t = tick; log += "effect $t"; onDispose { log += "dispose $t" } }
            SideEffect { log += "side $tick" }
        }
        rule.runOnIdle { println("> first: $log"); log.clear(); tick++ }
        rule.runOnIdle { println("> second: $log") }
    }

    @Test fun `SideEffect runs after each run, with a key only once per key`() {
        var tick by mutableIntStateOf(0)
        var screen by mutableStateOf("home")
        rule.setContent {
            Text("$tick $screen")
            SideEffect { log += "each" }
            SideEffect(screen) { log += "screen $screen" }
        }
        repeat(3) { rule.runOnIdle { tick++ }; rule.waitForIdle() }
        rule.runOnIdle { screen = "cart" }
        rule.runOnIdle { 
            assertEquals(5, log.count { it == "each" })
            assertEquals(listOf("screen home", "screen cart"), log.filter { it != "each" })
        }
    }

    @Test fun `the scope dies with its call site`() {
        var visible by mutableStateOf(true)
        rule.mainClock.autoAdvance = false
        rule.setContent { if (visible) ClickTimer(onTimeout = { log += "timeout" }) }
        rule.onNodeWithText("Start").performClick()
        rule.mainClock.advanceTimeBy(1_000)
        rule.runOnIdle { visible = false }
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(5_000)
        assertEquals(emptyList<String>(), log)
    }

    @Test fun `produceState turns a suspending source into a state`() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            val price by produceState(initialValue = "…") { delay(1_000); value = "12.30" }
            Text(price)
        }
        rule.onNodeWithText("…").assertIsDisplayed()
        rule.mainClock.advanceTimeBy(1_100)
        rule.onNodeWithText("12.30").assertIsDisplayed()
    }

    @Test fun `an effect for a remembered flag runs again after the restoration`() {
        val tester = StateRestorationTester(rule)
        tester.setContent { val sent = remember { true }; LaunchedEffect(Unit) { if (sent) log += "navigate" } }
        rule.waitForIdle()
        tester.emulateSavedInstanceStateRestore()
        rule.waitForIdle()
        assertEquals(listOf("navigate", "navigate"), log)
    }

    @Test fun `a message is shown once, also after the restoration`() {
        val host = SnackbarHostState()
        var message by mutableStateOf<String?>("Saved")
        val tester = StateRestorationTester(rule)
        tester.setContent { MessageEffect(message, host, onShown = { log += "shown"; message = null }); SnackbarHost(host) }
        rule.onNodeWithText("Saved").assertIsDisplayed()
        rule.runOnIdle { host.currentSnackbarData?.dismiss() }
        rule.waitForIdle()
        tester.emulateSavedInstanceStateRestore()
        rule.onNodeWithText("Saved").assertDoesNotExist()
        assertEquals(listOf("shown"), log)
    }
}
