package com.androidaccelerator.p11.ch02

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/** Its output becomes the input of the next worker in the chain. */
class ShrinkWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val photoId = inputData.getString(UploadPhotoWorker.PHOTO_ID) ?: return Result.failure()
        return Result.success(workDataOf(UploadPhotoWorker.PHOTO_ID to "$photoId-small"))
    }
}

class CleanUpWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = Result.success()
}

/** Counts slowly, so that you can stop it in the middle and read the reason in the log. */
class SlowWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        repeat(inputData.getInt("seconds", 60)) { second ->
            Log.i("SlowWorker", "try $runAttemptCount, second $second")
            delay(1_000)
        }
        Log.i("SlowWorker", "done")
        Result.success()
    } catch (stopped: CancellationException) {
        val reason = if (Build.VERSION.SDK_INT >= 31) stopReasonName(stopReason) else "unknown"
        Log.i("SlowWorker", "stopped: $reason")
        throw stopped // never swallow this one: see chapter 2.2
    }
}

fun stopReasonName(reason: Int): String = when (reason) {
    WorkInfo.STOP_REASON_NOT_STOPPED -> "not stopped"
    WorkInfo.STOP_REASON_CANCELLED_BY_APP -> "cancelled by the app"
    WorkInfo.STOP_REASON_CONSTRAINT_CONNECTIVITY -> "network lost"
    WorkInfo.STOP_REASON_QUOTA -> "quota used up"
    WorkInfo.STOP_REASON_TIMEOUT -> "ran too long"
    WorkInfo.STOP_REASON_DEVICE_STATE -> "Doze, heat or low memory"
    WorkInfo.STOP_REASON_USER -> "stopped by the user"
    WorkInfo.STOP_REASON_FOREGROUND_SERVICE_TIMEOUT -> "foreground service time used up"
    else -> "reason $reason"
}
