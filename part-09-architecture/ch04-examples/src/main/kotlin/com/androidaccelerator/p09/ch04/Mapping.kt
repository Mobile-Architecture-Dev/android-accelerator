package com.androidaccelerator.p09.ch04

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** What the server sends: strings, nulls, and names from 2014. */
data class BookingDto(val bk_id: String?, val price_ct: Long?, val curr: String?, val ts: Long?, val st: Int?)

/** What our app thinks in. If one of these exists, it's right. */
data class Booking(val id: BookingId, val price: Money, val departure: Instant, val status: BookingStatus)
@JvmInline value class BookingId(val value: String)
data class Money(val cents: Long, val currency: String)
enum class BookingStatus { Confirmed, Cancelled, Unknown }

/** What the screen shows: finished texts, and nothing to calculate. */
data class BookingRow(val key: String, val title: String, val price: String, val canCancel: Boolean)

/** Without an id or a price, it isn't a booking. An unknown status is something that we can live with. */
fun BookingDto.toDomain(): Booking? {
    return Booking(
        id = BookingId(bk_id ?: return null),
        price = Money(price_ct ?: return null, curr ?: return null),
        departure = Instant.ofEpochSecond(ts ?: return null),
        status = when (st) { 1 -> BookingStatus.Confirmed; 2 -> BookingStatus.Cancelled; else -> BookingStatus.Unknown },
    )
}

fun Booking.toRow(now: Instant, zone: ZoneId) = BookingRow(
    key = id.value,
    title = if (departure.atZone(zone).toLocalDate() == LocalDate.ofInstant(now, zone)) "Today" else departure.atZone(zone).toLocalDate().toString(),
    price = "%d.%02d %s".format(price.cents / 100, price.cents % 100, price.currency), // real apps: → 8.2
    canCancel = status == BookingStatus.Confirmed && departure > now,
)
