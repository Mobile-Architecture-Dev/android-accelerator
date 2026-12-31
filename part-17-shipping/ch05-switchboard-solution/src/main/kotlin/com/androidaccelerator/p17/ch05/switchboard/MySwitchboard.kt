package com.androidaccelerator.p17.ch05.switchboard

class MySwitchboard(private val sinks: List<Sink>, private val disk: Disk, private val newId: () -> String) : Switchboard {
    private var allowed = false
    private val seen = mutableSetOf<ShopEvent.Exposed>()

    override fun track(event: ShopEvent) {
        if (!allowed) return
        if (event is ShopEvent.Exposed && !seen.add(event)) return // Once per session is enough.
        val envelope = Envelope(newId(), event) // One id for all sinks, and for all attempts.
        sinks.forEach { sink ->
            val list = (waiting(sink) + envelope).takeLast(MAX_WAITING)
            disk.waiting[sink.name] = list // First write it down, then send.
            if (list.size >= BATCH) deliver(sink)
        }
    }

    override fun flush() = sinks.forEach(::deliver)

    override fun onConsent(granted: Boolean) {
        allowed = granted
        if (!granted) disk.waiting.clear()
    }

    private fun deliver(sink: Sink) {
        if (!allowed) return
        while (true) {
            val batch = waiting(sink).take(BATCH)
            // One sink in trouble must not get in the way of the others.
            if (batch.isEmpty() || !runCatching { sink.send(batch) }.getOrDefault(false)) return
            disk.waiting[sink.name] = waiting(sink).drop(batch.size)
        }
    }

    private fun waiting(sink: Sink) = disk.waiting[sink.name].orEmpty()
}
