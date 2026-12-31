package com.androidaccelerator.p17.ch05.switchboard

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SwitchboardTest {
    private class FakeSink(override val name: String) : Sink {
        var works: () -> Boolean = { true }
        val batches = mutableListOf<List<Envelope>>()
        val received get() = batches.flatten()
        override fun send(batch: List<Envelope>) = works().also { if (it) batches += batch }
    }

    private val warehouse = FakeSink("warehouse")
    private val marketing = FakeSink("marketing")
    private val disk = object : Disk { override val waiting = mutableMapOf<String, List<Envelope>>() }
    private var next = 0
    private fun start() = MySwitchboard(listOf(warehouse, marketing), disk) { "id-${next++}" }.also { it.onConsent(true) }
    private fun opened(n: Int) = ShopEvent.ProductOpened("p$n", ShopEvent.Source.SEARCH)

    @Test fun `1 one call, and all sinks get it`() {
        start().run { track(opened(1)); flush() }
        assertEquals(opened(1), warehouse.received.single().event)
        assertEquals(opened(1), marketing.received.single().event)
    }

    @Test fun `2 twenty events are one trip`() {
        val board = start()
        repeat(19) { board.track(opened(it)) }
        assertEquals(0, warehouse.batches.size)
        board.track(opened(19))
        assertEquals(listOf(20), warehouse.batches.map { it.size })
    }

    @Test fun `3 one sink is down, and the other one gets nothing twice`() {
        val board = start()
        marketing.works = { false }
        board.track(opened(1)); board.flush(); board.flush()
        marketing.works = { true }
        board.flush()
        assertEquals(1, warehouse.received.size)
        assertEquals(1, marketing.received.size)
        assertEquals(warehouse.received.single().id, marketing.received.single().id)
    }

    @Test fun `4 a sink that throws doesn't take the app with it`() {
        val board = start()
        warehouse.works = { error("vendor bug") }
        board.track(opened(1)); board.flush()
        assertEquals(1, marketing.received.size)
    }

    @Test fun `5 the process dies, and the events don't`() {
        start().track(opened(1))
        start().flush()
        assertEquals(1, warehouse.received.size)
    }

    @Test fun `6 without a yes, nothing is stored and nothing is sent`() {
        val board = MySwitchboard(listOf(warehouse), disk) { "id" }
        board.track(opened(1)); board.flush()
        assertTrue(disk.waiting.values.all { it.isEmpty() } && warehouse.received.isEmpty())
    }

    @Test fun `7 a no also counts for what's waiting`() {
        val board = start()
        board.track(opened(1)); board.onConsent(false); board.onConsent(true); board.flush()
        assertEquals(0, warehouse.received.size)
    }

    @Test fun `8 a week in the mountains - the newest 500 stay`() {
        val board = start()
        warehouse.works = { false }
        repeat(700) { board.track(opened(it)) }
        warehouse.works = { true }
        board.flush()
        assertEquals((200..699).map(::opened), warehouse.received.map { it.event })
    }

    @Test fun `9 a list that scrolls by 50 times is one exposure`() {
        val board = start()
        repeat(50) { board.track(ShopEvent.Exposed("checkout", "new")) }
        board.flush()
        assertEquals(1, warehouse.received.size)
    }
}
