package com.androidaccelerator.p22.ch06.gauntlet.pr11

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * PR 11: "Remembers the formatted price, so that we don't format it in each recomposition."
 */
@Composable
fun Price(cents: Long) {
    val text = remember(cents) { "%d.%02d".format(cents / 100, cents % 100) } // 👈 new price, new text
    Text(text)
}
