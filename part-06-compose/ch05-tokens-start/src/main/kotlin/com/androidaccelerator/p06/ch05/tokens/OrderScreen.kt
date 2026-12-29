package com.androidaccelerator.p06.ch05.tokens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun OrderScreen() {
    Column(Modifier.systemBarsPadding()) {
        Banner("Your address is missing", showRetry = true, retryText = "Add it")
        Text("1 pizza, 12.30")
    }
}
