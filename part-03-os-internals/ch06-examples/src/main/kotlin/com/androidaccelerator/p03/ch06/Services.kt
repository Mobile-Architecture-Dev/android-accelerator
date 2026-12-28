package com.androidaccelerator.p03.ch06

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.Process
import android.system.Os
import android.system.OsConstants.SIGSEGV
import android.util.Log
import kotlin.system.exitProcess

/** A started service without a notification. */
class SyncService : Service() {
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY.also { Log.i("Process", "service, intent: $intent") }
    override fun onBind(intent: Intent): IBinder? = null
}

class TimerService : Service() {
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel("timer", "Timer", NotificationManager.IMPORTANCE_LOW))
        startForeground(1, Notification.Builder(this, "timer").setSmallIcon(android.R.drawable.ic_menu_recent_history).setContentTitle("Tea").build())
        return START_NOT_STICKY
    }
    override fun onBind(intent: Intent): IBinder? = null
}

/** Lives in its own process, and dies on demand. */
class VictimService : Service() {
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Thread {
            when (intent?.action) {
                "exception" -> error("I tripped")
                "native" -> Os.kill(Process.myPid(), SIGSEGV)
                "exit" -> exitProcess(3)
                "kill" -> Process.killProcess(Process.myPid())
            }
        }.start()
        return START_NOT_STICKY
    }
    override fun onBind(intent: Intent): IBinder? = null
}
