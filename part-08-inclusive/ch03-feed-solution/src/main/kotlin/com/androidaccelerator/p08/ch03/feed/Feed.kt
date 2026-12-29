package com.androidaccelerator.p08.ch03.feed

import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class Feed(private val server: FeedServer, private val store: FeedStore) {
    /** First what we have, then what's new. Without a network, the first part is still worth a lot. */
    fun posts(): Flow<FeedState> = flow {
        val saved = store.load()
        if (saved.isNotEmpty()) emit(FeedState(saved, old = true))
        try {
            val fresh = server.posts()
            store.save(fresh)
            emit(FeedState(fresh, old = false))
        } catch (e: IOException) { // 👈 only this one: a bug in our code isn't "no network"
            emit(FeedState(saved, old = true, message = if (saved.isEmpty()) "No connection. Try again?" else "Offline. This is from last time."))
        }
    }
}
