package com.androidaccelerator.p06.ch02

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.testing.TestLifecycleOwner
import androidx.compose.runtime.CompositionLocalProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private var reads = 0
@Composable private fun Plain(n: State<Int>) { reads++; Text(if (n.value >= 10) "big" else "small") }
@Composable private fun Derived(n: State<Int>) {
    val big by remember { derivedStateOf { n.value >= 10 } }
    reads++; Text(if (big) "big" else "small")
}
@Composable private fun Computed(n: State<Int>) {
    val big by remember { computedStateOf { n.value >= 10 } }
    reads++; Text(if (big) "big" else "small")
}
@Composable private fun WastefulDerived(first: State<String>, last: State<String>) {
    val name by remember { derivedStateOf { "${first.value} ${last.value}" } }
    reads++; Text(name)
}

@RunWith(RobolectricTestRunner::class)
class StateClaimsTest {
    @get:Rule val rule = createComposeRule()

    @Test fun `a plain variable changes, and nobody notices`() {
        rule.setContent { PlainVariable() }
        rule.onNodeWithText("plain 0").performClick()
        rule.onNodeWithText("plain 0").assertIsDisplayed()
    }

    @Test fun `only the saved one survives the restoration`() {
        val tester = StateRestorationTester(rule)
        tester.setContent { Counters() }
        rule.onNodeWithText("remember 0").performClick()
        rule.onNodeWithText("saved 0").performClick()
        tester.emulateSavedInstanceStateRestore()
        rule.onNodeWithText("remember 0").assertIsDisplayed()
        rule.onNodeWithText("saved 1").assertIsDisplayed()
    }

    @Test fun `the saver brings back an equal object, not the same one`() {
        val tester = StateRestorationTester(rule)
        val seen = mutableSetOf<SearchState>()
        tester.setContent { val s = rememberSearchState(); seen += s; Text("q=${s.query} open=${s.open}") }
        rule.runOnIdle { seen.single().type("kotlin") }
        tester.emulateSavedInstanceStateRestore()
        rule.onNodeWithText("q=kotlin open=true").assertIsDisplayed()
        assertEquals(2, seen.size)
    }

    @Test fun `the owner can refuse an event`() {
        rule.setContent { TicketPicker(max = 2) }
        repeat(5) { rule.onNodeWithText("+").performClick() }
        rule.onNodeWithText("2").assertIsDisplayed()
    }

    private fun countRuns(content: @Composable (State<Int>) -> Unit): Int {
        val n = mutableIntStateOf(0)
        reads = 0
        rule.setContent { content(n) }
        repeat(20) { rule.runOnIdle { n.intValue++ }; rule.waitForIdle() }
        rule.onNodeWithText("big").assertIsDisplayed()
        return reads
    }

    @Test fun `plain read - 21 runs for 20 changes`() = assertEquals(21, countRuns { Plain(it) })
    @Test fun `derivedStateOf - 2 runs`() = assertEquals(2, countRuns { Derived(it) })
    @Test fun `computedStateOf - 2 runs`() = assertEquals(2, countRuns { Computed(it) })

    @Test fun `derivedStateOf saves nothing if each input changes the result`() {
        val first = mutableStateOf("a"); val last = mutableStateOf("b")
        reads = 0
        rule.setContent { WastefulDerived(first, last) }
        repeat(10) { rule.runOnIdle { first.value += "x" }; rule.waitForIdle() }
        assertEquals(11, reads)
    }

    @Test fun `derived caches, computed calculates for each read`() {
        val n = mutableIntStateOf(1)
        var derived = 0; var computed = 0
        val d = derivedStateOf { derived++; n.intValue * 2 }
        val c = computedStateOf { computed++; n.intValue * 2 }
        repeat(5) { d.value; c.value }
        assertEquals(1 to 5, derived to computed)
    }

    @Test fun `a list inside a state doesn't tell anybody that it has changed`() {
        val broken = mutableStateOf(mutableListOf("a"))
        val works = mutableStateListOf("a")
        rule.setContent { Text("broken ${broken.value.size}"); Text("works ${works.size}") }
        rule.runOnIdle { broken.value.add("b") }
        rule.onNodeWithText("broken 1").assertIsDisplayed()
        rule.runOnIdle { broken.value = broken.value.apply { add("c") } }      // the same list: equal, so no change
        rule.onNodeWithText("broken 1").assertIsDisplayed()
        rule.runOnIdle { works.add("b") }
        rule.onNodeWithText("works 2").assertIsDisplayed()
    }

    @Test fun `withLifecycle stops collecting in the background`() {
        val flow = MutableStateFlow(0)
        val owner = TestLifecycleOwner(Lifecycle.State.STARTED)
        rule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                val aware by flow.collectAsStateWithLifecycle()
                Text("aware $aware")
            }
        }
        rule.waitForIdle()
        assertEquals(1, flow.subscriptionCount.value)
        runBlocking { owner.setCurrentState(Lifecycle.State.CREATED) }
        rule.waitForIdle()
        assertEquals(0, flow.subscriptionCount.value)
    }

    @Test fun `collectAsState goes on in the background`() {
        val flow = MutableStateFlow(0)
        val owner = TestLifecycleOwner(Lifecycle.State.STARTED)
        rule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) { Text("${flow.collectAsState().value}") }
        }
        runBlocking { owner.setCurrentState(Lifecycle.State.CREATED) }
        rule.waitForIdle()
        assertEquals(1, flow.subscriptionCount.value)
    }

    @Test fun `snapshotFlow only sends results that differ`() {
        val list = LazyListState()
        val seen = mutableListOf<Boolean>()
        rule.setContent {
            LazyColumn(state = list) { items(100) { Text("Row $it") } }
            LaunchedEffect(list) { snapshotFlow { list.firstVisibleItemIndex > 0 }.collect { seen += it } }
        }
        repeat(20) { rule.runOnIdle { list.dispatchRawDelta(10f) }; rule.waitForIdle() }
        assertEquals(listOf(false, true), seen)
    }

    private fun localRuns(content: @Composable (Spacing) -> Unit): List<String> {
        val value = mutableStateOf(Spacing.Cozy)
        rule.setContent { content(value.value) }
        rule.runOnIdle { runs.clear(); value.value = Spacing.Compact }
        rule.onNodeWithText("Compact").assertIsDisplayed()
        return runs.toList()
    }

    @Test fun `a dynamic local only wakes up its readers`() =
        assertEquals(listOf("Reader"), localRuns { DynamicProvider(it) })

    @Test fun `a static local runs everything below it again`() =
        assertEquals(listOf("Middle", "Reader"), localRuns { StaticProvider(it) })
}
