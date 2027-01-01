package com.androidaccelerator.p18.ch04.tower

class MyTower : Tower {
    override fun check(shell: Shell, arrivals: List<Arrival>): Clearance {
        val versions = shell.pinned.toMutableMap()
        arrivals.forEach { versions += it.needs } // The last one wins.
        return Clearance(versions, emptyList())
    }
}
