package com.androidaccelerator.p12.ch03

/** One quality of the same film. Like in a playlist: bits per second and height. */
data class Quality(val bitrate: Int, val height: Int)

/**
 * The idea behind ExoPlayer's AdaptiveTrackSelection, without the special cases.
 * The numbers are its defaults (Media3 1.11).
 */
class QualityChooser(qualities: List<Quality>) {
    private val best = qualities.sortedByDescending { it.bitrate }
    var current: Quality? = null
        private set

    fun choose(measuredBitsPerSecond: Long, bufferedMs: Long): Quality {
        val affordable = (measuredBitsPerSecond * 0.7).toLong() // never spend everything
        val ideal = best.firstOrNull { it.bitrate <= affordable } ?: best.last()
        val now = current
        val next = when {
            now == null -> ideal
            // Better, but the buffer is thin: do not risk a stall for prettier pictures.
            ideal.bitrate > now.bitrate && bufferedMs < 10_000 -> now
            // Worse, but there is plenty in the buffer: maybe it gets better by itself.
            ideal.bitrate < now.bitrate && bufferedMs >= 25_000 -> now
            else -> ideal
        }
        current = next
        return next
    }
}
