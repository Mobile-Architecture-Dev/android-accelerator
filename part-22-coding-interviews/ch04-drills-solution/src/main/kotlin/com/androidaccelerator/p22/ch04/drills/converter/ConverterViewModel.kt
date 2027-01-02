package com.androidaccelerator.p22.ch04.drills.converter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

class ConverterViewModel(private val api: RatesApi, private val saved: SavedStateHandle) : ViewModel() {
    private val code = saved.getStateFlow("code", "EUR")
    private val amount = saved.getStateFlow("amount", "100") // 👈 text, as the user is still typing
    private var rates: Map<String, BigDecimal> = emptyMap()

    private val updates = flow {
        while (true) {
            val isOld = try { rates = api.rates(); false } catch (_: IOException) { true }
            emit(rates to isOld)
            delay(1000)
        }
    }

    val state = combine(code, amount, updates) { code, amount, (rates, isOld) ->
        val others = rates.keys.filter { it != code }.sorted()
        ConverterState(listOf(Row(code, amount)) + others.map { Row(it, convert(amount, code, it, rates)) }, isOld)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConverterState()) // nobody's looking: no requests

    fun onAmount(text: String) {
        val clean = text.replace(',', '.')
        if (clean.matches(Regex("""\d{0,12}(\.\d{0,2})?"""))) saved["amount"] = clean // everything else isn't accepted
    }

    fun onSelect(newCode: String) {
        val row = state.value.rows.find { it.code == newCode } ?: return
        saved["amount"] = row.amount
        saved["code"] = newCode
    }
}

fun convert(amount: String, from: String, to: String, rates: Map<String, BigDecimal>): String {
    val number = amount.toBigDecimalOrNull() ?: return ""
    val fromRate = rates[from] ?: return ""
    val toRate = rates[to] ?: return ""
    return (number * toRate).divide(fromRate, 2, RoundingMode.HALF_EVEN).toPlainString() // 👈 round once, at the end
}
