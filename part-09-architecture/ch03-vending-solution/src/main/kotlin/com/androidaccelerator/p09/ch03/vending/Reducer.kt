package com.androidaccelerator.p09.ch03.vending

/** Old state plus intent gives new state plus things to do. Nothing happens in here. */
fun reduce(state: MachineState, intent: MachineIntent): Next = when (intent) {
    is MachineIntent.Coin -> Next(state.copy(credit = state.credit + intent.cents, message = null))
    is MachineIntent.Select -> if (state.dispensing != null) Next(state) else select(state, intent.slot)
    MachineIntent.Refund ->
        if (state.dispensing != null || state.credit == 0) Next(state)
        else Next(state.copy(credit = 0, message = null), listOf(MachineEffect.GiveBack(state.credit)))
    MachineIntent.Delivered -> delivered(state)
    MachineIntent.Jammed -> Next(state.copy(dispensing = null, message = "Stuck, sorry. Your money is still here"))
}

private fun select(state: MachineState, slot: String): Next {
    val snack = state.stock[slot] ?: return Next(state.copy(message = "There's no $slot"))
    val missing = snack.price - state.credit
    return when {
        snack.left == 0 -> Next(state.copy(message = "${snack.name} is sold out"))
        missing > 0 -> Next(state.copy(message = "${missing / 100}.${"%02d".format(missing % 100)} missing"))
        else -> Next(state.copy(dispensing = slot, message = null), listOf(MachineEffect.Dispense(slot)))
    }
}

private fun delivered(state: MachineState): Next {
    val slot = state.dispensing ?: return Next(state) // 👈 the motor reports twice? Not our problem any more
    val snack = state.stock.getValue(slot)
    val change = state.credit - snack.price
    return Next(
        state.copy(stock = state.stock + (slot to snack.copy(left = snack.left - 1)), credit = 0, dispensing = null),
        if (change > 0) listOf(MachineEffect.GiveBack(change)) else emptyList(),
    )
}
