package com.androidaccelerator.p06.ch06

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp

/** Puts the children in lines, like words. */
@Composable
fun TagFlow(modifier: Modifier = Modifier, gap: Dp = 8.dp, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val space = gap.roundToPx()
        val children = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }

        var x = 0; var y = 0; var lineHeight = 0
        val places = children.map { child ->
            if (x > 0 && x + child.width > constraints.maxWidth) {      // the line is full
                x = 0; y += lineHeight + space; lineHeight = 0
            }
            val place = x to y
            x += child.width + space
            lineHeight = maxOf(lineHeight, child.height)
            place
        }
        layout(constraints.maxWidth, constraints.constrainHeight(y + lineHeight)) {
            children.forEachIndexed { i, child -> child.placeRelative(places[i].first, places[i].second) }
        }
    }
}
