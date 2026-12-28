@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch06

import com.androidaccelerator.p02.ch06.s1_mutex.Bank
import com.androidaccelerator.p02.ch06.s2_limits.*
import com.androidaccelerator.p02.ch06.s3_single.TokenStore
import com.androidaccelerator.p02.ch06.s4_actor.Inventory
import com.androidaccelerator.p02.ch06.s4_actor.backUp
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.test.*
import java.io.IOException
import kotlin.test.*
import com.androidaccelerator.p02.ch06.s1_mutex.buggy.Wallet as BuggyWallet
import com.androidaccelerator.p02.ch06.s1_mutex.fixed.Wallet as FixedWallet

private class SlowBank(var cents: Int) : Bank {
    override suspend fun balance(): Int { delay(100); return cents }
    override suspend fun setBalance(cents: Int) { delay(100); this.cents = cents }
}

class ClaimsTest {
    // 2.6.1
    @Test fun `two payments on one single thread, and one is free`() = runTest {
        val bank = SlowBank(100); val wallet = BuggyWallet(bank)
        assertEquals(listOf(true, true), List(2) { async { wallet.pay(80) } }.awaitAll()); assertEquals(20, bank.cents)
        val bank2 = SlowBank(100); val good = FixedWallet(bank2)
        assertEquals(listOf(true, false), List(2) { async { good.pay(80) } }.awaitAll()); assertEquals(20, bank2.cents)
    }

    @Test fun `a Mutex is not reentrant`() = runTest {
        val mutex = Mutex()
        assertNull(withTimeoutOrNull(3_600_000) { mutex.withLock { mutex.withLock { 1 } } })
        assertFalse(mutex.isLocked)          // released by the cancellation
    }

    @Test fun `a Mutex protects across a suspension, on many threads`(): Unit = runBlocking {
        val mutex = Mutex(); var inside = 0; var max = 0
        withContext(Dispatchers.Default) { repeat(20) { launch { mutex.withLock { inside++; max = maxOf(max, inside); delay(2); inside-- } } } }
        assertEquals(1, max)
    }

    // 2.6.2
    private suspend fun hammer(c: Counter): Int { withContext(Dispatchers.Default) { repeat(50) { launch { repeat(1_000) { c.increment() } } } }; return c.count }

    @Test fun `50 coroutines, one counter`(): Unit = runBlocking {
        println("broken: ${List(5) { hammer(BrokenCounter()) }}")
        assertEquals(50_000, hammer(AtomicCounter())); assertEquals(50_000, hammer(MutexCounter())); assertEquals(50_000, hammer(ConfinedCounter(Dispatchers.Default)))
    }

    @Test fun `at most four uploads`() = runTest {
        var now = 0; var max = 0
        val u = Uploader { f -> now++; max = maxOf(max, now); delay(100); now--; f.length }
        assertEquals(List(10) { 1 }, u.uploadAll(List(10) { "$it" })); assertEquals(4, max); assertEquals(300, currentTime)
    }

    @Test fun `limitedParallelism(1) does not protect across a suspension`() = runTest {
        val single = StandardTestDispatcher(testScheduler).limitedParallelism(1); var inside = 0; var max = 0
        List(3) { launch(single) { inside++; max = maxOf(max, inside); delay(100); inside-- } }.joinAll()
        assertEquals(3, max)
    }

    // 2.6.3
    @Test fun `ten rejected calls, one refresh`() = runTest {
        var refreshes = 0; val store = TokenStore("old") { delay(500); "new${++refreshes}" }
        assertEquals(List(10) { "new1" }, List(10) { async { store.fresh("old") } }.awaitAll()); assertEquals(1, refreshes)
        assertEquals("new1", store.fresh("old")); assertEquals(1, refreshes)
        assertEquals("new2", store.fresh("new1"))
    }

    @Test fun `if the refresh fails, each waiting call tries again, one after the other`() = runTest {
        var refreshes = 0; val store = TokenStore("old") { refreshes++; delay(500); throw IOException() }
        supervisorScope { List(10) { async { store.fresh("old") } }.forEach { assertFailsWith<IOException> { it.await() } } }
        assertEquals(10, refreshes); assertEquals(5_000, currentTime)
    }

    // 2.6.4
    @Test fun `the inventory never sells too much`(): Unit = runBlocking {
        val scope = CoroutineScope(Dispatchers.Default); val inventory = Inventory(scope); inventory.add("ticket", 30)
        val sold = withContext(Dispatchers.Default) { List(100) { async { inventory.take("ticket") } }.awaitAll() }
        assertEquals(30, sold.count { it }); scope.cancel()
    }

    @Test fun `if the actor is dead, callers wait forever`() = runTest {
        val scope = CoroutineScope(coroutineContext + Job()); val inventory = Inventory(scope); runCurrent(); scope.cancel()
        assertNull(withTimeoutOrNull(3_600_000) { inventory.take("ticket") })
    }

    @Test fun `the pipeline waits for its slowest station`() = runTest {
        val decoded = mutableListOf<String>(); val uploaded = mutableListOf<String>()
        val job = launch { backUp(List(20) { "$it" }, { decoded += it; it }, { delay(1_000); uploaded += it }) }
        advanceTimeBy(500); println("decoded while 3 upload: ${decoded.size}"); assertTrue(decoded.size <= 6)
        job.join(); assertEquals(20, uploaded.size); assertEquals(7_000, currentTime)
    }
}
