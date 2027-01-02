package com.androidaccelerator.p19.ch01

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MoneyTest {
    @Test fun half_a_cent_is_rounded_up() = assertEquals(Cents(1250), Cents(2499).minusPercent(50))
    @Test fun nothing_off_changes_nothing() = assertEquals(Cents(2499), Cents(2499).minusPercent(0))
    @Test fun everything_off_is_free() = assertEquals(Cents(0), Cents(2499).minusPercent(100))
    @Test fun more_than_everything_is_an_error() {
        assertFailsWith<IllegalArgumentException> { Cents(1).minusPercent(101) }
    }
}
