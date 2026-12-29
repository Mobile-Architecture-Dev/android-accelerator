package com.androidaccelerator.p08.ch03

/** What a picture costs in memory. The size of the file doesn't matter here. */
fun bitmapBytes(width: Int, height: Int, bytesPerPixel: Int = 4): Long = width.toLong() * height * bytesPerPixel

/** Seconds until the last byte is there, without the waiting before the first one. */
fun transferSeconds(bytes: Long, kbps: Int): Double = bytes * 8 / 1_000.0 / kbps
