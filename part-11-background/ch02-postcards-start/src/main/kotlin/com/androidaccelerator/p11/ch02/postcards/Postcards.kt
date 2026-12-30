package com.androidaccelerator.p11.ch02.postcards

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.util.UUID

// This is live. Some people get five cards, some get none, and a few phones never stop trying.
class Postcards(private val workManager: WorkManager) {
    fun send(cardId: String) {
        val request = OneTimeWorkRequestBuilder<PrintWorker>()
            .setInputData(workDataOf("card" to cardId))
            .build()
        workManager.enqueue(request)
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
            shop.print(cardId, key = UUID.randomUUID().toString())
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
