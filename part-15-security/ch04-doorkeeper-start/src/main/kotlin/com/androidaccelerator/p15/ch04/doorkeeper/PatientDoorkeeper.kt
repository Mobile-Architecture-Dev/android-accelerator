package com.androidaccelerator.p15.ch04.doorkeeper

/** Asks one question, and believes the answer. */
class PatientDoorkeeper(private val ourPackage: String, private val maxAgeMs: Long = 120_000) : Doorkeeper {
    override fun decide(request: Request, verdict: Verdict?, nowMs: Long): Answer =
        if ("MEETS_DEVICE_INTEGRITY" in verdict!!.device) Answer.Allow else Answer.Refuse("rooted") // TODO
}
