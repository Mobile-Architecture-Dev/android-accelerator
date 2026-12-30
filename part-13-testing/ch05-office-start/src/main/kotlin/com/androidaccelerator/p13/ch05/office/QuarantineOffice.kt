package com.androidaccelerator.p13.ch05.office

/** Decides about every test: does its red stop a merge, or does somebody have to repair the test first? */
class QuarantineOffice(private val owners: Map<String, String>, private val rules: Rules = Rules()) {
    private val runs = mutableMapOf<String, MutableList<Run>>()

    /** Every ticket that was ever written. */
    val tickets = mutableListOf<Ticket>()

    // TODO: when does a test go in, and when does it come out?
    fun record(run: Run) { runs.getOrPut(run.test) { mutableListOf() } += run }

    // TODO: bad luck, or a bug?
    fun health(test: String): Health = if (runs[test].orEmpty().any { !it.passed }) Health.FLAKY else Health.HEALTHY

    fun stopsMerge(test: String) = health(test) == Health.BROKEN

    /** In quarantine for too long. A quarantine without an end is a graveyard. */
    fun overdue(today: Int): List<Ticket> = emptyList()
}
