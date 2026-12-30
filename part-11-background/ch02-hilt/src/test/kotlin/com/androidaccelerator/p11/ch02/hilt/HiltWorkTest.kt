package com.androidaccelerator.p11.ch02.hilt

import androidx.work.ListenableWorker.Result
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.workDataOf
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import javax.inject.Inject

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class)
class HiltWorkTest {
    @get:Rule val hilt = HiltAndroidRule(this)
    @Inject lateinit var setup: WorkSetup

    @Before fun setUp() = hilt.inject()

    @Test fun `Hilt builds the worker and hands in the repository`() = runBlocking {
        val worker = TestListenableWorkerBuilder<SyncDiaryWorker>(RuntimeEnvironment.getApplication())
            .setWorkerFactory(setup.configuration().workerFactory)
            .build()

        assertEquals(Result.success(workDataOf("synced" to 3)), worker.doWork())
    }
}
