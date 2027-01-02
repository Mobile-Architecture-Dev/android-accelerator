package com.androidaccelerator.p21.ch13

data class Queue(val events: Int, val bytes: Int, val oldestAgeMillis: Long, val hasUrgent: Boolean)
data class Moment(val online: Boolean, val metered: Boolean, val radioAwake: Boolean, val goingToBackground: Boolean)

/** When to send. Each reason has a name, so that it can be measured. */
fun flushReason(queue: Queue, now: Moment): String? = when {
    queue.events == 0 || !now.online -> null
    queue.hasUrgent -> "urgent"
    now.goingToBackground -> "background"
    queue.events >= 50 || queue.bytes >= 64_000 -> "full"
    now.radioAwake && queue.events >= 10 -> "ride along"
    queue.oldestAgeMillis >= (if (now.metered) 120_000 else 30_000) -> "old"
    else -> null
}
