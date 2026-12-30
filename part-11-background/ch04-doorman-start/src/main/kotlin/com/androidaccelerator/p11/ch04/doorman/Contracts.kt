package com.androidaccelerator.p11.ch04.doorman

import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

enum class Kind { MESSAGE, ORDER, IDEA }

/** One wish to bother the user. */
data class Event(
    val id: String,
    val kind: Kind,
    /** Events with the same thread share one notification, such as one chat or one order. */
    val thread: String,
    val createdAt: Instant,
    /** After this moment nobody cares any more. */
    val expiresAt: Instant = Instant.MAX,
)

sealed interface Decision {
    /** Make a sound and show it. */
    data object Ring : Decision

    /** Change the notification that is already there. No sound. */
    data object UpdateQuietly : Decision

    /** Keep it until this moment. */
    data class Later(val at: Instant) : Decision

    data class Drop(val reason: Reason) : Decision
}

enum class Reason { SEEN_BEFORE, TOO_OLD, TOO_MANY }

data class Rules(
    val zone: ZoneId,
    val quietFrom: LocalTime = LocalTime.of(22, 0),
    val quietUntil: LocalTime = LocalTime.of(8, 0),
    /** How many ideas may ring in this much time. Messages and orders have no limit. */
    val ideasAllowed: Int = 2,
    val ideasWindow: Duration = Duration.ofDays(1),
)
