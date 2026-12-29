package com.androidaccelerator.p04.ch07.nosy

import android.app.Activity
import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri

/** A library like many others. The interesting part is its manifest. */
object NosySdk {
    var started = false
        internal set
}

class SurveyActivity : Activity()

class NosyInitProvider : ContentProvider() {
    override fun onCreate(): Boolean { NosySdk.started = true; return true }
    override fun query(uri: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun update(uri: Uri, values: ContentValues?, s: String?, a: Array<String>?) = 0
    override fun delete(uri: Uri, s: String?, a: Array<String>?) = 0
}
