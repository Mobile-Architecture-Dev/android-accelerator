package com.androidaccelerator.p22.ch04.drills.cart

import androidx.lifecycle.SavedStateHandle
import com.androidaccelerator.p22.ch04.drills.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class CartTest {
    @get:Rule val main = MainDispatcherRule()

    private val saved = SavedStateHandle()
    private fun model() = CartViewModel(shelf, FakeCouponApi(), saved)
    private fun lines(tea: Int = 0, lamp: Int = 0, mug: Int = 0) = shelf.zip(listOf(tea, lamp, mug)) { item, n -> Line(item, n) }
    private fun check(block: suspend TestScope.(CartViewModel) -> Unit) = runTest { block(model()) }

    @Test fun `more, less, and never less than nothing`() = check { cart ->
        cart.onAdd("tea"); cart.onAdd("tea"); cart.onAdd("mug"); cart.onRemove("mug"); cart.onRemove("mug")
        assertEquals(listOf(2, 0, 0), cart.state.value.lines.map { it.count })
        assertEquals(Bill(900, 0), cart.state.value.bill)
    }

    @Test fun `percent, rounded down`() = assertEquals(89, discount(lines(mug = 1), Coupon.Percent("TEN", 10)))

    @Test fun `an amount, from the minimum on`() {
        val coupon = Coupon.Off("FIVE", 500, 900)
        assertEquals(listOf(0L, 500L), listOf(lines(mug = 1), lines(tea = 2)).map { discount(it, coupon) })
    }

    @Test fun `nobody gets money back`() = assertEquals(450, discount(lines(tea = 1), Coupon.Off("BIG", 10_000, 0)))

    @Test fun `the change, three things and the cheapest is free`() {
        val coupon = Coupon.CheapestFree("THREE")
        assertEquals(listOf(0L, 450L, 899L), listOf(lines(tea = 2), lines(tea = 1, lamp = 2), lines(mug = 3)).map { discount(it, coupon) })
    }

    @Test fun `a code, typed like a human`() = check { cart ->
        cart.onAdd("lamp"); cart.onCode(" ten "); advanceUntilIdle()
        assertEquals(Bill(2999, 299), cart.state.value.bill)
        cart.onCode("NOPE"); advanceUntilIdle()
        assertEquals(Bill(2999, 0) to "We don't know this code", cart.state.value.run { bill to message })
    }

    @Test fun `the minimum is checked again with each change`() = check { cart ->
        cart.onAdd("lamp"); cart.onCode("FIVE"); advanceUntilIdle()
        assertEquals(500, cart.state.value.bill.discount)
        cart.onRemove("lamp"); cart.onAdd("tea")
        assertEquals(0L to "Not enough in the cart for this coupon", cart.state.value.run { bill.discount to message })
    }

    @Test fun `cart and coupon survive the process`() = check { cart ->
        cart.onAdd("lamp"); cart.onCode("TEN"); advanceUntilIdle()
        val next = model(); advanceUntilIdle()
        assertEquals(cart.state.value, next.state.value)
        assertEquals(299, next.state.value.bill.discount)
    }
}
