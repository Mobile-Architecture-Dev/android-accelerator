package com.androidaccelerator.p04.ch03.news

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import androidx.activity.ComponentActivity

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(40, 200, 40, 40)
            (1..3).forEach { id -> addView(Button(context).apply { text = "Article $id"; setOnClickListener { startActivity(articleIntent(context, id)) } }) }
        })
    }
}
