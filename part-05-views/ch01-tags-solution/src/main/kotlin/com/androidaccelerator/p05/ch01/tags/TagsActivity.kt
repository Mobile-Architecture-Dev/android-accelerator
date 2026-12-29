package com.androidaccelerator.p05.ch01.tags

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.TextView

/** Shows both views, so that you can look at your work. */
class TagsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val density = resources.displayMetrics.density
        val tags = FlowLayout(this).apply { gap = (8 * density).toInt() }
        listOf("vegan", "spicy", "ready in 20 minutes", "one pot", "for guests", "cheap", "without nuts").forEach { name ->
            tags.addView(TextView(this).apply {
                text = name
                setBackgroundColor(0xFFE0E7FF.toInt())
                val p = (8 * density).toInt()
                setPadding(p, p, p, p)
            })
        }
        val ring = ProgressRing(this).apply { id = R.id.ring; progress = 0.7f }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(ring, LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT))
            addView(tags, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        })
    }
}
