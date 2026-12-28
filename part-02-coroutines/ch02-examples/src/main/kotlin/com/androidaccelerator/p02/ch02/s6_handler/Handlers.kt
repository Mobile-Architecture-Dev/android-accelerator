package com.androidaccelerator.p02.ch02.s6_handler

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

fun reporter(log: MutableList<String>) =
    CoroutineExceptionHandler { _, e -> log += "report: ${e.message}" }

/** A root coroutine: the handler is asked. */
fun CoroutineScope.onRoot(handler: CoroutineExceptionHandler): Job =
    launch(handler) {
        launch { error("boom") }
    }

/** A child: it hands the exception to its parent, and the handler is never asked. */
fun CoroutineScope.onChild(handler: CoroutineExceptionHandler): Job =
    launch {
        launch(handler) { error("boom") }
    }

/** A direct child of a supervisor deals with its own exceptions, so the handler is asked. */
fun CoroutineScope.underSupervisor(handler: CoroutineExceptionHandler): Job =
    launch {
        supervisorScope {
            launch(handler) { error("boom") }
        }
    }
