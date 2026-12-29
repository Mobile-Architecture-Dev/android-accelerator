package com.androidaccelerator.p09.ch05.courier

// TODO 2: add the header "Authorization: Bearer <token>" on the way down
class TokenStation(private val token: () -> String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response = chain.proceed(chain.request)
}

// TODO 3: ask again from 500 on, but only for GET, and not more than [attempts] times in total
class RetryStation(private val attempts: Int) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response = chain.proceed(chain.request)
}

// TODO 4: remember good answers to GET requests, and don't ask again
class CacheStation : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response = chain.proceed(chain.request)
}
