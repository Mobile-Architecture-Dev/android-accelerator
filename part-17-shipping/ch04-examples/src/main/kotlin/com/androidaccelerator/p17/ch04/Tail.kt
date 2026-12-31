package com.androidaccelerator.p17.ch04

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Share of the sessions that we'd lose with a new minimum version. */
fun lostShare(sessionsByVersion: Map<Int, Long>, newMinimum: Int): Double =
    sessionsByVersion.filterKeys { it < newMinimum }.values.sum().toDouble() / sessionsByVersion.values.sum()

/** The highest minimum that costs at most [budget], for example 0.005. */
fun affordableMinimum(sessionsByVersion: Map<Int, Long>, budget: Double): Int =
    sessionsByVersion.keys.sorted().last { lostShare(sessionsByVersion, it) <= budget }

data class Train(val version: String, val cut: LocalDate, val rollout: LocalDate, val full: LocalDate)

/** A timetable: every second Monday a cut, a week of testing, and a week of rollout. */
fun timetable(from: LocalDate, first: Int, trains: Int): List<Train> {
    val monday = from.with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY))
    return List(trains) { n ->
        val cut = monday.plusWeeks(2L * n)
        Train("4.${first + n}", cut, cut.plusDays(8), cut.plusDays(15))
    }
}
