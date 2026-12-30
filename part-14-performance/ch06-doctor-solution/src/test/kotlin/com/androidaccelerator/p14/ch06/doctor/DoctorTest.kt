package com.androidaccelerator.p14.ch06.doctor

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import com.androidaccelerator.p14.ch06.doctor.StartMode.*

class DoctorTest {
    private val notebook = object : Notebook { override var text = "" }
    /** A new process each time: nothing survives, except for the notebook. */
    private fun doctor(): Doctor = NightDoctor(notebook)
    private var now = 0L
    private fun startAndCrash(afterMs: Long): StartMode {
        val doctor = doctor()
        return doctor.starting(now).also { now += afterMs; doctor.crashed(now) }
    }

    @Test fun `a healthy patient`() {
        repeat(5) { doctor().apply { assertEquals(NORMAL, starting(now)); healthy() } }
    }

    @Test fun `each bad start makes us more careful`() =
        assertEquals(listOf(NORMAL, NORMAL, WITHOUT_EXPERIMENTS, WITHOUT_CACHE, SAFE_MODE, SAFE_MODE), List(6) { startAndCrash(afterMs = 800) })

    @Test fun `a crash after an hour isn't a loop`() =
        assertTrue(List(6) { startAndCrash(afterMs = 3_600_000) }.all { it == NORMAL })

    @Test fun `a death without a word counts, too`() {
        val modes = List(3) { doctor().starting(now).also { now += 500 } } // killed by a signal: no handler, no note
        assertEquals(listOf(NORMAL, NORMAL, WITHOUT_EXPERIMENTS), modes)
    }

    @Test fun `one good day, and everything's forgotten`() {
        repeat(4) { startAndCrash(800) }
        doctor().apply { assertEquals(SAFE_MODE, starting(now)); healthy() }
        assertEquals(NORMAL, doctor().starting(now))
    }

    @Test fun `a broken notebook doesn't kill the patient`() {
        for (nonsense in listOf("", "%%%", "7", "-3;x", ";;;;")) { notebook.text = nonsense; assertEquals(NORMAL, doctor().starting(now)) }
    }

    private val sorter: Sorter = CrashSorter(ours = "com.shop")
    private fun crash(message: String = "", line: Int = 1, method: String = "pay", cause: Crash? = null) = Crash(
        "IllegalStateException", message,
        listOf(Frame("java.util.ArrayList", "get", 427), Frame("com.shop.Checkout", method, line), Frame("com.shop.CartScreen", "onPay", line + 9)), cause,
    )

    @Test fun `the same bug in another version is the same bug`() {
        assertEquals(sorter.groupOf(crash("order 17", line = 40)), sorter.groupOf(crash("order 99", line = 43)))
        assertEquals(sorter.groupOf(crash(method = "pay$1")), sorter.groupOf(crash(method = "pay$2")))
    }

    @Test fun `another bug is another bug`() = assertTrue(sorter.groupOf(crash()) != sorter.groupOf(crash(method = "refund")))

    @Test fun `the first cause decides, and our own code`() {
        val wrapped = Crash("RuntimeException", "Unable to start activity", listOf(Frame("android.app.ActivityThread", "performLaunchActivity", 1)), cause = crash())
        assertEquals(sorter.groupOf(crash()), sorter.groupOf(wrapped))
        assertEquals("IllegalStateException | com.shop.Checkout.pay | com.shop.CartScreen.onPay", sorter.groupOf(wrapped))
    }
}
