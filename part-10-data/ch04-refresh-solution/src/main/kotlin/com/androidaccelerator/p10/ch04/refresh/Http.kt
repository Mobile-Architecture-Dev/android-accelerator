package com.androidaccelerator.p10.ch04.refresh

import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

private const val HEADER = "Authorization"

/** On the way out: show the token, but only to our own API. */
class TokenInterceptor(private val apiHost: String, private val session: Session) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = session.accessToken().takeIf { request.url.host == apiHost } ?: return chain.proceed(request)
        return chain.proceed(request.newBuilder().header(HEADER, "Bearer $token").build())
    }
}

/** On the way back, and only after a 401. OkHttp sends whatever we return. */
class TokenAuthenticator(private val session: Session) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        val rejected = response.request.header(HEADER)?.removePrefix("Bearer ") ?: return null // sent without a token
        val refusals = generateSequence(response) { it.priorResponse }.count { it.code == 401 }
        if (refusals >= 2) return null                                      // 👈 a fresh token didn't help either
        val token = runBlocking { session.tokenAfter(rejected) } ?: return null // this is OkHttp's thread, not Main
        return response.request.newBuilder().header(HEADER, "Bearer $token").build()
    }
}
