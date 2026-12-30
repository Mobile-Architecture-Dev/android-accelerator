package com.androidaccelerator.p12.ch04

import androidx.camera.compose.CameraXViewfinder
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CameraScreen(viewModel: CameraViewModel, modifier: Modifier = Modifier) {
    val surface by viewModel.surface.collectAsStateWithLifecycle()
    val ticket by viewModel.ticket.collectAsStateWithLifecycle()
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner) { viewModel.run(owner) }

    Box(modifier.fillMaxSize()) {
        surface?.let {
            CameraXViewfinder(it, Modifier.fillMaxSize(), isTapToFocusEnabled = true, isPinchToZoomEnabled = true)
        }
        ticket?.let { Text(it, Modifier.align(Alignment.BottomCenter)) }
    }
}
