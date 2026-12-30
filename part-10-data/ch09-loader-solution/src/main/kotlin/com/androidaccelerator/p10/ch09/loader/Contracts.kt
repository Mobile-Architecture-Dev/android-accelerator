package com.androidaccelerator.p10.ch09.loader

/** A decoded picture. Four bytes per pixel, like ARGB_8888. */
data class Picture(val url: String, val width: Int, val height: Int) { val bytes: Long get() = 4L * width * height }

/** [width] and [height] of the view, not of the file. */
data class ImageRequest(val url: String, val width: Int, val height: Int)

fun interface Network { suspend fun fetch(url: String): ByteArray }

interface Decoder {
    /** Reads only the header (inJustDecodeBounds). */
    fun size(file: ByteArray): Pair<Int, Int>
    /** Slow. [sampleSize] 4 → a quarter of the width and of the height. */
    fun decode(url: String, file: ByteArray, sampleSize: Int): Picture
}

/** Something that shows a picture, and gets reused while scrolling. */
interface Slot { fun show(picture: Picture?) }
