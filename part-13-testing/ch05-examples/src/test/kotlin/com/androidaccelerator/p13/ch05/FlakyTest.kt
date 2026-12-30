package com.androidaccelerator.p13.ch05

import java.time.LocalDate
import java.time.temporal.ChronoUnit.DAYS
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** A voucher is good for one month. */
fun lastDay(boughtOn: LocalDate): LocalDate = boughtOn.plusMonths(1)

/** Shared by everybody, and never empty again. */
object Basket { val items = mutableListOf<String>() }

/** The usual suspects. Each test shows how often a tempting version would have been red. */
class FlakyTest {
    @Test fun `time - this test is only green in some months`() {
        val days = generateSequence(LocalDate.of(2027, 1, 1)) { it.plusDays(1) }.takeWhile { it.year == 2027 }
        val red = days.count { today -> DAYS.between(today, lastDay(today)) != 30L } // "a month has 30 days"
        println("TIME red on $red of 365 days")
        assertTrue(red > 0)
    }

    @Test fun `sleep - long enough on my computer`() {
        fun redIn1000(slowdown: Double) = Random(1).let { r -> (1..1_000).count { (20 + r.nextInt(60)) * slowdown > 100 } }
        println("SLEEP 100 ms, work takes 20 to 80: red ${redIn1000(1.0)} of 1000, on a slow machine ${redIn1000(2.0)}")
        assertEquals(0, redIn1000(1.0))
    }

    @Test fun `shared state - it depends on who was here before`() {
        val addsMilk = { Basket.items += "Milk"; "Milk" in Basket.items }
        val startsEmpty = { Basket.items.isEmpty() }
        fun run(vararg tests: () -> Boolean) = tests.map { it() }.also { Basket.items.clear() }
        assertEquals(listOf(true, true), run(startsEmpty, addsMilk))
        assertEquals(listOf(true, false), run(addsMilk, startsEmpty)) // 👈 the same tests, in another order
    }

    @Test fun `order - a set makes no promises`() {
        val names = listOf("Mia", "Ben", "Zoe", "Ada")
        println("ORDER of a HashSet: ${names.toHashSet()}")
        assertNotEquals(names, names.toHashSet().toList())
        assertEquals(names.toSet(), names.toHashSet()) // 👈 compare sets with sets
    }

    @Test fun `random - write down the seed`() {
        val seed = Random.nextInt()
        val random = Random(seed)
        repeat(1_000) {
            val books = random.nextInt(0, 50)
            val price = random.nextInt(0, 10_000)
            assertTrue(total(books, price, member = true) in 0..books * price, "seed=$seed books=$books price=$price")
        }
    }

    @Test fun `what a little flakiness does to a big build`() {
        for (tests in listOf(100, 1_000, 5_000)) {
            val row = listOf(0.001, 0.0001).joinToString { "%.1f %%".format(100 * greenBuilds(tests, it)) }
            val retried = "%.2f %%".format(100 * greenBuilds(tests, 0.001, attempts = 2))
            println("ODDS $tests tests: green in $row, with a retry $retried")
        }
        println("ODDS runs to catch 1 in 100: ${runsToCatch(0.01)}, 1 in 1000: ${runsToCatch(0.001)}")
        assertEquals(299, runsToCatch(0.01))
    }
}
