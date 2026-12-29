package com.androidaccelerator.p09.ch03.vending

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Holds the state, and carries out the effects. An effect can answer with a new intent. */
class Machine(
    initial: MachineState,
    private val scope: CoroutineScope,
    private val perform: suspend (MachineEffect) -> MachineIntent?,
) {
    private val _state = MutableStateFlow(initial)
    val state: StateFlow<MachineState> = _state.asStateFlow()

    fun send(intent: MachineIntent) {
        val effects = advance(intent)
        effects.forEach { effect -> scope.launch { perform(effect)?.let(::send) } }
    }

    /** `update {}` can run its block several times. That's fine for a pure reducer, but not for effects. So they come out of here. */
    private fun advance(intent: MachineIntent): List<MachineEffect> {
        while (true) {
            val old = _state.value
            val next = reduce(old, intent)
            if (_state.compareAndSet(old, next.state)) return next.effects
        }
    }
}
