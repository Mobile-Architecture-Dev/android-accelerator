package com.androidaccelerator.p10.ch04.refresh

import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

private const val HEADER = "Authorization"

class TokenInterceptor(private val apiHost: String, private val session: Session) : Interceptor {
    // TODO 4: not everybody should see it
    override fun intercept(chain: Interceptor.Chain): Response =
        chain.proceed(chain.request().newBuilder().header(HEADER, "Bearer ${session.accessToken()}").build())
}

class TokenAuthenticator(private val session: Session) : Authenticator {
    // TODO 5: when should it give up?
    override fun authenticate(route: Route?, response: Response): Request? {
        val rejected = response.request.header(HEADER)?.removePrefix("Bearer ") ?: return null
        val token = runBlocking { session.tokenAfter(rejected) } ?: return null
        return response.request.newBuilder().header(HEADER, "Bearer $token").build()
    }
}
