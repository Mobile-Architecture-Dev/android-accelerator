package com.androidaccelerator.p10.ch02

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class KtorPlantApi(engine: HttpClientEngine, private val baseUrl: String) {
    private val client = HttpClient(engine) {
        expectSuccess = true // 👈 without it, a 404 isn't an exception
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        install(HttpTimeout) { requestTimeoutMillis = 10_000 }
    }

    suspend fun plant(id: String): Plant = client.get("$baseUrl/plants/$id").body()
}
