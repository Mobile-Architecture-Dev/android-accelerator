package com.androidaccelerator.p08.ch01

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import androidx.core.view.AccessibilityDelegateCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.RangeInfoCompat

/** Five painted stars. To a screen reader, a painted view is an empty box, until a delegate describes it. */
class StarsView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    var stars = 3
        set(value) { field = value.coerceIn(0, 5); invalidate(); ViewCompat.setStateDescription(this, "$field of 5 stars") }

    init {
        isFocusable = true
        contentDescription = "Your rating"
        ViewCompat.setStateDescription(this, "$stars of 5 stars")
        ViewCompat.setAccessibilityDelegate(this, StarsDelegate)
    }

    override fun onDraw(canvas: Canvas) = repeat(5) { i ->
        paint.color = if (i < stars) Color.rgb(179, 92, 0) else Color.LTGRAY
        canvas.drawCircle(height * (i + 0.5f), height / 2f, height * 0.4f, paint)
    }

    private object StarsDelegate : AccessibilityDelegateCompat() {
        override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfoCompat) {
            super.onInitializeAccessibilityNodeInfo(host, info)
            val stars = (host as StarsView).stars
            info.className = SeekBar::class.java.name // 👈 "I behave like a slider"
            info.rangeInfo = RangeInfoCompat(RangeInfoCompat.RANGE_TYPE_INT, 0f, 5f, stars.toFloat())
            if (stars < 5) info.addAction(AccessibilityActionCompat.ACTION_SCROLL_FORWARD)
            if (stars > 0) info.addAction(AccessibilityActionCompat.ACTION_SCROLL_BACKWARD)
        }

        override fun performAccessibilityAction(host: View, action: Int, args: Bundle?): Boolean {
            val view = host as StarsView
            when (action) {
                AccessibilityNodeInfoCompat.ACTION_SCROLL_FORWARD -> view.stars++
                AccessibilityNodeInfoCompat.ACTION_SCROLL_BACKWARD -> view.stars--
                else -> return super.performAccessibilityAction(host, action, args)
            }
            return true
        }
    }
}
