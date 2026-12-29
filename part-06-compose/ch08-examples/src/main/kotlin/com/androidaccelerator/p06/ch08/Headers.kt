package com.androidaccelerator.p06.ch08

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

var headerRuns = 0

/** ❌ scroll.value is read in the composition: the whole function runs again for each pixel. */
@Composable
fun EagerHeader(scroll: ScrollState = rememberScrollState()) {
    val y = with(LocalDensity.current) { (scroll.value / 2).toDp() }
    SideEffect { headerRuns++ }
    Column(Modifier.verticalScroll(scroll)) {
        Text("Title", Modifier.offset(y = y).height(200.dp))
        Text("Long text", Modifier.height(3000.dp))
    }
}

/** ✅ The lambdas read it later: the first one in the layout phase, the second one in the draw phase. */
@Composable
fun DeferredHeader(scroll: ScrollState = rememberScrollState()) {
    SideEffect { headerRuns++ }
    Column(Modifier.verticalScroll(scroll)) {
        Text(
            "Title",
            Modifier.offset { IntOffset(0, scroll.value / 2) }
                .graphicsLayer { alpha = 1f - scroll.value / 400f }
                .height(200.dp),
        )
        Text("Long text", Modifier.height(3000.dp))
    }
}
