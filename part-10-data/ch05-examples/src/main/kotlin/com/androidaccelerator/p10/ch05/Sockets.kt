package com.androidaccelerator.p10.ch05

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources

/** The socket lives exactly as long as somebody collects. */
fun OkHttpClient.messages(request: Request): Flow<String> = callbackFlow {
    val socket = newWebSocket(request, object : WebSocketListener() {
        override fun onMessage(webSocket: WebSocket, text: String) { trySend(text) }
        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) { webSocket.close(1000, null); close() }
        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) { close(t) }
    })
    awaitClose { socket.cancel() } // 👈 collector gone → socket gone
}

data class ServerEvent(val id: String?, val data: String)

fun OkHttpClient.serverEvents(request: Request, lastId: String? = null): Flow<ServerEvent> = callbackFlow {
    val again = request.newBuilder().apply { lastId?.let { header("Last-Event-ID", it) } }.build() // "I've read up to here"
    val source = EventSources.createFactory(this@serverEvents).newEventSource(again, object : EventSourceListener() {
        override fun onEvent(eventSource: EventSource, id: String?, type: String?, data: String) { trySend(ServerEvent(id, data)) }
        override fun onClosed(eventSource: EventSource) { close() }
        override fun onFailure(eventSource: EventSource, t: Throwable?, response: Response?) { close(t ?: IllegalStateException("HTTP ${response?.code}")) }
    })
    awaitClose { source.cancel() }
}
