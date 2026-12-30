package com.androidaccelerator.p11.ch03

import android.content.Context
import android.content.pm.ServiceInfo
import android.util.Log
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters

/** Where a stopped backup goes on. Kept on disk in a real app. */
interface BackupProgress {
    var filesDone: Int
}

/** Runs longer than ten minutes, because WorkManager puts it in a foreground service. */
class BackupWorker(
    context: Context,
    params: WorkerParameters,
    private val progress: BackupProgress,
    private val files: List<String>,
    private val send: suspend (String) -> Unit,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        try {
            setForeground(getForegroundInfo())
        } catch (e: IllegalStateException) {
            // We are in the background, or the six hours of today are gone.
            // The work goes on as a normal job, with a normal job's time limit.
            Log.w("BackupWorker", "No foreground service now", e)
        }
        for (index in progress.filesDone until files.size) {
            send(files[index])
            progress.filesDone = index + 1 // saved after every file, so a stop costs one file at most
        }
        return Result.success()
    }

    override suspend fun getForegroundInfo(): ForegroundInfo {
        NotificationManagerCompat.from(applicationContext).createNotificationChannel(
            NotificationChannelCompat.Builder("backup", NotificationManagerCompat.IMPORTANCE_LOW)
                .setName("Backup")
                .build(),
        )
        val stop = WorkManager.getInstance(applicationContext).createCancelPendingIntent(id)
        val notification = NotificationCompat.Builder(applicationContext, "backup")
            .setSmallIcon(R.drawable.ic_run)
            .setContentTitle("Backing up your photos")
            .setProgress(files.size, progress.filesDone, false)
            .addAction(0, "Stop", stop)
            .setOngoing(true)
            .build()
        return ForegroundInfo(8, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
    }
}
