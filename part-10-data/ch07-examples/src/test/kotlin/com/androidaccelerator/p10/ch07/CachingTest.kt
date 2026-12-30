package com.androidaccelerator.p10.ch07

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TestTimeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

class CachingTest {
    @Test fun `first old, then new`() = runTest {
        val clock = TestTimeSource(); var n = 0; val cache = SwrCache<String, Int>(5.minutes, clock) { ++n }
        assertEquals(listOf(Shown(1, true)), cache.get("a").toList()); assertEquals(listOf(Shown(1, true)), cache.get("a").toList())
        clock += 5.minutes; assertEquals(listOf(Shown(1, false), Shown(2, true)), cache.get("a").toList())
    }

    private fun TestScope.flights() = SingleFlight<String, Int>(CoroutineScope(SupervisorJob() + StandardTestDispatcher(testScheduler)))

    @Test fun `a hundred without, a hundred loads`() = runTest {
        var loads = 0; val cache = mutableMapOf<String, Int>()
        List(100) { async { cache["a"] ?: run { loads++; delay(100); 7 }.also { cache["a"] = it } } }.awaitAll(); assertEquals(100, loads)
    }

    @Test fun `a hundred with, one load`() = runTest {
        var loads = 0; val f = flights()
        assertEquals(List(100) { 7 }, List(100) { async { f.run("a") { loads++; delay(100); 7 } } }.awaitAll()); assertEquals(1, loads)
        f.run("a") { loads++; 8 }; assertEquals(2, loads) // it isn't a cache
    }

    @Test fun `the first one leaves, the others get their answer`() = runTest {
        val f = flights(); val first = launch { f.run("a") { delay(100); 7 } }; delay(10); val second = async { f.run("a") { error("not needed") } }
        delay(10); first.cancelAndJoin(); assertEquals(7, second.await())
    }

    @Test fun `a failure isn't remembered`() = runTest { val f = flights(); assertFailsWith<IllegalStateException> { f.run("a") { error("no") } }; assertEquals(7, f.run("a") { 7 }) }

    @Test fun `floors`() = runTest {
        val memory = MapLayer<String, Int>(); val disk = MapLayer<String, Int>(); var trips = 0
        val cache = LayeredCache(listOf(memory, disk)) { ++trips }
        cache.get("a"); assertEquals(1 to 1, memory.map["a"] to disk.map["a"])
        memory.map.clear(); cache.get("a"); assertEquals(1, trips); assertEquals(1, memory.map["a"])
        cache.invalidate("a"); assertNull(disk.map["a"]); assertEquals(2, cache.get("a"))
    }
}
