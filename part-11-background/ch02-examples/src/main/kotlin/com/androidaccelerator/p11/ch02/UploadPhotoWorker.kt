package com.androidaccelerator.p11.ch02

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.IOException

/** The server throws IOException for a bad network and RejectedException for a bad photo. */
interface PhotoServer {
    suspend fun upload(photoId: String, idempotencyKey: String, onProgress: suspend (Int) -> Unit): String
}

class RejectedException(message: String) : Exception(message)

class UploadPhotoWorker(
    context: Context,
    params: WorkerParameters,
    private val server: PhotoServer,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val photoId = inputData.getString(PHOTO_ID) ?: return Result.failure()
        return try {
            // The work id stays the same on every retry, so the server can spot a repeat.
            val url = server.upload(photoId, idempotencyKey = id.toString()) { percent ->
                setProgress(workDataOf(PERCENT to percent))
            }
            Result.success(workDataOf(URL to url))
        } catch (_: IOException) {
            // Bad network: worth another try, but not forever.
            if (runAttemptCount < MAX_TRIES - 1) Result.retry() else Result.failure()
        } catch (e: RejectedException) {
            // The server said no. Asking again gives the same answer.
            Result.failure(workDataOf(ERROR to e.message))
        }
    }

    companion object {
        const val PHOTO_ID = "photo_id"
        const val PERCENT = "percent"
        const val URL = "url"
        const val ERROR = "error"
        const val MAX_TRIES = 5
    }
}

/** WorkManager only stores the name of the class. This factory knows how to build it. */
class PhotoWorkerFactory(private val server: PhotoServer) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? = when (workerClassName) {
        UploadPhotoWorker::class.java.name -> UploadPhotoWorker(appContext, workerParameters, server)
        else -> null // not ours: WorkManager builds it with the usual two-argument constructor
    }
}
