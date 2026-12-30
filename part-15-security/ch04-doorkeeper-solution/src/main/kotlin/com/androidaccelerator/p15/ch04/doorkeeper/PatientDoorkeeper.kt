package com.androidaccelerator.p15.ch04.doorkeeper

class PatientDoorkeeper(private val ourPackage: String, private val maxAgeMs: Long = 120_000) : Doorkeeper {
    private val seen = mutableMapOf<Verdict, Long>()

    override fun decide(request: Request, verdict: Verdict?, nowMs: Long): Answer {
        if (verdict == null) return doubtful(request, "no verdict")

        // 1. Does this ticket belong to this request at all? If not, the rest of it means nothing.
        if (verdict.packageName != ourPackage) return Answer.Refuse("ticket for another app")
        if (verdict.requestHash != request.hash) return Answer.Refuse("ticket for another request")
        if (nowMs - verdict.timestampMs !in 0..maxAgeMs) return Answer.Refuse("ticket too old")
        if (!firstTime(verdict, nowMs)) return Answer.Refuse("ticket already used")

        // 2. Only now: what does it say?
        return when {
            verdict.app == "UNRECOGNIZED_VERSION" -> Answer.Refuse("not our app")
            verdict.app != "PLAY_RECOGNIZED" -> doubtful(request, "app not evaluated")
            "MEETS_DEVICE_INTEGRITY" !in verdict.device -> doubtful(request, "unknown device")
            verdict.license != "LICENSED" -> doubtful(request, "not from Play")
            else -> Answer.Allow
        }
    }

    /** Doubt isn't proof. The more there is to lose, the more we ask for. */
    private fun doubtful(request: Request, why: String): Answer =
        if (request.risk == Risk.READ) Answer.Allow else Answer.StepUp(why)

    private fun firstTime(verdict: Verdict, nowMs: Long): Boolean {
        seen.values.removeAll { nowMs - it > maxAgeMs } // Older ones are refused anyway.
        return seen.putIfAbsent(verdict, verdict.timestampMs) == null
    }
}
