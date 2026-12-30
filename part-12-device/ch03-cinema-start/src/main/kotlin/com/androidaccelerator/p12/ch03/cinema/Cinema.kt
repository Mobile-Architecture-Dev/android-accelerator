package com.androidaccelerator.p12.ch03.cinema

/** A feed of videos, one per page, and at most [size] projectors. */
class Cinema(
    private val videos: List<String>,
    private val size: Int = 3,
    private val newProjector: () -> Projector,
) {
    /** The finger is still moving. Nothing is loaded for pages that only fly by. */
    fun onScrollStarted() = Unit

    // TODO: play this page, and have the neighbors ready.
    fun onSettled(page: Int) = Unit

    /** The phone needs memory. Only the film that is running stays. */
    fun onLowMemory() = Unit

    fun close() = Unit
}
