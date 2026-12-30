package com.androidaccelerator.p11.ch03

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.PersistableBundle
import android.util.Log
import androidx.annotation.RequiresApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Call this from a button. The system refuses when no screen of the app is visible. */
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
fun Context.sendVideo(videoId: Int, bytes: Long): Boolean {
    val job = JobInfo.Builder(videoId, ComponentName(this, SendVideoJob::class.java))
        .setUserInitiated(true)
        .setRequiredNetwork(
            NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                .build(),
        )
        .setEstimatedNetworkBytes(0, bytes)
        .setExtras(PersistableBundle().apply { putLong("bytes", bytes) })
        .build()
    return getSystemService(JobScheduler::class.java).schedule(job) == JobScheduler.RESULT_SUCCESS
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class SendVideoJob : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var sending: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        // This kind of job must show a notification, and soon.
        setNotification(params, params.jobId, notification(0), JOB_END_NOTIFICATION_POLICY_REMOVE)
        sending = scope.launch {
            for (percent in 10..100 step 10) {
                delay(1_000) // send the next piece to the server
                updateTransferredNetworkBytes(params, 0, params.extras.getLong("bytes") * percent / 100)
                setNotification(params, params.jobId, notification(percent), JOB_END_NOTIFICATION_POLICY_REMOVE)
                Log.i("SendVideoJob", "$percent %")
            }
            jobFinished(params, false)
        }
        return true // work goes on after this method
    }

    /** The network is gone or the system needs the phone. True means: start me again later. */
    override fun onStopJob(params: JobParameters): Boolean {
        Log.i("SendVideoJob", "stopped, reason ${params.stopReason}")
        sending?.cancel()
        return params.stopReason != JobParameters.STOP_REASON_USER
    }

    override fun onDestroy() = scope.cancel()

    private fun notification(percent: Int): Notification {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel("send", "Sending videos", NotificationManager.IMPORTANCE_LOW),
        )
        return Notification.Builder(this, "send")
            .setSmallIcon(R.drawable.ic_run)
            .setContentTitle("Sending your video")
            .setProgress(100, percent, false)
            .build()
    }
}
