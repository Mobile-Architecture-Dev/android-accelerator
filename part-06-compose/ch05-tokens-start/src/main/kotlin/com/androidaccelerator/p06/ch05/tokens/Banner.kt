package com.androidaccelerator.p06.ch05.tokens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

// TODO: each screen brings its own orange, and each new wish is a new Boolean.
//  Make it Banner(modifier, action = { ... }) { text }, with everything else from the theme.
@Composable
fun Banner(text: String, showRetry: Boolean = false, retryText: String = "Retry", big: Boolean = false) {
    Column(Modifier.testTag("banner").background(Color(0xFFFF9800)).padding(if (big) 24.dp else 15.dp)) {
        Text(text, color = Color.White)
        if (showRetry) Text(retryText, color = Color.White)
    }
}
