package com.androidaccelerator.p22.ch07

import kotlin.math.abs

/** One interviewer's grade for one recorded interview, from 1 (clear no) to 4 (clear yes). */
data class Grade(val interviewer: String, val recording: String, val score: Int)

data class Habit(val interviewer: String, val comparedToOthers: Double)

/** Who's stricter than the others? Compared are only grades for the same recording. */
fun habits(grades: List<Grade>): List<Habit> {
    val byRecording = grades.groupBy { it.recording }
    return grades.groupBy { it.interviewer }.map { (name, own) ->
        val differences = own.mapNotNull { grade ->
            val others = byRecording.getValue(grade.recording).filter { it.interviewer != name }
            if (others.isEmpty()) null else grade.score - others.map { it.score }.average()
        }
        Habit(name, differences.average())
    }.sortedBy { it.comparedToOthers }
}

/** Which recordings do we have to talk about? Those where the grades are far apart. */
fun worthDiscussing(grades: List<Grade>, atLeast: Int = 2): List<String> =
    grades.groupBy { it.recording }.filterValues { g -> abs(g.maxOf { it.score } - g.minOf { it.score }) >= atLeast }.keys.sorted()
