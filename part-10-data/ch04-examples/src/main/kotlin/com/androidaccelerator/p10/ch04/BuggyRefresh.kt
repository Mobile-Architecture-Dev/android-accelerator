package com.androidaccelerator.p10.ch04

import java.util.concurrent.CompletableFuture
import okhttp3.Authenticator
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/** ❌ Refreshes through the queue of the client that's waiting for it. */
class QueueingAuthenticator(private val refreshUrl: okhttp3.HttpUrl, private val client: () -> OkHttpClient) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        val token = CompletableFuture<String>()
        client().newCall(Request(refreshUrl)).enqueue(object : Callback { // 👈 number six in a queue for five
            override fun onFailure(call: Call, e: java.io.IOException) { token.completeExceptionally(e) }
            override fun onResponse(call: Call, response: Response) { token.complete(response.use { it.body.string() }) }
        })
        return response.request.newBuilder().header("Authorization", "Bearer ${token.get()}").build() // waits
    }
}
