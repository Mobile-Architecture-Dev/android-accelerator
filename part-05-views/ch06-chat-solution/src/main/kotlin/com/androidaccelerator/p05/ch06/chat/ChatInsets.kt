package com.androidaccelerator.p05.ch06.chat

import android.view.View
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsCompat.Type.displayCutout
import androidx.core.view.WindowInsetsCompat.Type.ime
import androidx.core.view.WindowInsetsCompat.Type.systemBars

object ChatInsets {
    /** Everybody takes the sides that they touch. The keyboard only matters at the bottom. */
    fun apply(title: View, messages: View, input: View) {
        title.padFor { Insets.of(it.left, it.top, it.right, 0) }
        messages.padFor { Insets.of(it.left, 0, it.right, 0) }
        input.padFor { Insets.of(it.left, 0, it.right, it.bottom) }
    }

    private fun View.padFor(sides: (Insets) -> Insets) {
        val own = Insets.of(paddingLeft, paddingTop, paddingRight, paddingBottom)        // from the layout, read once
        ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
            // One question for all types gives the largest value per side, and not the sum.
            val covered = insets.getInsets(systemBars() or displayCutout() or ime())
            val all = Insets.add(own, sides(covered))
            view.setPadding(all.left, all.top, all.right, all.bottom)
            insets                                       // not consumed: whoever is inside may ask as well
        }
    }
}
