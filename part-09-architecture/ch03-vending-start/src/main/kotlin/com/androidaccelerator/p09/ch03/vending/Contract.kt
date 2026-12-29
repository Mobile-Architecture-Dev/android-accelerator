package com.androidaccelerator.p09.ch03.vending

data class Snack(val name: String, val price: Int, val left: Int)

/** Everything there is to know about the machine. Money is in cents. */
data class MachineState(
    val stock: Map<String, Snack>,
    val credit: Int = 0,
    val dispensing: String? = null,
    val message: String? = null,
)

/** What can happen: the first three come from a person, the last two from the motor. */
sealed interface MachineIntent {
    data class Coin(val cents: Int) : MachineIntent
    data class Select(val slot: String) : MachineIntent
    data object Refund : MachineIntent
    data object Delivered : MachineIntent
    data object Jammed : MachineIntent
}

/** What the machine should do in the real world. */
sealed interface MachineEffect {
    data class Dispense(val slot: String) : MachineEffect
    data class GiveBack(val cents: Int) : MachineEffect
}

data class Next(val state: MachineState, val effects: List<MachineEffect> = emptyList())
