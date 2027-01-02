package com.androidaccelerator.p21.ch06.trip

enum class Phase { SEARCHING, DRIVER_COMING, DRIVER_HERE, RIDING, FINISHED, CANCELED }

/** The whole truth of the server. [version] grows by one with each change. */
data class Trip(val id: String, val version: Long, val phase: Phase, val driver: String? = null)

/** A wish of the user that the server hasn't answered yet. */
enum class Wish { CANCEL }

data class TripScreen(
    val phase: Phase,
    val driver: String?,
    val canceling: Boolean,
    val canCancel: Boolean,
    val trackDriver: Boolean,
    val problem: String? = null,
)

interface TripKeeper {
    val screen: TripScreen

    /** True if the app has to fetch the trip from the server now. */
    val needsRefresh: Boolean

    /** From the socket or a push: "the trip has changed". Only the change, and maybe late. */
    fun onEvent(tripId: String, version: Long, phase: Phase, driver: String? = null)

    /** The complete answer of the server. */
    fun onSnapshot(trip: Trip)

    fun onUserWants(wish: Wish)

    /** The server has said no. */
    fun onRefused(wish: Wish, reason: String)
}
