package com.androidaccelerator.p02.ch02.s1_jobs

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun CoroutineScope.syncAll(log: MutableList<String>): Job = launch {
    launch { delay(100); log += "contacts" }
    launch {
        launch { delay(300); log += "photos" }
        log += "gallery: my own code is done"
    }
    log += "parent: my own code is done"
}
