package com.androidaccelerator.p12.ch02.frog

/** What Android says about the network. */
data class SystemView(
    val networkId: Long?,
    /** Android has reached the internet through it. */
    val validated: Boolean = false,
    /** A page is waiting where somebody has to sign in. */
    val signInPage: Boolean = false,
)

/** What came out of one of our own requests. */
sealed interface Outcome {
    /** The server answered. A 500 is an answer too. */
    data class Answer(val status: Int, val tookMs: Long) : Outcome
    data object NoAnswer : Outcome
}

enum class Weather { ONLINE, SLOW, OFFLINE, SIGN_IN }

data class Habits(
    val failuresInARow: Int = 3,
    val slowMs: Long = 2_000,
    /** How many answers count for the speed. */
    val memory: Int = 5,
)
