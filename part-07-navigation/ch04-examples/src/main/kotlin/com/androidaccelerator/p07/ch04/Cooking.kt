package com.androidaccelerator.p07.ch04

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag

/** Two halves that stay away from the hinge. */
@Composable
fun CookingScreen(posture: Posture = currentWindowAdaptiveInfoV2().windowPosture) {
    var step by rememberSaveable { mutableIntStateOf(1) }
    val hinge = posture.hingeList.firstOrNull { it.isSeparating }

    val picture = @Composable { Text("Picture of step $step") }
    val controls = @Composable { Button({ step++ }) { Text("Next step") } }

    HingedLayout(hinge, first = picture, second = controls, Modifier.stepKeys { step = (step + it).coerceAtLeast(1) })
}

@Composable
private fun HingedLayout(
    hinge: HingeInfo?,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) = with(LocalDensity.current) {
    when {
        hinge == null -> Column(modifier.fillMaxSize()) { first(); second() }
        hinge.isVertical -> Row(modifier.fillMaxSize()) { // like a book
            Box(Modifier.width(hinge.bounds.left.toDp())) { first() }
            Spacer(Modifier.width(hinge.bounds.width.toDp()))
            Box { second() }
        }
        else -> Column(modifier.fillMaxSize()) { // like a tiny laptop
            Box(Modifier.fillMaxWidth().height(hinge.bounds.top.toDp())) { first() }
            Spacer(Modifier.height(hinge.bounds.height.toDp()))
            Box { second() }
        }
    }
}

/** Hands full of dough: arrow keys are enough. */
@Composable
private fun Modifier.stepKeys(onStep: (Int) -> Unit): Modifier {
    val focus = remember { FocusRequester() }
    LaunchedEffect(focus) { focus.requestFocus() } // keys only go to whoever has the focus
    return onKeyEvent { event ->
        val by = when (event.key) {
            Key.DirectionRight, Key.Spacebar -> 1
            Key.DirectionLeft -> -1
            else -> return@onKeyEvent false // not ours, let the others have it
        }
        if (event.type == KeyEventType.KeyDown) onStep(by)
        true
    }.focusRequester(focus).focusable().testTag("cooking")
}
