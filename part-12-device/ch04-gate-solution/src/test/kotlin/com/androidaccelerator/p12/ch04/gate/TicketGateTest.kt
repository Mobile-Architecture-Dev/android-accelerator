package com.androidaccelerator.p12.ch04.gate

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TicketGateTest {
    private class FakeFrame(override val atMs: Long) : Frame {
        var closed = 0
        override fun close() { closed++ }
    }

    private val accepted = mutableListOf<String>()
    private val frames = mutableListOf<FakeFrame>()
    private var answer: Result<List<String>> = Result.success(emptyList())
    private val gate = TicketGate({ _, done -> done(answer) }) { accepted += it }

    private fun see(vararg codes: String, at: Long) = show(Result.success(codes.toList()), at)
    private fun show(result: Result<List<String>>, at: Long) {
        answer = result
        gate.onFrame(FakeFrame(at).also { frames += it })
    }

    @Test fun `1 - three looks are a ticket`() {
        see("A", at = 0); see("A", at = 100)
        assertEquals(emptyList(), accepted)
        see("A", at = 200)
        assertEquals(listOf("A"), accepted)
    }

    @Test fun `2 - a misread code opens nothing`() {
        see("A", at = 0); see("A", at = 100); see("8", at = 200); see("A", at = 300)
        assertEquals(emptyList(), accepted)
    }

    @Test fun `3 - three looks in a minute are not a ticket`() {
        see("A", at = 0); see("A", at = 900); see("A", at = 1_800)
        assertEquals(emptyList(), accepted)
    }

    @Test fun `4 - a ticket that stays in front of the camera counts once`() {
        (0..100).forEach { see("A", at = it * 100L) }
        assertEquals(listOf("A"), accepted)
        (0..2).forEach { see("A", at = 14_000 + it * 100L) }
        assertEquals(listOf("A", "A"), accepted)
    }

    @Test fun `5 - the next person does not have to wait`() {
        (0..2).forEach { see("A", at = it * 100L) }
        (3..5).forEach { see("B", at = it * 100L) }
        assertEquals(listOf("A", "B"), accepted)
    }

    @Test fun `6 - two tickets at once are no ticket`() {
        (0..9).forEach { see("A", "B", at = it * 100L) }
        assertEquals(emptyList(), accepted)
    }

    @Test fun `7 - every picture is given back, whatever happens`() {
        see(at = 0); see("A", at = 100); show(Result.failure(IllegalStateException("blurred")), at = 200)
        assertEquals(listOf(1, 1, 1), frames.map { it.closed })
        val broken = FakeFrame(300)
        TicketGate({ _, _ -> error("not ready") }) { }.onFrame(broken)
        assertEquals(1, broken.closed)
    }

    @Test fun `8 - but not while the reader is still looking at it`() {
        lateinit var finish: () -> Unit
        val slow = TicketGate({ _, done -> finish = { done(Result.success(listOf("A"))) } }) { }
        val frame = FakeFrame(0)
        slow.onFrame(frame)
        assertFalse(frame.closed > 0)
        finish()
        assertTrue(frame.closed == 1)
    }
}
