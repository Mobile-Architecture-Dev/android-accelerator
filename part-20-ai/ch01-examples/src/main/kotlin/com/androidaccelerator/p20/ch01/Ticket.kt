package com.androidaccelerator.p20.ch01

import java.time.LocalDate
import java.time.format.DateTimeParseException

/** What the model returns: text in the right shape, and nothing more. */
data class TicketDraft(val from: String, val to: String, val date: String, val cents: Long)

data class Ticket(val from: String, val to: String, val date: LocalDate, val cents: Long)

/** The model fills in the form. Ordinary code checks it against the text that it came from. */
fun TicketDraft.check(source: String, today: LocalDate): Result<Ticket> = runCatching {
    require(from in source) { "\"$from\" isn't on the ticket" }
    require(to in source) { "\"$to\" isn't on the ticket" }
    val day = try {
        LocalDate.parse(date)
    } catch (e: DateTimeParseException) {
        throw IllegalArgumentException("\"$date\" isn't a date", e)
    }
    require(day in today.minusYears(1)..today.plusYears(1)) { "$day is too far away" }
    require("%d.%02d".format(cents / 100, cents % 100) in source) { "the price isn't on the ticket" }
    Ticket(from, to, day, cents)
}
