package com.androidaccelerator.p04.ch06

import android.app.Activity
import android.app.Application
import android.app.Service
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.os.IBinder
import android.util.TypedValue
import java.util.Locale

class ContextApp : Application()

class PinkActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); last = this }
    companion object { @Volatile var last: PinkActivity? = null }
}

class OtherActivity : Activity()

class QuietService : Service() {
    override fun onCreate() { last = this }
    override fun onBind(intent: Intent?): IBinder? = null
    companion object { @Volatile var last: QuietService? = null }
}

/** What does this context believe the theme is? */
fun Context.mood(): String? = TypedValue().let { if (theme.resolveAttribute(R.attr.mood, it, true)) it.string.toString() else null }

/** All the wrappers, from the outside to the core. */
fun Context.onion(): List<String> =
    generateSequence(this) { (it as? ContextWrapper)?.baseContext }.map { it.javaClass.simpleName }.toList()

/** A View often doesn't have the activity itself, but a wrapper around it. A cast isn't enough. */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** The same app in another language. The original context doesn't change. */
fun Context.inLanguage(tag: String): Context =
    createConfigurationContext(Configuration(resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) })

fun Context.atNight(): Context = createConfigurationContext(
    Configuration(resources.configuration).apply {
        uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_YES
    },
)
