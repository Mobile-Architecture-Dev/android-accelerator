package com.androidaccelerator.p11.ch02.postcards

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Configuration
import androidx.work.ListenableWorker.Result
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkQuery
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
class PostcardsTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val shop = FakeShop()
    private lateinit var workManager: WorkManager

    @Before fun setUp() {
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(Log.ERROR)
            .setExecutor(SynchronousExecutor())
            .setWorkerFactory(PostcardWorkerFactory(shop))
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
        workManager = WorkManager.getInstance(context)
    }

    private fun waiting(): List<WorkInfo> =
        workManager.getWorkInfos(WorkQuery.fromStates(WorkInfo.State.ENQUEUED)).get()

    @Test fun `1 - an impatient thumb sends one card, not five`() {
        repeat(5) { Postcards(workManager).send("beach") }
        waiting().forEach { WorkManagerTestInitHelper.getTestDriver(context)!!.setAllConstraintsMet(it.id) }

        assertEquals(1, shop.printed.size)
    }

    @Test fun `2 - two different cards are two jobs`() {
        Postcards(workManager).send("beach")
        Postcards(workManager).send("mountain")
        waiting().forEach { WorkManagerTestInitHelper.getTestDriver(context)!!.setAllConstraintsMet(it.id) }

        assertEquals(setOf("beach", "mountain"), shop.printed.map { it.first }.toSet())
    }

    @Test fun `3 - no network, no attempt`() {
        Postcards(workManager).send("beach")

        assertEquals(NetworkType.CONNECTED, waiting().single().constraints.requiredNetworkType)
        assertTrue(shop.keysSeen.isEmpty())
    }

    @Test fun `4 - a bad network means try again, but not forever`() = runTest {
        shop.trouble = { throw IOException("tunnel") }

        assertEquals(Result.retry(), worker("beach", tries = 0).doWork())
        assertEquals(Result.retry(), worker("beach", tries = 3).doWork())
        assertEquals(Result.failure(), worker("beach", tries = 4).doWork())
    }

    @Test fun `5 - a wrong address fails at once and says why`() = runTest {
        shop.trouble = { throw AddressException() }

        val expected = Result.failure(workDataOf("error" to "We cannot find this address"))
        assertEquals(expected, worker("beach", tries = 0).doWork())
    }

    @Test fun `6 - the answer got lost, so the job runs twice, but the card prints once`() = runTest {
        worker("beach", tries = 0).doWork()
        worker("beach", tries = 1).doWork()

        assertEquals(2, shop.keysSeen.size)
        assertEquals(1, shop.printed.size)
    }

    private fun worker(card: String, tries: Int) = TestListenableWorkerBuilder<PrintWorker>(context)
        .setInputData(workDataOf("card" to card))
        .setRunAttemptCount(tries)
        .setWorkerFactory(PostcardWorkerFactory(shop))
        .build()

    private class FakeShop : PrintShop {
        val keysSeen = mutableListOf<String>()
        val printed = mutableListOf<Pair<String, String>>()
        var trouble: () -> Unit = {}

        override suspend fun print(cardId: String, key: String) {
            trouble()
            if (key !in keysSeen) printed += cardId to key
            keysSeen += key
        }
    }
}
