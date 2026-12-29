package com.androidaccelerator.p08.ch03.feed

import java.io.IOException

data class Post(val id: Int, val title: String)

/** How the phone is doing right now. */
data class Conditions(val basicPhone: Boolean, val metered: Boolean, val dataSaver: Boolean)

interface FeedServer { @Throws(IOException::class) suspend fun posts(): List<Post> }

/** On the disk, so it survives the end of the process. */
interface FeedStore {
    suspend fun load(): List<Post>
    suspend fun save(posts: List<Post>)
}

/** @property old true if this is what we had, and not what the server says now. */
data class FeedState(val posts: List<Post>, val old: Boolean, val message: String? = null)
