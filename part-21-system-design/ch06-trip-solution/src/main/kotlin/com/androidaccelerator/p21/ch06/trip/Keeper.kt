package com.androidaccelerator.p21.ch06.trip

class Keeper(private var trip: Trip) : TripKeeper {
    private var wish: Wish? = null
    private var problem: String? = null

    override var needsRefresh = false
        private set

    override val screen: TripScreen
        get() {
            val beforeTheRide = trip.phase < Phase.RIDING
            return TripScreen(
                phase = trip.phase,
                driver = trip.driver,
                canceling = wish == Wish.CANCEL,
                canCancel = beforeTheRide && wish == null,
                trackDriver = trip.phase in Phase.DRIVER_COMING..Phase.RIDING,
                problem = problem,
            )
        }

    override fun onEvent(tripId: String, version: Long, phase: Phase, driver: String?) {
        if (tripId != trip.id || version <= trip.version) return
        if (version > trip.version + 1) {
            needsRefresh = true
            return
        }
        accept(trip.copy(version = version, phase = phase, driver = driver ?: trip.driver))
    }

    override fun onSnapshot(trip: Trip) {
        if (trip.id != this.trip.id || trip.version < this.trip.version) return
        needsRefresh = false
        accept(trip)
    }

    override fun onUserWants(wish: Wish) {
        if (!screen.canCancel) return
        this.wish = wish
        problem = null
    }

    override fun onRefused(wish: Wish, reason: String) {
        this.wish = null
        problem = reason
    }

    private fun accept(new: Trip) {
        trip = new
        if (new.phase >= Phase.RIDING) wish = null
    }
}
