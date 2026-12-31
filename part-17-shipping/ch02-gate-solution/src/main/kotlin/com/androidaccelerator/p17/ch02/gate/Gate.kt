package com.androidaccelerator.p17.ch02.gate

/** From our server. Changing it needs no release. */
data class Policy(val minVersion: Int, val recommendedVersion: Int)

data class Situation(
    val installed: Int,
    /** Null: we've never received one, for example at the first start without a network. */
    val policy: Policy?,
    /** What the store has for *this* phone. Null: we don't know. */
    val storeOffers: Int?,
    /** The person is paying at the moment, or on a call. */
    val busy: Boolean = false,
    val daysSinceLastAsked: Int? = null,
)

sealed interface Decision {
    data object Open : Decision
    /** A small, polite hint. "Later" is allowed. */
    data object Suggest : Decision
    /** Full screen. The app can't be used any more. */
    data object Block : Decision
    /** Reading works, and everything that the server still understands. With an explanation. */
    data object Limited : Decision
}

const val ASK_AGAIN_AFTER_DAYS = 7

fun interface Gate { fun decide(now: Situation): Decision }
