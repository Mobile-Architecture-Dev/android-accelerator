package com.androidaccelerator.p15.ch03.locksmith

/** A public key, reduced to its fingerprint. */
typealias Pin = String

/** From [fromDay] on, the server shows this chain: its own key first, the root last. */
data class Chain(val fromDay: Int, val keys: List<Pin>)

/** A version of the app. After [expiresDay], it doesn't check pins any more. */
data class Release(val version: Int, val day: Int, val pins: Set<Pin>, val expiresDay: Int? = null)

/** On [day], [share] percent of the users are still on [version]. */
data class Installed(val day: Int, val version: Int, val share: Int)

data class Lockout(val day: Int, val version: Int, val share: Int)

interface Locksmith {
    /** Does this release talk to a server that shows this chain, on this day? */
    fun opens(release: Release, chain: Chain, day: Int): Boolean

    /** Who stands in front of a locked door, and when? */
    fun lockouts(releases: List<Release>, chains: List<Chain>, installed: List<Installed>): List<Lockout>

    /** What's wrong with these pins, before anybody installs them? Empty: nothing. */
    fun complaints(release: Release, current: Chain): List<String>
}
