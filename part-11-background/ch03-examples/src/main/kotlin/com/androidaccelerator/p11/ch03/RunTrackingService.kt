package com.androidaccelerator.p11.ch03

import android.app.ForegroundServiceStartNotAllowedException
import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat

/** Tracks a run. The user pressed Start and sees the notification until they press Stop. */
class RunTrackingService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        try {
            // Call this first, before any slow work. The system gives us only a few seconds.
            ServiceCompat.startForeground(
                this, NOTIFICATION_ID, notification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION,
            )
        } catch (e: SecurityException) {
            // The user took the location permission away. Without it this type is not allowed.
            Log.w(TAG, "Not allowed to track", e)
            stopSelf()
            return START_NOT_STICKY
        }
        // Start the location updates here.
        return START_NOT_STICKY
    }

    private fun notification(): Notification {
        NotificationManagerCompat.from(this).createNotificationChannel(
            NotificationChannelCompat.Builder("run", NotificationManagerCompat.IMPORTANCE_LOW)
                .setName("Your run")
                .build(),
        )
        return NotificationCompat.Builder(this, "run")
            .setSmallIcon(R.drawable.ic_run)
            .setContentTitle("Tracking your run")
            .setOngoing(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP = "stop"
        private const val NOTIFICATION_ID = 7
        private const val TAG = "RunTracking"

        /** False when the system says no. Then show a notification that the user can tap. */
        fun start(context: Context): Boolean = try {
            ContextCompat.startForegroundService(context, Intent(context, RunTrackingService::class.java))
            true
        } catch (e: IllegalStateException) {
            if (Build.VERSION.SDK_INT < 31 || e !is ForegroundServiceStartNotAllowedException) throw e
            Log.w(TAG, "The app is in the background, so it may not start this", e)
            false
        }
    }
}
