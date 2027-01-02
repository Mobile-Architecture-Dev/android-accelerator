package com.androidaccelerator.p21.ch13.blackbox

import kotlin.test.Test
import kotlin.test.assertEquals

class BlackBoxTest {
    private val disk = Disk()
    private val sent = mutableListOf<List<String>>()
    private var reply: (List<Event>) -> Reply = { Reply.THANKS }

    private fun box(capacity: Int = 100, batchSize: Int = 10): Recorder = BlackBox(
        disk,
        { batch -> reply(batch).also { if (it == Reply.THANKS) sent += batch.map { e -> e.id } } },
        capacity,
        batchSize,
    )

    private fun Recorder.trackAll(vararg ids: String) = ids.forEach { track(Event(it, "tap")) }

    @Test fun `tracked and sent`() {
        val box = box()
        box.setConsent(true)
        box.trackAll("a", "b")
        box.flush()
        assertEquals(listOf("a", "b"), sent.flatten())
    }

    @Test fun `the process dies, and the events don't`() {
        box().apply { setConsent(true); trackAll("a", "b") }
        box().flush()
        assertEquals(listOf("a", "b"), sent.flatten())
    }

    @Test fun `sent in packets`() {
        val box = box(batchSize = 2)
        box.setConsent(true)
        box.trackAll("a", "b", "c", "d", "e")
        box.flush()
        assertEquals(listOf(listOf("a", "b"), listOf("c", "d"), listOf("e")), sent)
    }

    @Test fun `deleted only after the thank you`() {
        val box = box()
        box.setConsent(true)
        box.trackAll("a")
        reply = { Reply.LATER }
        box.flush()
        reply = { Reply.THANKS }
        box.flush()
        box.flush()
        assertEquals(listOf(listOf("a")), sent)
    }

    @Test fun `no answer yet means wait, and no means forget`() {
        val box = box()
        box.trackAll("a")
        box.flush()
        assertEquals(emptyList(), sent)
        box.setConsent(false)
        box.trackAll("b")
        box.setConsent(true)
        box.flush()
        assertEquals(emptyList(), sent)
    }

    @Test fun `a full box throws away the oldest, and counts it`() {
        val box = box(capacity = 3)
        box.setConsent(true)
        box.trackAll("a", "b", "c", "d", "e")
        box.flush()
        assertEquals(listOf("c", "d", "e"), sent.flatten())
        assertEquals(2, box.dropped)
    }

    @Test fun `a purchase isn't thrown away for a scroll`() {
        val box = box(capacity = 2)
        box.setConsent(true)
        box.track(Event("order", "purchase", Priority.IMPORTANT))
        box.trackAll("a", "b", "c")
        box.flush()
        assertEquals(listOf("order", "c"), sent.flatten())
    }

    @Test fun `too large is cut in half, and one giant doesn't block the rest`() {
        val box = box(batchSize = 4)
        box.setConsent(true)
        box.trackAll("a", "GIANT", "b", "c")
        reply = { batch -> if (batch.any { it.id == "GIANT" }) Reply.TOO_LARGE else Reply.THANKS }
        box.flush()
        assertEquals(listOf("a", "b", "c"), sent.flatten())
        assertEquals(1, box.dropped)
    }

    @Test fun `the host never hears from our problems`() {
        val box = box()
        box.setConsent(true)
        box.trackAll("a")
        reply = { error("no network") }
        box.flush()
        reply = { Reply.THANKS }
        box.flush()
        assertEquals(listOf("a"), sent.flatten())
    }
}
