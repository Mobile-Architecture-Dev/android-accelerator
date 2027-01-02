package com.androidaccelerator.p22.ch06.gauntlet.pr13

import java.time.Instant
import java.time.ZoneId

/**
 * PR 13: "Shows 'Today' if the order is from today. Without a date library, only a little math."
 */
fun isToday(orderedAt: Instant, now: Instant, zone: ZoneId): Boolean {
    val day = 24 * 60 * 60 * 1000L
    return orderedAt.toEpochMilli() / day == now.toEpochMilli() / day
}
