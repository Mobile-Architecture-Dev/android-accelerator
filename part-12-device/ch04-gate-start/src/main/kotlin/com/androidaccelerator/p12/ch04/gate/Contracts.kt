package com.androidaccelerator.p12.ch04.gate

/** One picture from the camera. As long as it is not closed, the camera has to wait. */
interface Frame : AutoCloseable {
    val atMs: Long
}

/** Finds codes in a picture. It answers later, and sometimes it fails. */
fun interface CodeReader {
    fun read(frame: Frame, done: (Result<List<String>>) -> Unit)
}

data class GateRules(
    /** A code counts when it was read this many times … */
    val looks: Int = 3,
    /** … within this time. */
    val withinMs: Long = 1_000,
    /** The same ticket is only accepted again when it was out of sight for this long. */
    val awayMs: Long = 3_000,
)
