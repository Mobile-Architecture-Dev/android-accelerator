package com.androidaccelerator.p21.ch13.blackbox

enum class Priority { NORMAL, IMPORTANT }

data class Event(val id: String, val name: String, val priority: Priority = Priority.NORMAL)

/** Survives the process. In an SDK: a small file or a database of its own. */
class Disk {
    val events = mutableListOf<Event>()

    /** null: nobody has asked yet. */
    var consent: Boolean? = null
}

enum class Reply { THANKS, LATER, TOO_LARGE }

fun interface Sender {
    fun send(batch: List<Event>): Reply
}

interface Recorder {
    /** How many events were thrown away. Gets reported, because a silent hole is a lie. */
    val dropped: Int

    /** Called from the host's app, maybe on the main thread. Never throws. */
    fun track(event: Event)

    fun setConsent(given: Boolean)

    /** Sends everything that's possible right now. */
    fun flush()
}
