package com.androidaccelerator.p10.ch08.tunnel

import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SyncEngine(
    private val disk: MutableStateFlow<Saved>,
    private val server: Server,
    private val newKey: () -> String,
    private val onRejected: (Wish) -> Unit = {},
) {
    private val oneAtATime = Mutex()

    /** What the server said, with our wishes painted over it. */
    val posts: Flow<List<Post>> = disk.map { saved -> saved.outbox.fold(saved.posts, ::paint).values.toList() }.distinctUntilChanged()

    private fun paint(posts: Map<String, Post>, wish: Wish): Map<String, Post> {
        val post = posts[wish.postId]?.takeIf { it.likedByMe != wish.liked } ?: return posts
        return posts + (post.id to post.copy(likedByMe = wish.liked, likes = post.likes + if (wish.liked) 1 else -1))
    }

    fun setLike(postId: String, liked: Boolean) {
        val wish = Wish(newKey(), postId, liked)
        disk.update { saved ->
            val others = saved.outbox.filterNot { it.postId == postId && !it.attempted } // 👈 nobody has seen those
            val before = others.lastOrNull { it.postId == postId }?.liked ?: saved.posts[postId]?.likedByMe
            saved.copy(outbox = if (before == liked) others else others + wish)
        }
    }

    /** true: all done. false: no network, please call again later. */
    suspend fun sync(): Boolean = oneAtATime.withLock {
        try { push(); pull(); true } catch (e: IOException) { false }
    }

    private suspend fun push() {
        while (true) {
            val wish = disk.value.outbox.firstOrNull() ?: return
            disk.update { s -> s.copy(outbox = s.outbox.map { if (it.key == wish.key) it.copy(attempted = true) else it }) }
            val answer = try { server.setLike(wish.key, wish.postId, wish.liked) } catch (e: Rejected) { null }
            disk.update { s -> // 👈 the answer comes in and the wish goes out, in one step: nothing flickers
                s.copy(posts = if (answer == null) s.posts else s.posts + (answer.id to answer), outbox = s.outbox.filterNot { it.key == wish.key })
            }
            if (answer == null) onRejected(wish) // the paint is gone, so the old state is back by itself
        }
    }

    private suspend fun pull() {
        try {
            do {
                val page = server.changesSince(disk.value.token)
                disk.update { it.copy(posts = it.posts + page.updated.associateBy(Post::id) - page.deleted.toSet(), token = page.nextToken) }
            } while (page.hasMore)
        } catch (e: TokenExpired) {
            startOver()
        }
    }

    /** Collects everything first, and swaps it then. The outbox stays: those wishes exist only here. */
    private suspend fun startOver() {
        val all = linkedMapOf<String, Post>()
        var token: String? = null
        do {
            val page = server.changesSince(token)
            page.updated.associateByTo(all, Post::id); all -= page.deleted.toSet(); token = page.nextToken
        } while (page.hasMore)
        disk.update { it.copy(posts = all, token = token) }
    }
}
