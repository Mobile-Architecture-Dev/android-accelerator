package com.androidaccelerator.p04.ch06.whoami

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.ContextWrapper
import android.view.View

object Dialogs {
    var shown: AlertDialog? = null
        private set

    fun confirm(view: View) {
        val activity = view.context.findActivity() ?: return
        if (activity.isFinishing || activity.isDestroyed) return
        // The view's own context, so that the dialog has the same theme as the button.
        shown = AlertDialog.Builder(view.context).setMessage("Delete it?").setPositiveButton("Yes", null).show()
    }
}

/** Peels off one wrapper after the other. */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
