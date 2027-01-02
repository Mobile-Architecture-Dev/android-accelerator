package com.androidaccelerator.p22.ch04.drills.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(private val api: ChatApi, private val store: MessageStore, private val saved: SavedStateHandle) : ViewModel() {
    private val draft = saved.getStateFlow("draft", "")
    val state = combine(store.messages, draft, ::ChatState)
        .stateIn(viewModelScope, SharingStarted.Eagerly, ChatState(store.messages.value, draft.value))

    init { store.messages.value.filter { it.status == Status.PENDING }.forEach(::send) } // 👈 what the last process didn't finish

    fun onDraft(text: String) { saved["draft"] = text }

    fun onSend() {
        val text = draft.value.trim().ifEmpty { return }
        saved["draft"] = ""
        send(Message(UUID.randomUUID().toString(), text, Status.PENDING)) // the id is born here, once
    }

    fun onRetry(id: String) {
        store.messages.value.find { it.id == id && it.status == Status.FAILED }?.let(::send)
    }

    private fun send(message: Message) {
        store.put(message.copy(status = Status.PENDING)) // first written down, and then sent
        viewModelScope.launch {
            val result = try {
                api.send(message.id, message.text)
                Status.SENT
            } catch (_: IOException) {
                Status.FAILED
            }
            store.put(message.copy(status = result))
        }
    }
}
