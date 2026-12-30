package com.androidaccelerator.p13.ch02.inspector

import app.cash.turbine.test
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
open class SearchViewModelTest : InspectedTest() {
    open fun create(books: Books): SearchModel = SearchViewModel(books)

    private val books = FakeBooks("Emma", "Dune", "Dune Messiah")

    @Test fun `shows what it's doing, and then what it found`() = runTest {
        val model = create(books)
        model.state.test {
            assertEquals(SearchState.Start, awaitItem())
            model.search("Dune")
            assertEquals(SearchState.Searching, awaitItem())
            assertEquals(SearchState.Found(listOf(Book(2, "Dune"), Book(3, "Dune Messiah"))), awaitItem())
        }
    }

    @Test fun `spaces around the words don't matter`() = runTest {
        val model = create(books)
        model.search("  Emma ")
        advanceUntilIdle()
        assertEquals(SearchState.Found(listOf(Book(1, "Emma"))), model.state.value)
    }

    @Test fun `nothing found is a state of its own`() = runTest {
        val model = create(books)
        model.search("Ulysses")
        advanceUntilIdle()
        assertEquals(SearchState.Nothing, model.state.value)
    }

    @Test fun `the last question wins, even if the first answer is late`() = runTest {
        books.answerSlowly("Emma", ms = 5_000)
        val model = create(books)
        model.search("Emma")
        testScheduler.advanceTimeBy(50)
        model.search("Messiah")
        advanceUntilIdle()
        assertEquals(SearchState.Found(listOf(Book(3, "Dune Messiah"))), model.state.value)
    }

    @Test fun `no network, and then there is one again`() = runTest {
        val model = create(books)
        books.offline = true
        model.search("Emma")
        advanceUntilIdle()
        assertEquals(SearchState.NoNetwork, model.state.value)

        books.offline = false
        model.search("Emma")
        advanceUntilIdle()
        assertEquals(SearchState.Found(listOf(Book(1, "Emma"))), model.state.value)
    }
}
