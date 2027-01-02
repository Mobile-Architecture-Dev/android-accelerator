package com.androidaccelerator.p22.ch04.drills.chat

import androidx.lifecycle.SavedStateHandle
import com.androidaccelerator.p22.ch04.drills.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ChatTest {
    @get:Rule val main = MainDispatcherRule()

    private val sent = mutableListOf<Pair<String, String>>()
    private var answer: suspend (String) -> Unit = { delay(100) }
    private val api = object : ChatApi {
        override suspend fun send(id: String, text: String) { sent += id to text; answer(text) }
    }
    private val store = InMemoryStore()
    private val saved = SavedStateHandle()
    private fun model() = ChatViewModel(api, store, saved)
    private fun check(block: suspend TestScope.(ChatViewModel) -> Unit) = runTest { block(model()) }
    private val ChatViewModel.seen get() = state.value.messages.map { it.text to it.status }
    private fun ChatViewModel.say(text: String) { onDraft(text); onSend() }

    @Test fun `there at once, and then sent`() = check { chat ->
        chat.say(" Hi "); runCurrent()
        assertEquals(listOf("Hi" to Status.PENDING) to "", chat.seen to chat.state.value.draft)
        advanceUntilIdle()
        assertEquals(listOf("Hi" to Status.SENT), chat.seen)
    }

    @Test fun `nothing isn't a message`() = check { chat ->
        chat.say("   "); advanceUntilIdle()
        assertEquals(0 to 0, chat.seen.size to sent.size)
        chat.say("x"); advanceUntilIdle()
        assertEquals(1, sent.size)
    }

    @Test fun `trying again uses the same id`() = check { chat ->
        answer = { throw IOException() }
        chat.say("Hi"); advanceUntilIdle()
        assertEquals(listOf("Hi" to Status.FAILED), chat.seen)
        answer = { delay(100) }
        val id = chat.state.value.messages.single().id
        chat.onRetry(id); runCurrent(); chat.onRetry(id); advanceUntilIdle() // an impatient second tap
        assertEquals(listOf("Hi" to Status.SENT), chat.seen)
        assertEquals(listOf(id, id), sent.map { it.first })
    }

    @Test fun `the order is the order of writing`() = check { chat ->
        answer = { delay(if (it == "one") 1000 else 10) }
        chat.say("one"); runCurrent(); chat.say("two"); advanceTimeBy(500)
        assertEquals(listOf("one" to Status.PENDING, "two" to Status.SENT), chat.seen)
        advanceUntilIdle()
        assertEquals(listOf("one" to Status.SENT, "two" to Status.SENT), chat.seen)
    }

    @Test fun `the draft survives the process`() = check { chat ->
        chat.onDraft("Dear"); runCurrent()
        val next = model(); runCurrent()
        assertEquals("Dear", next.state.value.draft)
    }

    @Test fun `killed while sending, and sent at the next start`() = runTest {
        store.put(Message("id-1", "Hi", Status.PENDING)) // the last process wrote this, and then it was gone
        val chat = model(); advanceUntilIdle()
        assertEquals(listOf("Hi" to Status.SENT), chat.seen)
        assertEquals(listOf("id-1" to "Hi"), sent)
    }
}
