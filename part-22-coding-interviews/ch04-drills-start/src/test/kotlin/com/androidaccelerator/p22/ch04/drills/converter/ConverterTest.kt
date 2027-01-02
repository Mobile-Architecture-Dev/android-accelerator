package com.androidaccelerator.p22.ch04.drills.converter

import androidx.lifecycle.SavedStateHandle
import com.androidaccelerator.p22.ch04.drills.MainDispatcherRule
import java.io.IOException
import java.math.BigDecimal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ConverterTest {
    @get:Rule val main = MainDispatcherRule()

    private var requests = 0
    private var dollar: String? = "2" // null: no network
    private val api = object : RatesApi {
        override suspend fun rates(): Map<String, BigDecimal> {
            requests++
            return mapOf("EUR" to BigDecimal.ONE, "USD" to BigDecimal(dollar ?: throw IOException()), "JPY" to BigDecimal(150))
        }
    }
    private val saved = SavedStateHandle()
    private fun check(block: suspend TestScope.(ConverterViewModel) -> Unit) = runTest {
        val model = ConverterViewModel(api, saved)
        val watching = launch { model.state.collect { } }
        runCurrent(); block(model); watching.cancel()
    }
    private val ConverterViewModel.shown get() = state.value.rows.map { "${it.code} ${it.amount}" }

    @Test fun `one amount, all currencies`() = check { model ->
        assertEquals(listOf("EUR 100", "JPY 15000.00", "USD 200.00"), model.shown)
        model.onAmount("12,5"); runCurrent()
        assertEquals(listOf("EUR 12.5", "JPY 1875.00", "USD 25.00"), model.shown)
    }

    @Test fun `new rates leave the typed text alone`() = check { model ->
        model.onAmount("1."); dollar = "3"; advanceTimeBy(1001)
        assertEquals(listOf("EUR 1.", "JPY 150.00", "USD 3.00"), model.shown)
    }

    @Test fun `a tapped currency goes to the top with its amount`() = check { model ->
        model.onSelect("USD"); runCurrent()
        assertEquals(listOf("USD 200.00", "EUR 100.00", "JPY 15000.00"), model.shown)
    }

    @Test fun `nonsense isn't accepted, and empty is allowed`() = check { model ->
        model.onAmount("1.2.3"); model.onAmount("-5"); model.onAmount("1.234"); runCurrent()
        assertEquals("EUR 100", model.shown.first())
        model.onAmount(""); runCurrent()
        assertEquals(listOf("EUR ", "JPY ", "USD "), model.shown)
    }

    @Test fun `without a network, the last rates stay, with a note`() = check { model ->
        dollar = null; advanceTimeBy(1001)
        assertEquals(true to "USD 200.00", model.state.value.isOld to model.shown.last())
        dollar = "2"; advanceTimeBy(1000); runCurrent()
        assertEquals(false, model.state.value.isOld)
    }

    @Test fun `nobody's looking, nobody's asking`() = runTest {
        val model = ConverterViewModel(api, saved)
        val watching = launch { model.state.collect { } }
        runCurrent(); watching.cancel(); advanceTimeBy(5001)
        val before = requests
        advanceTimeBy(60_000)
        assertEquals(before to true, requests to (requests > 0))
    }

    @Test fun `currency and amount survive the process`() = check { model ->
        model.onSelect("USD"); model.onAmount("7"); runCurrent()
        val next = ConverterViewModel(api, saved)
        val watching = launch { next.state.collect { } }
        runCurrent(); assertEquals("USD 7", next.shown.first()); watching.cancel()
    }
}
