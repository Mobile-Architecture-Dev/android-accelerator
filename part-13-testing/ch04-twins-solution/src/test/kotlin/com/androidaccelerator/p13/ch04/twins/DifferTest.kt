package com.androidaccelerator.p13.ch04.twins

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DifferTest {
    /** A white card, 200 by 200, with a blue button and a small red dot for "new". */
    private val button = Box(40, 150, 160, 180)
    private val dot = Box(180, 10, 185, 15)
    private val golden = Picture(200, 200, 0xFFFFFF).paint(button, 0x2255CC).paint(dot, 0xCC2222)

    @Test fun `1 - the same is the same`() = assertEquals(Verdict.Same, Differ().compare(golden, golden.copy()))

    @Test fun `2 - no golden isn't a pass`() = assertEquals(Verdict.NoGolden, Differ().compare(null, golden))

    @Test fun `3 - another size is said clearly`() {
        // As many pixels as before, and all of them white
        val before = Picture(200, 100, 0xFFFFFF)
        assertEquals(Verdict.WrongSize("200x100", "100x200"), Differ().compare(before, Picture(100, 200, 0xFFFFFF)))
    }

    @Test fun `4 - another computer rounds a color differently`() =
        assertEquals(Verdict.Same, Differ().compare(golden, golden.copy().paint(button, 0x2553CF)))

    @Test fun `5 - a bit of dust is allowed`() {
        val dusty = golden.copy()
        repeat(20) { i -> val x = 5 + i * 9; dusty.paint(Box(x, 60, x, 60), 0x808080) }
        assertEquals(Verdict.Same, Differ().compare(golden, dusty))
        val sandstorm = golden.copy()
        val random = Random(1)
        repeat(900) { val x = random.nextInt(200); val y = random.nextInt(200); sandstorm.paint(Box(x, y, x, y), 0x808080) }
        assertIs<Verdict.Different>(Differ().compare(golden, sandstorm))
    }

    @Test fun `6 - a lost dot is a bug, although it's smaller than the dust limit`() {
        val lost = golden.copy().paint(dot, 0xFFFFFF)
        val verdict = assertIs<Verdict.Different>(Differ().compare(golden, lost))
        assertTrue(verdict.share < Rules().maxShare)
    }

    @Test fun `7 - and it says where`() {
        val lost = golden.copy().paint(dot, 0xFFFFFF)
        assertEquals(dot, assertIs<Verdict.Different>(Differ().compare(golden, lost)).box)
    }

    @Test fun `8 - nobody looks at the clock`() {
        val clock = Box(0, 0, 60, 20)
        val later = golden.copy().paint(Box(10, 5, 30, 15), 0x000000)
        assertIs<Verdict.Different>(Differ().compare(golden, later))
        assertEquals(Verdict.Same, Differ(Rules(ignore = listOf(clock))).compare(golden, later))
    }
}
