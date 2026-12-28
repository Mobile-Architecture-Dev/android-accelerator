package com.androidaccelerator.p02.ch05.collect

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow

@Composable
fun PlaceScreen(places: StateFlow<Int>) {
    val place by places.collectAsStateWithLifecycle()
    Text("Place $place")
}
