package com.androidaccelerator.p05.ch05.reveal

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout

/** The first child is the action, the second one the front. A swipe to the left shows the action. */
class RevealLayout @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {
    private val action: View get() = getChildAt(0)
    val front: View get() = getChildAt(1)

    /** 0 is closed, 1 is open. */
    val progress: Float get() = -front.translationX / action.width

    // TODO: the finger moves the front. Decide when it's a swipe (slop, direction),
    //  stop at the width of the action, and settle when the finger is gone.
}
