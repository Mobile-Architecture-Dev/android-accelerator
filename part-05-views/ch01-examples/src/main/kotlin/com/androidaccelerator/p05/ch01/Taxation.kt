package com.androidaccelerator.p05.ch01

import android.content.Context
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.RelativeLayout
import androidx.constraintlayout.widget.ConstraintLayout

/** The same leaf, wrapped in layouts that measure their children more than once. */
object Taxation {

    /** Horizontal rows with weights, one inside the other. */
    fun nestedWeights(context: Context, leaf: View, depth: Int): View {
        var inner = leaf
        repeat(depth) {
            inner = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(inner, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
                addView(View(context), LinearLayout.LayoutParams(0, 10, 1f))
            }
        }
        return inner
    }

    fun nestedRelative(context: Context, leaf: View, depth: Int): View {
        var inner = leaf
        repeat(depth) {
            inner = RelativeLayout(context).apply {
                addView(inner, RelativeLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT))
            }
        }
        return inner
    }

    /** One flat layout: half of the width, next to a neighbor. */
    fun flat(context: Context, leaf: View): View {
        leaf.id = View.generateViewId()
        val neighbor = View(context).apply { id = View.generateViewId() }
        return ConstraintLayout(context).apply {
            addView(leaf, ConstraintLayout.LayoutParams(0, WRAP_CONTENT).apply {
                startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                endToStart = neighbor.id
            })
            addView(neighbor, ConstraintLayout.LayoutParams(0, 10).apply {
                startToEnd = leaf.id
                endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            })
        }
    }

    fun paramsFull() = android.widget.FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT)
}
