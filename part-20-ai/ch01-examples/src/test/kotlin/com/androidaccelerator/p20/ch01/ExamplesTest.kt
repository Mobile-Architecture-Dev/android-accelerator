package com.androidaccelerator.p20.ch01

import kotlinx.coroutines.test.runTest
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExamplesTest {
    private val paper = "Lisbon - Porto, June 14, 2027, 08:09, EUR 31.90"
    private val today = LocalDate.of(2027, 6, 1)
    private val good = TicketDraft("Lisbon", "Porto", "2027-06-14", 3190)

    @Test fun a_correct_form_becomes_a_ticket() {
        assertEquals(Ticket("Lisbon", "Porto", LocalDate.of(2027, 6, 14), 3190), good.check(paper, today).getOrThrow())
    }

    @Test fun the_right_shape_is_not_the_truth() {
        val wrong = listOf(
            good.copy(to = "Madrid"),
            good.copy(date = "tomorrow"),
            good.copy(date = "2207-06-14"),
            good.copy(cents = 31900),
        )
        val messages = wrong.map { it.check(paper, today).exceptionOrNull()?.message }
        assertEquals(
            listOf("\"Madrid\" isn't on the ticket", "\"tomorrow\" isn't a date", "2207-06-14 is too far away", "the price isn't on the ticket"),
            messages,
        )
    }

    @Test fun a_sign_cannot_give_orders() {
        assertEquals(Decision.DO, decide(Wish("add_note", "buy bread"), readForeignText = false))
        assertEquals(Decision.ASK_THE_USER, decide(Wish("add_note", "buy bread"), readForeignText = true))
        assertEquals(Decision.ASK_THE_USER, decide(Wish("share_trip", "everyone"), readForeignText = false))
        assertEquals(Decision.REFUSE, decide(Wish("delete_everything", ""), readForeignText = false))
    }

    @Test fun the_bill_at_the_end_of_the_month() {
        val usage = Usage(usersPerDay = 200_000, requestsPerUser = 3.0, tokensIn = 1500, tokensOut = 200)
        val price = Price(perMillionIn = 0.30, perMillionOut = 2.50)
        println("cloud only: %,.0f dollars".format(dollarsPerMonth(usage, price)))
        println("40%% on the phone: %,.0f dollars".format(dollarsPerMonth(usage, price, onDeviceShare = 0.4)))
        assertEquals(17_100.0, dollarsPerMonth(usage, price), 0.01)
        assertEquals(10_260.0, dollarsPerMonth(usage, price, 0.4), 0.01)
    }

    @Test fun rules_instead_of_exact_texts() = runTest {
        val examples = listOf(
            Example("Rain in Porto, then the best soup.", mustContain = listOf("Porto"), mustNotContain = listOf("sunny")),
            Example("Missed the train to Lisbon.", mustContain = listOf("Lisbon", "missed")),
        )
        val old = evaluate(examples) { "You were there: $it" }
        val new = evaluate(examples) { "A sunny day in ${it.substringAfter(" in ").take(5)}" }
        assertEquals(1.0, old.rate)
        assertEquals(0.0, new.rate)
        assertEquals("Rain in Porto, then the best s: missing [], invented [sunny]", new.failures.first())
        assertTrue(mayShip(old, old))
        assertFalse(mayShip(new, old))
    }
}
