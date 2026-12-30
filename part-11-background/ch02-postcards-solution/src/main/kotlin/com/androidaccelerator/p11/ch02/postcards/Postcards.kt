package com.androidaccelerator.p11.ch02.postcards

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.IOException
import java.util.concurrent.TimeUnit

class Postcards(private val workManager: WorkManager) {
    fun send(cardId: String) {
        val request = OneTimeWorkRequestBuilder<PrintWorker>()
            .setInputData(workDataOf("card" to cardId))
            .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        workManager.enqueueUniqueWork("print-$cardId", ExistingWorkPolicy.KEEP, request)
    }
}

class PrintWorker(
    context: Context,
    params: WorkerParameters,
    private val shop: PrintShop,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val cardId = inputData.getString("card") ?: return Result.failure()
        return try {
            // The key names the card, not the attempt. A repeat prints nothing new.
            shop.print(cardId, key = "print-$cardId")
            Result.success()
        } catch (_: IOException) {
            if (runAttemptCount < MAX_TRIES - 1) Result.retry() else Result.failure()
        } catch (e: AddressException) {
            Result.failure(workDataOf("error" to e.message))
        }
    }

    companion object {
        const val MAX_TRIES = 5
    }
}
