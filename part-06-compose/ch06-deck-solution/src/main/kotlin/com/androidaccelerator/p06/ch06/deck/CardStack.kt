package com.androidaccelerator.p06.ch06.deck

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The first child is on top. Each one behind it is [peek] lower and 5 % smaller. */
@Composable
fun CardStack(modifier: Modifier = Modifier, peek: Dp = 16.dp, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val cards = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        val step = peek.roundToPx()
        val width = cards.maxOfOrNull { it.width } ?: 0
        val height = (cards.firstOrNull()?.height ?: 0) + step * (cards.size - 1).coerceAtLeast(0)

        layout(width, height) {
            cards.forEachIndexed { depth, card ->
                card.placeWithLayer(x = 0, y = step * depth, zIndex = -depth.toFloat()) {
                    scaleX = 1f - 0.05f * depth
                    scaleY = scaleX
                    transformOrigin = TransformOrigin(0.5f, 1f)          // the lower edge stays where it is
                }
            }
        }
    }
}
