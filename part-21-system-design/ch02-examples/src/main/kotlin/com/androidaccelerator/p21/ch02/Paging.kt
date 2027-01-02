package com.androidaccelerator.p21.ch02

data class Post(val id: Long)
data class Page(val posts: List<Post>, val next: Long?)

/** A server whose list grows at the top while somebody is reading. Newest first. */
class PostServer(count: Int) {
    private val posts = (count.toLong() downTo 1L).mapTo(ArrayDeque()) { Post(it) }

    fun publish() = posts.addFirst(Post(posts.first().id + 1))

    fun byOffset(offset: Int, size: Int): List<Post> = posts.drop(offset).take(size)

    fun after(cursor: Long?, size: Int): Page {
        val rest = posts.filter { cursor == null || it.id < cursor }
        val page = rest.take(size)
        return Page(page, if (rest.size > size) page.last().id else null)
    }
}
