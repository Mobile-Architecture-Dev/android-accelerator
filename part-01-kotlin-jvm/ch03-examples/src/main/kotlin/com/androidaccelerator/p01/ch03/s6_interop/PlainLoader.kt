package com.androidaccelerator.p01.ch03.s6_interop

import java.io.File

/** The same idea with no annotations. JavaCaller shows what that does to a Java caller. */
class PlainLoader(private val cacheDir: File, val maxSizeMb: Int = 64) {
    fun load(url: String, width: Int = 0, height: Int = 0, callback: (String) -> Unit) =
        callback("$cacheDir/${url.hashCode()}-${width}x$height")

    companion object {
        val DEFAULT_DIR = File("images")
        fun create(): PlainLoader = PlainLoader(DEFAULT_DIR)
    }
}
