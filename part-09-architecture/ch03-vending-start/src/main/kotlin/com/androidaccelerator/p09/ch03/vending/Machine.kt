package com.androidaccelerator.p09.ch03.vending

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Holds the state, and carries out the effects. An effect can answer with a new intent. */
class Machine(
    initial: MachineState,
    private val scope: CoroutineScope,
    private val perform: suspend (MachineEffect) -> MachineIntent?,
) {
    private val _state = MutableStateFlow(initial)
    val state: StateFlow<MachineState> = _state

    // TODO 2: this loses coins if two come at the same time, and nobody carries out the effects
    fun send(intent: MachineIntent) {
        _state.value = reduce(_state.value, intent).state
    }
}
