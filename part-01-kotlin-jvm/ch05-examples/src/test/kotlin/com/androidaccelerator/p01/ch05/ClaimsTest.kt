package com.androidaccelerator.p01.ch05

import com.androidaccelerator.p01.ch05.s1_threads.threadNames
import com.androidaccelerator.p01.ch05.s2_races.SessionHolder
import com.androidaccelerator.p01.ch05.s2_races.Wallet
import com.androidaccelerator.p01.ch05.s3_locks.PriceTable
import com.androidaccelerator.p01.ch05.s3_locks.Printer
import com.androidaccelerator.p01.ch05.s4_executors.imagePool
import com.androidaccelerator.p01.ch05.s5_singletons.FeatureFlags
import com.androidaccelerator.p01.ch05.s5_singletons.ImageCache
import com.androidaccelerator.p01.ch05.s5_singletons.OrderDatabase
import com.androidaccelerator.p01.ch05.s6_memorymodel.MenuBoard
import com.androidaccelerator.p01.ch05.s6_memorymodel.volatileRounds
import com.androidaccelerator.p01.ch05.s7_maps.BadKey
import com.androidaccelerator.p01.ch05.s7_maps.TapCounter
import com.androidaccelerator.p01.ch05.s8_cme.ScreenEvents
import com.androidaccelerator.p01.ch05.s8_cme.buggyRemoveSoldOut
import com.androidaccelerator.p01.ch05.s8_cme.removeSoldOut
import java.lang.management.ManagementFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import com.androidaccelerator.p01.ch05.s2_races.buggy.DownloadStats as BuggyStats
import com.androidaccelerator.p01.ch05.s2_races.fixed.DownloadStats as FixedStats
import com.androidaccelerator.p01.ch05.s3_locks.buggy.Account as BuggyAccount
import com.androidaccelerator.p01.ch05.s3_locks.buggy.transfer as buggyTransfer
import com.androidaccelerator.p01.ch05.s3_locks.fixed.Account as FixedAccount
import com.androidaccelerator.p01.ch05.s3_locks.fixed.transfer as fixedTransfer

/** Checks the outputs and the internals that chapter 1.5 promises. */
class ClaimsTest {
    /** Starts [threads] threads at the same moment and waits for all of them. */
    private fun together(threads: Int, block: (Int) -> Unit) {
        val start = CyclicBarrier(threads)
        List(threads) { n -> thread { start.await(); block(n) } }.forEach { it.join() }
    }

    private fun visibilityDemo(variant: String): String {
        val java = System.getProperty("java.home") + "/bin/java"
        return ProcessBuilder(
            java, "-cp", System.getProperty("java.class.path"),
            "com.androidaccelerator.p01.ch05.s2_races.VisibilityHangKt", variant,
        ).redirectErrorStream(true).start().inputStream.bufferedReader().readText().trim()
    }

    @Test
    fun `1_5_1 thread names`() {
        assertEquals("receipt-loader", threadNames().last())
        assertEquals(2, threadNames().size)
    }

    @Test
    fun `1_5_2 plus plus loses updates and AtomicInteger does not`() {
        var lost = 0
        repeat(20) {
            val stats = BuggyStats()
            together(4) { repeat(100_000) { stats.onFinished() } }
            if (stats.finished < 400_000) lost++
        }
        assertTrue(lost > 0, "expected at least one run with lost updates")

        val stats = FixedStats()
        together(4) { repeat(100_000) { stats.onFinished() } }
        assertEquals(400_000, stats.finished)
    }

    @Test
    fun `1_5_2 a plain flag can loop forever and a volatile one stops`() {
        assertEquals("still running", visibilityDemo("buggy"))
        assertEquals("stopped", visibilityDemo("fixed"))
    }

    @Test
    fun `1_5_2 check and change under one lock`() {
        val wallet = Wallet(cents = 1_000)
        val paid = java.util.concurrent.atomic.AtomicInteger()
        together(8) { repeat(1_000) { if (wallet.pay(10)) paid.incrementAndGet() } }
        assertEquals(100, paid.get())
        assertEquals(0, wallet.balance())

        val holder = SessionHolder()
        together(4) { repeat(10_000) { holder.onVisit() } }
        assertEquals(40_000, holder.current.visits)
    }

    @Test
    fun `1_5_3 opposite lock order deadlocks`() {
        val a = BuggyAccount(1, 100_000)
        val b = BuggyAccount(2, 100_000)
        thread(isDaemon = true) { while (true) buggyTransfer(a, b, 1) }
        thread(isDaemon = true) { while (true) buggyTransfer(b, a, 1) }
        val threads = ManagementFactory.getThreadMXBean()
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20)
        while (threads.findMonitorDeadlockedThreads() == null && System.nanoTime() < deadline) Thread.sleep(20)
        assertEquals(2, assertNotNull(threads.findMonitorDeadlockedThreads()).size)
    }

    @Test
    fun `1_5_3 one global order never deadlocks`() {
        val a = FixedAccount(1, 100_000)
        val b = FixedAccount(2, 100_000)
        together(2) { n -> repeat(50_000) { if (n == 0) fixedTransfer(a, b, 1) else fixedTransfer(b, a, 1) } }
        assertEquals(200_000, a.cents + b.cents)
    }

    @Test
    fun `1_5_3 locks`() {
        val prices = PriceTable().apply { update("mug", 900) }
        assertEquals(900, prices.priceOf("mug"))

        val printer = Printer()
        val busy = CountDownLatch(1)
        val done = CountDownLatch(1)
        val other = thread { printer.print { busy.countDown(); done.await() } }
        busy.await()
        assertFalse(printer.tryPrint(50) {})
        done.countDown()
        other.join()
        assertTrue(printer.tryPrint(50) { printer.print {} })       // reentrant: the same thread may enter again
    }

    @Test
    fun `1_5_3 a read lock cannot be upgraded, a write lock can be downgraded`() {
        val lock = ReentrantReadWriteLock()
        lock.readLock().lock()
        assertFalse(lock.writeLock().tryLock())
        lock.readLock().unlock()
        lock.writeLock().lock()
        assertTrue(lock.readLock().tryLock())
    }

    @Test
    fun `1_5_4 core, then queue, then extra threads, then rejection`() {
        val pool = imagePool(core = 1, max = 3, queueSize = 2)
        val gate = CountDownLatch(1)
        val steps = mutableListOf<Pair<Int, Int>>()
        repeat(5) {
            pool.execute { gate.await() }
            steps += pool.poolSize to pool.queue.size
        }
        assertEquals(listOf(1 to 0, 1 to 1, 1 to 2, 2 to 2, 3 to 2), steps)
        assertFailsWith<RejectedExecutionException> { pool.execute {} }
        gate.countDown()
        pool.shutdown()
    }

    @Test
    fun `1_5_4 with an unbounded queue the maximum is never used`() {
        val pool = ThreadPoolExecutor(1, 8, 1, TimeUnit.SECONDS, LinkedBlockingQueue())
        val gate = CountDownLatch(1)
        repeat(100) { pool.execute { gate.await() } }
        assertEquals(1, pool.poolSize)
        assertEquals(99, pool.queue.size)
        gate.countDown()
        pool.shutdown()
    }

    @Test
    fun `1_5_4 CallerRunsPolicy makes the sender do the work, and submit hides exceptions`() {
        val pool = imagePool(1, 1, 1, ThreadPoolExecutor.CallerRunsPolicy())
        val gate = CountDownLatch(1)
        repeat(2) { pool.execute { gate.await() } }
        var ranOn = ""
        pool.execute { ranOn = Thread.currentThread().name }
        assertEquals(Thread.currentThread().name, ranOn)
        gate.countDown()
        pool.shutdown()

        val single = Executors.newSingleThreadExecutor()
        val future = single.submit { error("disk full") }
        assertFailsWith<java.util.concurrent.ExecutionException> { future.get() }
        single.shutdown()
    }

    @Test
    fun `1_5_5 one instance, even with many threads`() {
        val databases = ConcurrentHashMap.newKeySet<OrderDatabase>()
        val caches = ConcurrentHashMap.newKeySet<ImageCache>()
        together(16) { databases += OrderDatabase.get("orders.db"); caches += ImageCache.shared }
        assertEquals(1, databases.size)
        assertEquals(1, caches.size)
        FeatureFlags.override("new_checkout", true)
        assertTrue(FeatureFlags.isOn("new_checkout"))
    }

    @Test
    fun `1_5_6 with volatile fields at least one cook sees the other`() {
        assertEquals(0, volatileRounds(200_000))
        val board = MenuBoard()
        assertNull(board.read())
        board.publish(listOf("Soup"))
        assertEquals(listOf("Soup"), board.read())
    }

    private fun tableOf(map: HashMap<*, *>): Array<*>? =
        HashMap::class.java.getDeclaredField("table").apply { isAccessible = true }.get(map) as Array<*>?

    @Test
    fun `1_5_7 a HashMap is lazy, and doubles after 12 entries`() {
        val map = HashMap<Int, String>()
        assertNull(tableOf(map))
        (1..12).forEach { map[it] = "" }
        assertEquals(16, tableOf(map)?.size)
        map[13] = ""
        assertEquals(32, tableOf(map)?.size)
    }

    @Test
    fun `1_5_7 a crowded bucket first grows the table, then becomes a tree`() {
        val map = HashMap<BadKey, Int>()
        val sizes = mutableListOf<Int>()
        val kinds = mutableListOf<String>()
        (1..11).forEach { n ->
            map[BadKey(n)] = n
            val table = tableOf(map)!!
            sizes += table.size
            kinds += table.filterNotNull().single().javaClass.simpleName
        }
        assertEquals(List(8) { 16 } + listOf(32, 64, 64), sizes)
        assertEquals(List(10) { "Node" } + "TreeNode", kinds)
        assertEquals(7, map[BadKey(7)])
    }

    @Test
    fun `1_5_7 two safe calls are not one atomic call`() {
        var lost = 0
        repeat(20) {
            val counter = TapCounter()
            together(4) { repeat(20_000) { counter.buggyOnTap("pay") } }
            if (counter.count("pay") < 80_000) lost++
        }
        assertTrue(lost > 0)
        val counter = TapCounter()
        together(4) { repeat(20_000) { counter.onTap("pay") } }
        assertEquals(80_000, counter.count("pay"))
    }

    @Test
    fun `1_5_7 ConcurrentHashMap refuses null and nested updates`() {
        val map = ConcurrentHashMap<String, String>()
        @Suppress("UNCHECKED_CAST")
        assertFailsWith<NullPointerException> { (map as MutableMap<String, String?>)["a"] = null }
        val error = assertFailsWith<IllegalStateException> {
            map.computeIfAbsent("a") { map.computeIfAbsent("a") { "inner" } }
        }
        assertEquals("Recursive update", error.message)
    }

    @Test
    fun `1_5_8 removing inside a for loop`() {
        assertFailsWith<ConcurrentModificationException> {
            buggyRemoveSoldOut(mutableListOf("Mug", "Tea", "Cup"), setOf("Mug"))
        }
        // The second-to-last element: no exception, and the last element is never looked at.
        val cart = mutableListOf("Mug", "Tea", "Cup")
        buggyRemoveSoldOut(cart, setOf("Tea", "Cup"))
        assertEquals(listOf("Mug", "Cup"), cart)

        val fixed = mutableListOf("Mug", "Tea", "Cup")
        removeSoldOut(fixed, setOf("Tea", "Cup"))
        assertEquals(listOf("Mug"), fixed)
    }

    @Test
    fun `1_5_8 snapshots and weakly consistent iterators`() {
        val events = ScreenEvents()
        val received = mutableListOf<String>()
        lateinit var once: (String) -> Unit
        once = { received += "once $it"; events.remove(once) }
        events.add(once)
        events.add { received += "always $it" }
        events.send("open")
        events.send("close")
        assertEquals(listOf("once open", "always open", "always close"), received)

        val map = ConcurrentHashMap(mapOf("a" to 1, "b" to 2))
        for (key in map.keys) map.remove(key)               // no exception
        assertTrue(map.isEmpty())
        assertSame(FeatureFlags, FeatureFlags)
    }
}
