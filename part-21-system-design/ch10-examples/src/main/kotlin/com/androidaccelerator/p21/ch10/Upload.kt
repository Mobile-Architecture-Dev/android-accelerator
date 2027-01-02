package com.androidaccelerator.p21.ch10

import java.security.MessageDigest

class ConnectionLost : Exception()

/** The server remembers how far each upload has come. That's what makes it resumable. */
interface UploadServer {
    fun knows(hash: String): Boolean
    fun offset(uploadId: String): Int

    /** Appends [bytes] at [offset], and returns the new offset. */
    fun append(uploadId: String, offset: Int, bytes: ByteArray): Int
}

fun sha256(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

enum class Outcome { UPLOADED, ALREADY_THERE, LATER }

/** One run of the worker. Can be called again and again until it's finished. */
fun backUp(photo: ByteArray, server: UploadServer, chunk: Int): Outcome {
    val hash = sha256(photo)
    if (server.knows(hash)) return Outcome.ALREADY_THERE
    return try {
        var offset = server.offset(hash) // ask, and don't remember: the answer may have got lost
        while (offset < photo.size) {
            val end = minOf(offset + chunk, photo.size)
            offset = server.append(hash, offset, photo.copyOfRange(offset, end))
        }
        Outcome.UPLOADED
    } catch (e: ConnectionLost) {
        Outcome.LATER
    }
}
