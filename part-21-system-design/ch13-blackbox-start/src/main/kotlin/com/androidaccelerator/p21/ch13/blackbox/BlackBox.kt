package com.androidaccelerator.p21.ch13.blackbox

/** Loses, doubles, and forgets to ask. Yours to repair. */
class BlackBox(
    private val disk: Disk,
    private val sender: Sender,
    private val capacity: Int,
    private val batchSize: Int,
) : Recorder {
    private val memory = mutableListOf<Event>()
    override var dropped = 0
        private set

    override fun track(event: Event) {
        memory += event
    }

    override fun setConsent(given: Boolean) {
        disk.consent = given
    }

    override fun flush() {
        sender.send(memory)
        memory.clear()
    }
}
