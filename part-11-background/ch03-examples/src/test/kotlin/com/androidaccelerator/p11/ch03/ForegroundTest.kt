package com.androidaccelerator.p11.ch03

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class ForegroundTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    @Test fun `the service shows its notification at once, with its type`() {
        val controller = Robolectric.buildService(RunTrackingService::class.java, Intent()).create().startCommand(0, 1)
        val service = controller.get()

        val shown = shadowOf(service).lastForegroundNotification
        assertEquals("Tracking your run", shown.extras.getString(Notification.EXTRA_TITLE))
        assertEquals(ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION, service.foregroundServiceType)
    }

    @Test fun `the stop button ends the service`() {
        val stop = Intent().setAction(RunTrackingService.ACTION_STOP)
        val service = Robolectric.buildService(RunTrackingService::class.java, stop).create().startCommand(0, 1).get()

        assertTrue(shadowOf(service).isStoppedBySelf)
    }

    @Test fun `a stopped backup goes on with the next file`() = runBlocking {
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        val progress = object : BackupProgress { override var filesDone = 0 }
        val sent = mutableListOf<String>()

        runCatching { worker(progress) { if (it == "c") error("process died") else sent += it }.doWork() }
        worker(progress) { sent += it }.doWork()

        assertEquals(listOf("a", "b", "c", "d"), sent)
    }

    @Test fun `the backup notification has a stop button`() = runBlocking {
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        val progress = object : BackupProgress { override var filesDone = 0 }
        val info = worker(progress) {}.getForegroundInfo()

        assertNotNull(info.notification.actions.single { it.title == "Stop" })
        assertEquals(ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC, info.foregroundServiceType)
    }

    private fun worker(progress: BackupProgress, send: suspend (String) -> Unit) =
        TestListenableWorkerBuilder<BackupWorker>(context)
            .setWorkerFactory(object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters,
                ): ListenableWorker =
                    BackupWorker(appContext, workerParameters, progress, listOf("a", "b", "c", "d"), send)
            })
            .build()
}
