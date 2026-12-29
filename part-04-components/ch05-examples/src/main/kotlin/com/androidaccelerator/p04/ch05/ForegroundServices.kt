package com.androidaccelerator.p04.ch05

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder

abstract class Foreground : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    protected fun notification(): Notification {
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel("work", "Work", NotificationManager.IMPORTANCE_LOW))
        return Notification.Builder(this, "work").setSmallIcon(android.R.drawable.stat_sys_upload).setContentTitle("Uploading").build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            startForeground(1, notification())
            Diary.write("${javaClass.simpleName} is in the foreground, type $foregroundServiceType")
        } catch (e: Exception) {
            Diary.write("${javaClass.simpleName} ${e.javaClass.simpleName}: ${e.message}")
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() = Diary.write("${javaClass.simpleName} onDestroy")
}

/** Everything is right: a type, its permission, and a polite end when the time is up. */
class UploadService : Foreground() {
    override fun onTimeout(startId: Int, fgsType: Int) {
        Diary.write("UploadService onTimeout type $fgsType")
        stopSelf()
    }
}

/** It gets the message that the time is up, and does nothing. */
class StubbornUploadService : Foreground() {
    override fun onTimeout(startId: Int, fgsType: Int) = Diary.write("StubbornUploadService onTimeout, ignored")
}

class NoTypeService : Foreground()
class NoPermissionService : Foreground()

/** Promises a notification with startForegroundService(), and never shows one. */
class ForgetfulService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int { Diary.write("ForgetfulService started"); return START_NOT_STICKY }
}
