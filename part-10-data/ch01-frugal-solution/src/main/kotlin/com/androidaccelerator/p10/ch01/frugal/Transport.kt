package com.androidaccelerator.p10.ch01.frugal

data class Answer(val code: Int, val headers: Map<String, String> = emptyMap(), val body: String = "")

/** The network. In the tests, it counts how often you use it. Throws an IOException when there's none. */
fun interface Transport {
    fun get(url: String, headers: Map<String, String>): Answer
}

/** Where a result comes from. */
enum class Source { NETWORK, CACHE, REVALIDATED, STALE }

data class Result(val body: String, val source: Source)
