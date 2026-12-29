package com.androidaccelerator.p09.ch05.courier

class TokenStation(private val token: () -> String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response =
        chain.proceed(chain.request.copy(headers = chain.request.headers + ("Authorization" to "Bearer ${token()}")))
}

/** Asks again if the server is down. Only for GET: nobody wants to pay twice. */
class RetryStation(private val attempts: Int) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var response = chain.proceed(chain.request)
        var tries = 1
        while (response.code >= 500 && chain.request.method == "GET" && tries < attempts) {
            response = chain.proceed(chain.request)
            tries++
        }
        return response
    }
}

class CacheStation : Interceptor {
    private val known = mutableMapOf<String, Response>()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request
        if (request.method != "GET") return chain.proceed(request)
        return known[request.path] ?: chain.proceed(request).also { if (it.code == 200) known[request.path] = it }
    }
}
