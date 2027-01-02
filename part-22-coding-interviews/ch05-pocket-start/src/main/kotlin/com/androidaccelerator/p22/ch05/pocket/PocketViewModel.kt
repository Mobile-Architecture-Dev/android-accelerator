package com.androidaccelerator.p22.ch05.pocket

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

const val API_KEY = "not-a-real-key-but-you-get-the-idea"

// TODO clean up
class PocketViewModel(api: TransactionsApi, saved: SavedStateHandle) : ViewModel() {
    private val getTransactions = GetTransactionsUseCase(TransactionsRepositoryImpl(api))
    val state = MutableStateFlow(PocketState())
    var all = mutableListOf<TransactionDto>()

    init { load() }

    fun load() {
        viewModelScope.launch {
            try {
                all = getTransactions(Unit).toMutableList()
                show()
            } catch (e: Exception) {
                e.printStackTrace()
                state.value = PocketState(Status.READY)
            }
        }
    }

    fun onQuery(query: String) {
        state.value = state.value.copy(query = query)
        show()
    }

    private fun show() {
        var sum = 0.0
        for (t in all) sum += t.amount.toDouble()
        // val sum = all.sumOf { it.amount.toFloat() }
        val rows = all.filter { it.title.contains(state.value.query) }.map { PocketRow(it.id, it.title, it.amount) }
        state.value = state.value.copy(status = Status.READY, rows = rows, balance = "$sum")
    }
}
