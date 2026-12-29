package com.androidaccelerator.p06.ch06

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/** The parent eats first: the header shrinks from 200 to 56 before the list moves. */
class HeaderScroll(private val min: Float, private val max: Float) : NestedScrollConnection {
    var height by mutableFloatStateOf(max)
        private set

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
        if (available.y < 0) Offset(0f, change(available.y)) else Offset.Zero           // up: header first

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        if (available.y > 0) Offset(0f, change(available.y)) else Offset.Zero           // down: list first

    /** Returns how much was used. */
    private fun change(by: Float): Float {
        val old = height
        height = (old + by).coerceIn(min, max)
        return height - old
    }
}

@Composable
fun CollapsingHeader() {
    val density = LocalDensity.current
    val header = remember(density) { with(density) { HeaderScroll(56.dp.toPx(), 200.dp.toPx()) } }
    Column(Modifier.nestedScroll(header)) {
        Box(Modifier.testTag("header").fillMaxWidth().height(with(density) { header.height.toDp() })) { Text("Header") }
        LazyColumn(Modifier.testTag("list")) { items(100) { Text("Row $it", Modifier.height(50.dp)) } }
    }
}
