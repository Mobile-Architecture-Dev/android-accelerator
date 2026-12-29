package com.androidaccelerator.p09.ch06.diy

import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotSame
import kotlin.test.assertSame

class DiyTest {
    @Test fun `1 once checked, twice given`() {
        val made = AtomicInteger(); val once = DoubleCheck.of { Any().also { made.incrementAndGet() } }
        assertEquals(0, made.get()); assertSame(once.get(), once.get()); assertEquals(1, made.get())
    }

    @Test fun `2 thirty two threads, one oven`() {
        repeat(50) {
            val made = AtomicInteger(); val once = DoubleCheck.of { Thread.sleep(1); made.incrementAndGet() }
            val pool = Executors.newFixedThreadPool(32); val gun = CountDownLatch(1)
            val seen = List(32) { pool.submit<Int> { gun.await(); once.get() } }
            gun.countDown(); assertEquals(setOf(1), seen.map { it.get() }.toSet()); pool.shutdown()
        }
    }

    @Test fun `3 who has baked can forget the recipe`() {
        val once = DoubleCheck.of { "bread" }; once.get()
        val held = once.javaClass.declaredFields.filter { it.type == Provider::class.java }.map { it.isAccessible = true; it.get(once) }
        assertEquals(listOf<Any?>(null), held)
    }

    @Test fun `4 null can be an answer, too`() {
        val made = AtomicInteger(); val once = DoubleCheck.of<String?> { made.incrementAndGet(); null }
        once.get(); once.get(); assertEquals(1, made.get())
    }

    @Test fun `5 already wrapped is wrapped enough`() { val once = DoubleCheck.of { 1 }; assertSame(once, DoubleCheck.of(once)) }

    @Test fun `6 whoever fails may try again`() {
        var works = false; val once = DoubleCheck.of { check(works); "bread" }
        assertFailsWith<IllegalStateException> { once.get() }; works = true; assertEquals("bread", once.get())
    }

    @Test fun `7 one oven per bakery, and new bread each time`() {
        val bakery = BakeryComponent.create()
        assertSame(bakery.oven(), bakery.oven()); assertNotSame(bakery.baker(), bakery.baker())
        assertSame(bakery.oven(), bakery.baker().oven); assertNotSame(bakery.oven(), BakeryComponent.create().oven())
    }

    @Test fun `8 opening the bakery doesn't heat the oven`() {
        Oven.heated = 0; val bakery = BakeryComponent.create(); assertEquals(0, Oven.heated)
        bakery.baker(); bakery.baker(); assertEquals(1, Oven.heated)
    }

    @Test fun `9 a shift has its own apron, and the same oven`() {
        val bakery = BakeryComponent.create(); val early = bakery.shift("early"); val late = bakery.shift("late")
        assertSame(early.apron(), early.apron()); assertNotSame(early.apron(), late.apron())
        assertEquals("late", late.apron().shift); assertSame(bakery.oven(), late.baker().oven)
    }
}
