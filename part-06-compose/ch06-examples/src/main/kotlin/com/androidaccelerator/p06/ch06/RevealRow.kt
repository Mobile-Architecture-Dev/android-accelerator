package com.androidaccelerator.p06.ch06

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

enum class Reveal { Closed, Open }

/** The card from chapter 5.5, once more: swipe left, and a button appears. */
@Composable
fun RevealRow(onDelete: () -> Unit) {
    val open = with(LocalDensity.current) { 96.dp.toPx() }
    val state = remember(open) {
        AnchoredDraggableState(Reveal.Closed, DraggableAnchors { Reveal.Closed at 0f; Reveal.Open at -open })
    }
    Box(Modifier.fillMaxWidth().height(72.dp)) {
        TextButton(onDelete, Modifier.align(Alignment.CenterEnd).width(96.dp)) { Text("Delete") }
        Box(
            Modifier.offset { IntOffset(state.requireOffset().roundToInt(), 0) }       // read in the layout phase
                .testTag("card")
                .anchoredDraggable(state, Orientation.Horizontal, flingBehavior = AnchoredDraggableDefaults.flingBehavior(state))
                .fillMaxWidth().height(72.dp).background(Color.White),
        ) { Text("Swipe me") }
    }
}
