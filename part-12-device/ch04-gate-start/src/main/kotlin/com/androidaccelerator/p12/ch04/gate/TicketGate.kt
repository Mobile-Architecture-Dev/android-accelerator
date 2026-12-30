package com.androidaccelerator.p12.ch04.gate

/** Stands between the camera and the turnstile. */
class TicketGate(
    private val reader: CodeReader,
    private val rules: GateRules = GateRules(),
    private val onTicket: (String) -> Unit,
) {
    // TODO: read the frame, close it at the right moment, and only believe what you see several times.
    fun onFrame(frame: Frame) = Unit
}
