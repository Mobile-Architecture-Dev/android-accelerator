package com.androidaccelerator.p04.ch06.whoami

import android.annotation.SuppressLint
import android.content.Context

/** Lives as long as the process. */
@SuppressLint("StaticFieldLeak")
object Session {
    private var context: Context? = null
    var user: String? = null
        private set

    fun start(context: Context, user: String) {
        this.context = context                          // TODO Part B: who's this, and how long does it live?
        this.user = user
    }

    fun preferences() = context!!.getSharedPreferences("session", Context.MODE_PRIVATE)
}
