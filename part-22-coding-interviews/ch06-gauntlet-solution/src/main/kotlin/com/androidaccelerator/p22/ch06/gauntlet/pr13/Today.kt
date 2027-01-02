package com.androidaccelerator.p22.ch06.gauntlet.pr13

import java.time.Instant
import java.time.ZoneId

/**
 * PR 13: "Shows 'Today' if the order is from today. Without a date library, only a little math."
 */
fun isToday(orderedAt: Instant, now: Instant, zone: ZoneId): Boolean =
    orderedAt.atZone(zone).toLocalDate() == now.atZone(zone).toLocalDate() // 👈 a day is a day somewhere
