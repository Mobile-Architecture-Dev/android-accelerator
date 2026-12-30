package com.androidaccelerator.p15.ch03.locksmith

class CarefulLocksmith : Locksmith {
    override fun opens(release: Release, chain: Chain, day: Int): Boolean {
        if (release.pins.isEmpty()) return true
        if (release.expiresDay != null && day >= release.expiresDay) return true
        return chain.keys.any { it in release.pins } // One matching key anywhere in the chain is enough.
    }

    override fun lockouts(releases: List<Release>, chains: List<Chain>, installed: List<Installed>): List<Lockout> {
        val byVersion = releases.associateBy { it.version }
        return installed
            .filter { it.share > 0 }
            .filterNot { opens(byVersion.getValue(it.version), chainOn(it.day, chains), it.day) }
            .map { Lockout(it.day, it.version, it.share) }
            .sortedBy { it.day }
    }

    override fun complaints(release: Release, current: Chain): List<String> = buildList {
        if (release.pins.isEmpty()) return@buildList
        if (!opens(release, current, release.day)) add("matches nothing: every user is locked out on day one")
        // A backup is a key that the server does NOT show yet.
        if (release.pins.all { it in current.keys }) add("no backup pin")
        if (release.expiresDay == null) add("no expiration: old versions stay locked out forever")
    }

    private fun chainOn(day: Int, chains: List<Chain>) = chains.filter { it.fromDay <= day }.maxBy { it.fromDay }
}
