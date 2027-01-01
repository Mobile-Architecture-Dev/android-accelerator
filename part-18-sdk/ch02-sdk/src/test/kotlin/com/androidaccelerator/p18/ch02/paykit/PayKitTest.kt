package com.androidaccelerator.p18.ch02.paykit

import java.io.File
import java.util.concurrent.Executor
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs

class PayKitTest {
    private val tasks = ArrayDeque<Runnable>()
    private val main = Executor { tasks += it }

    @Test
    fun `a payment in Kotlin`() {
        val log = mutableListOf<String>()
        val kit = PayKit(payConfig("m-1") { logger = PayLogger { log += it } }, main)
        val results = mutableListOf<PayResult>()
        kit.pay(PayRequest("order-7", 1_999, "EUR")) { results += it }
        assertEquals(emptyList(), results) // Never before pay() has returned.
        while (tasks.isNotEmpty()) tasks.removeFirst().run()
        assertEquals("sandbox-order-7", assertIs<PayResult.Paid>(results.single()).receiptId)
        assertEquals(listOf("pay order-7"), log)
    }

    @Test
    fun `the sandbox is the default`() = assertEquals(Environment.SANDBOX, payConfig("m-1").environment)

    @Test
    fun `errors of the developer are loud, and say what to do`() {
        assertContains(assertFailsWith<IllegalArgumentException> { payConfig(" ") }.message!!, "dashboard")
        assertFailsWith<IllegalArgumentException> { PayRequest("order-7", 0, "EUR") }
    }

    @Test
    fun `a reason that we don't know yet`() {
        fun text(reason: FailureReason) = when (reason) {
            FailureReason.DECLINED -> "Please use another card"
            else -> "That didn't work"
        }
        assertEquals("That didn't work", text(FailureReason.of("invented_in_2029")))
    }

    @Test
    fun `the API file shows what belongs to the promise`() {
        val api = File("api").walk().first { it.isFile }.readText()
        assertContains(api, "checked")                     // internal, but @PublishedApi
        assertFalse("Session :" in api.replace("PaySession", "")) // private
    }
}
