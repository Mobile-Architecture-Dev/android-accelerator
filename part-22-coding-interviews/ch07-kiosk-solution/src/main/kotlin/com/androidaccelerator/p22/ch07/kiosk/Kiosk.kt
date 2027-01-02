package com.androidaccelerator.p22.ch07.kiosk

/** From events to rentals. This part never changed in all four rounds. */
internal data class Rental(val user: String, val from: Int, val until: Int?)

internal fun rentals(events: List<Event>): List<Rental> {
    val out = HashMap<String, Event.Taken>()
    val finished = mutableListOf<Rental>()
    for (event in events.sortedBy { it.at }) when (event) {
        is Event.Taken -> check(out.put(event.bank, event) == null) { "${event.bank} is already out" }
        is Event.Returned -> {
            val taken = checkNotNull(out.remove(event.bank)) { "${event.bank} wasn't out" }
            finished += Rental(taken.user, taken.at, event.at)
        }
    }
    return finished + out.values.map { Rental(it.user, it.at, null) }
}

private const val DAY = 24 * 60
private const val KEEP = 7 * DAY

class Kiosk(private val members: Set<String> = emptySet()) {
    fun bill(events: List<Event>, now: Int): Map<String, Int> = rentals(events)
        .mapNotNull { rental -> price(rental, now)?.let { rental.user to it } }
        .groupingBy { it.first }.fold(0) { sum, (_, cents) -> sum + cents }

    /** One rental, one price. Null: nothing to pay yet. */
    private fun price(rental: Rental, now: Int): Int? {
        val minutes = (rental.until ?: now) - rental.from
        return when {
            minutes > KEEP -> 3000                          // part 4
            rental.until == null -> null                    // part 1: only what's been returned
            else -> byTime(minutes, free = if (rental.user in members) 1 else 0)
        }
    }

    private fun byTime(minutes: Int, free: Int): Int {
        val days = minutes / DAY                            // part 2
        return (0..days).sumOf { day ->
            val halfHours = (minOf(minutes - day * DAY, DAY) + 29) / 30
            val toPay = if (day == 0) maxOf(halfHours - free, 0) else halfHours // part 3
            minOf(toPay * 100, 600)
        }
    }
}
