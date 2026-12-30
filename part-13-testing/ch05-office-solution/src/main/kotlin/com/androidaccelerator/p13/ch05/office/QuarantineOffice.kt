package com.androidaccelerator.p13.ch05.office

/** Decides about every test: does its red stop a merge, or does somebody have to repair the test first? */
class QuarantineOffice(private val owners: Map<String, String>, private val rules: Rules = Rules()) {
    private val runs = mutableMapOf<String, MutableList<Run>>()
    private val inside = mutableMapOf<String, Ticket>()

    /** Every ticket that was ever written. */
    val tickets = mutableListOf<Ticket>()

    fun record(run: Run) {
        val history = runs.getOrPut(run.test) { mutableListOf() }
        history += run
        when {
            run.test in inside -> if (history.greenAtTheEnd() >= rules.greenMeansCured) inside -= run.test
            history.redAndGreen(run.commit) -> admit(run)
        }
    }

    fun health(test: String): Health {
        val history = runs[test].orEmpty()
        val last = history.lastOrNull() ?: return Health.HEALTHY
        val lately = history.takeLast(rules.redMeansBroken)
        return when {
            lately.size == rules.redMeansBroken && lately.all { !it.passed && it.commit == last.commit } -> Health.BROKEN
            test in inside -> Health.FLAKY
            last.passed -> Health.HEALTHY
            else -> Health.BROKEN
        }
    }

    fun stopsMerge(test: String) = health(test) == Health.BROKEN

    /** In quarantine for too long. A quarantine without an end is a graveyard. */
    fun overdue(today: Int): List<Ticket> = inside.values.filter { it.dueDay < today }

    private fun admit(run: Run) {
        val ticket = Ticket(run.test, owners[run.test] ?: "nobody", run.day + rules.daysToRepair)
        inside[run.test] = ticket
        tickets += ticket
    }

    private fun List<Run>.redAndGreen(commit: String) =
        takeLastWhile { it.commit == commit }.map { it.passed }.toSet().size == 2

    private fun List<Run>.greenAtTheEnd() = takeLastWhile { it.passed }.size
}
