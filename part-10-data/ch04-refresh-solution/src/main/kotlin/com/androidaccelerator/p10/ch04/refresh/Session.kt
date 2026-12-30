package com.androidaccelerator.p10.ch04.refresh

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class Session(
    private val store: TokenStore,
    private val server: AuthServer,
    private val onSessionEnded: () -> Unit,
) {
    private val mutex = Mutex()

    fun accessToken(): String? = store.read()?.access

    /** The server has refused [rejected]. Returns a better token, or null if there won't be one. */
    suspend fun tokenAfter(rejected: String): String? = mutex.withLock {
        val current = store.read() ?: return@withLock null            // somebody has logged out already
        if (current.access != rejected) return@withLock current.access // 👈 somebody was faster. Take theirs
        withContext(NonCancellable) {                                  // 👈 from here on, we finish it
            try {
                server.refresh(current.refresh).also(store::write).access
            } catch (e: SessionExpired) {
                store.write(null)
                onSessionEnded()
                null
            }
        }
    }
}
