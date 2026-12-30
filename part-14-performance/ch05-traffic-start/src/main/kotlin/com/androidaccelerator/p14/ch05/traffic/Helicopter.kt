package com.androidaccelerator.p14.ch05.traffic

/** Only looks at main, and says "too much traffic". */
class Helicopter : TrafficHelicopter {
    override fun look(dump: String): List<Car> {
        val lines = dump.lines().dropWhile { !it.startsWith("\"main\"") }.drop(1).takeWhile { it.isNotBlank() }
        return listOf(Car("main", 1, "?", lines.filter { "at " in it }.map { it.substringAfter("at ") })) // TODO: the others, states, locks
    }

    override fun diagnose(cars: List<Car>, ours: String) =
        Diagnosis(Cause.BUSY, listOf("main"), cars.first().frames.first()) // TODO: follow the locks, and find our line
}
