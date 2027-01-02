package com.androidaccelerator.p22.ch02.locktree

import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LockTreeTest {
    //           0 house
    //      1 up      2 down
    //     3   4     5    6
    private val parent = listOf(-1, 0, 0, 1, 1, 2, 2)
    private val tree = LockTree(parent)

    @Test fun `a locked room can't be locked again`() {
        assertTrue(tree.lock(3, "ana"))
        assertFalse(tree.lock(3, "ben")); assertFalse(tree.lock(3, "ana"))
    }

    @Test fun `nobody locks below a lock`() { tree.lock(1, "ana"); assertFalse(tree.lock(3, "ana")); assertTrue(tree.lock(5, "ben")) }

    @Test fun `nobody locks above a lock`() { tree.lock(3, "ana"); assertFalse(tree.lock(0, "ben")); assertFalse(tree.lock(1, "ana")) }

    @Test fun `only the owner unlocks`() {
        assertFalse(tree.unlock(3, "ana"))
        tree.lock(3, "ana")
        assertFalse(tree.unlock(3, "ben")); assertTrue(tree.unlock(3, "ana")); assertFalse(tree.unlock(3, "ana"))
        assertTrue(tree.lock(0, "ben"))
    }

    @Test fun `several small locks become a big one`() {
        tree.lock(3, "ana"); tree.lock(4, "ana")
        assertTrue(tree.upgrade(1, "ana"))
        assertFalse(tree.unlock(3, "ana")); assertFalse(tree.lock(3, "ben"))
        assertTrue(tree.unlock(1, "ana")); assertTrue(tree.lock(3, "ben"))
    }

    @Test fun `no upgrade over somebody else's lock, and nothing changes`() {
        tree.lock(3, "ana"); tree.lock(4, "ben")
        assertFalse(tree.upgrade(1, "ana"))
        assertTrue(tree.unlock(3, "ana")); assertTrue(tree.unlock(4, "ben"))
    }

    @Test fun `no upgrade without a lock below, or below a lock`() {
        assertFalse(tree.upgrade(1, "ana"))
        tree.lock(1, "ana")
        assertFalse(tree.upgrade(1, "ana")); assertFalse(tree.upgrade(3, "ana"))
    }

    @Test fun `eight impatient people`() {
        val inside = Array(7) { AtomicInteger() }
        val problems = AtomicInteger()
        val start = CountDownLatch(1)
        List(8) { user ->
            thread {
                val random = Random(user)
                start.await()
                repeat(20_000) {
                    val room = random.nextInt(7)
                    if (!tree.lock(room, "user $user")) return@repeat
                    if (inside[room].incrementAndGet() != 1) problems.incrementAndGet()
                    if (generateSequence(parent[room]) { parent[it] }.takeWhile { it >= 0 }.any { inside[it].get() != 0 }) problems.incrementAndGet()
                    inside[room].decrementAndGet()
                    if (!tree.unlock(room, "user $user")) problems.incrementAndGet()
                }
            }
        }.also { start.countDown() }.forEach { it.join(20_000) }
        assertEquals(0, problems.get())
    }
}
