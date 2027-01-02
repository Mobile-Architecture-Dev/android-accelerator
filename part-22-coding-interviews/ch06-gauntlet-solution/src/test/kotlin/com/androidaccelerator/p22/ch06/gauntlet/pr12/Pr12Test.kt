package com.androidaccelerator.p22.ch06.gauntlet.pr12

import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class Pr12Test {
    @Test fun `three tries, one key`() = runTest {
        val keys = mutableListOf<String>()
        Transfer { key, _ -> keys += key; if (keys.size < 3) throw IOException("the answer got lost") }.send(5000)
        assertEquals(3 to 1, keys.size to keys.distinct().size)
    }
}
