package com.androidaccelerator.p02.ch06.s3_single

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TokenStore(@Volatile private var token: String, private val refresh: suspend () -> String) {
    private val mutex = Mutex()

    fun current(): String = token

    /** [rejected] is the token that the server didn't accept. */
    suspend fun fresh(rejected: String): String = mutex.withLock {
        if (token == rejected) token = refresh()     // otherwise, somebody was faster
        token
    }
}
