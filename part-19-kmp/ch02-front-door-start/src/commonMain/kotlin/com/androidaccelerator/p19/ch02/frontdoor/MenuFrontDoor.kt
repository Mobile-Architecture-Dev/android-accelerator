package com.androidaccelerator.p19.ch02.frontdoor

import kotlinx.coroutines.CoroutineDispatcher

fun interface Cancellable {
    fun cancel()
}

enum class Problem { NO_NETWORK, SOLD_OUT, UNKNOWN }

enum class Phase { LOADING, CONTENT, FAILED }

/** One flat class instead of a sealed family. Swift can read all of it without a cast. */
data class MenuSnapshot(val phase: Phase, val dishes: List<Dish>, val problem: Problem?)

/** The front door for Swift: no suspend, no Flow, no sealed types, and no exceptions. */
class MenuFrontDoor(private val menu: Menu, private val main: CoroutineDispatcher) {
    // TODO 1: a scope of your own. One failed job must not end the others.

    /** TODO 2: turn each state into a snapshot, and deliver it on [main]. */
    fun watch(onEach: (MenuSnapshot) -> Unit): Cancellable = Cancellable { }

    /** TODO 3: exactly one of the two callbacks runs, on [main]. After a cancel, neither does. */
    fun order(dish: String, onSuccess: (Int) -> Unit, onProblem: (Problem) -> Unit): Cancellable = Cancellable { }

    /** TODO 4: end everything. */
    fun close() {}
}
