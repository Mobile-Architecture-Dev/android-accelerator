package com.androidaccelerator.p18.ch05.diary

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DiaryTest {
    private val passedOn = mutableListOf<Crash>()
    private val diary = MyDiary("com.paykit", "2.4.0") { passedOn += it }.apply { consent(true) }
    private fun crash(vararg frames: String, type: String = "IllegalStateException", message: String = "no") = Crash(type, message, frames.map(::Frame))
    private val ours = crash("com.paykit.Session", "com.shop.Checkout")
    private val theirs = crash("com.shop.Checkout", "com.paykit.Session", "com.shop.Main") // They crashed in our callback.

    @Test
    fun `our own crash is written down`() {
        diary.onCrash(ours)
        assertEquals(1, diary.takeEntries(10).size)
    }

    @Test
    fun `the crash is always passed on`() {
        diary.onCrash(ours)
        diary.onCrash(theirs)
        assertEquals(listOf(ours, theirs), passedOn)
    }

    @Test
    fun `a crash of the app is none of our business`() {
        diary.onCrash(theirs)
        diary.onCrash(crash("com.shop.Main"))
        diary.onCrash(crash("com.paykitten.Cat")) // Not every name that looks like ours is ours.
        assertEquals(emptyList(), diary.takeEntries(10))
    }

    @Test
    fun `thrown by Kotlin, caused by us`() {
        diary.onCrash(crash("java.util.ArrayList", "kotlin.collections.CollectionsKt", "com.paykit.Session", "com.shop.Main"))
        assertEquals(1, diary.takeEntries(10).size)
    }

    @Test
    fun `no message, and no classes of the app`() {
        diary.onCrash(crash("com.paykit.Session", "com.shop.SecretProject", message = "card 4111111111111111"))
        val text = diary.takeEntries(10).toString()
        assertTrue("com.paykit.Session" in text)
        assertFalse("4111" in text)
        assertFalse("SecretProject" in text)
    }

    @Test
    fun `without a yes, there's no diary`() {
        val fresh = MyDiary("com.paykit", "2.4.0") { }
        fresh.onCrash(ours)
        fresh.consent(true)
        assertEquals(emptyList(), fresh.takeEntries(10)) // A yes counts from now on, and not for yesterday.
    }

    @Test
    fun `a no deletes what's already there`() {
        diary.onCrash(ours)
        diary.consent(false)
        diary.consent(true)
        assertEquals(emptyList(), diary.takeEntries(10))
    }

    @Test
    fun `a thousand times the same is one entry`() {
        repeat(1_000) { diary.onCrash(ours) }
        assertEquals(1_000, diary.takeEntries(10).single().count)
    }

    @Test
    fun `the diary stays thin`() {
        repeat(1_000) { diary.onCrash(crash("com.paykit.Part$it")) }
        assertTrue(diary.takeEntries(Int.MAX_VALUE).size <= 50)
        assertEquals(emptyList(), diary.takeEntries(10)) // And it's empty after it was sent.
    }
}
