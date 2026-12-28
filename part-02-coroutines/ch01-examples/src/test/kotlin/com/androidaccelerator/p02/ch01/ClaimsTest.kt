@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch01

import com.androidaccelerator.p02.ch01.s2_suspend.brew
import com.androidaccelerator.p02.ch01.s2_suspend.brewBlocking
import com.androidaccelerator.p02.ch01.s3_builders.loadTitleBlocking
import com.androidaccelerator.p02.ch01.s3_builders.order
import com.androidaccelerator.p02.ch01.s4_scopes.LeakySearchScreen
import com.androidaccelerator.p02.ch01.s4_scopes.SearchScreen
import com.androidaccelerator.p02.ch01.s5_context.context
import com.androidaccelerator.p02.ch01.s5_context.describe
import com.androidaccelerator.p02.ch01.s5_context.inherit
import com.androidaccelerator.p02.ch01.s5_context.name
import com.androidaccelerator.p02.ch01.s5_context.renamed
import com.androidaccelerator.p02.ch01.s6_dispatchers.Order
import com.androidaccelerator.p02.ch01.s6_dispatchers.OrderDao
import com.androidaccelerator.p02.ch01.s7_parallel.Home
import com.androidaccelerator.p02.ch01.s7_parallel.ShopApi
import com.androidaccelerator.p02.ch01.s7_parallel.ShopHome
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.measureTime
import com.androidaccelerator.p02.ch01.s2_suspend.buggy.SettingsStore as BuggyStore
import com.androidaccelerator.p02.ch01.s2_suspend.fixed.SettingsStore as FixedStore
import com.androidaccelerator.p02.ch01.s6_dispatchers.buggy.OrderRepository as BuggyRepository
import com.androidaccelerator.p02.ch01.s6_dispatchers.fixed.OrderRepository as FixedRepository

class ClaimsTest {
    // 2.1.2
    @Test fun `one thread makes three coffees at once if it suspends`() {
        val suspending = measureTime { runBlocking { repeat(3) { launch { brew("Latte") } } } }
        val blocking = measureTime { runBlocking { repeat(3) { launch { brewBlocking("Latte") } } } }
        println("suspending: $suspending, blocking: $blocking")
        assertTrue(suspending.inWholeMilliseconds in 300..700)
        assertTrue(blocking.inWholeMilliseconds >= 900)
    }

    /** A File whose path is read by `readText`, so we learn which thread opens it. */
    private class SpyFile(path: String) : File(path) {
        val threads = mutableSetOf<Thread>()
        override fun getPath(): String = super.getPath().also { threads += Thread.currentThread() }
    }

    @Test fun `suspend alone does not leave the caller's thread`() = runBlocking {
        val real = File.createTempFile("settings", ".txt").apply { writeText("dark=true"); deleteOnExit() }
        val main = Thread.currentThread()
        val first = SpyFile(real.path).apply { threads.clear() }
        assertEquals("dark=true", BuggyStore(first).load())
        assertEquals(setOf(main), first.threads.toSet())
        val second = SpyFile(real.path).apply { threads.clear() }
        assertEquals("dark=true", FixedStore(second).load())
        assertFalse(main in second.threads)
    }

    // 2.1.3
    @Test fun `launch has no result, async has one`() = runTest {
        val log = mutableListOf<String>()
        order(log)
        advanceUntilIdle()
        assertEquals(listOf("table cleaned", "got cappuccino", "cleaning done: true"), log)
        assertEquals(200, currentTime)
    }

    @Test fun `runBlocking on the thread it needs never returns`() {
        val executor = Executors.newSingleThreadExecutor()
        val thread = executor.asCoroutineDispatcher()
        val done = CountDownLatch(1)
        executor.execute { loadTitleBlocking(thread); done.countDown() }
        assertFalse(done.await(500, TimeUnit.MILLISECONDS))
        executor.shutdownNow()

        assertEquals("Inbox", loadTitleBlocking(Dispatchers.Default))      // from another thread it works
    }

    // 2.1.4
    @Test fun `a closed scope cancels its work and ignores new work`() = runTest {
        val screen = SearchScreen(StandardTestDispatcher(testScheduler))
        val job = screen.search()
        delay(500)
        screen.close()
        advanceUntilIdle()
        assertTrue(job.isCancelled)
        assertEquals(0, screen.results)
        assertTrue(screen.search().isCancelled)                              // no error, it never runs
    }

    @Test fun `GlobalScope goes on after the screen is closed`() = runBlocking {
        val screen = LeakySearchScreen()
        val job = screen.search()
        screen.close()
        job.join()
        assertEquals(42, screen.results)
    }

    // 2.1.5
    @Test fun `the context works like a map`() = runBlocking {
        assertEquals("sync", name)
        assertEquals("upload", renamed[CoroutineName]?.name)
        assertEquals("sync", context[CoroutineName]?.name)
        assertNull(context[kotlinx.coroutines.Job])
        assertEquals("sync, has a job: true", withContext(context) { describe() })
        val log = mutableListOf<String>()
        inherit(log).join()
        assertEquals(listOf("name: parent", "same job: false"), log)
    }

    // 2.1.6
    @Test fun `the launching repository says saved too early`() = runBlocking {
        val gate = CountDownLatch(1)
        val saved = mutableListOf<Order>()
        val dao = OrderDao { gate.await(); saved += it }
        BuggyRepository(dao, Dispatchers.IO).save(Order("7"))
        assertEquals(emptyList(), saved.toList())                            // save() has returned
        gate.countDown()
        FixedRepository(dao, Dispatchers.IO).save(Order("8"))
        assertTrue(Order("8") in saved)
    }

    @Test fun `withContext reports the failure to the caller`() {
        val failing = OrderDao { error("disk full") }
        assertFailsWith<IllegalStateException> {
            runBlocking { FixedRepository(failing, Dispatchers.IO).save(Order("9")) }
        }
    }

    @Test fun `Unconfined resumes on whatever thread comes along`() = runBlocking {
        val before = Thread.currentThread()
        lateinit var first: Thread
        lateinit var second: Thread
        launch(Dispatchers.Unconfined) {
            first = Thread.currentThread()
            delay(10)
            second = Thread.currentThread()
        }.join()
        assertEquals(before, first)
        assertNotEquals(before, second)
    }

    // 2.1.7
    private object Api : ShopApi {
        override suspend fun user(): String { delay(300); return "Mina" }
        override suspend fun offers(): List<String> { delay(400); return listOf("Mug") }
        override suspend fun price(item: String): Int { delay(100L * item.length); return item.length }
    }

    private suspend fun TestScope.timeOf(block: suspend ShopHome.() -> Home): Long {
        val start = currentTime
        assertEquals(Home("Mina", listOf("Mug")), ShopHome(Api).block())
        return currentTime - start
    }

    @Test fun `only real parallel is fast`() = runTest {
        assertEquals(700, timeOf { sequential() })
        assertEquals(400, timeOf { parallel() })
        assertEquals(700, timeOf { fakeParallel() })
        assertEquals(700, timeOf { lazy() })
    }

    @Test fun `awaitAll keeps the order`() = runTest {
        assertEquals(listOf(4, 1, 2), ShopHome(Api).prices(listOf("lamp", "a", "bb")))
        assertEquals(400, currentTime)
    }

    @Test fun `a lazy async that nobody starts blocks its scope forever`() = runTest {
        assertEquals("Hello, Mina!", ShopHome(Api).greeting(isGuest = false))
        assertNull(withTimeoutOrNull(3_600_000) { ShopHome(Api).greeting(isGuest = true) })
    }
}
