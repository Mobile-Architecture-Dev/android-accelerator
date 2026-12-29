package com.androidaccelerator.p06.ch08

import androidx.compose.foundation.ScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.snapshots.SnapshotApplyConflictException
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.concurrent.thread

private val runs = mutableListOf<String>()
@Composable private fun Outer(n: State<Int>) { SideEffect { runs += "Outer" }; Inner(n); Other() }
@Composable private fun Inner(n: State<Int>) { SideEffect { runs += "Inner" }; Text("${n.value}") }
@Composable private fun Other() { SideEffect { runs += "Other" }; Text("other") }

@RunWith(RobolectricTestRunner::class)
class SnapshotClaimsTest {
    @get:Rule val rule = createComposeRule()

    @Test fun `a snapshot is a photo of all states`() {
        var name by mutableStateOf("Ada")
        val photo = Snapshot.takeSnapshot()
        name = "Grace"
        assertEquals("Ada", photo.enter { name })
        assertEquals("Grace", name)
        photo.dispose()
    }

    @Test fun `changes are private until they are applied`() {
        var name by mutableStateOf("Ada")
        val draft = Snapshot.takeMutableSnapshot()
        draft.enter { name = "Grace" }
        assertEquals("Ada", name)
        draft.apply().check()
        assertEquals("Grace", name)
        draft.dispose()
    }

    @Test fun `two drafts of the same state - the second one fails`() {
        var count by mutableIntStateOf(0)
        val a = Snapshot.takeMutableSnapshot(); val b = Snapshot.takeMutableSnapshot()
        a.enter { count = 1 }
        b.enter { count = 2 }
        a.apply().check()
        assertThrows(SnapshotApplyConflictException::class.java) { b.apply().check() }
        assertEquals(1, count)
        a.dispose(); b.dispose()
    }

    @Test fun `observers hear about reads and writes`() {
        val log = mutableListOf<String>()
        val state = mutableIntStateOf(0)
        val snapshot = Snapshot.takeMutableSnapshot(readObserver = { log += "read" }, writeObserver = { log += "write" })
        snapshot.enter { state.intValue; state.intValue = 5 }
        snapshot.dispose()
        assertEquals(listOf("read", "write"), log)
    }

    @Test fun `apply notifications come in one packet`() {
        val a = mutableIntStateOf(0); val b = mutableIntStateOf(0)
        val packets = mutableListOf<Int>()
        val handle = Snapshot.registerApplyObserver { changed, _ -> packets += changed.count { it === a || it === b } }
        a.intValue = 1; a.intValue = 2; b.intValue = 1
        assertEquals(emptyList<Int>(), packets.filter { it > 0 })
        Snapshot.sendApplyNotifications()
        handle.dispose()
        assertEquals(listOf(2), packets.filter { it > 0 })
    }

    private fun twoThreads(add: () -> Unit) = List(2) { thread { repeat(10_000) { add() } } }.forEach { it.join() }

    @Test fun `two threads, 20,000 increments`() {
        val plain = mutableIntStateOf(0)
        twoThreads { plain.intValue++ }

        // A snapshot with a retry isn't enough: if both have made 5 out of 4, there's no conflict
        val withRetry = mutableIntStateOf(0)
        twoThreads {
            while (true) {
                try { Snapshot.withMutableSnapshot { withRetry.intValue++ }; break } catch (_: SnapshotApplyConflictException) { }
            }
        }

        val locked = mutableIntStateOf(0)
        val lock = Any()
        twoThreads { synchronized(lock) { locked.intValue++ } }

        println("> plain ${plain.intValue}, snapshot with retry ${withRetry.intValue}, lock ${locked.intValue}")
        assertEquals(20_000, locked.intValue)
    }

    @Test fun `the same new value on both sides isn't a conflict`() {
        val count = mutableIntStateOf(4)
        val a = Snapshot.takeMutableSnapshot(); val b = Snapshot.takeMutableSnapshot()
        a.enter { count.intValue++ }
        b.enter { count.intValue++ }
        a.apply().check()
        b.apply().check()                       // no exception
        assertEquals(5, count.intValue)         // and one of the two is lost
        a.dispose(); b.dispose()
    }

    @Test fun `three writes, one recomposition`() {
        val n = mutableIntStateOf(0)
        runs.clear()
        rule.setContent { Outer(n) }
        rule.runOnIdle { runs.clear(); repeat(3) { n.intValue++ } }
        rule.waitForIdle()
        assertEquals(listOf("Inner"), runs)
        rule.onNodeWithText("3").assertIsDisplayed()
    }

    @Test fun `the same value isn't a change, unless you say so`() {
        val structural = mutableStateOf(listOf(1))
        val referential = mutableStateOf(listOf(1), referentialEqualityPolicy())
        fun runsAfter(state: MutableState<List<Int>>): Int {
            var changed = 0
            val handle = Snapshot.registerApplyObserver { set, _ -> if (state in set) changed++ }
            state.value = listOf(1)
            Snapshot.sendApplyNotifications()
            handle.dispose()
            return changed
        }
        assertEquals(0 to 1, runsAfter(structural) to runsAfter(referential))
    }

    private fun runsWhileScrolling(content: @Composable (ScrollState) -> Unit): Int {
        val scroll = ScrollState(0)
        rule.setContent { content(scroll) }
        rule.waitForIdle()
        headerRuns = 0
        repeat(60) { rule.runOnIdle { scroll.dispatchRawDelta(5f) }; rule.waitForIdle() }
        return headerRuns
    }

    @Test fun `read in the composition - 60 frames, 60 runs`() = assertEquals(60, runsWhileScrolling { EagerHeader(it) })
    @Test fun `read in layout and draw - 60 frames, no run`() = assertEquals(0, runsWhileScrolling { DeferredHeader(it) })

    @Test fun `a write after the read, in the same composition, never ends`() {
        rule.mainClock.autoAdvance = false
        var count = 0
        val n = mutableIntStateOf(0)
        rule.setContent {
            Text("${n.intValue}")
            n.intValue++                                            // ❌ a backwards write
            SideEffect { count++ }
        }
        repeat(20) { rule.mainClock.advanceTimeByFrame(); rule.waitForIdle() }
        println("> backwards write: $count runs in 20 frames")
        assertTrue(count >= 20)
    }
}
