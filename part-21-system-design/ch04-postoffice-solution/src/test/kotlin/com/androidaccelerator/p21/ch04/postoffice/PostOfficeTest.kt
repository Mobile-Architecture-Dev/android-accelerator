package com.androidaccelerator.p21.ch04.postoffice

import kotlin.test.Test
import kotlin.test.assertEquals

class PostOfficeTest {
    private val chat: Conversation = PostOffice()
    private fun theirs(sequence: Long) = Message("t$sequence", "hi $sequence", mine = false, sequence = sequence)
    private fun ids() = chat.messages.map { it.id }

    @Test fun `what I write is there at once, and waiting`() {
        chat.write("m1", "Hello")
        assertEquals(Status.WAITING, chat.messages.single().status)
        assertEquals(listOf("m1"), chat.outbox.map { it.id })
    }

    @Test fun `what the server has is no longer in the outbox`() {
        chat.write("m1", "Hello")
        chat.write("m2", "Are you there?")
        chat.onAccepted("m1", 1)
        assertEquals(listOf("m2"), chat.outbox.map { it.id })
    }

    @Test fun `socket, push, and sync deliver the same message, and it appears once`() {
        repeat(3) { chat.onReceived(theirs(1)) }
        assertEquals(listOf("t1"), ids())
    }

    @Test fun `the server's order counts, and not the order of arrival`() {
        listOf(3L, 1L, 2L).forEach { chat.onReceived(theirs(it)) }
        assertEquals(listOf("t1", "t2", "t3"), ids())
    }

    @Test fun `waiting messages are at the bottom until they have a number`() {
        chat.write("m1", "Hello")
        chat.onReceived(theirs(1))
        assertEquals(listOf("t1", "m1"), ids())
        chat.onAccepted("m1", 2)
        chat.onReceived(theirs(3))
        assertEquals(listOf("t1", "m1", "t3"), ids())
    }

    @Test fun `gaps are noticed`() {
        listOf(1L, 2L, 5L, 9L).forEach { chat.onReceived(theirs(it)) }
        assertEquals(listOf(3L..4L, 6L..8L), chat.gaps)
    }

    @Test fun `a receipt is for everything up to there, and only for mine`() {
        chat.write("m1", "a"); chat.onAccepted("m1", 1)
        chat.onReceived(theirs(2).copy(status = Status.SENT))
        chat.write("m3", "b"); chat.onAccepted("m3", 3)
        chat.onReceipt(Status.READ, 2)
        assertEquals(listOf(Status.READ, Status.SENT, Status.SENT), chat.messages.map { it.status })
    }

    @Test fun `blue never turns gray again`() {
        chat.write("m1", "a"); chat.onAccepted("m1", 1)
        chat.onReceipt(Status.READ, 1)
        chat.onReceipt(Status.DELIVERED, 1)
        assertEquals(Status.READ, chat.messages.single().status)
    }

    @Test fun `the answer got lost, and my own message comes back from the sync`() {
        chat.write("m1", "Hello")
        chat.onReceived(Message("m1", "Hello", mine = true, sequence = 1, status = Status.SENT))
        assertEquals(emptyList(), chat.outbox)
        assertEquals(1, chat.messages.size)
        chat.onAccepted("m1", 1)
        assertEquals(1, chat.messages.size)
    }
}
