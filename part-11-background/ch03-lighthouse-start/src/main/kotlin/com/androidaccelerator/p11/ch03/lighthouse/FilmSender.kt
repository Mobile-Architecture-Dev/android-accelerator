package com.androidaccelerator.p11.ch03.lighthouse

/** Works well at the office. At the lighthouse the network lasts four minutes. */
class FilmSender(private val server: FilmServer, private val pieceSize: Int) {

    // TODO: go on where the server stopped, and listen to the stop signal between pieces.
    fun send(filmId: String, film: ByteArray, stop: StopSignal): Outcome {
        server.append(filmId, 0, film)
        server.finish(filmId)
        return Outcome.Done
    }
}
