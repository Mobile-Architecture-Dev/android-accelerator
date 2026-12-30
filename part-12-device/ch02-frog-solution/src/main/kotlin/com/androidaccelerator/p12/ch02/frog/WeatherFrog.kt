package com.androidaccelerator.p12.ch02.frog

/** Sits on a ladder and says how the network is. It trusts experience more than forecasts. */
class WeatherFrog(private val habits: Habits = Habits()) {
    private var system = SystemView(networkId = null)
    private var failures = 0
    private val answers = ArrayDeque<Long>()

    val weather: Weather
        get() = when {
            system.networkId == null -> Weather.OFFLINE
            failures >= habits.failuresInARow -> if (system.signInPage) Weather.SIGN_IN else Weather.OFFLINE
            // Our own server answered a moment ago. That beats every opinion of the system.
            answers.isNotEmpty() -> if (typicalMs() > habits.slowMs) Weather.SLOW else Weather.ONLINE
            system.signInPage -> Weather.SIGN_IN
            system.validated -> Weather.ONLINE
            else -> Weather.OFFLINE
        }

    fun onSystem(view: SystemView) {
        // Experience with the old network says nothing about the new one.
        if (view.networkId != system.networkId) { failures = 0; answers.clear() }
        system = view
    }

    /** [networkId] is the network on which the request was started. */
    fun onOutcome(networkId: Long, outcome: Outcome) {
        if (networkId != system.networkId) return
        when (outcome) {
            Outcome.NoAnswer -> failures++
            is Outcome.Answer -> {
                failures = 0
                answers.addLast(outcome.tookMs)
                if (answers.size > habits.memory) answers.removeFirst()
            }
        }
    }

    /** The middle one, so that a single slow answer does not decide. */
    private fun typicalMs(): Long = answers.sorted()[answers.size / 2]
}
