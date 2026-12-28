package com.androidaccelerator.p02.ch02.s5_supervisor

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import java.io.IOException

data class Feed(val posts: List<String>?, val ads: List<String>?)

class FeedLoader(
    private val posts: suspend () -> List<String>,
    private val ads: suspend () -> List<String>,
) {
    /** All or nothing: if one fails, the other one is cancelled. */
    suspend fun loadBoth(): Feed = coroutineScope {
        val posts = async { posts() }
        val ads = async { ads() }
        Feed(posts.await(), ads.await())
    }

    /** Each part on its own: a missing ad doesn't take the posts away. */
    suspend fun loadWhatWorks(): Feed = supervisorScope {
        val posts = async { posts() }
        val ads = async { ads() }
        Feed(
            posts = try { posts.await() } catch (e: IOException) { null },
            ads = try { ads.await() } catch (e: IOException) { null },
        )
    }
}

/** The author wanted: "B survives if A fails". They got: "nobody can cancel this any more". */
@Suppress("DEPRECATION")
fun CoroutineScope.syncDetached(a: suspend () -> Unit, b: suspend () -> Unit): Job =
    launch(SupervisorJob()) {
        launch { a() }
        launch { b() }
    }

fun CoroutineScope.sync(a: suspend () -> Unit, b: suspend () -> Unit): Job = launch {
    supervisorScope {
        launch { a() }
        launch { b() }
    }
}
