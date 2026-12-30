package com.androidaccelerator.p15.bank

import com.google.gson.JsonParser
import java.net.URI

data class HttpRequest(val url: URI, val headers: Map<String, String>)

/** We ask our own server. It knows the partner's key, and it knows who's asking. */
class RatesClient {
    fun request(currency: String, token: String?) = HttpRequest(
        URI("https://api.bank.example/v1/rates/$currency"),
        if (token == null) emptyMap() else mapOf("Authorization" to "Bearer $token"),
    )

    fun parse(json: String): Double = JsonParser.parseString(json).asJsonObject["rate"].asDouble
}
