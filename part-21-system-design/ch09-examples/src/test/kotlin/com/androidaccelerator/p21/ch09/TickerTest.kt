package com.androidaccelerator.p21.ch09

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest

class TickerTest {
    @Test fun `2,000 ticks in a second become four updates`() = runTest {
        val storm = flow {
            repeat(1_000) { i ->
                emit(Tick("ABC", 100L + i, i.toLong()))
                emit(Tick("XYZ", 500L + i, i.toLong()))
                delay(1)
            }
        }
        val updates = storm.latestPerSymbol(250).toList()
        assertEquals(4, updates.size)
        assertEquals(mapOf("ABC" to 1_099L, "XYZ" to 1_499L), updates.last().mapValues { it.value.cents })
    }

    @Test fun `an old price never overwrites a new one`() = runTest {
        val mixedUp = flow {
            emit(Tick("ABC", 120, 8))
            emit(Tick("ABC", 110, 7))
        }
        assertEquals(120, mixedUp.latestPerSymbol(250).toList().single().getValue("ABC").cents)
    }

    @Test fun `a price that trembles around the line rings once`() {
        val alert = PriceAlert(limitCents = 100, direction = Crossing.ABOVE, calmCents = 5)
        assertEquals(listOf(false, true, false, false, false, false, true), listOf(98L, 101, 99, 102, 100, 90, 103).map(alert::onPrice))
    }

    @Test fun `the order has a limit, as the price has moved on`() {
        val order = Order("k1", "ABC", 3, shownCents = 10_000, maxSlipPercent = 1)
        assertTrue(order.stillFair(10_100))
        assertFalse(order.stillFair(10_101))
    }
}
