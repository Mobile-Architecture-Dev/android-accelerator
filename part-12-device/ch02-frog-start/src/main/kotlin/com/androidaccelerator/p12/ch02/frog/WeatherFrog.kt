package com.androidaccelerator.p12.ch02.frog

/** Sits on a ladder and says how the network is. It trusts experience more than forecasts. */
class WeatherFrog(private val habits: Habits = Habits()) {

    // TODO: combine what the system says with what really happened.
    val weather: Weather get() = TODO("Look out of the window")

    fun onSystem(view: SystemView) = Unit

    /** [networkId] is the network on which the request was started. */
    fun onOutcome(networkId: Long, outcome: Outcome) = Unit
}
