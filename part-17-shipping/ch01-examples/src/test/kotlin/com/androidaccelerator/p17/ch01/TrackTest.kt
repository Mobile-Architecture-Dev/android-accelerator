package com.androidaccelerator.p17.ch01

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class TrackTest {
    private val track = Track().apply { rollOut(41, 100.0) }
    private val phones = List(10_000) { Phone("user-$it") }.onEach { it.visitStore(track) }
    private fun with(version: Int) = phones.count { it.installed == version }
    private fun everybodyVisits() = phones.forEach { it.visitStore(track) }

    @Test fun `ten percent is about ten percent`() {
        track.rollOut(42, 10.0); everybodyVisits()
        assertTrue(with(42) in 900..1100, "it was ${with(42)}")
    }

    @Test fun `a halt stops new victims, and doesn't help the old ones`() {
        track.rollOut(42, 10.0); everybodyVisits()
        val before = with(42)
        track.halt(42); everybodyVisits()
        assertEquals(before, with(42))
    }

    @Test fun `after a resume, it's the same people`() {
        track.rollOut(42, 10.0); everybodyVisits()
        val first = phones.filter { it.installed == 42 }
        track.halt(42); track.resume(42); everybodyVisits()
        assertEquals(first, phones.filter { it.installed == 42 })
    }

    @Test fun `a full release can be halted, and new people get the previous one`() {
        track.rollOut(42, 100.0)
        phones.take(7_000).forEach { it.visitStore(track) }
        track.halt(42); everybodyVisits()
        assertEquals(7_000, with(42))
        assertEquals(3_000, with(41))
        assertEquals(41, Phone("new").also { it.visitStore(track) }.installed)
    }

    @Test fun `the very first release has nothing behind it`() {
        assertFailsWith<IllegalStateException> { track.halt(41) }
    }

    @Test fun `the cure needs a higher number, even if it's the old code`() {
        track.rollOut(42, 10.0); everybodyVisits(); track.halt(42)
        assertFailsWith<IllegalArgumentException> { track.rollOut(41, 100.0) }
        track.rollOut(43, 100.0); everybodyVisits()   // 43 = the source code of 41, built again
        assertEquals(10_000, with(43))
    }
}
