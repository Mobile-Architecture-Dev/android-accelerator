package com.androidaccelerator.p02.ch02.s3_cancellation.buggy

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class Poller(private val scope: CoroutineScope, private val log: (String) -> Unit) {
    fun start(refresh: suspend () -> Unit): Job = scope.launch {
        while (true) {
            try {
                delay(5_000)
                refresh()
            } catch (e: Exception) {
                log("Refresh failed: $e")         // try again in the next round
            }
        }
    }
}
