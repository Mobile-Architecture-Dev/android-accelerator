package com.androidaccelerator.p08.ch03.feed

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

fun Context.conditions(): Conditions {
    val network = getSystemService(ConnectivityManager::class.java)
    return Conditions(
        basicPhone = getSystemService(ActivityManager::class.java).isLowRamDevice,
        metered = network.isActiveNetworkMetered,
        dataSaver = network.restrictBackgroundStatus == ConnectivityManager.RESTRICT_BACKGROUND_STATUS_ENABLED,
    )
}

/** Turn on airplane mode, and start the app again. */
@Composable
fun FeedScreen() {
    val context = LocalContext.current
    val feed = remember { Feed(DemoServer(context), FileStore(File(context.filesDir, "feed.txt"))) }
    val state by produceState<FeedState?>(null) { feed.posts().collect { value = it } }
    Column(Modifier.padding(16.dp)) {
        Text(state?.message ?: if (state?.old != false) "Loading…" else "Fresh")
        state?.posts?.forEach { Text(it.title) }
        Text("${plan(context.conditions(), columnWidth = 1080)}")
    }
}

/** Slow like a bad network, and gone without one. */
private class DemoServer(private val context: Context) : FeedServer {
    override suspend fun posts(): List<Post> {
        delay(2_000)
        if (context.getSystemService(ConnectivityManager::class.java).activeNetwork == null) throw IOException("offline")
        return List(5) { Post(it, "Post number $it") }
    }
}

private class FileStore(private val file: File) : FeedStore {
    override suspend fun load() = withContext(Dispatchers.IO) {
        if (file.exists()) file.readLines().mapIndexed(::Post) else emptyList()
    }
    override suspend fun save(posts: List<Post>) = withContext(Dispatchers.IO) { file.writeText(posts.joinToString("\n") { it.title }) }
}
