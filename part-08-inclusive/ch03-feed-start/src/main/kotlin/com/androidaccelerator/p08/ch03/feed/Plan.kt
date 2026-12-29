package com.androidaccelerator.p08.ch03.feed

/** What the feed may do under these conditions. One place for all decisions. */
data class Plan(val imageWidth: Int, val preload: Int, val autoplay: Boolean)

fun plan(conditions: Conditions, columnWidth: Int) = Plan(imageWidth = 4000, preload = 20, autoplay = true)
