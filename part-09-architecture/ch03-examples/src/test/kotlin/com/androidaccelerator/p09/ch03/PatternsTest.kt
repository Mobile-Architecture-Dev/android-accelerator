package com.androidaccelerator.p09.ch03

import app.cash.molecule.RecompositionMode
import app.cash.molecule.moleculeFlow
import app.cash.turbine.test
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PatternsTest {
    private val main = StandardTestDispatcher()
    private val scope = TestScope(main)
    private val ice = listOf(Train("10:05", "Hamburg"))

    @Before fun before() = Dispatchers.setMain(main)
    @After fun after() = Dispatchers.resetMain()

    /** A longer name is answered faster. That's how real servers behave, on the worst possible day. */
    private val server = TrainServer { if (it == "Atlantis") throw IOException(); delay(1_000L / it.length); listOf(Train("10:05", it)) }

    private class FakeView : TrainsView {
        val log = mutableListOf<String>()
        override fun showLoading() { log += "loading" }
        override fun showTrains(trains: List<Train>) { log += "trains " + trains.size }
        override fun showError(message: String) { log += message }
    }

    @Test fun `MVP, an answer without a view is lost`() = scope.runTest {
        val presenter = TrainsPresenter({ delay(100); ice }, backgroundScope); val old = FakeView(); val new = FakeView()
        presenter.attach(old); presenter.search("Berlin")
        presenter.detach(); advanceTimeBy(200) // 👈 rotation, exactly now
        presenter.attach(new)
        assertEquals(listOf("loading"), old.log); assertEquals(emptyList<String>(), new.log)
    }

    @Test fun `MVVM, whoever comes later sees the state`() = scope.runTest {
        val viewModel = TrainsViewModel { delay(100); ice }
        viewModel.onSearch("Berlin"); advanceUntilIdle()
        assertEquals(TrainsUiState.Content(ice), viewModel.state.value)
    }

    @Test fun `MVVM, empty and broken are two different things`() = scope.runTest {
        val empty = TrainsViewModel { emptyList() }; val broken = TrainsViewModel(server)
        empty.onSearch("Nowhere"); broken.onSearch("Atlantis"); advanceUntilIdle()
        assertEquals(TrainsUiState.Empty("Nowhere"), empty.state.value)
        assertEquals(TrainsUiState.Error("No connection"), broken.state.value)
    }

    @Test fun `the late answer for the old question doesn't win`() = scope.runTest {
        val viewModel = TrainsViewModel(server)
        viewModel.onSearch("Be"); advanceTimeBy(10); viewModel.onSearch("Berlin"); advanceUntilIdle()
        assertEquals(TrainsUiState.Content(listOf(Train("10:05", "Berlin"))), viewModel.state.value)
    }

    @Test fun `MVI, a table is enough to test the logic`() {
        val searching = reduce(SearchState(), SearchIntent.Search("Berlin"))
        assertEquals(SearchState("Berlin", loading = true), searching)
        assertEquals(SearchState("Berlin", trains = ice), reduce(searching, SearchIntent.Arrived("Berlin", ice)))
        assertEquals(searching, reduce(searching, SearchIntent.Arrived("Be", ice))) // 👈 too late, wrong question
        assertEquals("No connection", reduce(searching, SearchIntent.Failed("Berlin")).error)
    }

    @Test fun `MVI, the whole way`() = scope.runTest {
        val viewModel = SearchViewModel(server)
        viewModel.send(SearchIntent.Search("Berlin")); assertEquals(true, viewModel.state.value.loading)
        advanceUntilIdle()
        assertEquals("Berlin", viewModel.state.value.trains.single().to)
    }

    @Test fun `a channel event can fall into a gap, a state can't`() = scope.runTest {
        val channel = PayWithChannel { "Receipt 1" }; val state = PayWithState { "Receipt 1" }
        var shown: String? = null
        val screen = launch { channel.paid.collect { delay(1); shown = it } } // 👈 taken out, but not shown yet
        channel.onPay(); state.onPay(); main.scheduler.runCurrent()
        screen.cancel() // 👈 the screen goes away
        val next = launch { channel.paid.collect { shown = it } }
        advanceTimeBy(100); next.cancel()
        assertNull(shown)
        assertEquals("Receipt 1", state.state.value.unseenReceipt)
        state.onReceiptSeen(); assertNull(state.state.value.unseenReceipt)
    }

    @Test fun `Molecule, the same states without a ViewModel`() = scope.runTest {
        moleculeFlow(RecompositionMode.Immediate) { trainsPresenter("Berlin", server) }.test {
            assertEquals(TrainsUiState.Loading, awaitItem())
            assertEquals(TrainsUiState.Content(listOf(Train("10:05", "Berlin"))), awaitItem())
        }
    }
}
