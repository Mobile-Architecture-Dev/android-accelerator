package com.androidaccelerator.p22.ch06.gauntlet.pr10

/**
 * PR 10: "Endless scrolling. The id is the key in the LazyColumn, as you taught me."
 */
data class Post(val id: String)

class Feed(private val load: suspend (page: Int) -> List<Post>) {
    var posts = emptyList<Post>()
        private set
    private var page = 0

    suspend fun more() {
        val next = load(page)
        page++ // 👈 only now: a failed page is asked for again
        posts = (posts + next).distinctBy { it.id } // 👈 new posts push old ones onto the next page. Better: a cursor
    }
}
