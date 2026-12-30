package com.androidaccelerator.p12.ch05

import com.androidaccelerator.p12.ch05.LibraryCard.Companion.NOT_ALLOWED
import com.androidaccelerator.p12.ch05.LibraryCard.Companion.OK
import com.androidaccelerator.p12.ch05.LibraryCard.Companion.READ_NUMBER
import com.androidaccelerator.p12.ch05.LibraryCard.Companion.SELECT
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HardwareTest {
    @Test fun `the pulse has one or two bytes`() {
        assertEquals(72, pulse(byteArrayOf(0, 72)))
        assertEquals(200, pulse(byteArrayOf(0, 200.toByte())))
        assertEquals(300, pulse(byteArrayOf(1, 44, 1)))
        assertNull(pulse(byteArrayOf(1, 44)))
        assertNull(pulse(byteArrayOf()))
    }

    @Test fun `the card only talks after it was selected`() {
        val card = LibraryCard { "LC-1" }
        assertArrayEquals(NOT_ALLOWED, card.answer(READ_NUMBER))
        assertArrayEquals(OK, card.answer(SELECT))
        assertArrayEquals("LC-1".encodeToByteArray() + OK, card.answer(READ_NUMBER))
        card.reset()
        assertArrayEquals(NOT_ALLOWED, card.answer(READ_NUMBER))
    }
}
