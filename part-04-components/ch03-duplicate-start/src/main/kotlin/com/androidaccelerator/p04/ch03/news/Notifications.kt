package com.androidaccelerator.p04.ch03.news

import android.app.PendingIntent
import android.content.Context

/** What the notification about an article does on a tap. */
fun tapOnNotification(context: Context, articleId: Int): PendingIntent =
    // TODO Part A: a tap opens a second copy of a screen that's already there.
    // TODO Part B: each notification opens the first article.
    PendingIntent.getActivity(context, 0, articleIntent(context, articleId), PendingIntent.FLAG_IMMUTABLE)
