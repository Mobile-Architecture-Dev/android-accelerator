package com.androidaccelerator.p10.ch10

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** "When did it happen?" is an Instant. "On which day?" needs a place, too. */
fun dayOf(moment: Instant, zone: ZoneId): LocalDate = moment.atZone(zone).toLocalDate()

/** The bill is due on a *day*, and that day ends somewhere. */
fun lastMoment(due: LocalDate, zone: ZoneId): Instant = due.plusDays(1).atStartOfDay(zone).toInstant().minusNanos(1)

/** Always from the first date: Jan 31, Feb 28, Mar 31. Adding month by month sticks at the 28th. */
fun payday(first: LocalDate, months: Long): LocalDate = first.plusMonths(months)

/** An alarm for "every day at 8" has to survive the night when the clocks change. */
fun nextReminder(now: Instant, at: LocalTime, zone: ZoneId): Instant {
    val today = now.atZone(zone).toLocalDate().atTime(at).atZone(zone).toInstant()
    return if (today > now) today else now.atZone(zone).toLocalDate().plusDays(1).atTime(at).atZone(zone).toInstant()
}
