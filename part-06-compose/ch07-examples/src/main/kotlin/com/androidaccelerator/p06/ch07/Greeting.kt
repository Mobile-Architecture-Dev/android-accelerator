package com.androidaccelerator.p06.ch07

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
fun Greeting(name: String) {
    BasicText("Hello $name")
}

@Composable
fun WithDefault(name: String = "you", times: Int) {
    repeat(times) { BasicText(name) }
}

@Composable
fun Choice(open: Boolean) {
    if (open) BasicText("open") else BasicText("closed")
}

/** Returns a value, so it can't run again on its own: no restart group. */
@Composable
fun doubled(n: Int): Int = remember(n) { n * 2 }
