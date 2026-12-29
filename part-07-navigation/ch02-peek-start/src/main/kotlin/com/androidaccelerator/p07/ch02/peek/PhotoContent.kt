package com.androidaccelerator.p07.ch02.peek

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag

// You don't have to change anything in this file.

@Stable
class PhotoState {
    var photo by mutableStateOf<Int?>(null)
        private set
    var caption by mutableStateOf("")
    var asking by mutableStateOf(false)
        private set

    val hasUnsavedCaption get() = photo != null && caption.isNotEmpty()

    fun open(id: Int) { photo = id }
    fun askToDiscard() { asking = true }
    fun keepWriting() { asking = false }
    fun close() {
        photo = null
        caption = ""
        asking = false
    }
}

/** @param scale 1 is full size. A lambda, so only the drawing repeats while the finger moves. */
@Composable
fun PhotoContent(state: PhotoState, scale: () -> Float) {
    Box(Modifier.fillMaxSize()) {
        Column {
            Text("Album")
            for (id in 1..3) Button({ state.open(id) }) { Text("Photo $id") }
        }
        state.photo?.let { id ->
            Column(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale()
                        scaleY = scale()
                    }
                    .testTag("photo")
                    .background(MaterialTheme.colorScheme.tertiaryContainer),
            ) {
                Text("🏔️ Number $id")
                TextField(state.caption, { state.caption = it }, label = { Text("Caption") })
            }
        }
        if (state.asking) {
            AlertDialog(
                onDismissRequest = state::keepWriting,
                title = { Text("Discard the caption?") },
                confirmButton = { Button(state::close) { Text("Discard") } },
                dismissButton = { Button(state::keepWriting) { Text("Keep writing") } },
            )
        }
    }
}
