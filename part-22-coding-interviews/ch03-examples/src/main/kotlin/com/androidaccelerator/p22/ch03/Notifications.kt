package com.androidaccelerator.p22.ch03

enum class Topic { SECURITY, ORDER, MARKETING }
data class Message(val topic: Topic, val userId: String, val text: String)

/** One way to reach somebody. Returns false if it didn't work. */
interface Channel {
    val name: String
    fun send(message: Message): Boolean
}

/** Each rule may take channels away. The order doesn't matter. */
fun interface Rule { fun allowed(message: Message, channel: Channel): Boolean }

class OptOut(private val noThanks: Set<Pair<String, Topic>>) : Rule {
    override fun allowed(message: Message, channel: Channel) =
        message.topic == Topic.SECURITY || (message.userId to message.topic) !in noThanks
}

class QuietHours(private val hour: () -> Int) : Rule {
    override fun allowed(message: Message, channel: Channel) = message.topic == Topic.SECURITY || hour() in 8..21
}

/** Tries the channels one after the other until one works. */
class Notifier(private val channels: List<Channel>, private val rules: List<Rule>) {
    fun send(message: Message): String? =
        channels.filter { channel -> rules.all { it.allowed(message, channel) } }.firstOrNull { it.send(message) }?.name
}
