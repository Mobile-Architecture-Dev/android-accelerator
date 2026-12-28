package com.androidaccelerator.p02.ch06.s2_limits

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class Uploader(private val upload: suspend (String) -> Int) {
    private val permits = Semaphore(4)       // one for the whole class, not one per call

    suspend fun uploadAll(files: List<String>): List<Int> = coroutineScope {
        files.map { file -> async { permits.withPermit { upload(file) } } }.awaitAll()
    }
}
