package com.androidaccelerator.p15.ch01.burglar

/** Looks at the front door only. */
class NightMap : BurglarsMap {
    override fun threats(flows: List<Flow>): List<Threat> =
        flows.filter { it.secret }.map { Threat(it, Stride.INFORMATION_DISCLOSURE) } // TODO: five more questions, and where's the border?

    override fun open(flows: List<Flow>, defences: List<Defence>): List<Threat> =
        if (defences.isEmpty()) threats(flows) else emptyList()
}
