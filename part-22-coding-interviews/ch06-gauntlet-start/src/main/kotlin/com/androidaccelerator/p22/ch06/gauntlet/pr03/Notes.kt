package com.androidaccelerator.p22.ch06.gauntlet.pr03

import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * PR 3: "Loads the saved notes from a file. It's a suspend function, so it doesn't block."
 */
class Notes(private val file: File, private val io: CoroutineDispatcher = Dispatchers.IO) {
    suspend fun load(onRead: () -> Unit = {}): List<String> {
        if (!file.exists()) return emptyList()
        return file.readLines().also { onRead() }
    }
}
