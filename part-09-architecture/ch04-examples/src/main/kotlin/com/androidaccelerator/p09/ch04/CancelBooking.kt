package com.androidaccelerator.p09.ch04

import java.time.Duration
import java.time.Instant

fun interface BookingActions { suspend fun cancel(id: BookingId, refund: Money) }

/** A use case that earns its file: it knows a rule that the server, the list, and the widget all care about. */
class CancelBookingUseCase(private val actions: BookingActions, private val now: () -> Instant) {
    sealed interface Answer { data class Cancelled(val refund: Money) : Answer; data object TooLate : Answer }

    suspend operator fun invoke(booking: Booking): Answer {
        val left = Duration.between(now(), booking.departure)
        val percent = when { left >= Duration.ofDays(7) -> 100; left >= Duration.ofDays(1) -> 50; else -> return Answer.TooLate }
        val refund = booking.price.copy(cents = booking.price.cents * percent / 100)
        actions.cancel(booking.id, refund)
        return Answer.Cancelled(refund)
    }
}
