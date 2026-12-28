package com.androidaccelerator.p00.ch02

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class SearchPresenterTest {
    /** The request for the shorter query is the slower one. */
    private val repository = ProductRepository { query ->
        delay(if (query == "te") 500 else 100)
        listOf(query)
    }

    @Test
    fun `buggy version ends up showing the older query`() = runTest {
        val presenter = com.androidaccelerator.p00.ch02.buggy.SearchPresenter(repository, backgroundScope)
        presenter.onQueryChanged("te")
        presenter.onQueryChanged("tea")
        delay(2_000)
        assertEquals(listOf("te"), presenter.results.value)
    }

    @Test
    fun `fixed version shows the latest query even if the older request is slower`() = runTest {
        val presenter = com.androidaccelerator.p00.ch02.fixed.SearchPresenter(repository, backgroundScope)
        backgroundScope.launch { presenter.results.collect {} }
        presenter.onQueryChanged("te")
        delay(350)                                   // past the debounce: the "te" request is running
        presenter.onQueryChanged("tea")
        delay(2_000)
        assertEquals(listOf("tea"), presenter.results.value)
        advanceUntilIdle()
    }
}
