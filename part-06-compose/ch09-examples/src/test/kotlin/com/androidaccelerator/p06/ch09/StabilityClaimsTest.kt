package com.androidaccelerator.p06.ch09

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DontMemoize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate
import java.time.LocalTime

private class Counted(val n: Int) {
    override fun equals(other: Any?): Boolean { compared++; return other is Counted && other.n == n }
    override fun hashCode() = n
}
private var compared = 0

@RunWith(RobolectricTestRunner::class)
class StabilityClaimsTest {
    @get:Rule val rule = createComposeRule()

    /** Runs the parent once more, and returns the children that ran with it. */
    private fun again(content: @Composable (tick: Int) -> Unit): Set<String> {
        var tick by mutableIntStateOf(0)
        rule.setContent { content(tick) }
        rule.runOnIdle { ran.clear(); tick++ }
        rule.onNodeWithText("parent 1").assertIsDisplayed()
        return ran.toSet()
    }

    private val source = listOf("a", "b")

    @Test fun `new, but equal objects - only the stable ones are skipped`() = assertEquals(
        setOf("var", "list", "time"),
        again { tick ->
            Text("parent $tick")
            FlatRow(Flat(1, "Ada"))
            VarRow(WithVar("Ada"))
            ListRow(WithList(source.map { it }))
            PromisedRow(Promised(listOf("a", "b")))
            DateRow(WithDate(LocalDate.of(2026, 1, 1)))
            TimeRow(WithTime(LocalTime.of(12, 0)))
            Tags(source.map { it })                     // a new list each time, and still skipped
            ImmutableTags(persistentListOf("a", "b"))
        },
    )

    @Test fun `the same objects - strong skipping skips them all`() {
        val v = WithVar("Ada"); val l = WithList(listOf("a", "b")); val t = WithTime(LocalTime.of(12, 0)); val tags = listOf("a", "b")
        assertEquals(emptySet<String>(), again { Text("parent $it"); VarRow(v); ListRow(l); TimeRow(t); Tags(tags) })
    }

    @Test fun `the opt-out runs each time`() {
        val flat = Flat(1, "Ada")
        assertEquals(setOf("always"), again { Text("parent $it"); FlatRow(flat); Always(flat) })
    }

    @Test fun `a secret change isn't seen`() {
        val item = WithVar("Ada")
        var tick by mutableIntStateOf(0)
        rule.setContent { Text("parent $tick"); VarRow(item) }
        rule.runOnIdle { item.name = "Grace"; tick++ }
        rule.onNodeWithText("parent 1").assertIsDisplayed()
        rule.onNodeWithText("Ada").assertIsDisplayed()               // still the old name
    }

    @Test fun `a broken promise hides a change`() {
        val tags = mutableListOf("a")
        val item = Promised(tags)
        var tick by mutableIntStateOf(0)
        rule.setContent { Text("parent $tick"); PromisedRow(item) }
        rule.runOnIdle { tags += "b"; tick++ }
        rule.onNodeWithText("parent 1").assertIsDisplayed()
        rule.onNodeWithText("[a]").assertIsDisplayed()
    }

    @Test fun `lambdas are remembered, also with unstable captures`() {
        val item = WithVar("Ada")
        assertEquals(emptySet<String>(), again { Text("parent $it"); Tap { item.name = "x" } })
    }

    @Test fun `a lambda that captures something new is new`() {
        assertEquals(setOf("tap"), again { Text("parent $it"); val item = WithVar("Ada"); Tap { item.name = "x" } })
    }

    @Test fun `DontMemoize`() {
        val item = WithVar("Ada")
        assertEquals(setOf("tap"), again { Text("parent $it"); Tap @DontMemoize { item.name = "x" } })
    }

    @Test fun `an immutable list compares each element`() {
        val source = List(10_000) { Counted(it) }
        val list = source.toPersistentList()
        val copy = List(10_000) { Counted(it) }.toPersistentList()
        compared = 0
        assertEquals(list, copy)
        println("> equal lists of 10,000: $compared comparisons")
        assertEquals(10_000, compared)
    }
}
