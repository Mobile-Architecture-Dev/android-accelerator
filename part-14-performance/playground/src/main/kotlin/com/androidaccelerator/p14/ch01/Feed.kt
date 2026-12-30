package com.androidaccelerator.p14.ch01

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Comment(val author: String, val likes: Int, val text: String)
data class Post(val id: Int, val title: String, val time: Long, val comments: List<Comment>)

/** What a row shows. Calculated once, and not on the main thread. */
data class PostRow(val id: Int, val title: String, val date: String, val best: String)

fun samplePosts(count: Int = 100): List<Post> {
    // So many comments that even an emulator on a fast computer notices them.
    val comments = List(8) { i -> List(40_000) { c -> Comment("user${(c * 7919 + i) % 1000}", (c * 7919 + i * 31) % 5000, "Comment $c") } }
    return List(count) { i -> Post(i, "Post number $i", 1_798_000_000_000 - i * 3_600_000L, comments[i % 8]) }
}

fun bestComment(post: Post): String =
    post.comments.sortedWith(compareByDescending<Comment> { it.likes }.thenBy { it.author }).first().text

fun formatDate(time: Long): String = SimpleDateFormat("EEEE, d MMMM yyyy HH:mm", Locale.US).format(Date(time))

fun Post.toRow() = PostRow(id, title, formatDate(time), bestComment(this))
