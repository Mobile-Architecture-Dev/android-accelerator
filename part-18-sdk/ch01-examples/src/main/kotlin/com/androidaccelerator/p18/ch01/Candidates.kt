package com.androidaccelerator.p18.ch01

import com.google.gson.Gson
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val ORDER = """{"id":7,"note":"no onions"}"""

class GsonOrder(val id: Int = 0, val note: String = "")
object WithGson { @JvmStatic fun run(): String = Gson().fromJson(ORDER, GsonOrder::class.java).note }

class MoshiOrder(val id: Int, val note: String)
object WithMoshi {
    @JvmStatic fun run(): String = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        .adapter(MoshiOrder::class.java).fromJson(ORDER)!!.note
}

@Serializable class PlainOrder(val id: Int, val note: String)
object WithSerialization { @JvmStatic fun run(): String = Json.decodeFromString<PlainOrder>(ORDER).note }

/** The same app without a library. It's the zero on the scale. */
object WithNothing { @JvmStatic fun run(): String = ORDER.substringAfter("note\":\"").substringBefore('"') }
