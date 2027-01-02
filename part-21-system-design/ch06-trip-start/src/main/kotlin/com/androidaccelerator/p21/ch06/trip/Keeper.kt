package com.androidaccelerator.p21.ch06.trip

/** Believes everything that it's told, in the order in which it's told. Yours to repair. */
class Keeper(private var trip: Trip) : TripKeeper {
    override val needsRefresh = false
    override val screen: TripScreen
        get() = TripScreen(trip.phase, trip.driver, canceling = false, canCancel = true, trackDriver = true)

    override fun onEvent(tripId: String, version: Long, phase: Phase, driver: String?) {
        trip = trip.copy(version = version, phase = phase, driver = driver)
    }

    override fun onSnapshot(trip: Trip) {
        this.trip = trip
    }

    override fun onUserWants(wish: Wish) {
        trip = trip.copy(phase = Phase.CANCELED)
    }

    override fun onRefused(wish: Wish, reason: String) {
        // TODO
    }
}
