package com.androidaccelerator.p10.ch08.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/** The engine doesn't know Android, and the worker doesn't know what syncing is. */
fun interface Sync { suspend fun sync(): Boolean }

class SyncWorker(context: Context, params: WorkerParameters, private val engine: Sync) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = if (engine.sync()) Result.success() else Result.retry()
}

fun requestSync(context: Context) {
    val work = OneTimeWorkRequestBuilder<SyncWorker>()
        .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
        .build()
    WorkManager.getInstance(context)
        .enqueueUniqueWork("sync", ExistingWorkPolicy.APPEND_OR_REPLACE, work) // 👈 KEEP could miss the newest wish
}
