@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch07.search

import app.cash.turbine.test
import com.androidaccelerator.p02.ch07.search.SearchState.*
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

open class SearchViewModelTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    protected open fun create(api: SearchApi, io: CoroutineDispatcher): SearchModel = SearchViewModel(api, io)

    private val asked = mutableListOf<String>()

    /** Answers after 100 ms, or later for the texts in [slow]. */
    private fun TestScope.model(slow: Map<String, Long> = emptyMap()) = create(
        api = { query ->
            asked += query
            delay(slow[query] ?: 100)
            if (query == "offline") throw IOException()
            listOf("$query!")
        },
        io = StandardTestDispatcher(testScheduler),
    )

    @Test fun `one search, 300 ms after the last letter`() = runTest {
        val model = model()
        model.state.test {
            assertEquals(Idle, awaitItem())
            model.onType("ko"); advanceTimeBy(200)
            model.onType("kotlin")
            assertEquals(Loading("kotlin"), awaitItem())
            assertEquals(500, currentTime)
            assertEquals(Results(listOf("kotlin!")), awaitItem())
            assertEquals(listOf("kotlin"), asked)
        }
    }

    @Test fun `an old answer never replaces a new one`() = runTest {
        val model = model(slow = mapOf("cat" to 5_000))
        model.state.test {
            assertEquals(Idle, awaitItem())
            model.onType("cat")
            assertEquals(Loading("cat"), awaitItem())
            model.onType("dog")
            assertEquals(Loading("dog"), awaitItem())
            assertEquals(Results(listOf("dog!")), awaitItem())
            advanceTimeBy(10_000)
            expectNoEvents()
        }
    }

    @Test fun `the same text again does not search again`() = runTest {
        val model = model()
        model.state.test {
            model.onType("kotlin"); advanceTimeBy(1_000)
            model.onType("kotli"); advanceTimeBy(100)
            model.onType("kotlin"); advanceTimeBy(1_000)
            assertEquals(listOf("kotlin"), asked)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun `after an error, the next search works`() = runTest {
        val model = model()
        model.state.test {
            assertEquals(Idle, awaitItem())
            model.onType("offline")
            assertEquals(Loading("offline"), awaitItem())
            assertEquals(Failed, awaitItem())
            model.onType("kotlin")
            assertEquals(Loading("kotlin"), awaitItem())
            assertEquals(Results(listOf("kotlin!")), awaitItem())
        }
    }
}
