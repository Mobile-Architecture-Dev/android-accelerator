package com.androidaccelerator.p06.ch02.pizza

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** The rules of the order. Knows nothing about buttons. */
@Stable
class PizzaState(count: Int = 1, toppings: Set<Topping> = emptySet()) {
    var count by mutableIntStateOf(count)
        private set
    var toppings by mutableStateOf(toppings)               // a read-only set: each change is a new one
        private set

    /** Calculated from the two above. There's nothing to keep in sync. */
    val total get() = count * (BASE_PRICE + toppings.sumOf { it.price })

    fun changeCount(by: Int) { count = (count + by).coerceIn(1, MAX_COUNT) }
    fun toggle(topping: Topping) { toppings = if (topping in toppings) toppings - topping else toppings + topping }

    companion object {
        val Saver: Saver<PizzaState, Any> = listSaver(
            save = { listOf(it.count) + it.toppings.map(Topping::name) },
            restore = { saved -> PizzaState(saved[0] as Int, saved.drop(1).map { Topping.valueOf(it as String) }.toSet()) },
        )
    }
}

@Composable
fun rememberPizzaState() = rememberSaveable(saver = PizzaState.Saver) { PizzaState() }
