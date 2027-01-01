package com.androidaccelerator.p18.ch01.shelter

import java.time.LocalDate

/** What we found out about a library before it moves in. */
data class Candidate(
    val name: String,
    /** The license of the library, and of everything that it brings along. */
    val licenses: Map<String, String>,
    val lastRelease: LocalDate,
    val maintainers: Int,
    val openSecurityHoles: Int = 0,
    val minSdk: Int = 21,
    /** A release build with it, minus one without it. */
    val addedKilobytes: Int = 50,
    val permissions: Set<String> = emptySet(),
    val startsItself: Boolean = false,
)

/** The rules of our home. */
data class House(
    val today: LocalDate,
    val minSdk: Int = 26,
    val goodLicenses: Set<String> = setOf("Apache-2.0", "MIT", "BSD-3-Clause"),
    val kilobytes: Int = 300,
)

sealed interface Verdict {
    data object Welcome : Verdict
    /** It may come in, if somebody takes care of these points. */
    data class OnlyIf(val conditions: List<String>) : Verdict
    data class No(val reasons: List<String>) : Verdict
}

fun interface Shelter { fun visit(candidate: Candidate, house: House): Verdict }
