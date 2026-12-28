package com.androidaccelerator.p02.ch01.s2_suspend.fixed

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class SettingsStore(
    private val file: File,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    /** Main-safe: you can call it from any thread. */
    suspend fun load(): String = withContext(io) { file.readText() }
}
