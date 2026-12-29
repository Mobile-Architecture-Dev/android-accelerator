package com.androidaccelerator.p08.ch03.feed

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class Feed(private val server: FeedServer, private val store: FeedStore) {
    fun posts(): Flow<FeedState> = flow {
        val fresh = server.posts()
        store.save(fresh)
        emit(FeedState(fresh, old = false))
    }
}
