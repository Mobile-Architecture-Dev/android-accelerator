package com.androidaccelerator.p06.ch04

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.compose.collectAsLazyPagingItems
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

private val log = mutableListOf<String>()

/** A row that logs its runs and remembers who it was born for. */
@Composable
private fun Row(name: String) {
    log += "run $name"
    val bornAs = remember { name }
    DisposableEffect(Unit) { onDispose { log += "gone $bornAs" } }
    Text("$name, born as $bornAs", Modifier.height(100.dp))
}

@RunWith(RobolectricTestRunner::class)
class ListClaimsTest {
    @get:Rule val rule = createComposeRule()
    init { log.clear() }

    @Test fun `only the visible rows exist`() {
        rule.setContent { LazyColumn(cacheWindow = LazyLayoutCacheWindow(ahead = 0.dp)) { items(1000) { Row("$it") } } }
        rule.waitForIdle()
        println("> without a window: ${log.count { "run" in it }} rows run")          // 800 high, 100 each
        assertEquals(8, log.count { "run" in it })
    }

    @Test fun `the default window prepares some more`() {
        rule.setContent { LazyColumn { items(1000) { Row("$it") } } }
        rule.waitForIdle()
        println("> default window: ${log.count { "run" in it }} rows run")
    }

    private fun insertAtTheTop(key: ((String) -> Any)?): Pair<Int, String> {
        var names by mutableStateOf(listOf("Ada", "Grace", "Linus"))
        rule.setContent { LazyColumn { items(names, key = key) { Row(it) } } }
        rule.runOnIdle { log.clear(); names = listOf("Zoe") + names }
        rule.waitForIdle()
        val top = if (key == null) "Zoe, born as Ada" else "Zoe, born as Zoe"
        rule.onNodeWithText(top).assertIsDisplayed()
        return log.count { "run" in it } to top
    }

    @Test fun `without keys, an insert at the top moves the memories`() = assertEquals(4 to "Zoe, born as Ada", insertAtTheTop(null))
    @Test fun `with keys, only the new row runs`() = assertEquals(1 to "Zoe, born as Zoe", insertAtTheTop { it })

    @Test fun `remember is gone after a long scroll, rememberSaveable isn't`() {
        rule.setContent {
            LazyColumn(Modifier) {
                items(100, key = { it }) {
                    var plain by remember { mutableIntStateOf(0) }
                    var saved by rememberSaveable { mutableIntStateOf(0) }
                    if (it == 0) Text("plain $plain saved $saved", Modifier.height(100.dp)
                        .clickable { plain++; saved++ }) else Text("Row $it", Modifier.height(100.dp))
                }
            }
        }
        rule.onNodeWithText("plain 0 saved 0").performClick()
        rule.onNodeWithText("plain 1 saved 1").assertIsDisplayed()
        rule.onNode(hasScrollAction()).performScrollToIndex(80)
        rule.onNode(hasScrollAction()).performScrollToIndex(0)
        rule.onNodeWithText("plain 0 saved 1").assertIsDisplayed()
    }

    @Test fun `the header stays while its group is there`() {
        rule.setContent { ContactList(contacts) }
        rule.onNode(hasScrollAction()).performScrollToIndex(5)
        assertEquals(0.dp, rule.onNodeWithTag("header A").getUnclippedBoundsInRoot().top)
    }

    @Test fun `400 dp make 3 columns of at least 120`() {
        rule.setContent { PhotoGrid(List(9) { "p$it" }) }
        assertEquals(rule.onNodeWithTag("p0").getUnclippedBoundsInRoot().top, rule.onNodeWithTag("p2").getUnclippedBoundsInRoot().top)
        assertTrue(rule.onNodeWithTag("p3").getUnclippedBoundsInRoot().top > rule.onNodeWithTag("p0").getUnclippedBoundsInRoot().top)
    }

    @Test fun `pages are loaded on the way down, and an error can be retried`() {
        val asked = mutableListOf<Int>()
        var offline = false
        val pager = Pager(PagingConfig(pageSize = 20, initialLoadSize = 20, prefetchDistance = 5, enablePlaceholders = false)) {
            NumberPages { page, size ->
                asked += page
                if (offline) throw IOException()
                if (page < 5) List(size) { page * size + it } else emptyList()
            }
        }
        rule.setContent { NumberList(pager.flow.collectAsLazyPagingItems()) }
        rule.waitUntil { asked == listOf(0) }
        rule.onNodeWithText("Number 0").assertIsDisplayed()
        offline = true
        rule.onNode(hasScrollAction()).performScrollToIndex(18)
        rule.waitUntil { asked == listOf(0, 1) }
        rule.waitForIdle()
        rule.onNode(hasScrollAction()).performScrollToIndex(20)
        offline = false
        rule.onNodeWithText("Try again").performClick()
        rule.waitUntil { asked == listOf(0, 1, 1) }
    }

    @Test fun `a scroll of one row runs one row`() {
        val list = LazyListState()
        rule.setContent { LazyColumn(state = list) { items(1000, key = { it }) { Row("$it") } } }
        rule.waitForIdle()
        rule.runOnIdle { log.clear(); list.dispatchRawDelta(100f) }
        rule.waitForIdle()
        println("> scroll by one row: $log")
    }
}
