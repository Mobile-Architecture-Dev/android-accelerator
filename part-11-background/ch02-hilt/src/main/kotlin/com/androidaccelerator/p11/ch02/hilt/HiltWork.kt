package com.androidaccelerator.p11.ch02.hilt

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiaryRepository @Inject constructor() {
    suspend fun sync(): Int = 3
}

/** WorkManager hands in the first two. Hilt hands in the rest. */
@HiltWorker
class SyncDiaryWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val diary: DiaryRepository,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result =
        Result.success(workDataOf("synced" to diary.sync()))
}

/** Your Application implements Configuration.Provider and returns this. */
class WorkSetup @Inject constructor(private val workerFactory: HiltWorkerFactory) {
    fun configuration(): Configuration =
        Configuration.Builder().setWorkerFactory(workerFactory).build()
}
