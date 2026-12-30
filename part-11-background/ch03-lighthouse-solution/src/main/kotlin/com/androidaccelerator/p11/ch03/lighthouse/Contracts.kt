package com.androidaccelerator.p11.ch03.lighthouse

/** A server that takes a film in pieces and remembers how much it has. */
interface FilmServer {
    /** How many bytes of this film are safe on the server. */
    fun received(filmId: String): Int

    /** Adds a piece. Throws when `offset` is not where the server stopped. */
    fun append(filmId: String, offset: Int, piece: ByteArray)

    /** Tells the server that the film is complete. */
    fun finish(filmId: String)
}

/** The system wants us to stop. In a real app this is onStopJob, onTimeout or isStopped. */
fun interface StopSignal {
    fun shouldStop(): Boolean
}

sealed interface Outcome {
    data object Done : Outcome

    /** Not finished, but nothing is lost. Ask for another turn. */
    data class Paused(val sent: Int, val total: Int) : Outcome
}
