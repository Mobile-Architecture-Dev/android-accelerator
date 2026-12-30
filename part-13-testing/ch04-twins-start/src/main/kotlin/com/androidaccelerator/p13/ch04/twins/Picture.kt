package com.androidaccelerator.p13.ch04.twins

/** Colors as 0xRRGGBB, row by row. */
class Picture(val width: Int, val height: Int, val pixels: IntArray) {
    constructor(width: Int, height: Int, color: Int) : this(width, height, IntArray(width * height) { color })

    init { require(pixels.size == width * height) }

    operator fun get(x: Int, y: Int) = pixels[y * width + x]
    fun copy() = Picture(width, height, pixels.copyOf())

    fun paint(box: Box, color: Int) = apply {
        for (y in box.top..box.bottom) for (x in box.left..box.right) pixels[y * width + x] = color
    }
}

/** All four edges belong to the box. */
data class Box(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    fun contains(x: Int, y: Int) = x in left..right && y in top..bottom
}

data class Rules(
    /** Red, green, and blue may each be off by this much. */
    val colorTolerance: Int = 8,
    /** This share of the pixels may be different, if they're scattered. */
    val maxShare: Double = 0.001,
    /** This many different pixels may touch each other. */
    val maxSpot: Int = 4,
    /** Here, nobody looks: a clock, a map, an ad. */
    val ignore: List<Box> = emptyList(),
)

sealed interface Verdict {
    data object Same : Verdict
    data object NoGolden : Verdict
    data class WrongSize(val expected: String, val actual: String) : Verdict
    /** [box] is the area around the largest spot. */
    data class Different(val share: Double, val box: Box) : Verdict
}
