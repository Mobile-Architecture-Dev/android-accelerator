package com.androidaccelerator.p11.ch02

import android.content.Context
import android.util.Log
import androidx.work.Configuration
import androidx.work.ListenableWorker.Result
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.work.workDataOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class PhotoWorkTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val server = FakeServer()
    private lateinit var workManager: WorkManager
    private lateinit var photos: PhotoWork

    @Before fun setUp() {
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.ERROR)
            .setExecutor(SynchronousExecutor())
            .setWorkerFactory(PhotoWorkerFactory(server))
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
        workManager = WorkManager.getInstance(context)
        photos = PhotoWork(workManager)
    }

    private fun infos(name: String) = workManager.getWorkInfosForUniqueWork(name).get()

    @Test fun `ten taps are one upload, and it waits for the network`() {
        repeat(10) { photos.upload("cat") }

        val work = infos("upload-cat").single()
        assertEquals(WorkInfo.State.ENQUEUED, work.state)

        WorkManagerTestInitHelper.getTestDriver(context)!!.setAllConstraintsMet(work.id)
        assertEquals(listOf("cat"), server.received)
        assertEquals(UploadState.Done("https://photos.example/cat"), infos("upload-cat").single().toUploadState())
    }

    @Test fun `the output of one step is the input of the next`() {
        photos.shrinkAndUpload("cat")

        assertEquals(listOf("cat-small"), server.received)
        assertTrue(infos("album-cat").all { it.state == WorkInfo.State.SUCCEEDED })
    }

    @Test fun `when one step fails for good, the steps behind it fail too`() {
        server.answer = { throw RejectedException("not a photo") }
        photos.shrinkAndUpload("cat")

        assertEquals(
            listOf(WorkInfo.State.SUCCEEDED, WorkInfo.State.FAILED, WorkInfo.State.FAILED),
            infos("album-cat").map { it.state }.sortedBy { it != WorkInfo.State.SUCCEEDED },
        )
    }

    @Test fun `a worker alone is easy to test`() = runTest {
        server.answer = { throw IOException("tunnel") }

        assertEquals(Result.retry(), worker(tries = 0).doWork())
        assertEquals(Result.failure(), worker(tries = 4).doWork())
    }

    private fun worker(tries: Int) = TestListenableWorkerBuilder<UploadPhotoWorker>(context)
        .setInputData(workDataOf(UploadPhotoWorker.PHOTO_ID to "cat"))
        .setRunAttemptCount(tries)
        .setWorkerFactory(PhotoWorkerFactory(server))
        .build()

    private class FakeServer : PhotoServer {
        val received = mutableListOf<String>()
        var answer: (String) -> String = { "https://photos.example/$it" }

        override suspend fun upload(
            photoId: String,
            idempotencyKey: String,
            onProgress: suspend (Int) -> Unit,
        ): String {
            onProgress(50)
            return answer(photoId).also { received += photoId }
        }
    }
}
