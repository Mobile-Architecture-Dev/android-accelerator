package com.androidaccelerator.p13.ch04.twins

import kotlin.math.abs

/** Compares a new screenshot with the approved one. */
class Differ(private val rules: Rules = Rules()) {

    fun compare(golden: Picture?, actual: Picture): Verdict {
        if (golden == null) return Verdict.NoGolden
        if (golden.width != actual.width || golden.height != actual.height) {
            return Verdict.WrongSize("${golden.width}x${golden.height}", "${actual.width}x${actual.height}")
        }
        val different = BooleanArray(golden.pixels.size) { i ->
            val x = i % golden.width
            val y = i / golden.width
            rules.ignore.none { it.contains(x, y) } && !alike(golden[x, y], actual[x, y])
        }
        val share = different.count { it }.toDouble() / different.size
        val largest = spots(different, golden.width).maxByOrNull { it.size } ?: return Verdict.Same
        if (share <= rules.maxShare && largest.size <= rules.maxSpot) return Verdict.Same
        return Verdict.Different(share, largest.box(golden.width))
    }

    private fun alike(a: Int, b: Int) = listOf(16, 8, 0).all { shift ->
        abs((a shr shift and 0xFF) - (b shr shift and 0xFF)) <= rules.colorTolerance
    }

    /** Different pixels that touch each other belong to one spot. */
    private fun spots(different: BooleanArray, width: Int): List<List<Int>> {
        val open = different.copyOf()
        return open.indices.mapNotNull { start ->
            if (!open[start]) return@mapNotNull null
            open[start] = false
            val spot = mutableListOf(start)
            var next = 0
            while (next < spot.size) {
                val i = spot[next++]
                val neighbors = listOfNotNull(
                    (i - 1).takeIf { i % width > 0 }, (i + 1).takeIf { i % width < width - 1 }, i - width, i + width,
                )
                for (n in neighbors) if (n in open.indices && open[n]) { open[n] = false; spot += n }
            }
            spot
        }
    }

    private fun List<Int>.box(width: Int) =
        Box(minOf { it % width }, minOf { it / width }, maxOf { it % width }, maxOf { it / width })
}
