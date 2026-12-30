package com.androidaccelerator.p11.ch04.doorman

import java.time.Instant

/** Stands between everybody who wants to ring and the one person who hears it. */
class Doorman(private val rules: Rules) {
    private val seen = mutableSetOf<String>()
    private val onScreen = mutableSetOf<String>()
    private val ideasRang = mutableListOf<Instant>()

    fun decide(event: Event, now: Instant): Decision {
        // The order matters: cheap and final answers first, and nothing is counted before it rings.
        if (event.id in seen) return Decision.Drop(Reason.SEEN_BEFORE)
        if (now >= event.expiresAt) return Decision.Drop(Reason.TOO_OLD)

        if (event.kind == Kind.IDEA) {
            val quietEnds = endOfQuietTime(now)
            if (quietEnds != null) {
                // Not marked as seen: it comes back to this method in the morning.
                return if (quietEnds < event.expiresAt) Decision.Later(quietEnds)
                else Decision.Drop(Reason.TOO_OLD)
            }
            ideasRang.removeAll { it <= now - rules.ideasWindow }
            if (ideasRang.size >= rules.ideasAllowed) return Decision.Drop(Reason.TOO_MANY)
            ideasRang += now
        }

        seen += event.id
        val isNew = onScreen.add(event.thread)
        return if (isNew) Decision.Ring else Decision.UpdateQuietly
    }

    /** The user opened or swiped away this notification. The next event may ring again. */
    fun gone(thread: String) {
        onScreen -= thread
    }

    /** The user is in quiet time until the returned moment. Null means: it is daytime. */
    private fun endOfQuietTime(now: Instant): Instant? {
        val local = now.atZone(rules.zone)
        val time = local.toLocalTime()
        val overMidnight = rules.quietFrom > rules.quietUntil
        val quiet = if (overMidnight) time >= rules.quietFrom || time < rules.quietUntil
        else time >= rules.quietFrom && time < rules.quietUntil
        if (!quiet) return null
        val day = if (time < rules.quietUntil) local.toLocalDate() else local.toLocalDate().plusDays(1)
        return day.atTime(rules.quietUntil).atZone(rules.zone).toInstant()
    }
}
