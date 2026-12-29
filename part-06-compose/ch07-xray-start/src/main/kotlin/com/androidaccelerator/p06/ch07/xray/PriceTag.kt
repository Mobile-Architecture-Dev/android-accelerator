package com.androidaccelerator.p06.ch07.xray

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/** The patient. Decompile it, and find each part again. */
@Composable
fun PriceTag(name: String, cents: Int = 0, onClick: () -> Unit) {
    val price = remember(cents) { formatPrice(cents) }
    BasicText("$name: $price", Modifier.clickable(onClick = onClick))
    SideEffect { bodyRuns++ }                          // for the tests
}

/** Called for real, and counted by the tests. */
fun formatPrice(cents: Int): String {
    formatted++
    return "%d.%02d".format(cents / 100, cents % 100)
}

var formatted = 0
var bodyRuns = 0

@Composable
fun total(prices: List<Int>): Int = remember(prices) { prices.sum() }
