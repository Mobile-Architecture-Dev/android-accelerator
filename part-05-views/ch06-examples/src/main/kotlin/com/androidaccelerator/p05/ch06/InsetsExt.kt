package com.androidaccelerator.p05.ch06

import android.view.View
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/** ❌ Adds the bar to whatever is there. The second time, that's the bar as well. */
fun View.addBarsToPaddingWrong() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        view.updatePadding(top = view.paddingTop + bars.top)
        insets
    }
}

/** ✅ Remembers the padding from the layout, and always starts there. */
fun View.padForInsets(types: Int, sides: (Insets) -> Insets = { it }) {
    val own = Insets.of(paddingLeft, paddingTop, paddingRight, paddingBottom)
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val all = Insets.add(own, sides(insets.getInsets(types)))
        view.setPadding(all.left, all.top, all.right, all.bottom)
        insets
    }
}
