package com.androidaccelerator.p06.ch04.feed

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun FeedScreen(feed: List<FeedItem>, onLike: (String) -> Unit) {
    val list = rememberLazyListState()
    val days = remember(feed) { latestFirst(feed).groupByDay() }
    Column(Modifier.systemBarsPadding()) {
        ReadCounter(list)
        LazyColumn(state = list, modifier = Modifier.testTag("feed")) {
            days.forEach { (day, posts) ->
                stickyHeader(key = day.id, contentType = "day") { DayHeader(day) }
                items(posts, key = { it.id }, contentType = { "post" }) { PostRow(it, onLike) }
            }
        }
    }
}

/** The only place that reads the scroll position, and only the slow part of it. */
@Composable
private fun ReadCounter(list: LazyListState) {
    val read by remember(list) { computedStateOf { list.firstVisibleItemIndex } }
    Text("$read read", Modifier.testTag("read"))
}

@Composable
private fun DayHeader(day: Day) {
    Surface(Modifier.fillMaxWidth()) { Text(day.name, Modifier.height(40.dp).testTag(day.id)) }
}

private fun List<FeedItem>.groupByDay(): Map<Day, List<Post>> {
    val days = linkedMapOf<Day, MutableList<Post>>()
    forEach { if (it is Day) days[it] = mutableListOf() else days.values.last() += it as Post }
    return days
}

/** Sorts the posts of each day. Slow, if the feed is long. */
private fun latestFirst(feed: List<FeedItem>): List<FeedItem> {
    Runs.sorts++
    val result = mutableListOf<FeedItem>()
    var posts = listOf<Post>()
    feed.forEach { item ->
        if (item is Post) {
            posts = posts + item
        } else {
            result += posts.sortedByDescending { it.minutes }
            result += item
            posts = emptyList()
        }
    }
    return result + posts.sortedByDescending { it.minutes }
}

@Composable
private fun PostRow(post: Post, onLike: (String) -> Unit) {
    Runs.rows += post.id
    var liked by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { liked = !liked; onLike(post.id) }, Modifier.height(80.dp).testTag(post.id)) {
        Text(if (liked) "♥ ${post.text}" else "♡ ${post.text}")
    }
}
