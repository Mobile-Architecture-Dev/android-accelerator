package com.androidaccelerator.p04.ch06.whoami

import android.annotation.SuppressLint
import android.content.Context

/** Lives as long as the process. */
@SuppressLint("StaticFieldLeak")     // Lint only sees a Context. This one is the Application.
object Session {
    private var context: Context? = null
    var user: String? = null
        private set

    fun start(context: Context, user: String) {
        this.context = context.applicationContext       // lives as long as we do
        this.user = user
    }

    fun preferences() = context!!.getSharedPreferences("session", Context.MODE_PRIVATE)
}
