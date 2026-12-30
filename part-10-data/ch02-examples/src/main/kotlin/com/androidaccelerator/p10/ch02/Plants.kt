package com.androidaccelerator.p10.ch02

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable data class Plant(val id: String, val name: String)

interface PlantApi {
    @GET("plants/{id}")
    suspend fun plant(@Path("id") id: String): Plant // 👈 404 → HttpException

    @GET("plants")
    suspend fun plants(@Query("light") light: String?): Response<List<Plant>> // 👈 404 → isSuccessful == false

    @POST("plants")
    suspend fun add(@Body plant: Plant): Plant
}

fun plantApi(baseUrl: HttpUrl, client: OkHttpClient): PlantApi = Retrofit.Builder()
    .baseUrl(baseUrl)
    .client(client)
    .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
    .build()
    .create(PlantApi::class.java)
