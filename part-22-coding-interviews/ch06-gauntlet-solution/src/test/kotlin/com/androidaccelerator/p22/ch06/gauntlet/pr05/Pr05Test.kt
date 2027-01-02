package com.androidaccelerator.p22.ch06.gauntlet.pr05

import com.androidaccelerator.p22.ch06.gauntlet.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class Pr05Test {
    @get:Rule val main = MainDispatcherRule()

    @Test fun `name and picture`() = runTest {
        val model = ProfileViewModel({ delay(100); "Ana" }, { delay(200); "ana.png" })
        model.load(); advanceUntilIdle()
        assertEquals(ProfileState("Ana", "ana.png"), model.state.value)
    }
}
