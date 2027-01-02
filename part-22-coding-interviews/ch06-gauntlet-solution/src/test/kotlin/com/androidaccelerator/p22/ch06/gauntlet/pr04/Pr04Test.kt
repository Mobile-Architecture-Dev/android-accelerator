package com.androidaccelerator.p22.ch06.gauntlet.pr04

import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class Pr04Test {
    private val shown = mutableListOf<String>()

    @Test fun `leaving the screen isn't an error`() = runTest {
        val job = launch { Upload({ awaitCancellation() }, { shown += it }).run() }
        runCurrent(); job.cancel(); job.join()
        assertEquals(emptyList<String>(), shown)
    }

    @Test fun `no network is one`() = runTest {
        Upload({ throw IOException() }, { shown += it }).run()
        assertEquals(listOf("Upload failed"), shown)
    }
}
