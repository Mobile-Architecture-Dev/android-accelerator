package com.androidaccelerator.p01.ch05.s2_races.fixed

import java.util.concurrent.atomic.AtomicInteger

class DownloadStats {
    private val count = AtomicInteger()
    val finished: Int get() = count.get()

    fun onFinished() { count.incrementAndGet() }
}

class Downloader {
    @Volatile private var cancelled = false     // 👈 the only change

    fun cancel() { cancelled = true }

    fun run(): Long {
        var chunks = 0L
        while (!cancelled) chunks++
        return chunks
    }
}
