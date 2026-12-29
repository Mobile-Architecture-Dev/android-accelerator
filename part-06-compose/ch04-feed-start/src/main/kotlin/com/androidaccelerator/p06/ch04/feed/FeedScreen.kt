package com.androidaccelerator.p06.ch04.feed

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

// TODO: five mistakes. Each one costs frames, or loses something.
@Composable
fun FeedScreen(feed: List<FeedItem>, onLike: (String) -> Unit) {
    val list = rememberLazyListState()
    val latest = latestFirst(feed)
    Column(Modifier.systemBarsPadding()) {
        Text("${list.firstVisibleItemIndex} read, ${list.firstVisibleItemScrollOffset} px", Modifier.testTag("read"))
        LazyColumn(state = list, modifier = Modifier.testTag("feed")) {
            items(latest) { item ->
                when (item) {
                    is Day -> Text(item.name, Modifier.height(40.dp).testTag(item.id))
                    is Post -> PostRow(item, onLike)
                }
            }
        }
    }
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
    var liked by remember { mutableStateOf(false) }
    TextButton(onClick = { liked = !liked; onLike(post.id) }, Modifier.height(80.dp).testTag(post.id)) {
        Text(if (liked) "♥ ${post.text}" else "♡ ${post.text}")
    }
}
