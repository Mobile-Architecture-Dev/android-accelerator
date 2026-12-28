package com.androidaccelerator.p02.ch02.s3_cancellation

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull

interface Door {
    suspend fun open()
    suspend fun close()
}

/** After a cancellation, `close()` stops at its first suspension point. The door stays open. */
suspend fun deliverBuggy(door: Door, work: suspend () -> Unit) {
    door.open()
    try {
        work()
    } finally {
        door.close()
    }
}

suspend fun deliver(door: Door, work: suspend () -> Unit) {
    door.open()
    try {
        work()
    } finally {
        withContext(NonCancellable) { door.close() }
    }
}

suspend fun nearbyOrThrow(search: suspend () -> List<String>): List<String> =
    withTimeout(2_000) { search() }

suspend fun nearby(search: suspend () -> List<String>): List<String> =
    withTimeoutOrNull(2_000) { search() } ?: emptyList()
