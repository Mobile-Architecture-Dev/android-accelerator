package com.androidaccelerator.p22.ch06.gauntlet.pr01

import com.androidaccelerator.p22.ch06.gauntlet.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class Pr01Test {
    @get:Rule val main = MainDispatcherRule()

    @Test fun `the last question wins`() = runTest {
        val model = SearchViewModel { text -> delay(if (text == "te") 900 else 100); listOf("hit for $text") }
        model.onQuery("te"); runCurrent(); model.onQuery("tea"); advanceUntilIdle()
        assertEquals(listOf("hit for tea"), model.hits.value)
    }
}
