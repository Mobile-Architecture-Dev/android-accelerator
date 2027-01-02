package com.androidaccelerator.p22.ch05.pocket

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import java.math.BigDecimal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class Transaction(val id: String, val title: String, val amount: BigDecimal)

class PocketViewModel(private val api: TransactionsApi, private val saved: SavedStateHandle) : ViewModel() {
    private sealed interface Data {
        data object Loading : Data
        data object Failed : Data
        data class Ready(val transactions: List<Transaction>) : Data
    }

    private val data = MutableStateFlow<Data>(Data.Loading)
    val state: StateFlow<PocketState> = combine(data, saved.getStateFlow("query", ""), ::toState)
        .stateIn(viewModelScope, SharingStarted.Eagerly, toState(data.value, saved["query"] ?: ""))

    init { load() }

    fun load() {
        data.value = Data.Loading
        viewModelScope.launch {
            data.value = try {
                Data.Ready(api.lastMonth().map { Transaction(it.id, it.title, BigDecimal(it.amount)) })
            } catch (_: IOException) {
                Data.Failed
            }
        }
    }

    fun onQuery(query: String) { saved["query"] = query }

    private fun toState(data: Data, query: String): PocketState = when (data) {
        Data.Loading -> PocketState(Status.LOADING, query = query)
        Data.Failed -> PocketState(Status.FAILED, query = query)
        is Data.Ready -> PocketState(
            Status.READY,
            rows = data.transactions.filter { it.title.contains(query.trim(), ignoreCase = true) }.map { PocketRow(it.id, it.title, it.amount.toPlainString()) },
            balance = data.transactions.sumOf { it.amount }.toPlainString(), // 👈 of everything, and not of what was found
            query = query,
        )
    }
}
