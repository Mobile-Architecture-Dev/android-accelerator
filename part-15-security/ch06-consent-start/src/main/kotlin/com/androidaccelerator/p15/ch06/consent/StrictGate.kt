package com.androidaccelerator.p15.ch06.consent

/** Starts everything, and asks later. */
class StrictGate(private val sdks: List<Sdk>, private val store: ConsentStore, private val textVersion: Int) : ConsentGate {
    override fun onAppStart() = sdks.forEach { it.start() } // TODO: may we?
    override fun onDecision(granted: Set<Purpose>, nowMs: Long) { store.decision = Decision(granted, textVersion, nowMs) }
    override fun onKillList(names: Set<String>) = Unit
    override fun mustAsk() = store.decision == null
}
