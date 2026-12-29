package com.androidaccelerator.p06.ch06.deck

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class Side { No, Undecided, Yes }

/** Can be dragged to both sides. Settles in the middle, or 500 px outside. Then it reports the side. */
// TODO 2: AnchoredDraggableState with three anchors, offset, a rotation of offset / 40 degrees in the draw phase,
//  and one call to onSwiped when the card has settled on Yes or No
@Composable
fun SwipeCard(onSwiped: (Side) -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier) { content() }
}
