package com.androidaccelerator.p21.ch17

enum class Ability { USER_NAME, LOCATION, PAY, CAMERA }

/** What a guest may do is in its contract, and what the user allows is asked at the moment of use. */
data class Guest(val id: String, val contract: Set<Ability>, val enabled: Boolean = true)

sealed interface Decision {
    data object Allowed : Decision
    data object AskUser : Decision
    data class Refused(val why: String) : Decision
}

class Host(private val userSaidYes: MutableSet<Pair<String, Ability>> = mutableSetOf()) {
    fun request(guest: Guest, ability: Ability): Decision = when {
        !guest.enabled -> Decision.Refused("switched off")
        ability !in guest.contract -> Decision.Refused("not in the contract")
        ability == Ability.PAY -> Decision.AskUser // every time, and on the host's own screen
        guest.id to ability in userSaidYes -> Decision.Allowed
        else -> Decision.AskUser
    }

    fun onUserSaidYes(guest: Guest, ability: Ability) {
        userSaidYes += guest.id to ability
    }
}

data class TrainSeat(val team: String, val ready: Boolean, val behindFlag: Boolean)

/** The train doesn't wait. Who isn't ready travels switched off, or takes the next one. */
fun notOnBoard(seats: List<TrainSeat>): List<String> = seats.filter { !it.ready && !it.behindFlag }.map { it.team }
