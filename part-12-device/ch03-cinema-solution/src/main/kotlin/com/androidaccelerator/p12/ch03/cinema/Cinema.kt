package com.androidaccelerator.p12.ch03.cinema

/** A feed of videos, one per page, and at most [size] projectors. */
class Cinema(
    private val videos: List<String>,
    private val size: Int = 3,
    private val newProjector: () -> Projector,
) {
    private val loaded = mutableMapOf<Int, Projector>() // page -> projector
    private val idle = ArrayDeque<Projector>()
    private var playing: Int? = null

    /** The finger is still moving. Nothing is loaded for pages that only fly by. */
    fun onScrollStarted() {
        playing?.let { loaded[it]?.pause() }
        playing = null
    }

    fun onSettled(page: Int) {
        // The page itself first, then where people usually go, then the way back.
        val wanted = listOf(page, page + 1, page - 1).filter { it in videos.indices }.take(size)
        if (playing != page) onScrollStarted()

        (loaded.keys - wanted.toSet()).forEach { idle.addLast(loaded.remove(it)!!) }
        for (next in wanted) {
            loaded.getOrPut(next) { (idle.removeFirstOrNull() ?: newProjector()).apply { load(videos[next]) } }
            if (next == page && playing != page) {
                loaded.getValue(page).play()
                playing = page
            }
        }
    }

    /** The phone needs memory. Only the film that is running stays. */
    fun onLowMemory() {
        (loaded.keys - setOfNotNull(playing)).forEach { loaded.remove(it)!!.release() }
        idle.forEach { it.release() }
        idle.clear()
    }

    fun close() {
        playing = null
        onLowMemory()
    }
}
