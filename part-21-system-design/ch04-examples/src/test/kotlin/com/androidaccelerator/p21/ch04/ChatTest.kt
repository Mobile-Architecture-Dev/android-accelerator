package com.androidaccelerator.p21.ch04

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ChatTest {
    @Test fun `one number answers for all messages`() {
        val receipts = Receipts(setOf("Ana", "Bo", "Chi"))
        receipts.onRead("Ana", 10)
        receipts.onRead("Bo", 7)
        receipts.onRead("Ana", 4)
        assertEquals(1, receipts.readBy(10))
        assertEquals(2, receipts.readBy(5))
        assertFalse(receipts.readByAll(5))
    }

    @Test fun `both sides get the same keys without sending one`() {
        val sender = KeyChain(ByteArray(32) { 7 })
        val receiver = KeyChain(ByteArray(32) { 7 })
        repeat(3) { assertContentEquals(sender.nextMessageKey(), receiver.nextMessageKey()) }
    }

    @Test fun `a thief gets the future, but not the past`() {
        val chain = KeyChain(ByteArray(32) { 7 })
        val past = List(3) { chain.nextMessageKey().toList() }
        val thief = chain.stolen()
        val future = chain.nextMessageKey()
        val stolenKeys = List(50) { thief.nextMessageKey().toList() }
        assertTrue(future.toList() in stolenKeys)
        assertTrue(past.none { it in stolenKeys })
    }
}
