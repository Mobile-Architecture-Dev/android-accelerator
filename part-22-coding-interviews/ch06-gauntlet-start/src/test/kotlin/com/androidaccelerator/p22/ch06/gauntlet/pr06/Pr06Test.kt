package com.androidaccelerator.p22.ch06.gauntlet.pr06

import com.androidaccelerator.p22.ch06.gauntlet.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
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
class Pr06Test {
    @get:Rule val main = MainDispatcherRule()

    @Test fun `paid while nobody was looking`() = runTest {
        val model = CheckoutViewModel { }
        model.onPay(); advanceUntilIdle() // the screen is being rotated, and isn't collecting
        var thanks = 0
        val screen = launch { model.paid.collect { thanks++ } }
        runCurrent(); screen.cancel()
        assertEquals(1, thanks)
    }
}
