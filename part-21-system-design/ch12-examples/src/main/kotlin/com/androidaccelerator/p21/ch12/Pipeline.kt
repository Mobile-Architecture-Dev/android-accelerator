package com.androidaccelerator.p21.ch12

data class Request(val data: Any, val width: Int, val height: Int)
class Picture(val pixels: String, val from: String)

/** One stage for your own ideas: a log, a different URL, a cache. Like an interceptor in OkHttp. */
fun interface Interceptor {
    suspend fun intercept(chain: Chain): Picture

    interface Chain {
        val request: Request
        suspend fun proceed(request: Request): Picture
    }
}

/** Gets bytes. Returns null if it isn't responsible, and then the next one is asked. */
fun interface Fetcher {
    suspend fun fetch(data: Any): ByteArray?
}

/** Turns bytes into pixels of the right size. Null if it doesn't know the format. */
fun interface Decoder {
    suspend fun decode(bytes: ByteArray, width: Int, height: Int): Picture?
}

class NobodyKnows(what: String) : Exception("No component for $what")

class ImageLoader(
    private val interceptors: List<Interceptor>,
    private val fetchers: List<Fetcher>,
    private val decoders: List<Decoder>,
) {
    suspend fun load(request: Request): Picture = Link(0, request).proceed(request)

    private inner class Link(val index: Int, override val request: Request) : Interceptor.Chain {
        override suspend fun proceed(request: Request): Picture {
            val next = interceptors.getOrNull(index) ?: return fetchAndDecode(request)
            return next.intercept(Link(index + 1, request))
        }
    }

    private suspend fun fetchAndDecode(request: Request): Picture {
        val bytes = fetchers.firstNotNullOfOrNull { it.fetch(request.data) } ?: throw NobodyKnows("${request.data}")
        return decoders.firstNotNullOfOrNull { it.decode(bytes, request.width, request.height) }
            ?: throw NobodyKnows("this format")
    }
}
