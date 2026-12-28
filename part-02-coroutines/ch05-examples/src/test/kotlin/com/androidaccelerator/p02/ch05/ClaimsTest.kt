@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch05

import com.androidaccelerator.p02.ch05.s1_hot.Radio
import com.androidaccelerator.p02.ch05.s1_hot.podcast
import com.androidaccelerator.p02.ch05.s2_state.Cart
import com.androidaccelerator.p02.ch05.s2_state.SilentCart
import com.androidaccelerator.p02.ch05.s4_channels.report
import com.androidaccelerator.p02.ch05.s4_channels.resizeAll
import com.androidaccelerator.p02.ch05.s5_sharing.ExpensiveModel
import com.androidaccelerator.p02.ch05.s5_sharing.WeatherModel
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import kotlin.test.*
import com.androidaccelerator.p02.ch05.s6_events.buggy.LoginModel as BuggyLogin
import com.androidaccelerator.p02.ch05.s6_events.fixed.LoginModel as FixedLogin

class ClaimsTest {
    // 2.5.1
    @Test fun `podcast from the start, radio from now on`() = runTest {
        val late = mutableListOf<String>()
        val radio = Radio()
        backgroundScope.launch { radio.broadcast() }
        advanceTimeBy(500)
        backgroundScope.launch { radio.program.collect { late += it } }
        advanceTimeBy(5_000)
        assertEquals(listOf("minute 2", "minute 3"), late)
        assertEquals(3, podcast.toList().size)
    }

    @Test fun `collecting a hot flow never ends`() = runTest {
        var after = false
        val job = launch { MutableStateFlow(1).collect { }; @Suppress("UNREACHABLE_CODE") run { after = true } }
        advanceUntilIdle(); assertTrue(job.isActive); assertFalse(after); job.cancel()
    }

    // 2.5.2
    @Test fun `StateFlow - equal values are ignored, fast ones are skipped`() = runTest {
        val state = MutableStateFlow(0); val seen = mutableListOf<Int>()
        backgroundScope.launch { state.collect { seen += it; delay(100) } }
        runCurrent()
        for (i in 1..5) state.value = i
        advanceTimeBy(1_000); assertEquals(listOf(0, 5), seen)
        state.value = 5; advanceTimeBy(1_000); assertEquals(listOf(0, 5), seen)
        state.value = 6; state.value = 5; advanceTimeBy(1_000); assertEquals(listOf(0, 5), seen)  // there and back: nobody noticed
    }

    @Test fun `a changed list in place stays silent`() = runTest {
        val good = Cart(); val bad = SilentCart(); val g = mutableListOf<Int>(); val b = mutableListOf<Int>()
        backgroundScope.launch { good.state.collect { g += it.items.size } }
        backgroundScope.launch { bad.state.collect { b += it.size } }
        runCurrent(); good.add("tea"); bad.add("tea"); runCurrent()
        assertEquals(listOf(0, 1), g); assertEquals(listOf(0), b)
    }

    // 2.5.3
    @Test fun `SharedFlow - replay, no subscribers, tryEmit`() = runTest {
        val plain = MutableSharedFlow<Int>()
        plain.emit(1)                                   // returns at once, and the value is lost
        assertTrue(plain.tryEmit(2))
        val seen = mutableListOf<Int>()
        backgroundScope.launch { plain.collect { seen += it } }; runCurrent()
        assertFalse(plain.tryEmit(3))                   // a subscriber, but no buffer
        plain.emit(4); runCurrent(); assertEquals(listOf(4), seen)
        val replay = MutableSharedFlow<Int>(replay = 2)
        for (i in 1..5) replay.emit(i)
        assertEquals(listOf(4, 5), replay.replayCache); assertEquals(listOf(4, 5), replay.take(2).toList())
        // equal values are not ignored
        val same = mutableListOf<Int>(); backgroundScope.launch { plain.collect { same += it } }; runCurrent()
        plain.emit(7); plain.emit(7); runCurrent(); assertEquals(listOf(7, 7), same)
    }

    @Test fun `SharedFlow - the slowest subscriber slows down emit`() = runTest {
        val flow = MutableSharedFlow<Int>()
        backgroundScope.launch { flow.collect { } }; backgroundScope.launch { flow.collect { delay(1_000) } }; runCurrent()
        repeat(3) { flow.emit(it) }
        println("3 emits took $currentTime ms"); assertEquals(2_000, currentTime)
        val dropping = MutableSharedFlow<Int>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
        val seen = mutableListOf<Int>(); backgroundScope.launch { dropping.collect { seen += it; delay(1_000) } }; runCurrent()
        val t = currentTime; for (i in 1..5) assertTrue(dropping.tryEmit(i)); assertEquals(t, currentTime)
        advanceTimeBy(5_000); assertEquals(listOf(5), seen)
    }

    @Test fun `StateFlow rebuilt from SharedFlow`() = runTest {
        val shared = MutableSharedFlow<Int>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
        shared.tryEmit(0)
        val like = shared.distinctUntilChanged(); val seen = mutableListOf<Int>()
        backgroundScope.launch { like.collect { seen += it } }; runCurrent()
        shared.tryEmit(0); runCurrent(); shared.tryEmit(1); runCurrent(); assertEquals(listOf(0, 1), seen)
    }

    // 2.5.4
    @Test fun `channel types`() = runTest {
        suspend fun fits(capacity: Int): Int { val c = Channel<Int>(capacity); var n = 0; while (n < 1_000 && c.trySend(n).isSuccess) n++; return n }
        assertEquals(0, fits(Channel.RENDEZVOUS)); assertEquals(64, fits(Channel.BUFFERED)); assertEquals(1_000, fits(Channel.UNLIMITED)); assertEquals(5, fits(5))
        val c = Channel<Int>(Channel.CONFLATED); repeat(5) { c.trySend(it) }; assertEquals(4, c.receive())
    }

    @Test fun `each element goes to one receiver`() = runTest {
        val photos = Channel<Int>(Channel.UNLIMITED); repeat(6) { photos.send(it) }; photos.close()
        val done = mutableListOf<Pair<Int, Int>>()
        resizeAll(photos, workers = 3) { w, p -> done += w to p }
        assertEquals(6, done.size); assertEquals((0..5).toSet(), done.map { it.second }.toSet()); assertEquals(setOf(0, 1, 2), done.map { it.first }.toSet()); assertEquals(200, currentTime)
        val log = Channel<String>(); val jobs = listOf(launch { report("a", log) }, launch { report("b", log) })
        val lines = List(4) { log.receive() }; assertEquals(setOf("a 0", "a 1", "b 0", "b 1"), lines.toSet()); jobs.joinAll()
    }

    @Test fun `receiveAsFlow splits, consumeAsFlow closes`() = runTest {
        val c = Channel<Int>(Channel.UNLIMITED); val a = mutableListOf<Int>(); val b = mutableListOf<Int>()
        backgroundScope.launch { c.receiveAsFlow().collect { a += it } }; backgroundScope.launch { c.receiveAsFlow().collect { b += it } }; runCurrent()
        repeat(4) { c.send(it); runCurrent() }
        assertEquals(4, a.size + b.size); assertTrue(a.isNotEmpty() && b.isNotEmpty())
    }

    // 2.5.5
    private class Source { var starts = 0; var active = 0
        val flow = flow { starts++; active++; try { var i = 0; while (true) { emit(i++); delay(1_000) } } finally { active-- } } }

    @Test fun `WhileSubscribed 5000 survives a short break, not a long one`() = runTest {
        val s = Source(); val model = WeatherModel(s.flow, backgroundScope)
        runCurrent(); assertEquals(0, s.starts)
        var ui = launch { model.temperature.collect { } }; advanceTimeBy(2_500); assertEquals(1, s.starts)
        ui.cancel(); advanceTimeBy(1_000)                                     // rotation
        ui = launch { model.temperature.collect { } }; advanceTimeBy(1_000); assertEquals(1, s.starts)
        ui.cancel(); advanceTimeBy(4_999); assertEquals(1, s.active); advanceTimeBy(2); assertEquals(0, s.active)
        val last = model.temperature.value; assertNotNull(last)               // the last value stays
        ui = launch { model.temperature.collect { } }; runCurrent(); assertEquals(2, s.starts); ui.cancel()
    }

    @Test fun `the three ways to start`() = runTest {
        suspend fun startsWith(started: SharingStarted): Triple<Int, Int, Int> { val s = Source(); val scope = CoroutineScope(coroutineContext + Job())
            val st = s.flow.stateIn(scope, started, null); advanceTimeBy(100); val before = s.active
            val ui = launch { st.collect { } }; advanceTimeBy(100); val during = s.active; ui.cancel(); advanceTimeBy(60_000); val after = s.active; scope.cancel(); return Triple(before, during, after) }
        assertEquals(Triple(1, 1, 1), startsWith(SharingStarted.Eagerly)); assertEquals(Triple(0, 1, 1), startsWith(SharingStarted.Lazily)); assertEquals(Triple(0, 1, 0), startsWith(SharingStarted.WhileSubscribed(5_000)))
    }

    @Test fun `stateIn in a function starts again and again`() = runTest {
        val s = Source(); val model = ExpensiveModel(s.flow, backgroundScope)
        repeat(3) { model.temperature().first { it != null } }; assertEquals(3, s.starts); assertEquals(3, s.active)
    }

    @Test fun `value without a collector is only the initial value`() = runTest {
        val s = Source(); val model = WeatherModel(s.flow, backgroundScope); advanceTimeBy(5_000); assertNull(model.temperature.value)
    }

    // 2.5.6
    @Test fun `an event in a StateFlow fires again after a rotation`() = runTest {
        val buggy = BuggyLogin(); var opened = 0
        suspend fun screen(): Unit = buggy.state.collect { if (it.openHome) opened++ }
        var ui = launch { screen() }; runCurrent(); buggy.onLoggedIn("Mina"); runCurrent(); assertEquals(1, opened)
        ui.cancel(); ui = launch { screen() }; runCurrent(); assertEquals(2, opened); ui.cancel()
        val fixed = FixedLogin(); opened = 0
        suspend fun good() = fixed.state.map { it.openHome }.distinctUntilChanged().collect { if (it) { opened++; fixed.onHomeOpened() } }
        ui = launch { good() }; runCurrent(); fixed.onLoggedIn("Mina"); runCurrent(); ui.cancel(); ui = launch { good() }; runCurrent(); assertEquals(1, opened); ui.cancel()
    }

    @Test fun `any other change fires the event again, too`() = runTest {
        val state = MutableStateFlow(com.androidaccelerator.p02.ch05.s6_events.buggy.LoginState()); var opened = 0
        val ui = launch { state.collect { if (it.openHome) opened++ } }; runCurrent()
        state.value = state.value.copy(openHome = true); runCurrent(); state.value = state.value.copy(name = "Mina"); runCurrent()
        assertEquals(2, opened); ui.cancel()
    }

    @Test fun `while the screen is away - SharedFlow loses, Channel keeps`() = runTest {
        val shared = MutableSharedFlow<String>(extraBufferCapacity = 64); val channel = Channel<String>(Channel.BUFFERED)
        shared.emit("saved"); channel.send("saved")               // the screen is stopped
        val a = mutableListOf<String>(); val b = mutableListOf<String>()
        backgroundScope.launch { shared.collect { a += it } }; val ui = backgroundScope.launch { channel.receiveAsFlow().collect { b += it } }; runCurrent()
        assertEquals(emptyList(), a); assertEquals(listOf("saved"), b)
        ui.cancel(); backgroundScope.launch { channel.receiveAsFlow().collect { b += it } }; runCurrent(); assertEquals(listOf("saved"), b)   // not twice
    }

    @Test fun `a Channel can lose an event that was already taken out`() = runTest {
        val channel = Channel<String>(Channel.BUFFERED); val shown = mutableListOf<String>()
        val ui = launch { channel.receiveAsFlow().collect { shown += it } }; runCurrent()
        channel.send("paid")                  // handed to the waiting collector, which hasn't run yet
        ui.cancel()                           // the screen stops at this moment
        backgroundScope.launch { channel.receiveAsFlow().collect { shown += it } }; advanceTimeBy(1_000)
        assertEquals(emptyList(), shown)
    }
}
