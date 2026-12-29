package com.androidaccelerator.p06.ch06.deck

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The first child is on top. Each one behind it is [peek] lower and 5 % smaller. */
// TODO 1: this is a Box: the last child is on top, and nothing peeks out. Use Layout.
//  The stack is as wide as its widest child, and as high as the first child plus the peeks.
@Composable
fun CardStack(modifier: Modifier = Modifier, peek: Dp = 16.dp, content: @Composable () -> Unit) {
    Box(modifier) { content() }
}
