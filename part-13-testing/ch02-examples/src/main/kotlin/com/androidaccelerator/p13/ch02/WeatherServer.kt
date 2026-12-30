package com.androidaccelerator.p13.ch02

import java.io.IOException
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.coroutines.executeAsync

class WeatherServer(private val client: OkHttpClient, private val base: HttpUrl) {
    /** The server answers with only a number. Busy (503)? Then once more. */
    suspend fun chanceOfRain(city: String): Int {
        val url = base.newBuilder().addPathSegment("rain").addQueryParameter("city", city).build()
        repeat(2) {
            client.newCall(Request(url)).executeAsync().use { response ->
                if (response.isSuccessful) {
                    val text = response.body.string()
                    return text.toIntOrNull() ?: throw IOException("Not a number: $text")
                }
                if (response.code != 503) throw IOException("Server says ${response.code}")
            }
        }
        throw IOException("Still busy")
    }
}
