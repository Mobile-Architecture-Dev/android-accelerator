package com.androidaccelerator.p09.ch08.sdui

import java.io.IOException

/** There's always a screen: from the server, or the last good one, or the one that has been in the app from the start. */
class ScreenSource(private val server: () -> String, private val builtIn: String, private val reader: PageReader) {
    private var lastGood: List<Block>? = null // in a real app: a file, so that it survives a restart

    fun load(): List<Block> {
        val fresh = try { reader.read(server()) } catch (e: IOException) { null }
        if (!fresh.isNullOrEmpty()) lastGood = fresh
        return lastGood ?: reader.read(builtIn).orEmpty()
    }
}
