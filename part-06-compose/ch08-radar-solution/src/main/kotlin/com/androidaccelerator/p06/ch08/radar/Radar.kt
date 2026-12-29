package com.androidaccelerator.p06.ch08.radar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** Changes 60 times per second, from more than one thread. */
class Radar {
    var x by mutableFloatStateOf(0f)                 // 0..1: where the plane is
    var fuel by mutableFloatStateOf(1f)              // 1..0
    var contacts by mutableIntStateOf(0)

    /** Called by two receivers, each on its own thread. */
    fun onContact() = synchronized(this) { contacts++ }
}

object Runs { var screen = 0; var plane = 0; var warning = 0 }

/** Hands the reading on, instead of the value. */
@Composable
fun RadarScreen(radar: Radar) {
    SideEffect { Runs.screen++ }
    Column(Modifier.systemBarsPadding()) {
        Plane(x = { radar.x })
        FuelWarning(fuel = { radar.fuel })
    }
}

@Composable
private fun Plane(x: () -> Float) {
    SideEffect { Runs.plane++ }
    Box(
        Modifier.offset { IntOffset((x() * 300.dp.toPx()).roundToInt(), 0) }      // layout phase
            .graphicsLayer { alpha = 1f - x() / 2 }                               // draw phase
            .testTag("plane").size(24.dp).background(Color.Red),
    )
}

@Composable
private fun FuelWarning(fuel: () -> Float) {
    SideEffect { Runs.warning++ }
    val low by remember { computedStateOf { fuel() < 0.2f } }
    if (low) Text("Low fuel")
}
