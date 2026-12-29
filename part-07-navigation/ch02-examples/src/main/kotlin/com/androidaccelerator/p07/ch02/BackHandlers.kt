package com.androidaccelerator.p07.ch02

import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Three people who'd like to answer the door. */
@Composable
fun ThreeHandlers(search: Boolean, selection: Boolean, log: (String) -> Unit) {
    BackHandler { log("screen") }
    BackHandler(enabled = search) { log("close search") }
    BackHandler(enabled = selection) { log("clear selection") }
}

/** Shrinks under the finger. Closes when it's lifted, springs back when it changes its mind. */
@Composable
fun PeekCard(onClose: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    PredictiveBackHandler { events ->
        try {
            events.collect { progress.snapTo(it.progress) }
            onClose() // the finger is up, and it meant it
        } catch (e: CancellationException) {
            scope.launch { progress.animateTo(0f) } // this coroutine is dead, so use another one
            throw e
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                val scale = 1f - 0.2f * progress.value
                scaleX = scale
                scaleY = scale
            }
            .testTag("card")
            .background(MaterialTheme.colorScheme.primaryContainer),
    ) { Text("A letter") }
}
