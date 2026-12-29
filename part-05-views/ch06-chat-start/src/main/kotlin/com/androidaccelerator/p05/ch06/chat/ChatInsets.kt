package com.androidaccelerator.p05.ch06.chat

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

object ChatInsets {
    // TODO: the padding grows each time. The keyboard covers the input,
    //  and in landscape, the camera covers the text.
    fun apply(title: View, @Suppress("UNUSED_PARAMETER") messages: View, input: View) {
        ViewCompat.setOnApplyWindowInsetsListener(title) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = view.paddingTop + bars.top)
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.setOnApplyWindowInsetsListener(input) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(bottom = view.paddingBottom + bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }
}
