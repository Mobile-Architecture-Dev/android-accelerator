package com.androidaccelerator.p15.ch05.porter

import android.content.Intent

interface Porter {
    /** May this page be shown in our WebView? The text comes from outside. */
    fun mayShow(url: String): Boolean

    /** Somebody handed us an intent and wants us to start it. Null: we don't. */
    fun sendOn(guest: Intent?): Intent?
}
