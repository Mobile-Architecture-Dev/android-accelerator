package com.androidaccelerator.p12.ch03

import android.content.ComponentName
import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.state.rememberPlayPauseButtonState

/** The remote control for the player in the service. Null until it is connected. */
@Composable
fun rememberRadio(): Player? {
    val context: Context = LocalContext.current
    var controller by remember { mutableStateOf<MediaController?>(null) }
    LifecycleStartEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, RadioService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({ controller = runCatching { future.get() }.getOrNull() }, ContextCompat.getMainExecutor(context))
        onStopOrDispose {
            controller?.clearVideoSurface() // 👈 first the picture, then the remote control
            MediaController.releaseFuture(future)
            controller = null
        }
    }
    return controller
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun RadioScreen(player: Player, modifier: Modifier = Modifier) {
    val playPause = rememberPlayPauseButtonState(player)
    Column(modifier) {
        ContentFrame(player, Modifier.aspectRatio(16f / 9f))
        Button(onClick = playPause::onClick, enabled = playPause.isEnabled) {
            Text(if (playPause.showPlay) "Play" else "Pause")
        }
    }
}
