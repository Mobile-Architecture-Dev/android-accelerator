package com.androidaccelerator.p11.ch03.lighthouse

/** Sends a film so that a stop at any moment costs one piece at most. */
class FilmSender(private val server: FilmServer, private val pieceSize: Int) {

    fun send(filmId: String, film: ByteArray, stop: StopSignal): Outcome {
        // The server knows best. Our own note could be older than the last piece that arrived.
        var sent = server.received(filmId)
        while (sent < film.size) {
            // Ask before every piece. Then the answer to "stop" is never later than one piece.
            if (stop.shouldStop()) return Outcome.Paused(sent, film.size)
            val end = minOf(sent + pieceSize, film.size)
            server.append(filmId, sent, film.copyOfRange(sent, end))
            sent = end
        }
        server.finish(filmId)
        return Outcome.Done
    }
}
