package com.androidaccelerator.p09.ch03.vending

/** Old state plus intent gives new state plus things to do. Nothing happens in here. */
// TODO 1: one branch per intent
fun reduce(state: MachineState, intent: MachineIntent): Next = Next(state)
