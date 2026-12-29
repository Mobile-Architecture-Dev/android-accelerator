package com.androidaccelerator.p04.ch03.news

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity

fun articleIntent(context: Context, id: Int): Intent = Intent(context, ArticleActivity::class.java).putExtra("id", id)

class ArticleActivity : ComponentActivity() {
    var shownId = 0; private set
    private lateinit var title: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = TextView(this).apply { textSize = 32f; setPadding(40, 200, 40, 40) }
        setContentView(title)
        show(intent)
        // TODO Part C: a reader who comes from a notification has no HomeActivity behind this screen.
    }

    // TODO Part A: what happens if this screen is already open, and the next intent arrives?

    private fun show(intent: Intent) {
        shownId = intent.getIntExtra("id", 0)
        title.text = "Article $shownId"
    }
}
