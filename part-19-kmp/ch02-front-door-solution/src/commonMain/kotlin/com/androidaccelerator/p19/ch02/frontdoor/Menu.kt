package com.androidaccelerator.p19.ch02.frontdoor

import kotlinx.coroutines.flow.Flow

data class Dish(val name: String, val cents: Long)

sealed interface MenuState {
    data object Loading : MenuState
    data class Content(val dishes: List<Dish>) : MenuState
    data class Failed(val cause: Throwable) : MenuState
}

class NoNetworkException : Exception("no network")
class SoldOutException(val dish: String) : Exception("$dish is sold out")

/** The shared code, as Kotlin likes it. */
interface Menu {
    val state: Flow<MenuState>
    suspend fun order(dish: String): Int
}
