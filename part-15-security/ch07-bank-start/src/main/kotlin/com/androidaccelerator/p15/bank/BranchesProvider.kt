package com.androidaccelerator.p15.bank

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri

class BranchesProvider : ContentProvider() {
    private val db by lazy { BankDb(context!!) }

    override fun onCreate() = true

    override fun query(uri: Uri, projection: Array<String>?, selection: String?, args: Array<String>?, order: String?): Cursor =
        db.readableDatabase.query("branches", projection, selection, args, null, null, order)

    override fun getType(uri: Uri) = "vnd.android.cursor.dir/vnd.bank.branch"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun update(uri: Uri, values: ContentValues?, selection: String?, args: Array<String>?) = 0
    override fun delete(uri: Uri, selection: String?, args: Array<String>?) = 0
}
