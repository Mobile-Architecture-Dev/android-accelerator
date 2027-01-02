package com.androidaccelerator.p22.ch06.gauntlet.pr15

import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class Pr15Test {
    private var loads = 0
    private var fails = false
    private fun TestScope.thumbnails() = Thumbnails(CoroutineScope(SupervisorJob() + StandardTestDispatcher(testScheduler))) {
        loads++; delay(100); if (fails) throw IOException(); byteArrayOf(1)
    }

    @Test fun `two rows, one request`() = runTest {
        val thumbnails = thumbnails()
        List(2) { async { thumbnails.get("a") } }.awaitAll()
        assertEquals(1, loads)
    }

    @Test fun `if one row scrolls away, the other one still gets its picture`() = runTest {
        val thumbnails = thumbnails()
        val first = launch { thumbnails.get("a") }
        val second = async { thumbnails.get("a") }
        runCurrent(); first.cancel(); advanceUntilIdle()
        assertEquals(1 to 1, second.await().size to loads)
    }

    @Test fun `after a failure, it's tried again`() = runTest {
        val thumbnails = thumbnails()
        fails = true; runCatching { thumbnails.get("a") }
        fails = false; thumbnails.get("a")
        assertEquals(2, loads)
    }
}
