package com.androidaccelerator.p06.ch09.ticker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

class TickerModel {
    var quotes by mutableStateOf(fromServer(0))
        private set
    var second by mutableIntStateOf(0)
        private set
    var opened by mutableStateOf<String?>(null)
        private set

    fun onServer(second: Int) { quotes = fromServer(second); this.second = second }
    fun open(symbol: String) { opened = symbol }
}

// TODO: each second, one price changes, and everything on the screen runs again.
//  Goal: one row, and the clock in the header. Don't touch Quote and fromServer.
@Composable
fun TickerScreen(model: TickerModel) {
    SideEffect { Runs.screen++ }
    val sorted = model.quotes.sortedBy { it.symbol }
    Column(Modifier.systemBarsPadding()) {
        Header(listOf("Prices", "second ${model.second}"))
        sorted.forEach { quote -> Row(quote, onOpen = { model.open(it) }) }
        Footer(sorted.size)
    }
}

@Composable
private fun Header(lines: List<String>) {
    SideEffect { Runs.header++ }
    Text(lines.joinToString())
}

@Composable
private fun Row(quote: Quote, onOpen: (String) -> Unit) {
    SideEffect { Runs.rows += quote.symbol }
    TextButton(onClick = { onOpen(quote.symbol) }) { Text("${quote.symbol} ${quote.cents} ${quote.tags}") }
}

@Composable
private fun Footer(count: Int) {
    SideEffect { Runs.footer++ }
    Text("$count quotes")
}
