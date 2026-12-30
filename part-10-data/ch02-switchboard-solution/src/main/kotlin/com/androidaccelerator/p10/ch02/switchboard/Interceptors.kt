package com.androidaccelerator.p10.ch02.switchboard

import okhttp3.Interceptor
import okhttp3.Response

/** Adds the key, but only for our own host. */
class ApiKeyInterceptor(private val ourHost: String, private val key: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != ourHost) return chain.proceed(request) // 👈 an image host doesn't need to know it
        return chain.proceed(request.newBuilder().header("X-Api-Key", key).build())
    }
}

/** 503 and "Retry-After"? Then once more, but only if the method allows it. */
class RetryAfterInterceptor(private val attempts: Int, private val sleep: (seconds: Long) -> Unit) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        var response = chain.proceed(request)
        var used = 1
        while (response.code == 503 && used < attempts && request.method in REPEATABLE) {
            val seconds = response.header("Retry-After")?.toLongOrNull() ?: break
            response.close() // 👈 before the next proceed. Otherwise: IllegalStateException
            sleep(seconds)
            response = chain.proceed(request)
            used++
        }
        return response
    }

    private companion object { val REPEATABLE = setOf("GET", "HEAD", "PUT", "DELETE") }
}

/** Writes down what went over the wire, without secrets. */
class WireLog(private val secret: Set<String>, private val log: (String) -> Unit) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val headers = request.headers.joinToString(" ") { (name, value) ->
            if (secret.any { it.equals(name, ignoreCase = true) }) "$name=██" else "$name=$value"
        }
        val response = chain.proceed(request)
        log("${request.method} ${request.url.encodedPath} → ${response.code} | $headers")
        return response
    }
}
