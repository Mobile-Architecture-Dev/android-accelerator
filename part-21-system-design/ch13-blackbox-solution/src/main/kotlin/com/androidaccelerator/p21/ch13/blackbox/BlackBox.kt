package com.androidaccelerator.p21.ch13.blackbox

class BlackBox(
    private val disk: Disk,
    private val sender: Sender,
    private val capacity: Int,
    private val batchSize: Int,
) : Recorder {
    override var dropped = 0
        private set

    override fun track(event: Event) {
        if (disk.consent == false) return
        disk.events += event
        if (disk.events.size > capacity) makeRoom()
    }

    override fun setConsent(given: Boolean) {
        disk.consent = given
        if (!given) disk.events.clear()
    }

    override fun flush() {
        if (disk.consent != true) return
        var size = batchSize
        while (disk.events.isNotEmpty()) {
            val batch = disk.events.take(size)
            when (sendSafely(batch)) {
                Reply.THANKS -> disk.events.subList(0, batch.size).clear()
                Reply.LATER -> return
                Reply.TOO_LARGE -> if (batch.size > 1) size = batch.size / 2 else dropFirst()
            }
        }
    }

    private fun sendSafely(batch: List<Event>): Reply =
        try { sender.send(batch) } catch (e: Exception) { Reply.LATER }

    /** The oldest normal one goes. An important one only if there's nothing else. */
    private fun makeRoom() {
        val victim = disk.events.indexOfFirst { it.priority == Priority.NORMAL }.coerceAtLeast(0)
        disk.events.removeAt(victim)
        dropped++
    }

    private fun dropFirst() {
        disk.events.removeAt(0)
        dropped++
    }
}
