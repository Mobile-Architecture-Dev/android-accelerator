package com.androidaccelerator.p02.ch01.s2_suspend

import kotlinx.coroutines.delay

/** Suspends: the thread is free while the machine works. */
suspend fun brew(coffee: String): String {
    delay(300)
    return "$coffee is ready"
}

/** Blocks: the thread stands in front of the machine and waits. */
fun brewBlocking(coffee: String): String {
    Thread.sleep(300)
    return "$coffee is ready"
}
