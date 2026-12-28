@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch07

import app.cash.turbine.test
import com.androidaccelerator.p02.ch07.s3_flows.ScoreViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlin.test.*
import kotlin.time.measureTime

class FlowTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test fun `the label follows the score`() = runTest {
        val scores = MutableSharedFlow<Int>()
        ScoreViewModel(scores).label.test {
            assertEquals("No game yet", awaitItem())
            runCurrent()                           // now, stateIn is collecting `scores`

            scores.emit(3)
            assertEquals("3 points", awaitItem())

            scores.emit(3)
            expectNoEvents()                       // the same label, so nothing new
        }
    }

    @Test fun `value works too, if somebody collects`() = runTest {
        val scores = MutableSharedFlow<Int>()
        val viewModel = ScoreViewModel(scores)
        backgroundScope.launch { viewModel.label.collect() }
        runCurrent()

        scores.emit(3)
        runCurrent()
        assertEquals("3 points", viewModel.label.value)
    }

    @Test fun `without a collector, the value never changes`() = runTest {
        val scores = MutableSharedFlow<Int>(replay = 1); scores.emit(3)
        val viewModel = ScoreViewModel(scores); advanceUntilIdle()
        assertEquals("No game yet", viewModel.label.value)
    }

    @Test fun `turbine - forgotten events fail the test`() {
        val e = assertFails { runTest { flowOf("one", "two").test { assertEquals("one", awaitItem()) } } }
        println("unconsumed: ${e.message}")
    }

    @Test fun `turbine - awaitItem gives up, in real time`() {
        val real = measureTime { val e = assertFails { runTest { MutableSharedFlow<Int>().test { awaitItem() } } }; println("no item: ${e.message}") }
        println("turbine gave up after $real")
    }

    @Test fun `turbine - virtual time passes while waiting`() = runTest {
        flow { delay(60_000); emit("late") }.test { assertEquals("late", awaitItem()); assertEquals(60_000, currentTime); awaitComplete() }
    }
}
