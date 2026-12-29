package com.androidaccelerator.p09.ch08.sdui

/** TODO 6: there's always a screen. From the server, or the last good one, or the built in one. */
class ScreenSource(private val server: () -> String, private val builtIn: String, private val reader: PageReader) {
    fun load(): List<Block> = reader.read(server()).orEmpty()
}
