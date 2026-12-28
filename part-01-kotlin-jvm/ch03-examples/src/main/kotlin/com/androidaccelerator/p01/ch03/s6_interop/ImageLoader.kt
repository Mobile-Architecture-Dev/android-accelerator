package com.androidaccelerator.p01.ch03.s6_interop

import java.io.File
import java.io.IOException

fun interface LoadCallback { fun onLoaded(path: String) }

class ImageLoader @JvmOverloads constructor(
    private val cacheDir: File,
    @JvmField val maxSizeMb: Int = 64,
) {
    @JvmOverloads
    fun load(url: String, width: Int = 0, height: Int = 0, callback: LoadCallback) =
        callback.onLoaded("$cacheDir/${url.hashCode()}-${width}x$height")

    @Throws(IOException::class)
    fun clearCache() {
        if (!cacheDir.isDirectory) throw IOException("$cacheDir is not a folder")
        cacheDir.listFiles()?.forEach { it.delete() }
    }

    companion object {
        const val VERSION = "3.1"
        @JvmField val DEFAULT_DIR = File("images")
        @JvmStatic fun create(): ImageLoader = ImageLoader(DEFAULT_DIR)
    }
}
