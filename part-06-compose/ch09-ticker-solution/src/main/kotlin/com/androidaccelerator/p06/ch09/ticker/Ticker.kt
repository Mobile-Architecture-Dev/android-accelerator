package com.androidaccelerator.p06.ch09.ticker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

class TickerModel {
    var quotes by mutableStateOf(fromServer(0))
        private set
    var second by mutableIntStateOf(0)
        private set
    var opened by mutableStateOf<String?>(null)
        private set

    /** Keeps the old object if nothing in it has changed: then === is enough for each row. */
    fun onServer(second: Int) {
        val old = quotes.associateBy { it.symbol }
        quotes = fromServer(second).map { new -> old[new.symbol]?.takeIf { it == new } ?: new }
        this.second = second
    }
    fun open(symbol: String) { opened = symbol }
}

@Composable
fun TickerScreen(model: TickerModel) {
    SideEffect { Runs.screen++ }
    Column(Modifier.systemBarsPadding()) {
        Header(second = { model.second })
        Quotes(model)
    }
}

/** A scope of its own: a new list doesn't touch the rest of the screen. */
@Composable
private fun Quotes(model: TickerModel) {
    val sorted = remember(model.quotes) { model.quotes.sortedBy { it.symbol } }
    Column {
        sorted.forEach { quote -> key(quote.symbol) { Row(quote, onOpen = model::open) } }
        Footer(sorted.size)
    }
}

@Composable
private fun Header(second: () -> Int) {
    SideEffect { Runs.header++ }
    Text("Prices, second ${second()}")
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
