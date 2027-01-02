package com.androidaccelerator.p21.ch03

/** Counts a post as seen after one second with at least half of it on the screen. And only once. */
class SeenTracker(private val report: (String) -> Unit) {
    private val since = mutableMapOf<String, Long>()
    private val reported = mutableSetOf<String>()

    fun onFrame(visibleShare: Map<String, Double>, nowMillis: Long) {
        val enough = visibleShare.filterValues { it >= 0.5 }.keys
        since.keys.retainAll(enough)
        for (id in enough) {
            val start = since.getOrPut(id) { nowMillis }
            if (nowMillis - start >= 1_000 && reported.add(id)) report(id)
        }
    }
}
