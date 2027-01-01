package com.androidaccelerator.p18.parcel

import android.content.ContentProvider
import android.content.ContentValues
import android.net.Uri
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class Parcel(val id: String, val city: String)

object Parcels {
    fun track(json: String): Flow<Parcel> = flowOf(Gson().fromJson(json, ParcelJson::class.java).let { Parcel(it.id, it.city) })
}

internal class ParcelJson { val id: String = ""; val city: String = "" }

/** Runs before the app's own code, in every app, whether it needs us today or not. */
internal class ParcelStarter : ContentProvider() {
    override fun onCreate() = true
    override fun query(uri: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?) = null
    override fun getType(uri: Uri) = null
    override fun insert(uri: Uri, values: ContentValues?) = null
    override fun delete(uri: Uri, s: String?, a: Array<String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, s: String?, a: Array<String>?) = 0
}
