package com.androidaccelerator.p02.ch03

import com.androidaccelerator.p02.ch03.s2_statemachine.CheckoutContinuation
import com.androidaccelerator.p02.ch03.s2_statemachine.Shop
import com.androidaccelerator.p02.ch03.s2_statemachine.checkout
import com.androidaccelerator.p02.ch03.s2_statemachine.checkoutByHand
import com.androidaccelerator.p02.ch03.s3_interceptor.PostingInterceptor
import com.androidaccelerator.p02.ch03.s6_callbacks.LocationCallback
import com.androidaccelerator.p02.ch03.s6_callbacks.LocationException
import com.androidaccelerator.p02.ch03.s6_callbacks.LocationSdk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.intrinsics.COROUTINE_SUSPENDED
import kotlin.coroutines.resume
import kotlin.coroutines.startCoroutine
import kotlin.coroutines.suspendCoroutine
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.test.assertTrue
import com.androidaccelerator.p02.ch03.s6_callbacks.buggy.awaitPlace as buggyAwaitPlace
import com.androidaccelerator.p02.ch03.s6_callbacks.fixed.awaitPlace as fixedAwaitPlace

class ClaimsTest {
    // 2.3.1
    @Test fun `a suspend function gets a Continuation and returns Object`() {
        val method = Class.forName("com.androidaccelerator.p02.ch03.s2_statemachine.CheckoutKt")
            .methods.single { it.name == "checkout" }
        assertContentEquals(arrayOf(Shop::class.java, Int::class.java, Continuation::class.java), method.parameterTypes)
        assertEquals(Any::class.java, method.returnType)
    }

    // 2.3.2
    /** Suspends on every call, until [answer] is called. */
    private class SlowShop : Shop {
        val calls = mutableListOf<String>()
        private var waiting: (() -> Unit)? = null
        fun answer() = waiting!!.also { waiting = null }()
        private suspend fun <T> later(name: String, value: T): T = suspendCoroutine { c ->
            calls += name
            waiting = { c.resume(value) }
        }
        override suspend fun login() = later("login", "Mina")
        override suspend fun price(user: String, items: Int) = later("price", items * 250)
        override suspend fun pay(user: String, cents: Int) = later("pay", "id-1")
    }

    private class FastShop : Shop {
        override suspend fun login() = "Mina"
        override suspend fun price(user: String, items: Int) = items * 250
        override suspend fun pay(user: String, cents: Int) = "id-1"
    }

    private var finished: String? = null
    private val completion = Continuation<String>(EmptyCoroutineContext) { finished = it.getOrThrow() }

    @Test fun `the hand-written state machine stops and goes on three times`() {
        val shop = SlowShop()
        val c = CheckoutContinuation(shop, 2, completion)
        assertSame(COROUTINE_SUSPENDED, checkoutByHand(c))
        assertEquals(1, c.label)
        shop.answer(); assertEquals(2, c.label); assertEquals("Mina", c.user)
        shop.answer(); assertEquals(3, c.label); assertEquals(500, c.cents)
        shop.answer()
        assertEquals("Mina paid 500 (id-1)", finished)
        assertEquals(listOf("login", "price", "pay"), shop.calls)
    }

    @Test fun `without suspension it returns the result directly, like the real one`() {
        assertEquals("Mina paid 500 (id-1)", checkoutByHand(CheckoutContinuation(FastShop(), 2, completion)))
        assertEquals("Mina paid 500 (id-1)", runBlocking { checkout(FastShop(), 2) })
        @Suppress("UNCHECKED_CAST")
        val raw = ::checkout as (Shop, Int, Continuation<String>) -> Any?
        assertSame(COROUTINE_SUSPENDED, raw(SlowShop(), 2, completion))
        assertEquals("Mina paid 500 (id-1)", raw(FastShop(), 2, completion))
    }

    @Test fun `the compiler's continuation has a label and fields for the locals`() {
        val fields = Class.forName("com.androidaccelerator.p02.ch03.s2_statemachine.CheckoutKt\$checkout$1")
            .declaredFields.map { it.name }
        println("fields: $fields")
        assertTrue("label" in fields && "result" in fields && "L$0" in fields)
    }

    // 2.3.3
    @Test fun `each piece goes through the interceptor`() {
        val queue = ArrayDeque<Runnable>()
        val shop = SlowShop()
        val block: suspend () -> String = { checkout(shop, 2) }
        block.startCoroutine(Continuation(PostingInterceptor { queue += it }) { finished = it.getOrThrow() })
        var posts = 0
        while (true) {
            queue.removeFirst().run(); posts++
            if (finished != null) break
            shop.answer()
        }
        assertEquals(4, posts)                      // the start, and one per suspension
    }

    // 2.3.5
    @Test fun `switching from Default to IO usually keeps the thread`() = runBlocking {
        val same = (1..100).count {
            withContext(Dispatchers.Default) {
                val before = Thread.currentThread()
                withContext(Dispatchers.IO) { Thread.currentThread() === before }
            }
        }
        println("same thread: $same of 100")
        assertTrue(same > 50)
    }

    private fun canRunAtOnce(count: Int, dispatcher: CoroutineDispatcher): Boolean = runBlocking {
        val all = CountDownLatch(count)
        val jobs = List(count) { launch(dispatcher) { all.countDown(); all.await(700, TimeUnit.MILLISECONDS) } }
        jobs.forEach { it.join() }
        val left = all.count
        left == 0L && jobs.none { it.isCancelled }
    }

    @Test fun `IO runs 64 blocking tasks at once, a view of it can have more`() {
        assertTrue(canRunAtOnce(64, Dispatchers.IO))
        assertTrue(canRunAtOnce(100, Dispatchers.IO.limitedParallelism(100)))
        val started = java.util.concurrent.atomic.AtomicInteger()
        val gate = CountDownLatch(1)
        runBlocking {
            repeat(80) { launch(Dispatchers.IO) { started.incrementAndGet(); gate.await() } }
            launch(Dispatchers.Default) { delay(300); assertEquals(64, started.get()); gate.countDown() }
        }
    }

    // 2.3.6
    private class FakeSdk(val answer: (LocationCallback) -> Unit) : LocationSdk {
        val open = mutableListOf<LocationCallback>()
        override fun request(callback: LocationCallback) { open += callback; answer(callback) }
        override fun cancel(callback: LocationCallback) { open -= callback }
    }

    @Test fun `the buggy wrapper ignores cancellation and errors`() = runBlocking {
        val sdk = FakeSdk { }
        val job = launch(start = CoroutineStart.UNDISPATCHED) { sdk.buggyAwaitPlace() }
        job.cancel()
        assertEquals(null, withTimeoutOrNull(200) { job.join() })            // still waiting
        assertEquals(1, sdk.open.size)
        sdk.open.single().onLocation("Home")                                   // only this frees it
        job.join()
    }

    @Test fun `the fixed wrapper cancels the request and reports errors`() = runBlocking {
        val sdk = FakeSdk { }
        val job = launch(start = CoroutineStart.UNDISPATCHED) { sdk.fixedAwaitPlace() }
        job.cancel()
        job.join()
        assertEquals(0, sdk.open.size)
        assertEquals("Home", FakeSdk { it.onLocation("Home"); it.onLocation("Work") }.fixedAwaitPlace())
        assertFailsWith<LocationException> { FakeSdk { it.onError("no signal") }.fixedAwaitPlace() }
        Unit
    }

    @Test fun `resuming twice is an error, except after a cancellation`() = runBlocking {
        assertFailsWith<IllegalStateException> { suspendCoroutine<Int> { it.resume(1); it.resume(2) } }
        assertFailsWith<IllegalStateException> { suspendCancellableCoroutine<Int> { it.resume(1); it.resume(2) } }
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            suspendCancellableCoroutine<Int> { c -> c.invokeOnCancellation { c.resume(1) } }
        }
        job.cancel(); job.join()
    }
}
