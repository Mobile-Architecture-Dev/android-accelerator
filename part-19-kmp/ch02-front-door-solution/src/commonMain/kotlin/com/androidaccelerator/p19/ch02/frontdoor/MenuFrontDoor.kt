package com.androidaccelerator.p19.ch02.frontdoor

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

fun interface Cancellable {
    fun cancel()
}

enum class Problem { NO_NETWORK, SOLD_OUT, UNKNOWN }

enum class Phase { LOADING, CONTENT, FAILED }

/** One flat class instead of a sealed family. Swift can read all of it without a cast. */
data class MenuSnapshot(val phase: Phase, val dishes: List<Dish>, val problem: Problem?)

/** The front door for Swift: no suspend, no Flow, no sealed types, and no exceptions. */
class MenuFrontDoor(private val menu: Menu, main: CoroutineDispatcher) {
    private val scope = CoroutineScope(SupervisorJob() + main)

    fun watch(onEach: (MenuSnapshot) -> Unit): Cancellable {
        val job = menu.state
            .catch { emit(MenuState.Failed(it)) }
            .map { it.toSnapshot() }
            .onEach { onEach(it) }
            .launchIn(scope)
        return Cancellable { job.cancel() }
    }

    fun order(dish: String, onSuccess: (Int) -> Unit, onProblem: (Problem) -> Unit): Cancellable {
        val job = scope.launch {
            val minutes = try {
                menu.order(dish)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onProblem(e.toProblem())
                return@launch
            }
            onSuccess(minutes)
        }
        return Cancellable { job.cancel() }
    }

    fun close() = scope.cancel()
}

private fun MenuState.toSnapshot() = when (this) {
    MenuState.Loading -> MenuSnapshot(Phase.LOADING, emptyList(), null)
    is MenuState.Content -> MenuSnapshot(Phase.CONTENT, dishes, null)
    is MenuState.Failed -> MenuSnapshot(Phase.FAILED, emptyList(), cause.toProblem())
}

private fun Throwable.toProblem() = when (this) {
    is NoNetworkException -> Problem.NO_NETWORK
    is SoldOutException -> Problem.SOLD_OUT
    else -> Problem.UNKNOWN
}
