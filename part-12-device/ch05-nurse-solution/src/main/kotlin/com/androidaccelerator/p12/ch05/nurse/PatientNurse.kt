package com.androidaccelerator.p12.ch05.nurse

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** Asks one question, waits for the answer, and only then asks the next one. */
class PatientNurse(private val link: Link, private val patience: Duration = 5.seconds) {
    private val oneAtATime = Mutex()
    @Volatile private var pending: CompletableDeferred<String>? = null
    @Volatile private var lost = false

    suspend fun ask(request: String): String = oneAtATime.withLock {
        // From here on, the answer belongs to us. Leaving early would hand it to the next one.
        withContext(NonCancellable) {
            if (lost) throw LinkLostException()
            val answer = CompletableDeferred<String>()
            pending = answer
            try {
                if (!link.start(request)) throw RefusedException(request)
                if (lost) throw LinkLostException()
                withTimeoutOrNull(patience) { answer.await() } ?: run {
                    onLost() // the answer may still come, and nobody could tell whose it is
                    link.close()
                    throw LinkLostException()
                }
            } finally {
                pending = null
            }
        }
    }

    /** Called by the system, on any thread. */
    fun onAnswer(value: String) {
        pending?.complete(value)
    }

    /** Called by the system, on any thread. */
    fun onLost() {
        lost = true
        pending?.completeExceptionally(LinkLostException())
    }
}
