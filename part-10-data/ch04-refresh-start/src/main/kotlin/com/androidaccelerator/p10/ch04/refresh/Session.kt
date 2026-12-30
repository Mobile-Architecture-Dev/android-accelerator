package com.androidaccelerator.p10.ch04.refresh

/** Works, as long as there's one request at a time. */
class Session(
    private val store: TokenStore,
    private val server: AuthServer,
    private val onSessionEnded: () -> Unit,
) {
    fun accessToken(): String? = store.read()?.access

    /** The server has refused [rejected]. Returns a better token, or null if there won't be one. */
    // TODO 1: fifty callers, one refresh
    // TODO 2: SessionExpired: empty the store, and report it once
    // TODO 3: what happens if the caller is cancelled in the middle of it?
    suspend fun tokenAfter(rejected: String): String? {
        val current = store.read() ?: return null
        return server.refresh(current.refresh).also(store::write).access
    }
}
