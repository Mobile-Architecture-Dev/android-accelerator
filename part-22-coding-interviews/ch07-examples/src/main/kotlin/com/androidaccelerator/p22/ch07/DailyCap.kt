package com.androidaccelerator.p22.ch07

/**
 * The question to the assistant: "A power bank costs 100 cents per started half hour,
 * but never more than 600 per day. Write a function."
 */
fun draftPrice(minutes: Int): Int = minOf((minutes + 29) / 30 * 100, 600)

/** After asking "and what if somebody keeps it for two days?" */
fun price(minutes: Int): Int {
    val fullDays = minutes / DAY
    return fullDays * 600 + minOf((minutes % DAY + 29) / 30 * 100, 600)
}

private const val DAY = 24 * 60
