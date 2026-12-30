package com.androidaccelerator.p15.ch06.consent

class StrictGate(private val sdks: List<Sdk>, private val store: ConsentStore, private val textVersion: Int) : ConsentGate {
    private val running = mutableSetOf<Sdk>()
    private var killed = emptySet<String>()

    override fun onAppStart() = apply()

    override fun onDecision(granted: Set<Purpose>, nowMs: Long) {
        val before = allowed()
        store.decision = Decision(granted, textVersion, nowMs) // First write it down, then act.
        apply()
        sdks.filter { it.purpose in before - granted }.forEach { it.forget() }
    }

    override fun onKillList(names: Set<String>) { killed = names; apply() }

    override fun mustAsk() = valid() == null

    /** The one place that decides. Everything else only calls it. */
    private fun apply() {
        for (sdk in sdks) {
            val may = sdk.purpose in allowed() && sdk.name !in killed
            if (may && running.add(sdk)) sdk.start()
            if (!may && running.remove(sdk)) sdk.stop()
        }
    }

    private fun allowed(): Set<Purpose> = valid()?.granted.orEmpty()

    /** A "yes" to the old text isn't a "yes" to the new one. */
    private fun valid() = store.decision?.takeIf { it.textVersion == textVersion }
}
