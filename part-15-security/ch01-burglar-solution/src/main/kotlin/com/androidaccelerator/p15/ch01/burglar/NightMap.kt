package com.androidaccelerator.p15.ch01.burglar

class NightMap : BurglarsMap {
    override fun threats(flows: List<Flow>): List<Threat> =
        flows.filter { it.crossesBorder }.flatMap { flow -> questionsFor(flow).map { Threat(flow, it) } }

    override fun open(flows: List<Flow>, defences: List<Defence>): List<Threat> =
        threats(flows)
            .filterNot { threat -> defences.any { it.answers(threat) } }
            .sortedByDescending { it.flow.danger }

    private fun questionsFor(flow: Flow): Set<Stride> = buildSet {
        add(Stride.SPOOFING)
        add(Stride.TAMPERING)
        if (flow.secret) add(Stride.INFORMATION_DISCLOSURE)
        if (flow.changesSomething) { add(Stride.REPUDIATION); add(Stride.ELEVATION_OF_PRIVILEGE) }
        if (flow.to.zone == Zone.OUR_SERVER) add(Stride.DENIAL_OF_SERVICE)
    }

    private fun Defence.answers(threat: Threat) =
        against == threat.type && data == threat.flow.data &&
            // A secret has to be protected by the sender. Everything else is checked by whoever receives it.
            enforcedIn == if (against == Stride.INFORMATION_DISCLOSURE) threat.flow.from.zone else threat.flow.to.zone

    private val Flow.crossesBorder get() = from.zone != to.zone
    private val Flow.danger get() = (if (changesSomething) 2 else 0) + (if (secret) 1 else 0)
}
