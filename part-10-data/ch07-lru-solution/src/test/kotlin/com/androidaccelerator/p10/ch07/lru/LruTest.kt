package com.androidaccelerator.p10.ch07.lru

import java.util.concurrent.atomic.AtomicLong
import kotlin.concurrent.thread
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LruTest {
    @Test fun `1 in and out`() { val c = LruCache<String, Int>(2); c.put("a", 1); assertEquals(1, c.get("a")); assertNull(c.get("b")) }

    @Test fun `2 the one that waited longest goes`() { val c = LruCache<String, Int>(2); c.put("a", 1); c.put("b", 2); c.put("c", 3); assertNull(c.get("a")); assertEquals(2, c.get("b")) }

    @Test fun `3 reading counts as using`() { val c = LruCache<String, Int>(2); c.put("a", 1); c.put("b", 2); c.get("a"); c.put("c", 3); assertNull(c.get("b")); assertEquals(1, c.get("a")) }

    @Test fun `4 replacing doesn't need more space`() { val c = LruCache<String, Int>(2); c.put("a", 1); c.put("b", 2); c.put("a", 9); assertEquals(2, c.size); assertEquals(9, c.get("a")); assertEquals(2, c.get("b")) }

    @Test fun `5 big ones push out several`() {
        val c = LruCache<String, String>(10, sizeOf = { _, v -> v.length.toLong() }); listOf("aaa", "bbb", "ccc").forEach { c.put(it, it) }
        c.put("d", "d".repeat(7)); assertEquals(10, c.size); assertEquals("ccc", c.get("ccc")); assertNull(c.get("bbb"))
    }

    @Test fun `6 what's too big doesn't throw the others out`() {
        val c = LruCache<String, String>(5, sizeOf = { _, v -> v.length.toLong() }); c.put("a", "aa"); c.put("b", "b".repeat(6)); assertNull(c.get("b")); assertEquals("aa", c.get("a"))
        c.put("a", "a".repeat(6)); assertNull(c.get("a")); assertEquals(0, c.size)
    }

    @Test fun `7 time runs out`() {
        var now = 0L; val gone = mutableListOf<String>(); val c = LruCache<String, Int>(3, { now }, { k, _ -> gone += k })
        c.put("a", 1, ttlMillis = 100); c.put("b", 2); now = 99; assertEquals(1, c.get("a")); now = 100; assertNull(c.get("a")); assertEquals(1, c.size); assertEquals(listOf("a"), gone); assertEquals(2, c.get("b"))
    }

    @Test fun `8 whoever is told may ask back`() {
        lateinit var c: LruCache<String, Int>; val seen = mutableListOf<String>()
        c = LruCache(1, onRemoved = { k, _ -> var other: Long = -1; thread { other = c.size }.join(1_000); assertTrue(other >= 0, "called inside the lock"); seen += k })
        c.put("a", 1); c.put("b", 2); assertEquals(listOf("a"), seen)
    }

    @Test fun `9 eight threads, and the numbers are still right`() {
        val c = LruCache<Int, Int>(100, sizeOf = { k, _ -> (k % 3 + 1).toLong() }); val broken = AtomicLong()
        List(8) { t -> thread { val r = Random(t); repeat(50_000) { val k = r.nextInt(300); try { if (r.nextBoolean()) c.put(k, k) else c.get(k)?.let { if (it != k) broken.incrementAndGet() } } catch (e: Exception) { broken.incrementAndGet() } } } }.forEach { it.join() }
        assertEquals(0, broken.get()); assertTrue(c.size <= 100); assertEquals(c.size, (0 until 300).filter { c.get(it) != null }.sumOf { (it % 3 + 1).toLong() })
    }

    @Test fun `10 a million isn't slower than a thousand`() {
        fun nanosPerCall(n: Int): Long { val c = LruCache<Int, Int>(n.toLong()); repeat(n) { c.put(it, it) }; val r = Random(1); val t = System.nanoTime(); repeat(20_000) { c.get(r.nextInt(n)); c.put(n + it, it) }; return (System.nanoTime() - t) / 20_000 }
        nanosPerCall(1_000); assertTrue(nanosPerCall(1_000_000) < 20_000, "not O(1)")
    }
}
