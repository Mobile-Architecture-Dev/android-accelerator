package com.androidaccelerator.p14.ch04.balloons

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertNull

class DetectiveTest {
    private val detective: Detective = BalloonDetective()
    private fun heap(vararg objects: Obj, roots: Map<Int, String>) = Heap(objects.associateBy { it.id }, roots)

    private val ticker = heap(
        Obj(1, "PriceTicker", 16, listOf(Ref("listeners", 2))),
        Obj(2, "ArrayList", 100, listOf(Ref("[0]", 3), Ref("[1]", 6))),
        Obj(3, "Lambda", 16, listOf(Ref("this\$0", 4))),
        Obj(4, "ShopActivity", 500, listOf(Ref("photo", 5), Ref("app", 8))),
        Obj(5, "Bitmap", 9_000),
        Obj(6, "Lambda", 16, listOf(Ref("this\$0", 7))),
        Obj(7, "ShopActivity", 500, listOf(Ref("app", 8))),
        Obj(8, "Application", 2_000),
        roots = mapOf(1 to "static PriceTicker", 8 to "native ActivityThread"),
    )

    @Test fun `the way from the root to the balloon`() =
        assertEquals(LeakPath(listOf("static PriceTicker", "listeners", "[0]", "this\$0")), detective.pathTo(ticker, 4))

    @Test fun `of two ways, the shorter one`() {
        val heap = heap(
            Obj(1, "A", 1, listOf(Ref("long", 2))), Obj(2, "B", 1, listOf(Ref("way", 3))),
            Obj(3, "Activity", 1), Obj(4, "C", 1, listOf(Ref("direct", 3))),
            roots = mapOf(1 to "thread", 4 to "static C"),
        )
        assertEquals(LeakPath(listOf("static C", "direct")), detective.pathTo(heap, 3))
    }

    @Test fun `a weak hand holds nothing`() {
        val heap = heap(Obj(1, "Watcher", 1, listOf(Ref("referent", 2, weak = true))), Obj(2, "Activity", 1), roots = mapOf(1 to "static Watcher"))
        assertNull(detective.pathTo(heap, 2))
    }

    @Test fun `two that hold each other aren't a leak`() {
        val heap = heap(Obj(1, "Root", 1), Obj(2, "A", 1, listOf(Ref("b", 3))), Obj(3, "B", 1, listOf(Ref("a", 2))), roots = mapOf(1 to "thread"))
        assertNull(detective.pathTo(heap, 2))
    }

    @Test fun `it takes the photo with it, but not the application`() =
        assertEquals(500 + 9_000, detective.retainedBytes(ticker, 4))

    @Test fun `what two hold together belongs to neither`() {
        val heap = heap(
            Obj(1, "Root", 1, listOf(Ref("a", 2), Ref("b", 3))), Obj(2, "A", 10, listOf(Ref("shared", 4))),
            Obj(3, "B", 10, listOf(Ref("shared", 4))), Obj(4, "Bitmap", 9_000), roots = mapOf(1 to "thread"),
        )
        assertEquals(10, detective.retainedBytes(heap, 2))
    }

    @Test fun `the same bug twice is one leak`() {
        val leak = detective.report(ticker, watched = listOf(4, 7)).single()
        assertEquals("static PriceTicker -> listeners -> [x] -> this\$0 -> ShopActivity", leak.signature)
        assertEquals(2, leak.count)
        assertEquals(10_000, leak.retainedBytes)
    }

    @Test fun `the most expensive one first, and only real ones`() {
        val heap = heap(
            Obj(1, "Root", 1, listOf(Ref("small", 2), Ref("big", 3))), Obj(2, "Screen", 10), Obj(3, "Screen", 900), Obj(4, "Screen", 5_000),
            roots = mapOf(1 to "static Root"),
        )
        assertEquals(listOf(900, 10), detective.report(heap, listOf(2, 3, 4)).map { it.retainedBytes })
    }
}
