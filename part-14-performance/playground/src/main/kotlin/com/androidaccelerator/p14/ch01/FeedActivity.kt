package com.androidaccelerator.p14.ch01

import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.metrics.performance.JankStats
import androidx.metrics.performance.PerformanceMetricsState
import androidx.tracing.trace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** `--ez janky true` prepares the rows while scrolling. Otherwise, they're ready before. `--ez profiles true`: traces from the system. */
class FeedActivity : ComponentActivity() {
    private lateinit var jankStats: JankStats

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val janky = intent.getBooleanExtra("janky", false)
        setContent { MaterialTheme { if (janky) JankyFeed() else SmoothFeed() } }

        if (Build.VERSION.SDK_INT >= 36 && intent.getBooleanExtra("profiles", false)) {
            FieldProfiles(this) { path, trigger -> Log.i("FieldProfiles", "trigger $trigger: $path") }.start()
        }
        jankStats = JankStats.createAndTrack(window) { frame ->
            if (frame.isJank) Log.i("Jank", "${frame.frameDurationUiNanos / 1_000_000} ms, ${frame.states}")
        }
        PerformanceMetricsState.getHolderForHierarchy(window.decorView).state?.putState("screen", "feed")
    }

    override fun onResume() { super.onResume(); jankStats.isTrackingEnabled = true }
    override fun onPause() { super.onPause(); jankStats.isTrackingEnabled = false }
}

@Composable
private fun JankyFeed() {
    val posts by produceState(emptyList()) { value = withContext(Dispatchers.Default) { samplePosts() } }
    Feed(posts, { it.id }) { post ->
        val best = trace("sort comments") { bestComment(post) }   // 👈 40,000 comments, for each row, while scrolling
        val date = trace("format date") { formatDate(post.time) } // 👈 builds a new formatter every time
        Row(post.title, date, best)
    }
}

@Composable
private fun SmoothFeed() {
    val rows by produceState(emptyList()) { value = withContext(Dispatchers.Default) { samplePosts().map { it.toRow() } } }
    Feed(rows, { it.id }) { Row(it.title, it.date, it.best) }
}

@Composable
private fun <T> Feed(all: List<T>, key: (T) -> Any, row: @Composable (T) -> Unit) {
    val list = rememberLazyListState()
    ReportScrolling { list.isScrollInProgress }
    LazyColumn(Modifier.fillMaxSize(), list) {
        items(all, key) { row(it) }
    }
}

/** A slow frame in the report then says if somebody was scrolling. */
@Composable
private fun ReportScrolling(scrolling: () -> Boolean) {
    val view = LocalView.current
    LaunchedEffect(view) {
        val state = PerformanceMetricsState.getHolderForHierarchy(view).state ?: return@LaunchedEffect
        snapshotFlow(scrolling).collect { if (it) state.putState("feed", "scrolling") else state.removeState("feed") }
    }
}

@Composable
private fun Row(title: String, date: String, best: String) = trace("feed row") {
    Column(Modifier.padding(16.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(date)
        Text(best)
    }
}
