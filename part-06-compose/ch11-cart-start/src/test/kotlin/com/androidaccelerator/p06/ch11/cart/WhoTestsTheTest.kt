package com.androidaccelerator.p06.ch11.cart

import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters

/** The test of your test: green for the good cart, red for each broken one. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class WhoTestsTheTest(private val name: String, private val cart: Cart) {
    @get:Rule val rule = createComposeRule()

    @Test fun check() {
        val error = runCatching { checkCart(rule, cart) }.exceptionOrNull()
        if (name == "good") error?.let { throw it } else assertTrue("your test didn't notice: $name", error != null)
    }

    companion object {
        @JvmStatic @Parameters(name = "{0}")
        fun carts() = (mapOf<String, Cart>("good" to { GoodCart(it) }) + brokenCarts).map { arrayOf(it.key, it.value) }
    }
}
