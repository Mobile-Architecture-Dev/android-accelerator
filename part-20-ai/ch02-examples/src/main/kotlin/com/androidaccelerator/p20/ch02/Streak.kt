package com.androidaccelerator.p20.ch02

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/** Version 1: looks right, reads well, and has a test that passes. */
fun streakDraft(visits: List<Instant>, now: Instant): Int {
    val days = visits.map { it.atZone(ZoneOffset.UTC).toLocalDate() }.distinct().sortedDescending()
    var expected = now.atZone(ZoneOffset.UTC).toLocalDate()
    var streak = 0
    for (day in days) {
        if (day != expected) break
        streak++
        expected = expected.minusDays(1)
    }
    return streak
}

/** Version 2, after the review: whose midnight is it? And does today already count as missed? */
fun streak(visits: List<Instant>, now: Instant, zone: ZoneId): Int {
    val days: Set<LocalDate> = visits.mapTo(mutableSetOf()) { it.atZone(zone).toLocalDate() }
    val today = now.atZone(zone).toLocalDate()
    val start = if (today in days) today else today.minusDays(1)
    return generateSequence(start) { it.minusDays(1) }.takeWhile { it in days }.count()
}
