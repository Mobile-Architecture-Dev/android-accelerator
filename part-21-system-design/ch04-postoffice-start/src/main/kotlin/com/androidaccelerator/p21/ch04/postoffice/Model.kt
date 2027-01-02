package com.androidaccelerator.p21.ch04.postoffice

enum class Status { WAITING, SENT, DELIVERED, READ }

/** [id] comes from the phone that wrote it. [sequence] comes from the server: 1, 2, 3, per chat. */
data class Message(
    val id: String,
    val text: String,
    val mine: Boolean,
    val sequence: Long? = null,
    val status: Status = Status.WAITING,
)

interface Conversation {
    /** In the order in which they're shown: confirmed ones by sequence, and then the waiting ones. */
    val messages: List<Message>

    /** The ranges that are missing and have to be asked for. */
    val gaps: List<LongRange>

    /** What has to be sent, or sent again, with the same id, in the order of writing. */
    val outbox: List<Message>

    fun write(id: String, text: String)

    /** The server has accepted one of my messages. */
    fun onAccepted(id: String, sequence: Long)

    /** A message arrives. Over the socket, by a push, or from a sync: nobody knows how often. */
    fun onReceived(message: Message)

    /** The other person has received or read all of my messages up to [upTo]. */
    fun onReceipt(status: Status, upTo: Long)
}
