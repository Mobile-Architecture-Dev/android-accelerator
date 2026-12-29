package com.androidaccelerator.p06.ch10

import android.content.Context
import android.util.AttributeSet
import android.widget.TextView

/** An old custom view. It works, and nobody wants to touch it. */
class StarsView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : TextView(context, attrs) {
    var onRate: (Int) -> Unit = {}
    var stars = 0
        set(value) { field = value; text = "★".repeat(value) + "☆".repeat(5 - value) }

    init {
        created++
        stars = 0
        setOnClickListener { onRate(stars % 5 + 1) }
    }

    companion object { var created = 0 }
}
