package com.androidaccelerator.p22.ch03

enum class Direction { UP, DOWN }

/** Goes on in one direction as long as somebody wants something there, and then turns around. */
class Elevator(var floor: Int = 0) {
    private val stops = sortedSetOf<Int>()
    var direction = Direction.UP
        private set
    val isIdle get() = stops.isEmpty()

    fun request(target: Int) { stops += target }

    /** One step of the machine: one floor, or opening the doors. Returns true if they open. */
    fun step(): Boolean {
        if (stops.remove(floor)) return true
        if (stops.isEmpty()) return false
        val goesOn = if (direction == Direction.UP) stops.higher(floor) != null else stops.lower(floor) != null
        if (!goesOn) direction = if (direction == Direction.UP) Direction.DOWN else Direction.UP
        floor += if (direction == Direction.UP) 1 else -1
        return false
    }

    fun distanceTo(target: Int): Int = when {
        isIdle -> kotlin.math.abs(target - floor)
        direction == Direction.UP -> if (target >= floor) target - floor else (stops.last() - floor) + (stops.last() - target)
        else -> if (target <= floor) floor - target else (floor - stops.first()) + (target - stops.first())
    }
}

/** Who comes? That's a decision of its own, so it can be replaced. */
fun interface Dispatcher { fun choose(elevators: List<Elevator>, floor: Int): Elevator }

val nearest = Dispatcher { elevators, floor -> elevators.minBy { it.distanceTo(floor) } }

class Building(private val elevators: List<Elevator>, private val dispatcher: Dispatcher = nearest) {
    fun call(floor: Int): Elevator = dispatcher.choose(elevators, floor).also { it.request(floor) }
}
