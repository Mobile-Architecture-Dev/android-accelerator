package com.androidaccelerator.p09.ch05

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/** Goes down with the request, and comes back up with the response. */
class Trace(private val name: String, private val log: MutableList<String>) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        log += "$name ↓"
        val response = chain.proceed(chain.request())
        log += "$name ↑ ${response.code}"
        return response
    }
}

/** Answers itself, and doesn't call `proceed`. Whoever comes after it never hears about the request. */
class Canned(private val body: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response = Response.Builder()
        .request(chain.request()).protocol(Protocol.HTTP_1_1).code(200).message("OK")
        .body(body.toResponseBody("text/plain".toMediaType()))
        .build()
}

/** Changes the request on its way down. */
class AddToken(private val token: () -> String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response =
        chain.proceed(chain.request().newBuilder().header("Authorization", "Bearer ${token()}").build())
}

fun client(vararg interceptors: Interceptor): OkHttpClient =
    OkHttpClient.Builder().apply { interceptors.forEach(::addInterceptor) }.build()
