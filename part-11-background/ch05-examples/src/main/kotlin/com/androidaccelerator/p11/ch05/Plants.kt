package com.androidaccelerator.p11.ch05

import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet

data class Plant(val id: String, val name: String, val everyDays: Int, val lastWater: LocalDate) {
    fun isThirsty(today: LocalDate): Boolean = !lastWater.plusDays(everyDays.toLong()).isAfter(today)
}

/** One source of truth for the app, the widget, the tile and the assistant. */
object Plants {
    private val state = MutableStateFlow<Map<String, Plant>>(emptyMap())

    /** Whoever draws plants listens to this. Then nobody has to be told about a change. */
    val all: StateFlow<Map<String, Plant>> = state.asStateFlow()

    fun put(plant: Plant) = state.update { it + (plant.id to plant) }

    fun thirsty(today: LocalDate): List<Plant> = state.value.values.filter { it.isThirsty(today) }

    fun water(id: String, day: LocalDate): Plant? =
        state.updateAndGet { plants ->
            val plant = plants[id] ?: return null
            plants + (id to plant.copy(lastWater = day))
        }[id]

    fun clear() = state.update { emptyMap() }
}
