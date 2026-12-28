package com.androidaccelerator.p03.ch06

import android.content.ComponentCallbacks2
import android.content.ComponentCallbacks2.TRIM_MEMORY_BACKGROUND
import android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN
import android.content.res.Configuration
import android.util.LruCache

class PictureCache(maxKb: Int) : ComponentCallbacks2 {
    private val pictures = object : LruCache<String, ByteArray>(maxKb) {
        override fun sizeOf(key: String, value: ByteArray) = value.size / 1024
    }

    fun put(name: String, picture: ByteArray) { pictures.put(name, picture) }
    fun sizeKb() = pictures.size()

    override fun onTrimMemory(level: Int) {
        if (level >= TRIM_MEMORY_BACKGROUND) pictures.evictAll()                              // we may be next
        else if (level >= TRIM_MEMORY_UI_HIDDEN) pictures.trimToSize(pictures.maxSize() / 4)  // nobody is looking
    }

    override fun onConfigurationChanged(newConfig: Configuration) = Unit
    @Deprecated("Android calls onTrimMemory") override fun onLowMemory() = Unit
}
