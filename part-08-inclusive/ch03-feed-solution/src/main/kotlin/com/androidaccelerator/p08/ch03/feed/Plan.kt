package com.androidaccelerator.p08.ch03.feed

/** What the feed may do under these conditions. One place for all decisions. */
data class Plan(val imageWidth: Int, val preload: Int, val autoplay: Boolean)

fun plan(conditions: Conditions, columnWidth: Int): Plan = with(conditions) {
    val careful = metered || dataSaver
    Plan(
        imageWidth = if (dataSaver || basicPhone) columnWidth / 2 else columnWidth, // never more than you can see
        preload = when { dataSaver -> 0; careful || basicPhone -> 3; else -> 10 },
        autoplay = !careful && !basicPhone,
    )
}
