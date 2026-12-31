package com.androidaccelerator.p17.ch05

import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExperimentsTest {
    private val users = List(100_000) { "user-$it" }

    @Test fun `about half and half, and always the same`() {
        val new = users.count { variant("checkout", it) == "new" }
        println("new: $new of ${users.size}, chi-square ${sampleRatio((users.size - new).toLong(), new.toLong())}")
        assertTrue(new in 49_000..51_000)
        assertEquals(variant("checkout", "user-7"), variant("checkout", "user-7"))
    }

    @Test fun `with the name of the experiment, two experiments don't know each other`() {
        val inFirst = users.filter { variant("checkout", it) == "new" }
        val alsoInSecond = inFirst.count { variant("search", it) == "new" }
        println("of ${inFirst.size} people with the new checkout, $alsoInSecond have the new search")
        assertTrue(alsoInSecond.toDouble() / inFirst.size in 0.48..0.52)

        // Without it: exactly the same people get everything that's new.
        assertEquals(inFirst.size, inFirst.count { variant("checkout", it) == "new" })
    }

    @Test fun `sample ratio mismatch - 50,000 against 48,500 is an alarm`() {
        println("50,000 : 49,700 -> ${sampleRatio(50_000, 49_700)}")
        println("50,000 : 48,500 -> ${sampleRatio(50_000, 48_500)}")
        assertTrue(sampleRatio(50_000, 49_700) < SRM_ALARM)
        assertTrue(sampleRatio(50_000, 48_500) > SRM_ALARM)
    }

    /** Both groups see exactly the same app. Whoever looks every day and stops at "significant" still finds a winner. */
    @Test fun `peeking finds winners where there are none`() {
        val random = Random(17)
        var onceAtTheEnd = 0
        var lookedDaily = 0
        repeat(2_000) {
            var a = 0; var b = 0; var n = 0; var stopped = false
            repeat(14) {
                repeat(200) { if (random.nextDouble() < 0.10) a++; if (random.nextDouble() < 0.10) b++ }
                n += 200
                if (abs(z(a, n, b, n)) > 1.96) stopped = true
            }
            if (stopped) lookedDaily++
            if (abs(z(a, n, b, n)) > 1.96) onceAtTheEnd++
        }
        println("false winners in 2,000 A/A tests: looked once $onceAtTheEnd, looked daily for 14 days $lookedDaily")
        assertTrue(onceAtTheEnd < 140)
        assertTrue(lookedDaily > 300)
    }

    /** 10% of the *events* cuts journeys to pieces. 10% of the *people* keeps them whole. */
    @Test fun `sampling by event destroys funnels`() {
        val random = Random(1)
        val both = users.count { random.nextDouble() < 0.1 && random.nextDouble() < 0.1 }
        val whole = users.count { bucket("sampling", it) < 1_000 }
        println("everybody opened and bought. Complete journeys, by event: $both, by person: $whole")
        assertTrue(both < 1_200 && whole > 9_500)
    }
}
