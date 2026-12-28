package com.androidaccelerator.p02.ch02.s2_cooperative

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Never asks, so `cancel()` has no effect until the loop is finished. */
suspend fun checksumDeaf(blocks: Sequence<ByteArray>): Int {
    var sum = 0
    for (block in blocks) sum += block.sum()
    return sum
}

/** Asks before each block. */
suspend fun checksum(blocks: Sequence<ByteArray>): Int {
    var sum = 0
    for (block in blocks) {
        currentCoroutineContext().ensureActive()     // throws if we've been cancelled
        sum += block.sum()
    }
    return sum
}
