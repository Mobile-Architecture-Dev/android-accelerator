package com.androidaccelerator.p04.ch06.whoami

import android.app.Activity
import android.app.AlertDialog
import android.view.View

object Dialogs {
    var shown: AlertDialog? = null
        private set

    // TODO Part A: crashes for each button of the design system. The first "fix" was view.context.applicationContext. That crashed as well.
    fun confirm(view: View) {
        val activity = view.context as Activity
        shown = AlertDialog.Builder(activity).setMessage("Delete it?").setPositiveButton("Yes", null).show()
    }
}
