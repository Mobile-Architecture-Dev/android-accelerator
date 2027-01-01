package com.androidaccelerator.p18.ch04.tower

data class Version(val major: Int, val minor: Int) : Comparable<Version> {
    override fun compareTo(other: Version) = compareValuesBy(this, other, Version::major, Version::minor)
    override fun toString() = "$major.$minor"
}

/** What an SDK of a feature team says about itself when it lands. */
data class Arrival(
    val name: String,
    /** The libraries it was compiled and tested with. */
    val needs: Map<String, Version>,
    /** Interfaces that the shell has to implement for it, for example `Session`. */
    val asksFor: Set<String> = emptySet(),
    /** Interfaces that it implements for others. */
    val offers: Set<String> = emptySet(),
    val snapshot: Boolean = false,
)

data class Shell(
    /** The versions that the shell has decided on. */
    val pinned: Map<String, Version>,
    val offers: Set<String>,
    val release: Boolean = true,
)

data class Clearance(
    /** The version that ends up in the app, for each library. */
    val versions: Map<String, Version>,
    val problems: List<String>,
)

fun interface Tower { fun check(shell: Shell, arrivals: List<Arrival>): Clearance }
