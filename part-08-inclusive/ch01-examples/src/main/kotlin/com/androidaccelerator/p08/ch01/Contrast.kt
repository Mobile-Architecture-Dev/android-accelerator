package com.androidaccelerator.p08.ch01

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** The formula from WCAG: 1 means invisible, 21 is black on white. Text needs 4.5, large text and icons need 3. */
fun contrast(a: Color, b: Color): Float {
    val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
    return (light + 0.05f) / (dark + 0.05f)
}
