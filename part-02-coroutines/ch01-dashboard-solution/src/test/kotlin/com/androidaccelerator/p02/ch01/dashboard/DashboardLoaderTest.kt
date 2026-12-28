package com.androidaccelerator.p02.ch01.dashboard

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class DashboardLoaderTest {
    private val orders = List(5) { Order(id = it, productId = 10 - it) }

    private open inner class FakeSdk : ShopSdk {
        val threads: MutableSet<Thread> = ConcurrentHashMap.newKeySet()
        private fun <T> call(result: T): T { threads += Thread.currentThread(); return result }
        override fun userName() = call("Mina")
        override fun orders() = call(orders)
        override fun productName(id: Int) = call("Product $id")
    }

    /** Waits until [parties] calls are running at the same time. */
    private class Meeting(parties: Int) {
        private val barrier = CyclicBarrier(parties)
        fun join() {
            try {
                barrier.await(2, TimeUnit.SECONDS)
            } catch (e: TimeoutException) {
                throw AssertionError("These calls don't run in parallel", e)
            }
        }
    }

    private fun load(sdk: ShopSdk) = runBlocking { DashboardLoader(sdk, Dispatchers.IO).load() }

    @Test fun `1 - returns the products in the order of the orders`() {
        val expected = Dashboard("Mina", listOf("Product 10", "Product 9", "Product 8", "Product 7", "Product 6"))
        assertEquals(expected, load(FakeSdk()))
    }

    @Test fun `2 - never blocks the caller's thread`() {
        val sdk = FakeSdk()
        load(sdk)
        assertFalse(Thread.currentThread() in sdk.threads)
    }

    @Test fun `3 - loads the user and the orders in parallel`() {
        val meeting = Meeting(2)
        load(object : FakeSdk() {
            override fun userName(): String { meeting.join(); return super.userName() }
            override fun orders(): List<Order> { meeting.join(); return super.orders() }
        })
    }

    @Test fun `4 - loads all products in parallel`() {
        val meeting = Meeting(orders.size)
        load(object : FakeSdk() {
            override fun productName(id: Int): String { meeting.join(); return super.productName(id) }
        })
    }

    @Test fun `5 - an error reaches the caller`() {
        val offline = object : FakeSdk() {
            override fun orders(): List<Order> = throw IllegalStateException("offline")
        }
        assertFailsWith<IllegalStateException> { load(offline) }
    }
}
