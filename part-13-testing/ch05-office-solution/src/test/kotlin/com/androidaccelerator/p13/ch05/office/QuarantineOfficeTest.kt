package com.androidaccelerator.p13.ch05.office

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QuarantineOfficeTest {
    private val office = QuarantineOffice(owners = mapOf("login" to "Team Door", "cart" to "Team Shop"))

    /** "+" is green, "-" is red. */
    private fun run(test: String, commit: String, results: String, day: Int = 1) =
        results.forEach { office.record(Run(test, commit, passed = it == '+', day)) }

    @Test fun `1 - red and green with the same code is flaky`() {
        run("login", "a1", "+-")
        assertEquals(Health.FLAKY, office.health("login"))
        assertFalse(office.stopsMerge("login"))
    }

    @Test fun `2 - red since the last change is broken`() {
        run("login", "a1", "+++")
        run("login", "b2", "-")
        assertEquals(Health.BROKEN, office.health("login"))
        assertTrue(office.stopsMerge("login"))
    }

    @Test fun `3 - red, then repaired by a change, is healthy`() {
        run("login", "a1", "-")
        run("login", "b2", "+")
        assertEquals(Health.HEALTHY, office.health("login"))
        assertTrue(office.tickets.isEmpty())
    }

    @Test fun `4 - one ticket, with an owner and a date`() {
        run("cart", "a1", "+-+-+-", day = 5)
        run("cart", "b2", "-+", day = 6)
        assertEquals(listOf(Ticket("cart", "Team Shop", dueDay = 19)), office.tickets)
    }

    @Test fun `5 - the quarantine doesn't hide a real bug`() {
        run("login", "a1", "+-+")
        assertFalse(office.stopsMerge("login"))
        run("login", "b2", "--")
        assertFalse(office.stopsMerge("login"))
        run("login", "b2", "-")
        assertTrue(office.stopsMerge("login"))
    }

    @Test fun `6 - twenty greens in a row, and it may go home`() {
        run("login", "a1", "+-" + "+".repeat(19))
        assertEquals(Health.FLAKY, office.health("login"))
        run("login", "b2", "+")
        assertEquals(Health.HEALTHY, office.health("login"))
        run("login", "c3", "-")
        assertTrue(office.stopsMerge("login"))
    }

    @Test fun `7 - whoever stays too long is on the list`() {
        run("login", "a1", "+-", day = 1)
        run("cart", "a1", "+-", day = 10)
        assertTrue(office.overdue(today = 15).isEmpty())
        assertEquals(listOf("login"), office.overdue(today = 16).map { it.test })
    }
}
