@file:OptIn(ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch05.checkout

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CheckoutModelTest {
    private var connections = 0
    private var active = 0
    private val totals = flow {
        connections++
        active++
        try {
            emit(4_200)
            awaitCancellation()
        } finally {
            active--
        }
    }

    /** A screen that shows each message for 2 seconds. Cancel the job, and it's closed. */
    private fun TestScope.openScreen(model: CheckoutModel, shown: MutableList<String>): Job = launch {
        model.state.map { it.message }.distinctUntilChanged().collect { message ->
            if (message == null) return@collect
            shown += message.text
            delay(2_000)
            model.onMessageShown(message.id)
        }
    }

    private fun TestScope.model() = CheckoutModel(totals, backgroundScope)

    @Test fun `1 - nobody watches, nobody listens to the prices`() = runTest {
        model()
        advanceTimeBy(10_000)
        assertEquals(0, connections)
    }

    @Test fun `2 - a rotation keeps the connection, leaving ends it`() = runTest {
        val model = model()
        val screen = openScreen(model, mutableListOf())
        advanceTimeBy(1_000)
        assertEquals(4_200, model.state.value.totalCents)
        screen.cancel()
        advanceTimeBy(1_000)
        val rotated = openScreen(model, mutableListOf())
        advanceTimeBy(10_000)
        assertEquals(1, connections)
        rotated.cancel()
        advanceTimeBy(5_001)
        assertEquals(0, active)
    }

    @Test fun `3 - a message isn't shown again after a rotation`() = runTest {
        val model = model()
        val shown = mutableListOf<String>()
        val screen = openScreen(model, shown)
        runCurrent()
        model.showMessage("Coupon added")
        advanceTimeBy(3_000)
        screen.cancel()
        openScreen(model, shown).also { advanceTimeBy(3_000) }.cancel()
        assertEquals(listOf("Coupon added"), shown)
    }

    @Test fun `4 - a message waits until the screen is back`() = runTest {
        val model = model()
        val shown = mutableListOf<String>()
        model.showMessage("Payment failed")
        advanceTimeBy(60_000)
        openScreen(model, shown).also { advanceTimeBy(3_000) }.cancel()
        assertEquals(listOf("Payment failed"), shown)
    }

    @Test fun `5 - two messages, even with the same text, are both shown`() = runTest {
        val model = model()
        val shown = mutableListOf<String>()
        val screen = openScreen(model, shown)
        runCurrent()
        model.showMessage("Out of stock")
        model.showMessage("Out of stock")
        advanceTimeBy(5_000)
        screen.cancel()
        assertEquals(listOf("Out of stock", "Out of stock"), shown)
    }
}
