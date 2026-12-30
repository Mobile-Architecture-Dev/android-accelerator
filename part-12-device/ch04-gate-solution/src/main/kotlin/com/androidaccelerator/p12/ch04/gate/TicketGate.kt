package com.androidaccelerator.p12.ch04.gate

/** Stands between the camera and the turnstile. */
class TicketGate(
    private val reader: CodeReader,
    private val rules: GateRules = GateRules(),
    private val onTicket: (String) -> Unit,
) {
    private var candidate: String? = null
    private val seenAt = ArrayDeque<Long>()
    private val lastSeen = mutableMapOf<String, Long>()

    fun onFrame(frame: Frame) {
        try {
            reader.read(frame) { result ->
                // Only here is nobody looking at the picture any more.
                frame.use { result.onSuccess { codes -> look(codes, frame.atMs) } }
            }
        } catch (e: Exception) {
            frame.close() // the reader did not even start, so it will never call back
        }
    }

    private fun look(codes: List<String>, now: Long) {
        // Two tickets in one picture: which one is it? Better to ask again than to guess.
        val code = codes.distinct().singleOrNull() ?: return
        val before = lastSeen[code]
        if (before != null && now - before < rules.awayMs) {
            lastSeen[code] = now // still in front of the camera
            return
        }

        if (code != candidate) { candidate = code; seenAt.clear() }
        seenAt.addLast(now)
        while (now - seenAt.first() > rules.withinMs) seenAt.removeFirst()
        if (seenAt.size < rules.looks) return

        candidate = null
        seenAt.clear()
        lastSeen.values.removeAll { now - it >= rules.awayMs }
        lastSeen[code] = now
        onTicket(code)
    }
}
