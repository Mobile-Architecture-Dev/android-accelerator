package com.androidaccelerator.p15.ch04.doorkeeper

/** What Google Play says about this request, already decrypted on OUR server. */
data class Verdict(
    val packageName: String,
    val requestHash: String,
    val timestampMs: Long,
    val app: String,            // PLAY_RECOGNIZED, UNRECOGNIZED_VERSION, UNEVALUATED
    val device: Set<String>,    // MEETS_DEVICE_INTEGRITY, ...
    val license: String,        // LICENSED, UNLICENSED, UNEVALUATED
)

/** What the app wants to do. [hash] is computed by the server from the request that really arrived. */
data class Request(val hash: String, val risk: Risk)

enum class Risk { READ, LOGIN, MONEY }

sealed interface Answer {
    data object Allow : Answer
    /** Do something extra: a second factor, a smaller limit, a check by a human. */
    data class StepUp(val why: String) : Answer
    data class Refuse(val why: String) : Answer
}

interface Doorkeeper {
    /** [verdict] is null if there wasn't any: old phone, no Google Play, Play is down. */
    fun decide(request: Request, verdict: Verdict?, nowMs: Long): Answer
}
