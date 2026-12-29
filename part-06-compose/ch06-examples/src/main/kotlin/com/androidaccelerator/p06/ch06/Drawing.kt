package com.androidaccelerator.p06.ch06

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/** The lambda is read in the draw phase: a new value is a new picture, and nothing else. */
@Composable
fun ProgressRing(progress: () -> Float, modifier: Modifier = Modifier) {
    Canvas(modifier.size(96.dp)) {
        val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
        drawArc(Color.LightGray, 0f, 360f, useCenter = false, style = stroke)
        drawArc(Color(0xFF6D28D9), -90f, 360f * progress(), useCenter = false, style = stroke)
    }
}

/** The brush is built once per size, not once per frame. */
fun Modifier.shine(progress: () -> Float) = drawWithCache {
    val brush = Brush.linearGradient(listOf(Color.Transparent, Color.White, Color.Transparent), end = Offset(size.width, 0f))
    onDrawWithContent {
        drawContent()
        drawRect(brush, topLeft = Offset(size.width * (progress() * 2 - 1), 0f))
    }
}

fun Modifier.fadeAndShrink(progress: () -> Float) = graphicsLayer {
    alpha = 1f - progress()
    scaleX = 1f - progress() / 2
    scaleY = scaleX
}
