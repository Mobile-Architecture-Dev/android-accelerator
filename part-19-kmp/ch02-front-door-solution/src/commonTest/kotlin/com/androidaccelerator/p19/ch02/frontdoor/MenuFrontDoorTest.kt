package com.androidaccelerator.p19.ch02.frontdoor

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MenuFrontDoorTest {
    private class FakeMenu(override val state: Flow<MenuState> = MutableStateFlow(MenuState.Loading)) : Menu {
        override suspend fun order(dish: String): Int {
            delay(100)
            return when (dish) {
                "Cake" -> throw SoldOutException(dish)
                "Fish" -> throw NoNetworkException()
                "Stone" -> error("who eats this?")
                else -> 12
            }
        }
    }

    private fun TestScope.door(menu: Menu) = MenuFrontDoor(menu, StandardTestDispatcher(testScheduler))

    @Test fun the_content_arrives_in_a_flat_snapshot() = runTest {
        val soup = Dish("Soup", 1250)
        val seen = mutableListOf<MenuSnapshot>()
        door(FakeMenu(MutableStateFlow(MenuState.Content(listOf(soup))))).watch { seen += it }
        runCurrent()
        assertEquals(listOf(MenuSnapshot(Phase.CONTENT, listOf(soup), null)), seen)
    }

    @Test fun a_failed_state_names_the_problem() = runTest {
        val seen = mutableListOf<MenuSnapshot>()
        door(FakeMenu(MutableStateFlow(MenuState.Failed(NoNetworkException())))).watch { seen += it }
        runCurrent()
        assertEquals(listOf(MenuSnapshot(Phase.FAILED, emptyList(), Problem.NO_NETWORK)), seen)
    }

    @Test fun a_broken_flow_does_not_end_the_app() = runTest {
        val seen = mutableListOf<MenuSnapshot>()
        door(FakeMenu(flow { emit(MenuState.Loading); error("disk full") })).watch { seen += it }
        runCurrent()
        assertEquals(listOf(Phase.LOADING, Phase.FAILED), seen.map { it.phase })
        assertEquals(Problem.UNKNOWN, seen.last().problem)
    }

    @Test fun after_a_cancel_no_state_arrives() = runTest {
        val state = MutableStateFlow<MenuState>(MenuState.Loading)
        val seen = mutableListOf<Phase>()
        val subscription = door(FakeMenu(state)).watch { seen += it.phase }
        runCurrent()
        subscription.cancel()
        state.value = MenuState.Content(emptyList())
        runCurrent()
        assertEquals(listOf(Phase.LOADING), seen)
    }

    @Test fun an_order_returns_the_minutes() = runTest {
        val calls = mutableListOf<String>()
        door(FakeMenu()).order("Soup", { calls += "ready in $it" }, { calls += "problem $it" })
        advanceTimeBy(101)
        assertEquals(listOf("ready in 12"), calls)
    }

    @Test fun each_exception_becomes_a_problem() = runTest {
        val problems = mutableListOf<Problem>()
        val door = door(FakeMenu())
        for (dish in listOf("Cake", "Fish", "Stone")) door.order(dish, { }, { problems += it })
        advanceTimeBy(101)
        assertEquals(listOf(Problem.SOLD_OUT, Problem.NO_NETWORK, Problem.UNKNOWN), problems)
    }

    @Test fun a_canceled_order_calls_nobody() = runTest {
        val calls = mutableListOf<String>()
        val door = door(FakeMenu())
        door.order("Soup", { calls += "first" }, { calls += "problem $it" }).cancel()
        door.order("Soup", { calls += "second" }, { calls += "problem $it" })
        advanceTimeBy(101)
        assertEquals(listOf("second"), calls)
    }

    @Test fun close_ends_everything() = runTest {
        var ended = false
        val endless = flow<MenuState> {
            emit(MenuState.Loading)
            try { awaitCancellation() } finally { ended = true }
        }
        val door = door(FakeMenu(endless))
        door.watch { }
        runCurrent()
        door.close()
        runCurrent()
        assertTrue(ended)
    }

    @Test fun nothing_is_called_before_the_main_thread_has_time() = runTest {
        val seen = mutableListOf<Phase>()
        door(FakeMenu()).watch { seen += it.phase }
        assertTrue(seen.isEmpty(), "the callback ran inside watch()")
        runCurrent()
        assertEquals(listOf(Phase.LOADING), seen)
    }
}
