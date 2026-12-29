package com.androidaccelerator.p06.ch06

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/** One value: say where it should end up. */
@Composable
fun GrowingBox(large: Boolean) {
    val size by animateDpAsState(if (large) 200.dp else 100.dp, spring(stiffness = Spring.StiffnessLow), label = "size")
    Box(Modifier.testTag("box").size(size).background(Color.Red))
}

/** Several values that belong together. */
@Composable
fun SelectableBox(selected: Boolean) {
    val transition = updateTransition(selected, label = "selected")
    val size by transition.animateDp(label = "size") { if (it) 120.dp else 100.dp }
    val color by transition.animateColor(label = "color") { if (it) Color.Green else Color.Gray }
    Box(Modifier.testTag("box").size(size).background(color))
}

@Composable
fun Cart(count: Int, showHint: Boolean) {
    Column {
        AnimatedContent(count, label = "count") { Text("$it items") }        // use it, not count
        AnimatedVisibility(showHint) { Text("Free delivery") }
    }
}

/** You hold the controls: start, stop, jump. */
suspend fun Animatable<Float, *>.shake() {
    repeat(3) {
        animateTo(12f, spring(stiffness = Spring.StiffnessHigh))
        animateTo(-12f, spring(stiffness = Spring.StiffnessHigh))
    }
    animateTo(0f)
}
