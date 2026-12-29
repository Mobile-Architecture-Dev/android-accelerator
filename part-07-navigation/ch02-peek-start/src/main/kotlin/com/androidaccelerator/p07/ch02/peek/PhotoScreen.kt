package com.androidaccelerator.p07.ch02.peek

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable

/** It works. But the system never learns what's going to happen. */
@Composable
fun PhotoScreen(state: PhotoState) {
    val activity = LocalActivity.current

    BackHandler {
        if (state.hasUnsavedCaption) {
            state.askToDiscard()
        } else if (state.photo != null) {
            state.close()
        } else {
            activity?.finish()
        }
    }

    PhotoContent(state, scale = { 1f })
}
