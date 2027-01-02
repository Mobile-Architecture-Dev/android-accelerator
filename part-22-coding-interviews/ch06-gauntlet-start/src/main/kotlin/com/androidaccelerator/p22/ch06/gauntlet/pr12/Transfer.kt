package com.androidaccelerator.p22.ch06.gauntlet.pr12

import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.delay

/**
 * PR 12: "Retries the transfer up to three times if the network is bad. Support will love it."
 */
class Transfer(private val post: suspend (key: String, cents: Long) -> Unit) {
    suspend fun send(cents: Long) {
        repeat(2) {
            try { return post(UUID.randomUUID().toString(), cents) } catch (_: IOException) { delay(1000) }
        }
        post(UUID.randomUUID().toString(), cents)
    }
}
