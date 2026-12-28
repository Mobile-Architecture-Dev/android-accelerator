package com.androidaccelerator.p02.ch02.s4_propagation

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.io.IOException

/** The `try` is over before the coroutine fails. */
fun CoroutineScope.loadOutside(api: suspend () -> String, show: (String) -> Unit) {
    try {
        launch { show(api()) }
    } catch (e: IOException) {
        show("offline")                    // never happens
    }
}

fun CoroutineScope.loadInside(api: suspend () -> String, show: (String) -> Unit): Job = launch {
    try {
        show(api())
    } catch (e: IOException) {
        show("offline")
    }
}

/** The exception is caught at `await()`, and still cancels the parent. */
fun CoroutineScope.asyncCaught(api: suspend () -> String, show: (String) -> Unit): Job = launch {
    val text: Deferred<String> = async { api() }
    try {
        show(text.await())
    } catch (e: IOException) {
        show("offline")
    }
}

/** `coroutineScope` is a wall: the failure comes out as a normal exception. */
fun CoroutineScope.asyncInScope(api: suspend () -> String, show: (String) -> Unit): Job = launch {
    try {
        coroutineScope {
            val text = async { api() }
            show(text.await())
        }
    } catch (e: IOException) {
        show("offline")
    }
}
