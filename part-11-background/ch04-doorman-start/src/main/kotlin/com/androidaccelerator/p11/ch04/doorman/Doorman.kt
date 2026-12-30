package com.androidaccelerator.p11.ch04.doorman

import java.time.Instant

/** On the first day this doorman lets everybody in. The neighbours are not happy. */
class Doorman(private val rules: Rules) {

    // TODO: doubles, old news, quiet hours, a limit for ideas, and one ring for each thread.
    fun decide(event: Event, now: Instant): Decision = Decision.Ring

    /** The user opened or swiped away this notification. The next event may ring again. */
    fun gone(thread: String) {
        // TODO
    }
}
