package com.androidaccelerator.p02.ch05.s4_channels

import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Fan-out: several workers, one channel. Each photo goes to exactly one of them. */
suspend fun resizeAll(photos: ReceiveChannel<Int>, workers: Int, done: (worker: Int, photo: Int) -> Unit) =
    coroutineScope {
        repeat(workers) { worker ->
            launch {
                for (photo in photos) {      // ends when the channel is closed
                    delay(100)
                    done(worker, photo)
                }
            }
        }
    }

/** Fan-in: several senders, one channel. */
suspend fun report(source: String, log: SendChannel<String>) {
    repeat(2) {
        delay(100)
        log.send("$source $it")
    }
}
