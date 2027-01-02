package com.androidaccelerator.p22.ch06.gauntlet.pr15

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async

/**
 * PR 15: "If two rows want the same picture, it's only loaded once."
 */
/** Created in the ViewModel, and only used from the main thread. */
class Thumbnails(private val scope: CoroutineScope, private val load: suspend (String) -> ByteArray) {
    private val running = HashMap<String, Deferred<ByteArray>>()

    suspend fun get(url: String): ByteArray {
        val job = running.getOrPut(url) { scope.async { load(url) } }
        try {
            return job.await()
        } finally {
            if (job.isCompleted) running.remove(url, job)
        }
    }
}
