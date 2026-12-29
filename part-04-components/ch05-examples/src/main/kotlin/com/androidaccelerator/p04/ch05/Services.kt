package com.androidaccelerator.p04.ch05

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder

/** Started: it runs until somebody says stop. */
open class StartedService(private val answer: Int = START_NOT_STICKY) : Service() {
    private val name = javaClass.simpleName
    override fun onCreate() = Diary.write("$name onCreate on ${Thread.currentThread().name}")

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Diary.write("$name onStartCommand #$startId ${intent?.getStringExtra("file") ?: "no intent"} flags=$flags")
        return answer
    }

    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() = Diary.write("$name onDestroy")
}

class StickyService : StartedService(START_STICKY)
class RedeliverService : StartedService(START_REDELIVER_INTENT)
class NotStickyService : StartedService(START_NOT_STICKY)

/** Bound: it lives as long as somebody is connected. */
class PlayerService : Service() {
    var playing = false
        private set

    inner class Remote : Binder() {
        val service get() = this@PlayerService
    }

    fun play() { playing = true }

    override fun onCreate() = Diary.write("Player onCreate")
    override fun onBind(intent: Intent?): IBinder { Diary.write("Player onBind"); return Remote() }
    override fun onUnbind(intent: Intent?): Boolean { Diary.write("Player onUnbind"); return false }
    override fun onDestroy() = Diary.write("Player onDestroy")
}
