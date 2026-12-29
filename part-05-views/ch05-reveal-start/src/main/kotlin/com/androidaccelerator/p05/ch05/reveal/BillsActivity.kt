package com.androidaccelerator.p05.ch05.reveal

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** A list of bills. Swipe one to the left, and "Pay" appears behind it. */
class BillsActivity : Activity() {
    lateinit var page: ScrollView
    lateinit var cards: List<RevealLayout>
    val opened = mutableListOf<Int>()
    val paid = mutableListOf<Int>()

    private fun Int.dp() = (this * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        cards = List(12) { index ->
            RevealLayout(this).apply {
                addView(TextView(context).apply {
                    setText(R.string.pay)
                    gravity = Gravity.CENTER
                    setBackgroundColor(Color.rgb(21, 128, 61))
                    setTextColor(Color.WHITE)
                    setOnClickListener { paid += index }
                }, FrameLayout.LayoutParams(100.dp(), MATCH_PARENT, Gravity.END))
                addView(TextView(context).apply {
                    text = getString(R.string.bill, index + 1)
                    gravity = Gravity.CENTER_VERTICAL
                    setBackgroundColor(Color.rgb(239, 246, 255))
                    setOnClickListener { opened += index }
                }, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
                column.addView(this, LinearLayout.LayoutParams(MATCH_PARENT, 100.dp()).apply { bottomMargin = 8.dp() })
            }
        }
        page = ScrollView(this).apply { addView(column) }
        setContentView(page)
    }
}
