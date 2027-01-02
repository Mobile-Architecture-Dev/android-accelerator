package com.androidaccelerator.p22.ch01.plain

// Write the three functions in a plain editor first. No autocomplete, 20 minutes each.
// Then paste them in here, count the compile errors, and only then run the tests.

/**
 * 1. Search in a comment thread. Keep every comment whose text contains [word] (ignoring case),
 * and everybody above it, so that one can see what it was an answer to. The order stays the same.
 */
fun search(comments: List<Comment>, word: String): List<Comment> = TODO()

/**
 * 2. When do all of us have time? Each person has busy times in minutes of the day, unsorted,
 * and they may overlap. `9*60..10*60` means busy from 9:00, and free again at 10:00.
 * Return the gaps within [day] that are at least [minutes] long.
 */
fun freeFor(calendars: List<List<IntRange>>, day: IntRange, minutes: Int): List<IntRange> = TODO()

/**
 * 3. The charts of the last hour. Plays arrive in order of time.
 * [top] returns the k most played tracks within the last [windowMillis]. With a tie: by name.
 * A play that's exactly [windowMillis] old doesn't count any more.
 */
class Charts(private val windowMillis: Long) {
    fun play(track: String, now: Long): Unit = TODO()
    fun top(k: Int, now: Long): List<String> = TODO()
}
