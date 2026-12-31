package com.androidaccelerator.p17.ch05.switchboard

class MySwitchboard(private val sinks: List<Sink>, private val disk: Disk, private val newId: () -> String) : Switchboard {
    override fun track(event: ShopEvent) {
        sinks.forEach { it.send(listOf(Envelope(newId(), event))) }
    }

    override fun flush() {}

    override fun onConsent(granted: Boolean) {}
}
