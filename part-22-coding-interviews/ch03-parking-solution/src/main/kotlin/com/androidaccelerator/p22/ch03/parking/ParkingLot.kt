package com.androidaccelerator.p22.ch03.parking

/** Where may somebody park, and which spot is best? Smaller is better, null means "not allowed". */
fun interface SpotRule { fun rank(spot: Spot, vehicle: Vehicle, electric: Boolean): Int? }

/** One line on the bill. */
fun interface Price { fun cents(ticket: Ticket, now: Long): Long }

val standardSpots = SpotRule { spot, vehicle, electric ->
    val smallest = when (vehicle) {
        Vehicle.MOTORCYCLE -> SpotSize.SMALL
        Vehicle.CAR -> SpotSize.MEDIUM
        Vehicle.VAN -> SpotSize.LARGE
    }
    when {
        spot.size < smallest -> null
        spot.charger && !electric -> null
        electric && !spot.charger -> 10 + spot.size.ordinal // 👈 allowed, but only if there's nothing better
        else -> spot.size.ordinal
    }
}

private fun Ticket.startedHours(now: Long) = (now - enteredAt + HOUR - 1) / HOUR

val hourly = Price { ticket, now ->
    ticket.startedHours(now) * when (ticket.vehicle) {
        Vehicle.MOTORCYCLE -> 100
        Vehicle.CAR -> 200
        Vehicle.VAN -> 300
    }
}
val charging = Price { ticket, now -> if (ticket.spot.charger) ticket.startedHours(now) * 50 else 0 }
fun flat(cents: Long) = Price { _, _ -> cents }

class ParkingLot(
    private val spots: List<Spot>,
    private val pricesFor: (Ticket) -> List<Price>, // 👈 the only place that knows about weekends
    private val rule: SpotRule = standardSpots,
) {
    constructor(spots: List<Spot>, isWeekend: (Long) -> Boolean) :
        this(spots, { listOf(if (isWeekend(it.enteredAt)) flat(500) else hourly, charging) }, standardSpots)

    private val taken = HashMap<String, Ticket>()
    private var counter = 0

    fun enter(vehicle: Vehicle, now: Long, electric: Boolean = false): Ticket? {
        val spot = spots.filter { it.id !in taken }
            .mapNotNull { spot -> rule.rank(spot, vehicle, electric)?.let { spot to it } }
            .minByOrNull { it.second }?.first ?: return null
        return Ticket(++counter, spot, vehicle, now, electric).also { taken[spot.id] = it }
    }

    fun leave(ticket: Ticket, now: Long): Long {
        check(taken.remove(ticket.spot.id, ticket)) { "Unknown ticket" }
        return pricesFor(ticket).sumOf { it.cents(ticket, now) }
    }
}
