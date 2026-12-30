package com.androidaccelerator.p10.ch04

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Everything that belongs to a person registers here: database, cookies, image cache, push token … */
fun interface PersonalData { suspend fun wipe() }

data class SessionEnded(val userId: String, val returnTo: String?)

class ForcedLogout(private val personal: List<PersonalData>, private val drafts: DraftVault) {
    private val mutex = Mutex()
    private var endedFor: String? = null
    private val events = Channel<SessionEnded>(Channel.BUFFERED)
    val sessionEnded: Flow<SessionEnded> = events.receiveAsFlow() // the UI resets its back stack with it

    suspend fun end(userId: String, currentRoute: String?) = mutex.withLock {
        if (endedFor == userId) return@withLock                   // 👈 50 calls fail, one logout
        endedFor = userId
        drafts.keep(userId)                                       // first save, then wipe
        withContext(NonCancellable) {                             // a half-wiped phone is worse than a slow one
            personal.forEach { runCatching { it.wipe() } }        // one failure doesn't protect the others
        }
        events.send(SessionEnded(userId, currentRoute))
    }

    suspend fun signedIn() = mutex.withLock { endedFor = null }
}

/** Drafts are kept per person. Whoever signs in next doesn't see them, unless it's the same one. */
class DraftVault {
    private val open = mutableMapOf<String, String>()
    private val kept = mutableMapOf<String, Map<String, String>>()
    fun write(id: String, text: String) { open[id] = text }
    fun keep(userId: String) { kept[userId] = open.toMap(); open.clear() }
    fun restore(userId: String): Map<String, String> = kept.remove(userId).orEmpty().also { open += it }
}
