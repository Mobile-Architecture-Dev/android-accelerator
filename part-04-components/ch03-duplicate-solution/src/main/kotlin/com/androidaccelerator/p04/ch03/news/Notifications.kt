package com.androidaccelerator.p04.ch03.news

import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/** What the notification about an article does on a tap. */
fun tapOnNotification(context: Context, articleId: Int): PendingIntent {
    val intent = articleIntent(context, articleId)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
}
