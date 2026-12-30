package com.androidaccelerator.p10.ch01.frugal

import java.io.IOException

class FrugalClient(private val transport: Transport, private val nowSeconds: () -> Long) {
    private class Entry(val body: String, val etag: String?, val freshUntil: Long, val staleUntil: Long)

    private val cache = mutableMapOf<String, Entry>()

    fun get(url: String): Result {
        val entry = cache[url]
        if (entry != null && nowSeconds() < entry.freshUntil) return Result(entry.body, Source.CACHE)

        val question = entry?.etag?.let { mapOf("If-None-Match" to it) }.orEmpty()
        val answer = try {
            transport.get(url, question)
        } catch (e: IOException) {
            return entry.orStale() ?: throw e
        }
        return when {
            answer.code == 304 && entry != null -> {
                store(url, entry.body, answer.headers, entry.etag) // 👈 a new date, the same text
                Result(entry.body, Source.REVALIDATED)
            }
            answer.code >= 500 -> entry.orStale() ?: throw IOException("HTTP ${answer.code}")
            answer.code != 200 -> { cache -= url; throw IOException("HTTP ${answer.code}") }
            else -> {
                store(url, answer.body, answer.headers, null)
                Result(answer.body, Source.NETWORK)
            }
        }
    }

    private fun Entry?.orStale() = this?.takeIf { nowSeconds() < it.staleUntil }?.let { Result(it.body, Source.STALE) }

    private fun store(url: String, body: String, headers: Map<String, String>, oldTag: String?) {
        val rules = headers["Cache-Control"].orEmpty().split(",").map { it.trim() }
        if ("no-store" in rules) { cache -= url; return }
        fun seconds(name: String) = rules.firstOrNull { it.startsWith("$name=") }?.substringAfter("=")?.toLongOrNull() ?: 0
        val freshUntil = nowSeconds() + if ("no-cache" in rules) 0 else seconds("max-age")
        cache[url] = Entry(body, headers["ETag"] ?: oldTag, freshUntil, freshUntil + seconds("stale-if-error"))
    }
}
