package com.androidaccelerator.p09.ch04

import java.io.IOException
import java.time.Instant
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DomainTest {
    private val now = Instant.parse("2026-12-29T12:00:00Z")
    private val dto = BookingDto("B7", 12_905, "EUR", now.plusSeconds(3_600).epochSecond, 1)

    @Test fun `three models, two borders`() {
        val row = dto.toDomain()!!.toRow(now, ZoneId.of("UTC"))
        assertEquals(BookingRow("B7", "Today", "129.05 EUR", canCancel = true), row)
    }

    @Test fun `bad data stops at the border`() {
        assertNull(dto.copy(price_ct = null).toDomain())
        assertEquals(BookingStatus.Unknown, dto.copy(st = 99).toDomain()!!.status) // 👈 the server has learned something new
    }

    @Test fun `expected errors become values, bugs keep flying`() = runTest {
        assertEquals(Outcome.Failed(LoadError.Offline), outcomeOf { throw IOException() })
        assertEquals(Outcome.Failed(LoadError.SessionExpired), outcomeOf { throw HttpException(401) })
        assertEquals("Sign in", LoadError.SessionExpired.toUi().button)
        assertFailsWith<IllegalStateException> { outcomeOf { error("a bug") } }
    }

    private suspend fun kotlinx.coroutines.CoroutineScope.afterCancel(wrap: suspend (suspend () -> Unit) -> Any): Boolean {
        var wentOn = false
        val job = launch { wrap { delay(1_000) }; wentOn = true }
        (this as kotlinx.coroutines.test.TestScope).runCurrent(); job.cancel(); job.join()
        return wentOn
    }

    @Test fun `runCatching swallows the cancellation`() = runTest {
        assertTrue(afterCancel { tooKind(it) }) // 👈 cancelled, and it goes on anyway
        assertEquals(false, afterCancel { resultOf(it) })
        assertEquals(false, afterCancel { outcomeOf(it) })
    }

    @Test fun `the rule about the refund`() = runTest {
        val sent = mutableListOf<Long>(); val cancel = CancelBookingUseCase({ _, refund -> sent += refund.cents }, { now })
        fun inDays(days: Long) = dto.toDomain()!!.copy(departure = now.plusSeconds(days * 86_400))
        cancel(inDays(7)); cancel(inDays(1))
        assertEquals(CancelBookingUseCase.Answer.TooLate, cancel(inDays(0)))
        assertEquals(listOf(12_905L, 6_452L), sent)
    }
}
