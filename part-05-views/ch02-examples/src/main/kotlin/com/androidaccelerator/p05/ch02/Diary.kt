package com.androidaccelerator.p05.ch02

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout

/** Everybody who sees an event writes a line. */
class Diary {
    val lines = mutableListOf<String>()

    fun note(who: String, method: String, event: MotionEvent) {
        lines += "$who.$method ${MotionEvent.actionToString(event.action).removePrefix("ACTION_")}"
    }
}

class DiaryGroup(
    context: Context,
    private val name: String,
    private val diary: Diary,
    private val consumes: Boolean = false,
    private val interceptIf: (MotionEvent) -> Boolean = { false },
) : FrameLayout(context) {

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        diary.note(name, "dispatch", ev)
        return super.dispatchTouchEvent(ev)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        diary.note(name, "onIntercept", ev)
        return interceptIf(ev)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        diary.note(name, "onTouch", event)
        return consumes
    }
}

class DiaryView(
    context: Context,
    private val name: String,
    private val diary: Diary,
    private val consumes: Boolean = true,
    private val onEvent: (View, MotionEvent) -> Unit = { _, _ -> },
) : View(context) {

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        diary.note(name, "onTouch", event)
        onEvent(this, event)
        return consumes
    }
}
