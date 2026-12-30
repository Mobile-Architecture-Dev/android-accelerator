package com.androidaccelerator.p15.ch06.consent

enum class Purpose { ANALYTICS, ADS, CRASH_REPORTS }

/** A library that somebody else wrote. Its first network request leaves in [start]. */
interface Sdk {
    val name: String
    val purpose: Purpose
    fun start()
    fun stop()
    /** Deletes what it has stored on this phone. */
    fun forget()
}

/** What the person decided, and about which text. Null isn't "yes". */
data class Decision(val granted: Set<Purpose>, val textVersion: Int, val atMs: Long)

interface ConsentStore { var decision: Decision? }

interface ConsentGate {
    /** At every start of the app. */
    fun onAppStart()
    /** The person has chosen something, for the first time or again in the settings. */
    fun onDecision(granted: Set<Purpose>, nowMs: Long)
    /** From our remote config: these SDKs misbehave. */
    fun onKillList(names: Set<String>)
    /** Is it time to show the dialog? */
    fun mustAsk(): Boolean
}
