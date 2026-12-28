@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch06.s4_actor

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.produce
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** Station 1: one coroutine decodes. At most 2 finished photos wait on the belt. */
fun CoroutineScope.decode(files: List<String>, decode: suspend (String) -> String): ReceiveChannel<String> =
    produce(capacity = 2) {
        for (file in files) send(decode(file))
    }

/** Station 2: three coroutines upload. If they're slow, station 1 has to wait. */
suspend fun backUp(files: List<String>, decode: suspend (String) -> String, upload: suspend (String) -> Unit) =
    coroutineScope {
        val photos = decode(files, decode)
        repeat(3) {
            launch { for (photo in photos) upload(photo) }
        }
    }
