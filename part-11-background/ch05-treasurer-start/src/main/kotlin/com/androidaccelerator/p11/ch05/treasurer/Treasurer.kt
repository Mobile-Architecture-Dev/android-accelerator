package com.androidaccelerator.p11.ch05.treasurer

import java.time.LocalDate

/** Runs in CI. An empty list means that the build may go on. */
class Treasurer(private val budget: Budget) {

    // TODO: check every entry alone, then check all entries together.
    fun check(entries: List<Entry>, today: LocalDate): List<Finding> = emptyList()
}
