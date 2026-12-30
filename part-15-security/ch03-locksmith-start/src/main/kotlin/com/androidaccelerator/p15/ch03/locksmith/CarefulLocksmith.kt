package com.androidaccelerator.p15.ch03.locksmith

/** Works today. */
class CarefulLocksmith : Locksmith {
    override fun opens(release: Release, chain: Chain, day: Int) = chain.keys.first() in release.pins // TODO: only the first one?

    override fun lockouts(releases: List<Release>, chains: List<Chain>, installed: List<Installed>): List<Lockout> =
        emptyList() // "That never happens."

    override fun complaints(release: Release, current: Chain): List<String> = emptyList()
}
