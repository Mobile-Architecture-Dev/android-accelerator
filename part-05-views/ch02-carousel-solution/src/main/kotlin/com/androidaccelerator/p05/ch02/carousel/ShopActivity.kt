package com.androidaccelerator.p05.ch02.carousel

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** A page that scrolls up and down, with a carousel that scrolls left and right. */
class ShopActivity : Activity() {
    lateinit var page: ScrollView
    lateinit var carousel: CarouselView
    val opened = mutableListOf<Int>()

    private fun Int.dp() = (this * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        carousel = CarouselView(this)
        repeat(6) { index ->
            carousel.addView(TextView(this).apply {
                text = getString(R.string.card, index + 1)
                gravity = Gravity.CENTER
                setBackgroundColor(if (index % 2 == 0) Color.rgb(219, 234, 254) else Color.rgb(220, 252, 231))
                setOnClickListener { opened += index }
            })
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(carousel, LinearLayout.LayoutParams(MATCH_PARENT, 300.dp()))
            repeat(20) { row -> addView(TextView(context).apply { text = getString(R.string.row, row + 1) }, LinearLayout.LayoutParams(MATCH_PARENT, 100.dp())) }
        }
        page = ScrollView(this).apply { addView(column) }
        setContentView(page)
    }
}
