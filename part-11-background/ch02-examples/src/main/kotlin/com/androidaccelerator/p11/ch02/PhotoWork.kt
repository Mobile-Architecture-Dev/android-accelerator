package com.androidaccelerator.p11.ch02

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class PhotoWork(private val workManager: WorkManager) {

    fun upload(photoId: String) {
        val request = OneTimeWorkRequestBuilder<UploadPhotoWorker>()
            .setInputData(workDataOf(UploadPhotoWorker.PHOTO_ID to photoId))
            .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag("photos")
            .build()
        // One name per photo. Ten taps on "Send" are still one upload.
        workManager.enqueueUniqueWork("upload-$photoId", ExistingWorkPolicy.KEEP, request)
    }

    /** For a short job that the user waits for, such as sending a chat message. */
    fun uploadNow(photoId: String) {
        val request = OneTimeWorkRequestBuilder<UploadPhotoWorker>()
            .setInputData(workDataOf(UploadPhotoWorker.PHOTO_ID to photoId))
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .build()
        workManager.enqueueUniqueWork("upload-$photoId", ExistingWorkPolicy.KEEP, request)
    }

    fun cleanEveryDay() {
        val request = PeriodicWorkRequestBuilder<CleanUpWorker>(
            repeatInterval = 24, TimeUnit.HOURS,
            flexTimeInterval = 6, TimeUnit.HOURS,
        ).setConstraints(Constraints(requiresCharging = true)).build()
        // UPDATE keeps the old rhythm and takes the new settings of this app version.
        workManager.enqueueUniquePeriodicWork("clean", ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    /** Shrink first, then upload, then delete the small copy. */
    fun shrinkAndUpload(photoId: String) {
        val input = workDataOf(UploadPhotoWorker.PHOTO_ID to photoId)
        workManager
            .beginUniqueWork(
                "album-$photoId",
                ExistingWorkPolicy.KEEP,
                OneTimeWorkRequestBuilder<ShrinkWorker>().setInputData(input).build(),
            )
            .then(OneTimeWorkRequestBuilder<UploadPhotoWorker>().build())
            .then(OneTimeWorkRequestBuilder<CleanUpWorker>().build())
            .enqueue()
    }

    fun watch(photoId: String): Flow<UploadState> =
        workManager.getWorkInfosForUniqueWorkFlow("upload-$photoId")
            .map { infos -> infos.lastOrNull().toUploadState() }
}

sealed interface UploadState {
    data object None : UploadState
    data object Waiting : UploadState
    data class Sending(val percent: Int) : UploadState
    data class Done(val url: String) : UploadState
    data class Failed(val reason: String?) : UploadState
}

fun WorkInfo?.toUploadState(): UploadState = when (this?.state) {
    null, WorkInfo.State.CANCELLED -> UploadState.None
    WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> UploadState.Waiting
    WorkInfo.State.RUNNING -> UploadState.Sending(progress.getInt(UploadPhotoWorker.PERCENT, 0))
    WorkInfo.State.SUCCEEDED -> UploadState.Done(outputData.getString(UploadPhotoWorker.URL).orEmpty())
    WorkInfo.State.FAILED -> UploadState.Failed(outputData.getString(UploadPhotoWorker.ERROR))
}
