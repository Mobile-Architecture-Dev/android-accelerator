package com.androidaccelerator.p07.ch02.peek

import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun PhotoScreen(state: PhotoState) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    // Nothing is open in the album. So there's no handler either, and the system shows the way home.
    PredictiveBackHandler(enabled = state.photo != null) { events ->
        try {
            events.collect { progress.snapTo(it.progress) }
            state.close()
            progress.snapTo(0f) // the next photo starts at its full size
        } catch (e: CancellationException) {
            scope.launch { progress.animateTo(0f) }
            throw e
        }
    }
    // Comes later, so it goes first
    BackHandler(enabled = state.hasUnsavedCaption) { state.askToDiscard() }

    PhotoContent(state, scale = { 1f - 0.3f * progress.value })
}
