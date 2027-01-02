package com.androidaccelerator.p22.ch04.drills.chat

import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

enum class Status { PENDING, SENT, FAILED }
data class Message(val id: String, val text: String, val status: Status)

interface ChatApi {
    /** Throws an IOException without a network. The server ignores an id that it already knows. */
    suspend fun send(id: String, text: String)
}

/** Survives the process. In the round, it's a fake. In production, it's Room. */
interface MessageStore {
    val messages: StateFlow<List<Message>>
    fun put(message: Message)
}

data class ChatState(val messages: List<Message> = emptyList(), val draft: String = "")

class InMemoryStore : MessageStore {
    override val messages = MutableStateFlow(emptyList<Message>())
    override fun put(message: Message) = messages.update { old ->
        if (old.none { it.id == message.id }) old + message else old.map { if (it.id == message.id) message else it }
    }
}

object FakeChat : ChatApi, MessageStore by InMemoryStore() {
    private var requests = 0
    override suspend fun send(id: String, text: String) {
        delay(1500)
        if (++requests % 3 == 0) throw IOException("No network")
    }
}
