package com.androidaccelerator.p01.ch06

import com.androidaccelerator.p01.ch06.s1_lifetimes.Photo
import com.androidaccelerator.p01.ch06.s1_lifetimes.RecentPhotos
import com.androidaccelerator.p01.ch06.s1_lifetimes.SearchHistory
import com.androidaccelerator.p01.ch06.s1_lifetimes.nameLength
import com.androidaccelerator.p01.ch06.s2_references.BuggyPriceScreen
import com.androidaccelerator.p01.ch06.s2_references.PriceFeed
import com.androidaccelerator.p01.ch06.s2_references.PriceScreen
import com.androidaccelerator.p01.ch06.s2_references.References
import com.androidaccelerator.p01.ch06.s2_references.Screen
import com.androidaccelerator.p01.ch06.s3_roots.CartEvents
import com.androidaccelerator.p01.ch06.s3_roots.Checkout
import com.androidaccelerator.p01.ch06.s3_roots.Log
import java.io.File
import java.lang.ref.WeakReference
import java.util.WeakHashMap
import java.util.concurrent.CountDownLatch
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import com.androidaccelerator.p01.ch06.s3_roots.buggy.CartScreen as BuggyCartScreen
import com.androidaccelerator.p01.ch06.s3_roots.fixed.CartScreen as FixedCartScreen

class ClaimsTest {
    // 1.6.1
    @Test
    fun `an object that only a finished function knew is collected`() {
        assertEquals(9, nameLength())
        fun make() = WeakReference(Photo("beach.jpg"))
        assertTrue(wasCollected(make()))
    }

    @Test
    fun `a growing object keeps everything, a bounded one does not`() {
        val recent = RecentPhotos(max = 3)
        repeat(10) { SearchHistory.remember(Photo("$it")); recent.remember(Photo("$it")) }
        assertEquals(10, SearchHistory.size)
        assertEquals(3, recent.size)
    }

    @Test
    fun `two objects that point at each other are still collected`() {
        class Node { var other: Node? = null }
        fun cycle(): WeakReference<Node> {
            val a = Node(); val b = Node()
            a.other = b; b.other = a
            return WeakReference(a)
        }
        assertTrue(wasCollected(cycle()))
    }

    // 1.6.2
    @Test
    fun `weak is cleared and enqueued, soft survives, phantom get is always null`() {
        var screen: Screen? = Screen("home")
        val refs = References(screen!!)
        assertNull(refs.phantom.get())
        assertFalse(wasCollected(refs.weak))
        assertNull(refs.queue.poll())

        screen = null
        System.gc(); Thread.sleep(50)
        assertNotNull(refs.weak.get(), "the soft reference still keeps it alive")
        refs.soft.clear()
        assertTrue(wasCollected(refs.weak))
        assertEquals(setOf(refs.weak, refs.phantom), setOf(refs.queue.remove(2000), refs.queue.remove(2000)))
        assertNull(screen)
    }

    @Test
    fun `soft references are cleared before an OutOfMemoryError`() {
        val java = File(System.getProperty("java.home"), "bin/java").path
        val process = ProcessBuilder(
            java, "-Xmx32m", "-cp", System.getProperty("java.class.path"),
            "com.androidaccelerator.p01.ch06.s2_references.ReferencesKt",
        ).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().readText().trim()
        assertEquals("after a normal GC: still there\nafter an OutOfMemoryError: cleared", output)
    }

    @Test
    fun `a weakly held lambda stops working after a GC`() {
        val feed = PriceFeed()
        val buggy = BuggyPriceScreen(feed)
        val fixed = PriceScreen(feed)
        feed.publish(100)
        assertEquals(100 to 100, buggy.shown to fixed.shown)
        assertTrue(wasCollected(WeakReference(Any())))
        feed.publish(200)
        assertEquals(100 to 200, buggy.shown to fixed.shown)
    }

    @Test
    fun `WeakHashMap leaks when the value holds the key`() {
        val good = WeakHashMap<Screen, String>()
        val bad = WeakHashMap<Screen, () -> String>()
        fun fill() {
            good[Screen("a")] = "a"
            val key = Screen("b")
            bad[key] = { key.name }
        }
        fill()
        wasCollected(WeakReference(Any()))
        Thread.sleep(50)
        assertEquals(0, good.size)
        assertEquals(1, bad.size)
    }

    // 1.6.3
    @Test
    fun `removing a new lambda removes nothing`() {
        val before = CartEvents.count
        fun openAndClose(): WeakReference<BuggyCartScreen> =
            BuggyCartScreen().apply { onStart(); onStop() }.let(::WeakReference)
        assertFalse(wasCollected(openAndClose()))
        assertEquals(before + 1, CartEvents.count)
    }

    @Test
    fun `removing the same lambda lets the screen go`() {
        fun openAndClose(): WeakReference<FixedCartScreen> =
            FixedCartScreen().apply { onStart(); CartEvents.changed(); onStop() }.let(::WeakReference)
        assertTrue(wasCollected(openAndClose()))
    }

    @Test
    fun `a lambda that reads a property holds the whole object`() {
        fun make(pick: (Checkout) -> Any): Pair<Any, WeakReference<Checkout>> {
            val checkout = Checkout(Log())
            return pick(checkout) to WeakReference(checkout)
        }
        val (heavy, heavyOwner) = make { it.heavyCallback() }
        val (light, lightOwner) = make { it.lightCallback() }
        val (nested, nestedOwner) = make { Checkout.NestedTask() }
        assertFalse(wasCollected(heavyOwner))
        assertTrue(wasCollected(lightOwner))
        assertTrue(wasCollected(nestedOwner))
        assertEquals(3, listOf(heavy, light, nested).size)
    }

    @Test
    fun `a running thread is a GC root`() {
        val finish = CountDownLatch(1)
        fun start(): WeakReference<Photo> {
            val photo = Photo("upload.jpg")
            thread(name = "uploader") { finish.await(); photo.name.length }
            return WeakReference(photo)
        }
        val photo = start()
        assertFalse(wasCollected(photo))
        finish.countDown()
        assertTrue(wasCollected(photo))
    }
}
