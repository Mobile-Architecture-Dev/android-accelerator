package com.androidaccelerator.p02.ch02.s3_cancellation.fixed

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException

class Poller(private val scope: CoroutineScope, private val log: (String) -> Unit) {
    fun start(refresh: suspend () -> Unit): Job = scope.launch {
        while (true) {
            delay(5_000)
            try {
                refresh()
            } catch (e: IOException) {            // only what we expect
                log("Refresh failed: $e")
            }
        }
    }
}
