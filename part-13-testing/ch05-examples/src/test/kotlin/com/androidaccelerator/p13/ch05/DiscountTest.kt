package com.androidaccelerator.p13.ch05

import kotlin.test.Test
import kotlin.test.assertEquals

/** Every line is executed. Nothing is checked. */
class WeakDiscountTest {
    @Test fun `it runs`() {
        total(books = 3, priceInCents = 1_000, member = true)
        total(books = 1, priceInCents = 1_000, member = false)
    }
}

class DiscountTest {
    @Test fun `two books cost twice as much`() = assertEquals(2_000, total(2, 1_000, member = false))
    @Test fun `from the third one on, it gets cheaper`() = assertEquals(2_700, total(3, 1_000, member = false))
    @Test fun `members save 5 euros`() = assertEquals(1_500, total(2, 1_000, member = true))
    @Test fun `nobody gets money back`() = assertEquals(0, total(1, 300, member = true))
}
