package com.androidaccelerator.p01.ch04

import com.androidaccelerator.p01.ch04.s1_language.PaymentState
import com.androidaccelerator.p01.ch04.s1_language.Role
import com.androidaccelerator.p01.ch04.s1_language.Row
import com.androidaccelerator.p01.ch04.s1_language.dailyUploads
import com.androidaccelerator.p01.ch04.s1_language.messageFor
import com.androidaccelerator.p01.ch04.s1_language.priceTag
import com.androidaccelerator.p01.ch04.s1_language.productSchema
import com.androidaccelerator.p01.ch04.s1_language.totalOf
import com.androidaccelerator.p01.ch04.s2_context.Analytics
import com.androidaccelerator.p01.ch04.s2_context.CheckoutPresenter
import com.androidaccelerator.p01.ch04.s2_context.OldSearchViewModel
import com.androidaccelerator.p01.ch04.s2_context.OrderDatabase
import com.androidaccelerator.p01.ch04.s2_context.SearchViewModel
import com.androidaccelerator.p01.ch04.s2_context.Transaction
import com.androidaccelerator.p01.ch04.s2_context.buggy.ShoppingCart
import com.androidaccelerator.p01.ch04.s2_context.insertOrder
import com.androidaccelerator.p01.ch04.s2_context.reserveStock
import com.androidaccelerator.p01.ch04.s3_k2.Podcast
import com.androidaccelerator.p01.ch04.s3_k2.Song
import com.androidaccelerator.p01.ch04.s3_k2.subtitle
import com.androidaccelerator.p01.ch04.s4_policy.suggestions
import com.androidaccelerator.p01.ch04.s2_context.fixed.ShoppingCart as FixedCart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** Checks the outputs and the generated code that chapter 1.4 promises. */
class ClaimsTest {
    @Test
    fun `1_4_1 guards are checked from top to bottom`() {
        assertEquals("Let's try another card", messageFor(PaymentState.Failed(code = 402, attempts = 3)))
        assertEquals("Your bank said no", messageFor(PaymentState.Failed(code = 402, attempts = 1)))
        assertEquals("Something went wrong. Try again?", messageFor(PaymentState.Failed(code = 500, attempts = 1)))
    }

    @Test
    fun `1_4_1 exhaustiveness, dollars and jumps`() {
        assertEquals(3, dailyUploads(Role.GUEST))
        assertTrue("\"\$schema\"" in productSchema("Mug"))
        assertTrue("\"title\": \"Mug\"" in productSchema("Mug"))
        assertEquals("US\$25", priceTag(25))
        val rows = listOf(Row("a", "10"), Row(null, "99"), Row("b", "oops"), Row("c", "5"), Row("END", "0"), Row("d", "7"))
        assertEquals(15, totalOf(rows))
    }

    @Test
    fun `1_4_2 a context parameter is a normal JVM parameter`() {
        val events = mutableListOf<String>()
        CheckoutPresenter(object : Analytics {
            override fun track(event: String) { events += event }
        }).onOpened()
        assertEquals(listOf("checkout_step_1", "checkout_step_2", "checkout_step_3"), events)

        val method = Class.forName("com.androidaccelerator.p01.ch04.s2_context.OrderLoggingKt")
            .declaredMethods.single { it.name == "trackCheckoutStep" }
        assertEquals(listOf(Analytics::class.java, Int::class.java), method.parameterTypes.toList())
    }

    @Test
    fun `1_4_2 functions that need a transaction only run inside one`() {
        val db = OrderDatabase()
        db.transaction {
            insertOrder("7")
            reserveStock("7")
            assertTrue(db.committed.isEmpty())
        }
        assertEquals(listOf("INSERT order 7", "UPDATE stock for 7"), db.committed)
        assertTrue(
            Class.forName("com.androidaccelerator.p01.ch04.s2_context.TransactionsKt").declaredMethods
                .first { it.name == "insertOrder" }.parameterTypes.contains(Transaction::class.java),
        )
    }

    @Test
    fun `1_4_2 explicit backing field - one field, public getter with the read-only type`() {
        val model = SearchViewModel().apply { onTyped("mug") }
        assertEquals("mug", model.query.value)
        val field = SearchViewModel::class.java.declaredFields.single()
        assertEquals("query", field.name)
        assertEquals(MutableStateFlow::class.java, field.type)
        assertEquals(2, OldSearchViewModel::class.java.declaredFields.size)
    }

    @Test
    fun `1_4_2 a backing field is not a wrapper - callers can cast back`() {
        assertIs<MutableStateFlow<String>>(SearchViewModel().query)
        assertFalse(OldSearchViewModel().query is MutableStateFlow<String>)
        val cart = ShoppingCart().apply { add("Mug") }
        val snapshot = cart.items
        cart.add("Tea")
        assertEquals(2, snapshot.size)              // it's a live view, not a copy

        val fixed = FixedCart().apply { add("Mug") }
        val before = fixed.items.value
        fixed.add("Tea")
        assertEquals(listOf("Mug") to listOf("Mug", "Tea"), before to fixed.items.value)
    }

    @Test
    fun `1_4_3 and 1_4_4`() {
        assertEquals("Ana", subtitle(Song("Rain", "Ana")))
        assertEquals("Compile Time", subtitle(Podcast("Compile Time", "Sam")))
        assertEquals(listOf("tea", "mug", "cups"), suggestions(listOf("teapot", "tea", "mug", "cups")))
    }
}
