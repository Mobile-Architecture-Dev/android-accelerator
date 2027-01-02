package com.androidaccelerator.p21.ch04.postoffice

/** Fine as long as everything arrives once, and in order. Yours to repair. */
class PostOffice : Conversation {
    override val messages = mutableListOf<Message>()
    override val gaps: List<LongRange> = emptyList()
    override val outbox: List<Message> get() = messages.filter { it.mine }

    override fun write(id: String, text: String) {
        messages += Message(id, text, mine = true)
    }

    override fun onAccepted(id: String, sequence: Long) {
        messages.replaceAll { if (it.id == id) it.copy(sequence = sequence, status = Status.SENT) else it }
    }

    override fun onReceived(message: Message) {
        messages += message
    }

    override fun onReceipt(status: Status, upTo: Long) {
        messages.replaceAll { it.copy(status = status) }
    }
}
