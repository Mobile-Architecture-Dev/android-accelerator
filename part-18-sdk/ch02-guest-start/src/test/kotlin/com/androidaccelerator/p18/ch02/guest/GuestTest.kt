package com.androidaccelerator.p18.ch02.guest

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GuestTest {
    private class Thread : java.util.concurrent.Executor {
        val tasks = ArrayDeque<Runnable>()
        override fun execute(task: Runnable) { tasks += task }
        fun run() { while (tasks.isNotEmpty()) tasks.removeFirst().run() }
    }

    private val main = Thread()
    private val worker = Thread()
    private val log = mutableListOf<String>()
    private var calls = 0
    private var greetings = 0
    private var answer: () -> String = { "approved:r-1" }
    private val bank = object : Bank {
        override fun hello() { greetings++ }
        override fun charge(orderId: String, cents: Long, card: Card): String { calls++; return answer() }
    }
    private val sdk by lazy { MyPaySdk(Host(main, worker) { log += it }, bank) }
    private val order = Order("order-7", 1_999, Card("4111111111111111", "737"))
    private val results = mutableListOf<Result>()

    @Test
    fun `a payment works`() {
        sdk.start(order) { results += it }
        worker.run(); main.run()
        assertEquals(listOf<Result>(Result.Paid("r-1")), results)
    }

    @Test
    fun `moving in makes no noise`() {
        sdk
        assertEquals(0, greetings)
        assertTrue(worker.tasks.isEmpty() && main.tasks.isEmpty())
    }

    @Test
    fun `the main thread is never blocked`() {
        sdk.start(order) { results += it }
        assertEquals(0, calls) // The bank is only called on the worker.
    }

    @Test
    fun `the answer comes on the main thread, and never inside of start`() {
        sdk.start(order) { results += it }
        assertEquals(emptyList(), results)
        worker.run()
        assertEquals(emptyList(), results)
        main.run()
        assertEquals(1, results.size)
    }

    @Test
    fun `two taps, one payment`() {
        sdk.start(order) { results += it }
        sdk.start(order) { results += it }
        worker.run(); main.run()
        assertEquals(1, calls)
        assertEquals(2, results.size) // Both of them get the answer.
    }

    @Test
    fun `after cancel there's silence`() {
        val session = sdk.start(order) { results += it }
        worker.run()
        session.cancel() // The answer is already on its way to the main thread.
        main.run()
        assertEquals(emptyList(), results)
    }

    @Test
    fun `no connection doesn't mean no money`() {
        answer = { throw IOException("timeout") }
        sdk.start(order) { results += it }
        worker.run(); main.run()
        assertEquals(listOf<Result>(Result.Unknown), results)
    }

    @Test
    fun `a word from the future`() {
        answer = { "needs_fingerprint" }
        sdk.start(order) { results += it }
        worker.run(); main.run()
        assertEquals(listOf<Result>(Result.Unknown), results)
    }

    @Test
    fun `nothing secret in the host's log`() {
        answer = { throw IllegalStateException("bad request: 4111111111111111") }
        runCatching { sdk.start(order) { results += it } }
        worker.run(); main.run()
        assertTrue(log.isNotEmpty())
        assertTrue(log.none { "4111111111111111" in it || "737" in it })
    }
}
