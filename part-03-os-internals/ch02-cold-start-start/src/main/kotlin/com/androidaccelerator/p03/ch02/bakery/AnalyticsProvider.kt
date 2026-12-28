package com.androidaccelerator.p03.ch02.bakery

import android.content.ContentProvider
import android.content.ContentValues
import android.net.Uri

/** Came with the SDK: "No setup needed!" */
class AnalyticsProvider : ContentProvider() {
    override fun onCreate(): Boolean {
        Analytics.start()
        return true
    }

    override fun query(uri: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?) = null
    override fun getType(uri: Uri) = null
    override fun insert(uri: Uri, values: ContentValues?) = null
    override fun delete(uri: Uri, s: String?, a: Array<String>?) = 0
    override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<String>?) = 0
}
