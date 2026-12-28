package com.androidaccelerator.p02.ch03.s7_cost

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.lang.management.ManagementFactory

fun plain(x: Int): Int = x + 1

suspend fun neverSuspends(x: Int): Int = x + 1

/** Two calls and a local that's needed after the first one, so this one has a state machine. */
suspend fun mightSuspend(x: Int): Int {
    val first = maybeYield(x)
    return maybeYield(first) + x
}

private suspend fun maybeYield(x: Int): Int { if (x < 0) yield(); return x + 1 }

private val threads = ManagementFactory.getThreadMXBean() as com.sun.management.ThreadMXBean

private inline fun measure(name: String, times: Int, block: () -> Unit) {
    val bytes = threads.currentThreadAllocatedBytes
    val start = System.nanoTime()
    block()
    val nanos = System.nanoTime() - start
    println("%-28s %6d ns  %5d bytes".format(name, nanos / times, (threads.currentThreadAllocatedBytes - bytes) / times))
}

/** ./gradlew -q :part-02-coroutines:ch03-examples:costDemo */
fun main() = runBlocking {
    val n = 2_000_000
    var sink = 0
    repeat(2) { round ->
        if (round == 1) println("after warm-up:") else println("cold:")
        measure("plain call", n) { repeat(n) { sink = plain(sink) } }
        measure("suspend, never suspends", n) { repeat(n) { sink = neverSuspends(sink) } }
        measure("suspend with state machine", n) { repeat(n) { sink = mightSuspend(it) } }
        measure("yield()", n / 10) { repeat(n / 10) { yield() } }
        measure("launch + join", n / 10) { repeat(n / 10) { launch { sink++ }.join() } }
        measure("withContext(Default)", n / 20) { repeat(n / 20) { withContext(Dispatchers.Default) { sink++ } } }
    }
    println(sink != 0)
}
