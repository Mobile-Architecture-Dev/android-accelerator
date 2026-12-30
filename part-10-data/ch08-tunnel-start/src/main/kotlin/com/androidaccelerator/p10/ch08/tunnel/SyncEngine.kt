package com.androidaccelerator.p10.ch08.tunnel

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class SyncEngine(
    private val disk: MutableStateFlow<Saved>,
    private val server: Server,
    private val newKey: () -> String,
    private val onRejected: (Wish) -> Unit = {},
) {
    // TODO 1: paint the wishes from the outbox over what the server said
    val posts: Flow<List<Post>> = disk.map { it.posts.values.toList() }

    // TODO 2: a wish replaces an older one for the same post. Always?
    fun setLike(postId: String, liked: Boolean) {
        disk.update { it.copy(outbox = it.outbox + Wish(newKey(), postId, liked)) }
    }

    /** true: all done. false: no network, please call again later. */
    // TODO 3: first push the outbox, one by one. No network? Rejected? The answer is lost?
    // TODO 4: then pull, page by page. Deleted posts? A token that's too old?
    // TODO 5: what if somebody calls this five times at once?
    suspend fun sync(): Boolean {
        val page = server.changesSince(null)
        disk.update { it.copy(posts = page.updated.associateBy(Post::id)) }
        return true
    }
}
