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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/** Changes 60 times per second, from more than one thread. */
class Radar {
    var x by mutableFloatStateOf(0f)                 // 0..1: where the plane is
    var fuel by mutableFloatStateOf(1f)              // 1..0
    var contacts by mutableIntStateOf(0)

    /** Called by two receivers, each on its own thread. */
    // TODO 1: contacts get lost
    fun onContact() { contacts++ }
}

object Runs { var screen = 0; var plane = 0; var warning = 0 }

// TODO 2: nothing on this screen may run again when the plane moves,
//  and the warning only when it appears or disappears
@Composable
fun RadarScreen(radar: Radar) {
    SideEffect { Runs.screen++ }
    Column(Modifier.systemBarsPadding()) {
        Plane(radar.x, 1f - radar.x / 2)
        FuelWarning(radar.fuel)
    }
}

@Composable
private fun Plane(x: Float, alpha: Float) {
    SideEffect { Runs.plane++ }
    Box(Modifier.offset(x = (x * 300).dp).testTag("plane").size(24.dp).background(Color.Red.copy(alpha = alpha)))
}

@Composable
private fun FuelWarning(fuel: Float) {
    SideEffect { Runs.warning++ }
    if (fuel < 0.2f) Text("Low fuel")
}
