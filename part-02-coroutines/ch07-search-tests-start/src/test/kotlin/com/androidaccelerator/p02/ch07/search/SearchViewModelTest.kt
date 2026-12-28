@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch07.search

import com.androidaccelerator.p02.ch07.search.SearchState.*
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull

open class SearchViewModelTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    /** BugHuntTest replaces this function, so create your ViewModels only here. */
    protected open fun create(api: SearchApi, io: CoroutineDispatcher): SearchModel =
        SearchViewModel(api)                 // TODO: the test should decide about the dispatcher

    /** Slow, and always green. Even if you delete the whole search. */
    @Test fun `search works`() = runTest {
        val viewModel = create({ listOf("Kotlin") }, Dispatchers.IO)
        viewModel.onType("kotlin")
        Thread.sleep(1_000)
        assertNotNull(viewModel.state.value)
    }
}
