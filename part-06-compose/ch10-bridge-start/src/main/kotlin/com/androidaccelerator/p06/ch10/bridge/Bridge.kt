package com.androidaccelerator.p06.ch10.bridge

import android.content.Context
import android.widget.FrameLayout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.viewinterop.AndroidView

// TODO 1: a new dial is built for each volume, and the listener is called for changes that the user didn't make
@Composable
fun SoundSettings(volume: Int, onVolume: (Int) -> Unit) {
    key(volume) {
        AndroidView(
            factory = { context -> VolumeDial(context).apply { setListener(onVolume); setVolume(volume) } },
        )
    }
    Text(if (volume == 0) "Muted" else "Sound on")
}

// TODO 2: when the panel is moved to another parent, all of its state is lost
class SoundPanel(context: Context) : FrameLayout(context) {
    fun bind(content: @Composable () -> Unit) {
        removeAllViews()
        val view = ComposeView(context)
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
        view.setContent(content)
        addView(view)
    }
}
