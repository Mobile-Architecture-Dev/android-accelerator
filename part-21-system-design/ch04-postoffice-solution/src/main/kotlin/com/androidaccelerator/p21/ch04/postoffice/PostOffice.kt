package com.androidaccelerator.p21.ch04.postoffice

class PostOffice : Conversation {
    private val byId = linkedMapOf<String, Message>()
    private var deliveredUpTo = 0L
    private var readUpTo = 0L

    override val messages: List<Message>
        get() = byId.values.sortedBy { it.sequence ?: Long.MAX_VALUE }

    override val gaps: List<LongRange>
        get() = (listOf(0L) + byId.values.mapNotNull { it.sequence }.sorted())
            .zipWithNext()
            .filter { (a, b) -> b > a + 1 }
            .map { (a, b) -> a + 1..<b }

    override val outbox: List<Message> get() = byId.values.filter { it.mine && it.sequence == null }

    override fun write(id: String, text: String) {
        byId.putIfAbsent(id, Message(id, text, mine = true))
    }

    override fun onAccepted(id: String, sequence: Long) {
        byId.computeIfPresent(id) { _, old -> old.copy(sequence = sequence).withReceipts() }
    }

    override fun onReceived(message: Message) {
        val old = byId[message.id]
        byId[message.id] = (old ?: message).copy(sequence = message.sequence).withReceipts()
    }

    override fun onReceipt(status: Status, upTo: Long) {
        if (status >= Status.DELIVERED) deliveredUpTo = maxOf(deliveredUpTo, upTo)
        if (status == Status.READ) readUpTo = maxOf(readUpTo, upTo)
        byId.replaceAll { _, message -> message.withReceipts() }
    }

    /** The status is calculated, and never set. So it can't go backward. */
    private fun Message.withReceipts(): Message {
        val number = sequence ?: return this
        if (!mine) return this
        return copy(
            status = when {
                number <= readUpTo -> Status.READ
                number <= deliveredUpTo -> Status.DELIVERED
                else -> Status.SENT
            },
        )
    }
}
