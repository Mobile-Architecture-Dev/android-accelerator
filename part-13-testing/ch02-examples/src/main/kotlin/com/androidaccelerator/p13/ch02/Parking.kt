package com.androidaccelerator.p13.ch02

/** The first half hour is free. Then every started hour costs 2 euros, and a day never more than 15. */
fun parkingFee(minutes: Int): Int {
    require(minutes >= 0) { "Nobody parks for $minutes minutes" }
    if (minutes <= 30) return 0
    val days = minutes / DAY
    val hours = (minutes % DAY + 59) / 60
    return days * 15 + minOf(hours * 2, 15)
}

private const val DAY = 24 * 60
