package com.androidaccelerator.p10.ch05

data class Numbered(val seq: Long, val text: String)

/** Puts messages in order, throws out doubles, and says from where something is missing. */
class Inbox(private var last: Long = 0) {
    private val waiting = sortedMapOf<Long, Numbered>()

    fun receive(message: Numbered): List<Numbered> {
        if (message.seq <= last) return emptyList()  // seen it already
        waiting[message.seq] = message
        return buildList { while (true) add(waiting.remove(last + 1)?.also { last++ } ?: break) }
    }

    /** Not null: "please send again, starting after this one". */
    fun gapAfter(): Long? = last.takeIf { waiting.isNotEmpty() }
}
