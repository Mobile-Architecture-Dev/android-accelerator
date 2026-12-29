package com.androidaccelerator.p04.ch06.whoami

import android.app.Activity
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.View
import android.widget.Button
import android.widget.LinearLayout

class MainActivity : Activity() {
    lateinit var delete: View
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Session.start(this, user = "mina")
        // The design system wraps its buttons in a theme of their own.
        val themed = ContextThemeWrapper(this, android.R.style.ThemeOverlay_Material_Dark)
        delete = Button(themed).apply { text = "Delete"; setOnClickListener { Dialogs.confirm(it) } }
        setContentView(LinearLayout(this).apply { setPadding(48, 200, 48, 48); addView(delete) })
        last = this
    }

    companion object { var last: MainActivity? = null }
}
