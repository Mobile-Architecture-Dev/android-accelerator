package com.androidaccelerator.p21.ch03.feed

data class Post(val id: String, val likes: Int = 0)

/** What the server answers. [next] is opaque: store it, send it back, never read it. */
data class Page(val posts: List<Post>, val next: String?)

/** What the screen draws. [waiting] is the little pill: "3 new posts". */
data class FeedState(
    val posts: List<Post> = emptyList(),
    val waiting: Int = 0,
    val next: String? = null,
    val endReached: Boolean = false,
)

interface Feed {
    val state: FeedState

    /** The first page, at the start or after pull to refresh in the background. */
    fun onFirstPage(page: Page)

    /** The page that was requested with [cursor]. */
    fun onNextPage(cursor: String, page: Page)

    /** The user tapped the pill, or is at the very top. */
    fun showWaiting()

    /** A post has changed on the server. */
    fun onChanged(post: Post)
}
