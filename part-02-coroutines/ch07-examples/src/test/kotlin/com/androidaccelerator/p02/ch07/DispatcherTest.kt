@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch07

import com.androidaccelerator.p02.ch07.s2_dispatchers.ProfileViewModel
import com.androidaccelerator.p02.ch07.s2_dispatchers.fixed.ProfileRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlin.test.*
import kotlin.time.measureTime
import com.androidaccelerator.p02.ch07.s2_dispatchers.buggy.ProfileRepository as BuggyRepository

class DispatcherTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test fun `the title contains the name`() = runTest {
        val io = StandardTestDispatcher(testScheduler)
        val viewModel = ProfileViewModel(ProfileRepository({ delay(2_000); "Mina" }, io))

        viewModel.load()
        runCurrent()
        assertEquals("Loading", viewModel.title.value)

        advanceUntilIdle()
        assertEquals("Hello, Mina", viewModel.title.value)
    }

    @Test fun `standard waits, unconfined starts at once`() {
        fun order(d: TestDispatcher) = buildList { runTest(d) { add("before"); launch { add("child") }; add("after") } }
        Dispatchers.resetMain()
        assertEquals(listOf("before", "after", "child"), order(StandardTestDispatcher()))
        assertEquals(listOf("before", "child", "after"), order(UnconfinedTestDispatcher()))
    }

    @Test fun `a hard-coded dispatcher needs real time`() {
        val real = measureTime { runTest { BuggyRepository { delay(500); "Mina" }.name(); assertEquals(0, currentTime) } }
        println("hard-coded IO: $real"); assertTrue(real.inWholeMilliseconds >= 500)
    }

    @Test fun `with a hard-coded dispatcher, advanceUntilIdle comes too early`() = runTest {
        var name = "Loading"
        val job = launch { name = BuggyRepository { delay(200); "Mina" }.name() }
        advanceUntilIdle()
        assertEquals("Loading", name)               // idle, but not finished
        job.join(); assertEquals("Mina", name)
    }

    @Test fun `two schedulers are an error, and Main shares its scheduler`() {
        Dispatchers.resetMain()
        val e = assertFails { runTest { withContext(StandardTestDispatcher()) { } } }
        println("two schedulers: ${e::class.simpleName}: ${e.message}")
        val main = StandardTestDispatcher(); Dispatchers.setMain(main)
        runTest { assertSame(main.scheduler, testScheduler); withContext(StandardTestDispatcher()) { } }
    }

    @Test fun `the JUnit 4 rule sets and resets Main`() {
        Dispatchers.resetMain(); var ran = false
        MainDispatcherRule().apply(object : org.junit.runners.model.Statement() {
            override fun evaluate() = runTest { withContext(Dispatchers.Main) { ran = true } }
        }, org.junit.runner.Description.EMPTY).evaluate()
        assertTrue(ran)
        println("without setMain: " + assertFails { runBlocking { withContext(Dispatchers.Main) { } } }.message)
    }

    @Test fun `a fast fake hides the loading state`() = runTest {
        val state = MutableStateFlow("Idle"); val std = mutableListOf<String>(); val unc = mutableListOf<String>()
        backgroundScope.launch { state.collect { std += it } }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { state.collect { unc += it } }
        runCurrent(); launch { state.value = "Loading"; state.value = "Ready" }; runCurrent()
        assertEquals(listOf("Idle", "Ready"), std); assertEquals(listOf("Idle", "Loading", "Ready"), unc)
    }
}
