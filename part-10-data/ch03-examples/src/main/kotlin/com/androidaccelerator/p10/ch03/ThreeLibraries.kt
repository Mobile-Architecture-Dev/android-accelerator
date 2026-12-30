package com.androidaccelerator.p10.ch03

import com.google.gson.Gson
import com.squareup.moshi.Moshi
import com.squareup.moshi.adapter
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** `name` can't be null. That's what the compiler promises. */
@Serializable
data class Guest(val name: String, val seats: Int = 2, val vip: Boolean = false)

fun withGson(json: String): Guest = Gson().fromJson(json, Guest::class.java)

private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
@OptIn(ExperimentalStdlibApi::class)
fun withMoshi(json: String): Guest? = moshi.adapter<Guest>().fromJson(json)

fun withKotlinx(json: String): Guest = Json.decodeFromString<Guest>(json)
