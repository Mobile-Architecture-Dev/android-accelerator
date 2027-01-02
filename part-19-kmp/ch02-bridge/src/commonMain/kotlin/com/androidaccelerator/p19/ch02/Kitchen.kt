package com.androidaccelerator.p19.ch02

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.coroutines.cancellation.CancellationException

sealed interface OrderState {
    data object Waiting : OrderState
    data class Cooking(val minutesLeft: Int) : OrderState
    data class Ready(val table: Int?) : OrderState
}

class SoldOutException(val dish: String) : Exception("$dish is sold out")

class Kitchen {
    fun order(dish: String, count: Int = 1): String = "$count x $dish"

    fun track(dish: String): Flow<OrderState> = flow {
        emit(OrderState.Waiting)
        for (left in 2 downTo 1) {
            delay(20)
            emit(OrderState.Cooking(left))
        }
        emit(OrderState.Ready(table = 7))
    }

    /** Swift gets an error that it can catch. */
    @Throws(SoldOutException::class, CancellationException::class)
    suspend fun cook(dish: String): String {
        delay(20)
        if (dish == "Cake") throw SoldOutException(dish)
        return "$dish, hot"
    }

    /** No @Throws: from Swift, this ends the app. */
    fun taste(dish: String): String = throw SoldOutException(dish)
}
