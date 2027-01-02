package com.androidaccelerator.p21.ch11

/** [session] grows with each start of a playback. The server hands it out. */
data class Progress(val film: String, val session: Long, val seconds: Int, val watchedAt: Long)

/** The newest session wins, and not the largest position: maybe somebody started again from the beginning. */
fun merge(a: Progress, b: Progress): Progress =
    if (a.session != b.session) maxOf(a, b, compareBy { it.session }) else maxOf(a, b, compareBy { it.watchedAt })

data class Film(val seconds: Int, val creditsFrom: Int)

enum class Shelf { NOTHING, CONTINUE, NEXT_EPISODE }

fun shelfFor(progress: Progress, film: Film): Shelf = when {
    progress.seconds < 60 -> Shelf.NOTHING
    progress.seconds >= film.creditsFrom -> Shelf.NEXT_EPISODE
    else -> Shelf.CONTINUE
}
