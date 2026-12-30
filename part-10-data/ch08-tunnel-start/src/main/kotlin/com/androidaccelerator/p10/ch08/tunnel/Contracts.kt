package com.androidaccelerator.p10.ch08.tunnel

data class Post(val id: String, val text: String, val likes: Int, val likedByMe: Boolean)

/** A wish that the server doesn't know yet. [key] stays the same, however often we send it. */
data class Wish(val key: String, val postId: String, val liked: Boolean, val attempted: Boolean = false)

/** Everything that survives a restart. One update of it is one transaction. */
data class Saved(val posts: Map<String, Post> = emptyMap(), val outbox: List<Wish> = emptyList(), val token: String? = null)

data class Changes(val updated: List<Post>, val deleted: List<String>, val nextToken: String, val hasMore: Boolean)

/** Both throw an IOException if there's no answer. */
interface Server {
    /** The same [key] twice counts once. Throws [Rejected] if it doesn't want to. */
    suspend fun setLike(key: String, postId: String, liked: Boolean): Post
    /** null: everything from the start. Throws [TokenExpired] if the token is too old. */
    suspend fun changesSince(token: String?): Changes
}

class Rejected(reason: String) : Exception(reason)
class TokenExpired : Exception()
