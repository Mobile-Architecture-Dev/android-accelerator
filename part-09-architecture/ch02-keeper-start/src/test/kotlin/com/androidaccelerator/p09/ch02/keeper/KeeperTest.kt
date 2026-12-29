package com.androidaccelerator.p09.ch02.keeper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class KeeperTest {
    private class Thing(val name: String = "") : Keepable() {
        var cleared = 0
        override fun onCleared() { cleared++ }
    }
    private fun start() = Robolectric.buildActivity(MainActivity::class.java).setup()

    @Test fun `1 the store creates a thing once`() {
        val store = Store(); var created = 0
        val a = store.getOrCreate("a") { created++; Thing() }
        val b = store.getOrCreate("a") { created++; Thing() }
        assertSame(a, b); assertEquals(1, created)
    }

    @Test fun `2 other key, other thing`() {
        val store = Store()
        assertNotSame(store.getOrCreate("a") { Thing() }, store.getOrCreate("b") { Thing() })
    }

    @Test fun `3 clear tells everyone, once`() {
        val store = Store(); val a = store.getOrCreate("a") { Thing() }; val b = store.getOrCreate("b") { Thing() }
        store.clear(); store.clear()
        assertEquals(listOf(1, 1), listOf(a.cleared, b.cleared))
        assertNotSame(a, store.getOrCreate("a") { Thing() })
    }

    @Test fun `4 the counter survives a rotation`() {
        val controller = start(); val old = controller.get()
        old.counter.count = 7
        controller.recreate()
        assertNotSame(old, controller.get())
        assertEquals(7, controller.get().counter.count)
    }

    @Test fun `5 and a second one, without anybody touching the store in between`() {
        val controller = Robolectric.buildActivity(QuietActivity::class.java).setup()
        val thing = controller.get().store.getOrCreate("x") { Thing() }
        controller.recreate() // 👈 QuietActivity never asks for its store
        controller.recreate()
        assertSame(thing, controller.get().store.getOrCreate("x") { Thing() })
        assertEquals(0, thing.cleared)
    }

    @Test fun `6 when it's really over, everything is cleared`() {
        val controller = start(); val counter = controller.get().counter
        controller.recreate()
        assertTrue(!counter.isCleared)
        controller.get().finish(); controller.pause().stop().destroy()
        assertTrue(counter.isCleared)
    }
}
