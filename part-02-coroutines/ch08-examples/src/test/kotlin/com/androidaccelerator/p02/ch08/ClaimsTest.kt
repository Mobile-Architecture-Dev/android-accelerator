@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch08

import com.androidaccelerator.p02.ch08.s1_rx.Shop
import com.androidaccelerator.p02.ch08.s2_mapping.*
import com.androidaccelerator.p02.ch08.s3_interop.*
import io.reactivex.rxjava3.core.*
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.disposables.Disposable
import io.reactivex.rxjava3.exceptions.*
import io.reactivex.rxjava3.plugins.RxJavaPlugins
import io.reactivex.rxjava3.schedulers.Schedulers
import io.reactivex.rxjava3.schedulers.TestScheduler
import io.reactivex.rxjava3.subjects.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.rx3.*
import kotlinx.coroutines.test.*
import java.io.IOException
import java.util.concurrent.*
import java.util.concurrent.TimeUnit.MILLISECONDS
import kotlin.test.*
import com.androidaccelerator.p02.ch08.s1_rx.buggy.ProductPresenter as BuggyPresenter
import com.androidaccelerator.p02.ch08.s1_rx.fixed.ProductPresenter as FixedPresenter

private class FakeShop(val prices: Observable<Int> = Observable.never(), val product: Single<String> = Single.just("Lamp")) : Shop {
    override fun product(id: String) = product
    override fun coupon(user: String): Maybe<String> = Maybe.empty()
    override fun buy(id: String): Completable = Completable.complete()
    override fun prices(id: String) = prices
}

class ClaimsTest {
    private fun named(name: String) = Schedulers.from(Executors.newSingleThreadExecutor { Thread(it, name).apply { isDaemon = true } })
    private fun thread() = Thread.currentThread().name

    // 2.8.1
    @Test fun `subscribeOn twice - the one closest to the source wins`() {
        val seen = ConcurrentHashMap<String, String>()
        Observable.fromCallable { seen["source"] = thread(); 1 }
            .subscribeOn(named("first")).subscribeOn(named("second"))
            .doOnNext { seen["after"] = thread() }.blockingFirst()
        assertEquals(mapOf("source" to "first", "after" to "first"), seen.toMap())
    }

    @Test fun `observeOn changes everything below it, each time`() {
        val seen = CopyOnWriteArrayList<String>()
        Observable.just(1).subscribeOn(named("io")).doOnNext { seen += thread() }
            .observeOn(named("a")).doOnNext { seen += thread() }.observeOn(named("b")).doOnNext { seen += thread() }.blockingFirst()
        assertEquals(listOf("io", "a", "b"), seen.toList())
    }

    @Test fun `the hook - the spinner is shown from the wrong thread`() {
        val seen = ConcurrentHashMap<String, String>(); val done = CountDownLatch(1)
        Observable.just("cart").switchMapSingle { Single.fromCallable { seen["price"] = thread(); 5 }.subscribeOn(named("io")) }
            .observeOn(named("main")).doOnSubscribe { seen["spinner"] = thread() }.subscribeOn(named("computation"))
            .subscribe({ seen["render"] = thread(); done.countDown() }, { })
        assertTrue(done.await(2, TimeUnit.SECONDS)); assertEquals(mapOf("price" to "io", "spinner" to "computation", "render" to "main"), seen.toMap())
    }

    @Test fun `dispose interrupts the thread, cancelling a coroutine does not`() {
        val started = CountDownLatch(2); val rx = CountDownLatch(1); val co = CountDownLatch(1)
        val d = Single.fromCallable { started.countDown(); try { Thread.sleep(1_000) } catch (e: InterruptedException) { rx.countDown() }; 1 }.subscribeOn(Schedulers.io()).subscribe({ }, { })
        val job = CoroutineScope(Dispatchers.IO).launch { started.countDown(); try { Thread.sleep(500) } catch (e: InterruptedException) { co.countDown() } }
        started.await(); Thread.sleep(50); d.dispose(); job.cancel()
        assertTrue(rx.await(400, MILLISECONDS)); assertFalse(co.await(600, MILLISECONDS))
    }

    @Test fun `nothing runs without subscribe, and each subscriber starts it again`() {
        var runs = 0; val s = Single.fromCallable { ++runs }
        assertEquals(0, runs); s.subscribe(); s.subscribe(); assertEquals(2, runs)
    }

    @Test fun `dispose is final, clear is not`() {
        val prices = PublishSubject.create<Int>(); val main = Schedulers.trampoline(); val shown = CopyOnWriteArrayList<Int>()
        val buggy = BuggyPresenter(FakeShop(prices), main); buggy.start { shown += it }; Thread.sleep(100); prices.onNext(1); buggy.stop(); buggy.start { shown += it }; Thread.sleep(100); prices.onNext(2)
        assertEquals(listOf(1), shown.toList()); assertFalse(prices.hasObservers())
        val fixed = FixedPresenter(FakeShop(prices), main); fixed.start({ shown += it }, {}); Thread.sleep(100); fixed.stop(); assertFalse(prices.hasObservers()); fixed.start({ shown += it }, {}); Thread.sleep(100); prices.onNext(3)
        assertEquals(listOf(1, 3), shown.toList())
        val c = CompositeDisposable(); c.dispose(); val d = Disposable.empty(); c.add(d); assertTrue(d.isDisposed)
    }

    @Test fun `an error without a handler, and an error after dispose, go to the global hook`() {
        val hook = CopyOnWriteArrayList<Throwable>(); RxJavaPlugins.setErrorHandler { hook += it }
        try {
            Single.error<Int>(IOException("offline")).subscribe({ })
            lateinit var emitter: SingleEmitter<Int>
            Single.create<Int> { emitter = it }.subscribe({ }, { }).dispose(); emitter.onError(IOException("too late"))
        } finally { RxJavaPlugins.reset() }
        assertEquals(listOf("OnErrorNotImplementedException", "UndeliverableException"), hook.map { it::class.simpleName })
    }

    @Test fun `flowable complains, observable buffers`() {
        val clock = TestScheduler()
        val f = Flowable.interval(1, MILLISECONDS, clock).observeOn(TestScheduler()).test(); clock.advanceTimeBy(1_000, MILLISECONDS)
        val main = TestScheduler(); val src = PublishSubject.create<Int>(); val o = src.observeOn(main).test(); repeat(100_000) { src.onNext(it) }; main.triggerActions(); assertEquals(100_000, o.values().size)
        val main2 = TestScheduler(); val f2 = Flowable.interval(1, MILLISECONDS, clock).observeOn(main2).test(); clock.advanceTimeBy(1_000, MILLISECONDS); main2.triggerActions()
        println("flowable: ${f2.values().size} values, then an error"); f2.assertError(MissingBackpressureException::class.java); f.cancel()
    }

    // 2.8.2
    @Test fun `both searches give the same result`() {
        val clock = TestScheduler(); val typed = PublishSubject.create<String>()
        fun answer(q: String): Single<String> = if (q == "bad") Single.error(IOException()) else Single.timer(if (q == "kot") 5_000 else 100, MILLISECONDS, clock).map { "$q!" }
        val rx = rxSearch(typed, ::answer, clock).test()
        val steps = listOf("k" to 100L, "kot" to 1_000L, "kotlin" to 1_000L, "bad" to 1_000L, "java" to 9_000L)
        for ((q, p) in steps) { typed.onNext(q); clock.advanceTimeBy(p, MILLISECONDS) }
        val flow = mutableListOf<String>()
        runTest { flowSearch(flow { for ((q, p) in steps) { emit(q); delay(p) } }) { q -> if (q == "bad") throw IOException(); delay(if (q == "kot") 5_000 else 100); "$q!" }.toList(flow) }
        assertEquals(listOf("kotlin!", "offline", "java!"), flow); assertEquals(flow, rx.values())
    }

    @Test fun `flatMap has different limits`() = runTest {
        var rx = 0; Observable.range(1, 1_000).flatMap { rx++; Observable.never<Int>() }.subscribe()
        var fl = 0; Flowable.range(1, 1_000).flatMap { fl++; Flowable.never<Int>() }.subscribe()
        var co = 0; backgroundScope.launch { (1..1_000).asFlow().flatMapMerge { flow<Int> { co++; awaitCancellation() } }.collect() }; runCurrent()
        assertEquals(listOf(1_000, 128, 16), listOf(rx, fl, co))
    }

    @Test fun `BehaviorSubject reports equal values, StateFlow does not`() = runTest {
        val subject = BehaviorSubject.createDefault(1); val rx = subject.test(); subject.onNext(1); subject.onNext(1); assertEquals(3, rx.values().size)
        val state = MutableStateFlow(1); val seen = mutableListOf<Int>(); backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { state.collect { seen += it } }
        state.value = 1; state.value = 1; assertEquals(listOf(1), seen)
        val failed = BehaviorSubject.createDefault(1); failed.onError(IOException()); failed.test().assertError(IOException::class.java)
        assertFailsWith<NullPointerException> { @Suppress("UNCHECKED_CAST") (subject as BehaviorSubject<Any?>).onNext(null) }
    }

    @Test fun `await disposes on cancellation, and throws the original error`() = runTest {
        var disposed = false
        val client = ShopClient(FakeShop(product = Single.never<String>().doOnDispose { disposed = true }))
        val job = launch { client.product("1") }; runCurrent(); job.cancelAndJoin(); assertTrue(disposed)
        val e = assertFailsWith<IOException> { ShopClient(FakeShop(product = Single.error(IOException("offline")))).product("1") }; assertEquals("offline", e.message)
    }

    @Test fun `dispose cancels the coroutine, and rxSingle runs on Default`(): Unit = runBlocking {
        val started = CompletableDeferred<String>(); val cancelled = CompletableDeferred<Unit>()
        val d = rxSingle { started.complete(thread()); try { awaitCancellation() } finally { cancelled.complete(Unit) } }.subscribe({ }, { })
        val t = started.await(); println("rxSingle runs on $t"); assertTrue("DefaultDispatcher" in t); d.dispose(); withTimeout(1_000) { cancelled.await() }
    }

    @Test fun `asFlow blocks a fast source when its buffer is full`(): Unit = runBlocking {
        val subject = PublishSubject.create<Int>(); val sent = java.util.concurrent.atomic.AtomicInteger()
        val job = launch(Dispatchers.Default) { subject.asFlow().collect { awaitCancellation() } }
        while (!subject.hasObservers()) delay(5)
        val t = Thread { runCatching { repeat(1_000) { subject.onNext(it); sent.incrementAndGet() } } }.apply { isDaemon = true; start() }
        delay(300); println("asFlow: source stuck after ${sent.get()}"); assertTrue(t.isAlive); job.cancelAndJoin(); t.join(1_000)
        val s2 = PublishSubject.create<Int>(); val seen = CopyOnWriteArrayList<Int>(); val gate = CompletableDeferred<Unit>()
        val j2 = launch(Dispatchers.Default) { s2.asFlow().conflate().collect { seen += it; gate.await() } }
        while (!s2.hasObservers()) delay(5)
        repeat(1_000) { s2.onNext(it) }; gate.complete(Unit); delay(200); println("conflated: $seen"); assertEquals(999, seen.last()); j2.cancel()
    }

    @Test fun `there and back`() {
        val rx = RxShopClient(ShopClient(FakeShop(prices = Observable.just(1, 2, 3))))
        assertEquals("Lamp", rx.product("1").blockingGet()); assertEquals(listOf(1, 2, 3), rx.prices("1").toList().blockingGet())
    }
}
