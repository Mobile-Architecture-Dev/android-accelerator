package com.androidaccelerator.p06.ch06

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.unit.Dp

/** 1. The function that people use. */
fun Modifier.dashedBorder(color: Color, width: Dp): Modifier = this then DashedBorderElement(color, width)

/** 2. The description: cheap, new in each composition, comparable. */
private data class DashedBorderElement(val color: Color, val width: Dp) : ModifierNodeElement<DashedBorderNode>() {
    override fun create() = DashedBorderNode(color, width).also { created++ }
    override fun update(node: DashedBorderNode) { node.color = color; node.width = width; updated++ }
}

/** 3. The worker: lives as long as the modifier is at this place. */
private class DashedBorderNode(var color: Color, var width: Dp) : Modifier.Node(), DrawModifierNode {
    override fun ContentDrawScope.draw() {
        drawContent()
        val px = width.toPx()
        val dashes = PathEffect.dashPathEffect(floatArrayOf(px * 4, px * 2))
        drawRect(color, style = Stroke(px, pathEffect = dashes))
    }
}

// For the tests
var created = 0
var updated = 0
