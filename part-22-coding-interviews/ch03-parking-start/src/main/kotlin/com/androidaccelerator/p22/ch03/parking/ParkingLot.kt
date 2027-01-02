package com.androidaccelerator.p22.ch03.parking

/**
 * This is where you stand after 25 minutes. Part 1 works.
 * Now the interviewer says: "Nice. Two changes."
 *
 * Change 1: some spots have a charger. Electric cars want one if possible, and otherwise take a normal spot.
 *           Nobody else may use a spot with a charger. Charging costs 50 cents per started hour on top.
 * Change 2: on weekends, there's a flat rate: 500 for the whole stay, for everybody, plus charging.
 *           Whether it's the weekend is decided when the vehicle enters.
 */
class ParkingLot(private val spots: List<Spot>, private val isWeekend: (Long) -> Boolean) {
    private val taken = HashMap<String, Ticket>()
    private var counter = 0

    fun enter(vehicle: Vehicle, now: Long, electric: Boolean = false): Ticket? {
        for (spot in spots) {
            if (taken.containsKey(spot.id)) continue
            val fits = when (vehicle) {
                Vehicle.MOTORCYCLE -> true
                Vehicle.CAR -> spot.size != SpotSize.SMALL
                Vehicle.VAN -> spot.size == SpotSize.LARGE
            }
            if (fits) return Ticket(++counter, spot, vehicle, now).also { taken[spot.id] = it }
        }
        return null
    }

    fun leave(ticket: Ticket, now: Long): Long {
        check(taken.remove(ticket.spot.id, ticket)) { "Unknown ticket" }
        val hours = (now - ticket.enteredAt + HOUR - 1) / HOUR
        return when (ticket.vehicle) {
            Vehicle.MOTORCYCLE -> hours * 100
            Vehicle.CAR -> hours * 200
            Vehicle.VAN -> hours * 300
        }
    }
}
