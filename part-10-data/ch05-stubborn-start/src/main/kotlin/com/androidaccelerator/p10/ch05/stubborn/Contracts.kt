package com.androidaccelerator.p10.ch05.stubborn

import kotlinx.coroutines.flow.Flow

data class Message(val seq: Long, val text: String)

/** One connection. The flow ends or throws when it breaks. The server sends everything after [after]. */
fun interface Line {
    fun connect(after: Long): Flow<Message>
}

sealed interface Event {
    data class Received(val message: Message) : Event
    data class Waiting(val attempt: Int) : Event
}
