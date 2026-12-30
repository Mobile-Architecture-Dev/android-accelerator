package com.androidaccelerator.p15.bank

import com.google.gson.JsonParser
import java.net.URI

data class HttpRequest(val url: URI, val headers: Map<String, String>)

/** Exchange rates come from another company. They send us a bill for every request with our key. */
class RatesClient {
    fun request(currency: String, token: String?) = HttpRequest(
        URI("https://rates.partner.example/v1/$currency"),
        mapOf("X-Api-Key" to "demo-rates-key-7f3a9c51"),
    )

    fun parse(json: String): Double = JsonParser.parseString(json).asJsonObject["rate"].asDouble
}
