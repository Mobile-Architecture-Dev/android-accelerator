package com.androidaccelerator.p10.ch08.worker

import android.content.Context
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SyncWorkerTest {
    private val context = RuntimeEnvironment.getApplication()
    private val answers = ArrayDeque<Boolean>()
    private var runs = 0
    private val factory = object : WorkerFactory() {
        override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters): ListenableWorker =
            SyncWorker(appContext, workerParameters) { runs++; answers.removeFirst() }
    }
    private val info get() = WorkManager.getInstance(context).getWorkInfosForUniqueWork("sync").get().last()

    @Before fun setUp() = WorkManagerTestInitHelper.initializeTestWorkManager(
        context, Configuration.Builder().setExecutor(SynchronousExecutor()).setTaskExecutor(SynchronousExecutor()).setWorkerFactory(factory).setWorkerCoroutineContext(kotlinx.coroutines.Dispatchers.Unconfined).build(),
    )

    @Test fun waitsForTheNetwork_andTriesAgain() {
        answers += false; answers += true
        requestSync(context); assertEquals(0, runs); assertEquals(WorkInfo.State.ENQUEUED, info.state)
        val driver = WorkManagerTestInitHelper.getTestDriver(context)!!
        driver.setAllConstraintsMet(info.id); assertEquals(1, runs); assertEquals(WorkInfo.State.ENQUEUED, info.state); assertEquals(1, info.runAttemptCount)
        driver.setInitialDelayMet(info.id); driver.setAllConstraintsMet(info.id); println("STATE ${info.state} runs=$runs attempts=${info.runAttemptCount}")
    }
}
