package com.androidaccelerator.p02.ch01.s3_builders

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

fun CoroutineScope.order(log: MutableList<String>) {
    val job: Job = launch {                       // start it, no result
        delay(100)
        log += "table cleaned"
    }
    val coffee: Deferred<String> = async {        // start it, result later
        delay(200)
        "cappuccino"
    }
    launch {
        log += "got ${coffee.await()}"            // suspends until the result is there
        log += "cleaning done: ${job.isCompleted}"
    }
}

/** Call this on [thread]'s own thread, and it waits forever: a deadlock with one participant. */
fun loadTitleBlocking(thread: CoroutineDispatcher): String = runBlocking {
    withContext(thread) { "Inbox" }
}
