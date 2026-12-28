package com.androidaccelerator.p02.ch01.s5_context

import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

val context: CoroutineContext = Dispatchers.Default + CoroutineName("sync")

val name: String? = context[CoroutineName]?.name                 // "sync"
val renamed: CoroutineContext = context + CoroutineName("upload")  // same key: the right side wins

suspend fun describe(): String {
    val context = currentCoroutineContext()
    return "${context[CoroutineName]?.name}, has a job: ${context[Job] != null}"
}

/** The child gets everything from its parent, except the Job: it has its own. */
fun CoroutineScope.inherit(log: MutableList<String>) = launch(CoroutineName("parent")) {
    val parentJob = currentCoroutineContext()[Job]
    launch {
        val child = currentCoroutineContext()
        log += "name: ${child[CoroutineName]?.name}"
        log += "same job: ${child[Job] === parentJob}"
    }
}
