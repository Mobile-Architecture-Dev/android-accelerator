package com.androidaccelerator.p03.ch02

import android.content.ContentProvider
import android.content.ContentValues
import android.net.Uri

abstract class EmptyProvider : ContentProvider() {
    override fun query(uri: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?) = null
    override fun getType(uri: Uri) = null
    override fun insert(uri: Uri, values: ContentValues?) = null
    override fun delete(uri: Uri, s: String?, a: Array<String>?) = 0
    override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<String>?) = 0
}

/** `initOrder="100"` in the manifest. The higher number goes first. */
class FirstProvider : EmptyProvider() {
    override fun onCreate(): Boolean { Launch.step("FirstProvider.onCreate"); return true }
}

class SecondProvider : EmptyProvider() {
    override fun onCreate(): Boolean { Launch.step("SecondProvider.onCreate"); return true }
}
