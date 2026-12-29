package com.androidaccelerator.p09.ch03

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.io.IOException

/** A presenter as a composable function that doesn't draw, but returns a state. Molecule makes a flow out of it. */
@Composable
fun trainsPresenter(station: String?, server: TrainServer): TrainsUiState {
    if (station == null) return TrainsUiState.Start
    var result by remember(station) { mutableStateOf<TrainsUiState>(TrainsUiState.Loading) } // 👈 new station, new result
    LaunchedEffect(station) {
        result = try {
            server.next(station).let { if (it.isEmpty()) TrainsUiState.Empty(station) else TrainsUiState.Content(it) }
        } catch (e: IOException) { TrainsUiState.Error("No connection") }
    }
    return result
}
