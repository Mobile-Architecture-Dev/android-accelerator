package com.androidaccelerator.p21.ch01

/** The numbers you say aloud in the first ten minutes. Rough on purpose. */
data class FeedUse(val sessionsPerDay: Int, val postsPerSession: Int, val imageKb: Int, val textKb: Int)

fun FeedUse.megabytesPerDay(): Double = sessionsPerDay * postsPerSession * (imageKb + textKb) / 1000.0

/** One photo in memory: width x height x 4 bytes, whatever the file size says. */
fun bitmapMegabytes(width: Int, height: Int): Double = width * height * 4 / 1_000_000.0

/** Requests per second that a habit of your app causes on the server. */
fun requestsPerSecond(activeUsers: Long, everySeconds: Int): Long = activeUsers / everySeconds
