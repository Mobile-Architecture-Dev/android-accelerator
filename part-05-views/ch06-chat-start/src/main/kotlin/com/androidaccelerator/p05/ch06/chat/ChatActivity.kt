package com.androidaccelerator.p05.ch06.chat

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** A title on top, messages, and an input at the bottom. */
class ChatActivity : Activity() {
    lateinit var title: TextView
    lateinit var messages: ScrollView
    lateinit var input: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = TextView(this).apply { setText(R.string.title); textSize = 24f; setPadding(16, 16, 16, 16) }
        messages = ScrollView(this).apply {
            setPadding(8, 0, 8, 0)
            addView(TextView(context).apply { text = List(60) { getString(R.string.message, it + 1) }.joinToString("\n\n") })
        }
        input = LinearLayout(this).apply {
            setPadding(16, 8, 16, 8)
            addView(EditText(context).apply { setHint(R.string.hint) }, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
            addView(Button(context).apply { setText(R.string.send) })
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(title, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            addView(messages, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
            addView(input, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        }
        setContentView(root)
        ChatInsets.apply(title, messages, input)
    }
}
