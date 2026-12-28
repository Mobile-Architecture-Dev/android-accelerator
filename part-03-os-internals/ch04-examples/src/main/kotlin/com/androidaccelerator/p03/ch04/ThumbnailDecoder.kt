package com.androidaccelerator.p03.ch04

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.Process

class ThumbnailDecoder : AutoCloseable {
    private val thread = HandlerThread("thumbnail-decoder", Process.THREAD_PRIORITY_BACKGROUND)
        .apply { start() }                                 // 👈 start() before .looper
    private val handler = Handler(thread.looper)
    private val mainHandler = Handler(Looper.getMainLooper())

    fun decode(path: String, onResult: (Bitmap?) -> Unit) {
        val accepted = handler.post {
            val bitmap = BitmapFactory.decodeFile(path)    // off the main thread
            mainHandler.post { onResult(bitmap) }
        }
        if (!accepted) onResult(null)                      // 👈 thread has already quit
    }

    override fun close() {
        thread.quitSafely()                                // finish due work, then stop
    }
}
