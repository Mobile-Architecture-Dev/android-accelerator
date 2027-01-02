package com.androidaccelerator.p22.ch06.gauntlet.pr10

/**
 * PR 10: "Endless scrolling. The id is the key in the LazyColumn, as you taught me."
 */
data class Post(val id: String)

class Feed(private val load: suspend (page: Int) -> List<Post>) {
    var posts = emptyList<Post>()
        private set
    private var page = 0

    suspend fun more() { posts = posts + load(page++) }
}
