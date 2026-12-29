package com.androidaccelerator.p06.ch10.bridge

import android.content.Context
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.viewinterop.AndroidView

/** The state is the boss. The dial shows it, and reports what the user has done. */
@Composable
fun SoundSettings(volume: Int, onVolume: (Int) -> Unit) {
    Column {
        AndroidView(
            factory = { context -> VolumeDial(context) },
            update = { dial ->
                dial.setListener(null)                              // this change isn't from the user
                if (dial.volume != volume) dial.setVolume(volume)
                dial.setListener(onVolume)
            },
        )
        Text(if (volume == 0) "Muted" else "Sound on")
    }
}

class SoundPanel(context: Context) : FrameLayout(context) {
    private val compose = ComposeView(context).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
    }

    init { addView(compose) }

    fun bind(content: @Composable () -> Unit) = compose.setContent(content)
}
