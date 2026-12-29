package com.androidaccelerator.p04.ch03.news

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback

/** The id is a part of the data, not an extra. So two articles are two different intents, also for a PendingIntent. */
fun articleIntent(context: Context, id: Int): Intent =
    Intent(context, ArticleActivity::class.java).setData(Uri.parse("news://article/$id"))

class ArticleActivity : ComponentActivity() {
    var shownId = 0; private set
    private lateinit var title: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = TextView(this).apply { textSize = 32f; setPadding(40, 200, 40, 40) }
        setContentView(title)
        show(intent)
        // Only without a screen behind us, Back is our job. Otherwise, the system animates it.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(isTaskRoot) {
            override fun handleOnBackPressed() {
                startActivity(Intent(this@ArticleActivity, HomeActivity::class.java))
                finish()
            }
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)                       // after a rotation, onCreate must find the new one
        show(intent)
    }

    private fun show(intent: Intent) {
        shownId = intent.data?.lastPathSegment?.toIntOrNull() ?: 0
        title.text = "Article $shownId"
    }
}
