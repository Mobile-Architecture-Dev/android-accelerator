package com.androidaccelerator.p04.ch05.night

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri

abstract class InitProvider(private val init: () -> Unit) : ContentProvider() {
    override fun onCreate(): Boolean { init(); return true }
    override fun query(uri: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun update(uri: Uri, values: ContentValues?, s: String?, a: Array<String>?) = 0
    override fun delete(uri: Uri, s: String?, a: Array<String>?) = 0
}

// TODO Part C: replace these three with an Initializer each.
class CrashInitProvider : InitProvider({ Crash.start() })
class AnalyticsInitProvider : InitProvider({ Analytics.start() })
class MapInitProvider : InitProvider({ MapSdk.start() })

fun openMap(context: Context): MapSdk = MapSdk
