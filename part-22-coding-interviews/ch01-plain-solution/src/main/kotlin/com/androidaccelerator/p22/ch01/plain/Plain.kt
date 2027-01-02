package com.androidaccelerator.p22.ch01.plain

import java.util.PriorityQueue

/** Children first, and then me: I stay if I match, or if one of them stayed. O(n) */
fun search(comments: List<Comment>, word: String): List<Comment> = comments.mapNotNull { comment ->
    val replies = search(comment.replies, word)
    if (replies.isNotEmpty() || comment.text.contains(word, ignoreCase = true)) comment.copy(replies = replies) else null
}

/** One list, sorted, and a finger on the end of the busy time so far. O(n log n) */
fun freeFor(calendars: List<List<IntRange>>, day: IntRange, minutes: Int): List<IntRange> {
    val free = mutableListOf<IntRange>()
    var freeFrom = day.first
    for (busy in calendars.flatten().sortedBy { it.first }) {
        val until = minOf(busy.first, day.last)
        if (until - freeFrom >= minutes) free += freeFrom..until
        freeFrom = maxOf(freeFrom, busy.last) // 👈 never back
    }
    if (day.last - freeFrom >= minutes) free += freeFrom..day.last
    return free
}

/** A window and a counter that always agree. play: O(1) on average. top: O(tracks * log k) */
class Charts(private val windowMillis: Long) {
    private val window = ArrayDeque<Pair<Long, String>>()
    private val counts = HashMap<String, Int>()

    fun play(track: String, now: Long) {
        forgetOld(now)
        window.addLast(now to track)
        counts[track] = (counts[track] ?: 0) + 1
    }

    fun top(k: Int, now: Long): List<String> {
        forgetOld(now)
        val best = PriorityQueue(compareBy<Map.Entry<String, Int>> { it.value }.thenByDescending { it.key })
        for (entry in counts) {
            best += entry
            if (best.size > k) best.poll()
        }
        return generateSequence { best.poll()?.key }.toList().asReversed()
    }

    private fun forgetOld(now: Long) {
        while (window.isNotEmpty() && window.first().first <= now - windowMillis) {
            val (_, track) = window.removeFirst()
            val left = counts.getValue(track) - 1
            if (left == 0) counts.remove(track) else counts[track] = left // 👈 or the map grows forever
        }
    }
}
