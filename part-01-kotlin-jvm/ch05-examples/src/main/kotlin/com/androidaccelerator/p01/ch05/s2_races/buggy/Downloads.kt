package com.androidaccelerator.p01.ch05.s2_races.buggy

class DownloadStats {
    var finished = 0
        private set

    fun onFinished() { finished++ }
}

class Downloader {
    private var cancelled = false

    fun cancel() { cancelled = true }

    fun run(): Long {
        var chunks = 0L
        while (!cancelled) chunks++             // 👈 may never see the change
        return chunks
    }
}
