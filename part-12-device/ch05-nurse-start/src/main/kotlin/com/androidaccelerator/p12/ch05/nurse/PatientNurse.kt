package com.androidaccelerator.p12.ch05.nurse

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** Asks one question, waits for the answer, and only then asks the next one. */
class PatientNurse(private val link: Link, private val patience: Duration = 5.seconds) {

    // TODO: start the request, and wait for its answer. What if there are two callers?
    suspend fun ask(request: String): String {
        link.start(request)
        return ""
    }

    /** Called by the system, on any thread. */
    fun onAnswer(value: String) = Unit

    /** Called by the system, on any thread. */
    fun onLost() = Unit
}
