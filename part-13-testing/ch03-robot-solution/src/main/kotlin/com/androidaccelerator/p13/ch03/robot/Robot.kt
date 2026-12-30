package com.androidaccelerator.p13.ch03.robot

/** Says whether something is still going on that the main queue doesn't know about. */
interface IdlingResource {
    val name: String
    val isIdle: Boolean
}

/** Up when work starts, down when it's done. */
class CountingIdlingResource(override val name: String) : IdlingResource {
    private var running = 0
    override val isIdle get() = running == 0
    fun increment() { running++ }
    fun decrement() { check(--running >= 0) { "$name: finished more often than started" } }
}

class AppNotIdleException(message: String) : RuntimeException(message)

/** A tiny Espresso. It never looks at the screen while the app is still busy. */
class Robot(private val phone: PaperPhone, private val timeoutMs: Long = 60_000) {
    private val resources = mutableListOf<IdlingResource>()

    fun register(resource: IdlingResource) { resources += resource }

    /** Waits until the app is idle, and then looks or taps. */
    fun <T> onScreen(look: () -> T): T {
        waitFor(timeoutMs, "still busy: ") { busy().isEmpty() }
        return look()
    }

    /** Doesn't care about idle. It asks again and again until it's true. */
    fun waitUntil(timeoutMs: Long = 1_000, condition: () -> Boolean) =
        waitFor(timeoutMs, "the condition was never true, ", condition)

    private fun busy(): List<String> = buildList {
        val next = phone.nextDueMs
        if (next != null && next - phone.nowMs < SOON_MS) add("main queue")
        resources.filterNot { it.isIdle }.forEach { add(it.name) }
    }

    private fun waitFor(timeoutMs: Long, problem: String, done: () -> Boolean) {
        val end = phone.nowMs + timeoutMs
        while (!done()) {
            if (phone.nowMs >= end) throw AppNotIdleException("After $timeoutMs ms, $problem${busy()}")
            phone.live()
        }
    }

    private companion object {
        /** A message that's due this soon counts as "now". */
        const val SOON_MS = 15
    }
}
