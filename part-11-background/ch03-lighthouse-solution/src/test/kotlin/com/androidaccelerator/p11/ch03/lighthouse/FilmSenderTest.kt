package com.androidaccelerator.p11.ch03.lighthouse

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class FilmSenderTest {
    private val film = ByteArray(1_000) { it.toByte() }
    private val server = FakeServer()
    private val never = StopSignal { false }

    /** Says stop after this many questions. */
    private fun stopAfter(pieces: Int): StopSignal {
        var asked = 0
        return StopSignal { asked++ >= pieces }
    }

    @Test fun `1 - a film arrives in pieces and in one piece`() {
        assertEquals(Outcome.Done, FilmSender(server, 300).send("storm", film, never))

        assertContentEquals(film, server.bytes("storm"))
        assertEquals(listOf(300, 300, 300, 100), server.pieces)
        assertTrue("storm" in server.finished)
    }

    @Test fun `2 - a stop comes back quickly and says how far we got`() {
        val outcome = FilmSender(server, 300).send("storm", film, stopAfter(2))

        assertEquals(Outcome.Paused(600, 1_000), outcome)
        assertTrue(server.finished.isEmpty())
    }

    @Test fun `3 - the next turn goes on where the last one stopped`() {
        FilmSender(server, 300).send("storm", film, stopAfter(2))
        val outcome = FilmSender(server, 300).send("storm", film, never)

        assertEquals(Outcome.Done, outcome)
        assertEquals(listOf(300, 300, 300, 100), server.pieces)
        assertContentEquals(film, server.bytes("storm"))
    }

    @Test fun `4 - the piece arrived but the answer got lost`() {
        server.loseAnswerOfPiece = 2
        assertFailsWith<IOException> { FilmSender(server, 300).send("storm", film, never) }

        assertEquals(Outcome.Done, FilmSender(server, 300).send("storm", film, never))
        assertContentEquals(film, server.bytes("storm"))
    }

    @Test fun `5 - stopped after the last piece, only the finish is missing`() {
        server.failFinish = true
        assertFailsWith<IOException> { FilmSender(server, 500).send("storm", film, never) }
        server.failFinish = false

        assertEquals(Outcome.Done, FilmSender(server, 500).send("storm", film, never))
        assertEquals(2, server.pieces.size)
        assertTrue("storm" in server.finished)
    }

    @Test fun `6 - stopped before the first piece, nothing is sent`() {
        assertEquals(Outcome.Paused(0, 1_000), FilmSender(server, 300).send("storm", film, stopAfter(0)))
        assertTrue(server.pieces.isEmpty())
    }

    private class FakeServer : FilmServer {
        private val films = mutableMapOf<String, ByteArray>()
        val pieces = mutableListOf<Int>()
        val finished = mutableSetOf<String>()
        var loseAnswerOfPiece = 0
        var failFinish = false

        fun bytes(filmId: String) = films[filmId]

        override fun received(filmId: String) = films[filmId]?.size ?: 0

        override fun append(filmId: String, offset: Int, piece: ByteArray) {
            check(offset == received(filmId)) { "Expected ${received(filmId)} but got $offset" }
            films[filmId] = (films[filmId] ?: ByteArray(0)) + piece
            pieces += piece.size
            if (pieces.size == loseAnswerOfPiece) throw IOException("the answer got lost")
        }

        override fun finish(filmId: String) {
            if (failFinish) throw IOException("no network")
            finished += filmId
        }
    }
}
