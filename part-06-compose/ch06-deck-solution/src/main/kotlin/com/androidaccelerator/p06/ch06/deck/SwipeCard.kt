package com.androidaccelerator.p06.ch06.deck

import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

enum class Side { No, Undecided, Yes }

private const val OUTSIDE = 500f

/** Can be dragged to both sides. Settles in the middle, or 500 px outside. Then it reports the side. */
@Composable
fun SwipeCard(onSwiped: (Side) -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val state = remember {
        val anchors = DraggableAnchors { Side.No at -OUTSIDE; Side.Undecided at 0f; Side.Yes at OUTSIDE }
        AnchoredDraggableState(Side.Undecided, anchors)
    }
    val latestOnSwiped by rememberUpdatedState(onSwiped)
    LaunchedEffect(state) {
        latestOnSwiped(snapshotFlow { state.settledValue }.first { it != Side.Undecided })
    }
    Box(
        modifier
            .offset { IntOffset(state.requireOffset().roundToInt(), 0) }           // layout phase
            .graphicsLayer { rotationZ = state.requireOffset() / 40 }              // draw phase
            .anchoredDraggable(state, Orientation.Horizontal, flingBehavior = AnchoredDraggableDefaults.flingBehavior(state)),
    ) { content() }
}
