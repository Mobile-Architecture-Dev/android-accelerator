package com.androidaccelerator.p10.ch09.loader

import java.io.File

/** TODO 2: least recently used goes first, and [maxBytes] means bytes. */
class MemoryCache(private val maxBytes: Long) {
    fun get(key: ImageRequest): Picture? = null
    fun put(key: ImageRequest, picture: Picture) {}
}

/** TODO 3: a file is there completely, or not at all. */
class DiskCache(private val folder: File) {
    fun get(url: String): ByteArray? = null
    fun put(url: String, bytes: ByteArray) {}
}
