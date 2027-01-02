package com.androidaccelerator.p22.ch04.drills.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Drill 3, 45 minutes. One chat, and only your own messages.
 * - A message appears at once, as "sending". Then it's sent, or failed.
 * - Tap on a failed one: it's sent again. It must never arrive twice.
 * - Messages stay in the order in which they were written, even if the first one takes longer.
 * - The unfinished text stays after rotation and process death.
 * - After 30 minutes: "The app was killed while a message was on its way. What does the user see at the next start?"
 */
class ChatViewModel(private val api: ChatApi, private val store: MessageStore, private val saved: SavedStateHandle) : ViewModel() {
    val state: StateFlow<ChatState> = MutableStateFlow(ChatState())

    fun onDraft(text: String) { /* TODO */ }
    fun onSend() { /* TODO */ }
    fun onRetry(id: String) { /* TODO */ }
}
