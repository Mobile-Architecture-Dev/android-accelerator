package com.androidaccelerator.p21.ch10

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BackupTest {
    private class FlakyServer(private val dieAfterBytes: MutableList<Int>, private val loseAnswer: Boolean = false) : UploadServer {
        val files = mutableMapOf<String, ByteArray>()
        var received = 0
        override fun knows(hash: String) = files[hash]?.let { sha256(it) == hash } ?: false
        override fun offset(uploadId: String) = files[uploadId]?.size ?: 0

        override fun append(uploadId: String, offset: Int, bytes: ByteArray): Int {
            check(offset == offset(uploadId)) { "wrong offset" }
            val limit = dieAfterBytes.firstOrNull()
            if (limit != null && received + bytes.size > limit) {
                dieAfterBytes.removeFirst()
                if (loseAnswer) store(uploadId, bytes)
                throw ConnectionLost()
            }
            store(uploadId, bytes)
            return offset(uploadId)
        }

        private fun store(id: String, bytes: ByteArray) {
            received += bytes.size
            files[id] = (files[id] ?: ByteArray(0)) + bytes
        }
    }

    private val photo = ByteArray(10_000) { (it % 251).toByte() }

    @Test fun `three broken connections cost no byte twice`() {
        val server = FlakyServer(mutableListOf(3_000, 5_000, 9_000))
        val outcomes = List(4) { backUp(photo, server, chunk = 1_000) }
        assertEquals(listOf(Outcome.LATER, Outcome.LATER, Outcome.LATER, Outcome.UPLOADED), outcomes)
        assertEquals(10_000, server.received)
        assertContentEquals(photo, server.files.values.single())
    }

    @Test fun `the answer got lost, and the file is still whole`() {
        val server = FlakyServer(mutableListOf(3_000), loseAnswer = true)
        repeat(2) { backUp(photo, server, chunk = 1_000) }
        assertContentEquals(photo, server.files.values.single())
    }

    @Test fun `the same photo from the old phone isn't sent again`() {
        val server = FlakyServer(mutableListOf())
        backUp(photo, server, 1_000)
        assertEquals(Outcome.ALREADY_THERE, backUp(photo.copyOf(), server, 1_000))
        assertEquals(10_000, server.received)
    }

    @Test fun `only safe photos are deleted from the phone`() = assertEquals(
        listOf(1L),
        mayFreeSpace(listOf(Photo(1, State.SAFE), Photo(2, State.UPLOADING), Photo(3, State.SAFE, onPhone = false))),
    )

    @Test fun `videos wait for the charger, unless somebody is waiting for them`() {
        val evening = Phone(charging = false, unmetered = true, batteryLow = false, userIsWaiting = false)
        assertTrue(mayUpload(isVideo = false, evening))
        assertFalse(mayUpload(isVideo = true, evening))
        assertTrue(mayUpload(isVideo = true, evening.copy(charging = true)))
        assertTrue(mayUpload(isVideo = true, evening.copy(unmetered = false, userIsWaiting = true)))
    }
}
