package com.androidaccelerator.p20.ch02

/** All values are hours per developer and week. Measured in your team, and not copied from a slide. */
data class Week(
    val writingSaved: Double,
    val extraReview: Double,
    val extraRework: Double,
    val toolCare: Double,
)

fun Week.netHours(): Double = writingSaved - extraReview - extraRework - toolCare

data class Delivery(val changesPerWeek: Double, val changeFailPercent: Double, val reviewHours: Double)

enum class Course { EXPAND, FIX_THE_BOTTLENECK, PAUSE }

/** More changes are only good news if they don't break more, and if somebody still reads them. */
fun course(before: Delivery, after: Delivery): Course = when {
    after.changeFailPercent > before.changeFailPercent * 1.25 -> Course.PAUSE
    after.reviewHours > before.reviewHours * 1.5 -> Course.FIX_THE_BOTTLENECK
    after.changesPerWeek > before.changesPerWeek -> Course.EXPAND
    else -> Course.FIX_THE_BOTTLENECK
}
