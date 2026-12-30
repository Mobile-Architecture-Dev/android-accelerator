package com.androidaccelerator.p10.ch02.switchboard

import okhttp3.Interceptor
import okhttp3.Response

/** TODO 4: adds the header "X-Api-Key", but only for our own host. */
class ApiKeyInterceptor(private val ourHost: String, private val key: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response =
        chain.proceed(chain.request().newBuilder().header("X-Api-Key", key).build())
}

/** TODO 5: 503 and "Retry-After"? Then once more, but only if the method allows it. */
class RetryAfterInterceptor(private val attempts: Int, private val sleep: (seconds: Long) -> Unit) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response = chain.proceed(chain.request())
}

/** TODO 6: "GET /song → 200 | name=value …", and ██ for secrets. */
class WireLog(private val secret: Set<String>, private val log: (String) -> Unit) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response = chain.proceed(chain.request())
}
