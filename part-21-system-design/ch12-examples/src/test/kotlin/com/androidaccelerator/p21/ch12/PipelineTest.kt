package com.androidaccelerator.p21.ch12

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.test.runTest

class PipelineTest {
    private val web = Fetcher { data -> (data as? String)?.takeIf { it.startsWith("https") }?.encodeToByteArray() }
    private val contact = Fetcher { data -> (data as? Int)?.let { "contact $it".encodeToByteArray() } }
    private val plain = Decoder { bytes, w, h -> Picture("${bytes.decodeToString()} ${w}x$h", "network") }

    @Test fun `a new source is a new component, and not a change to the library`() = runTest {
        val loader = ImageLoader(emptyList(), listOf(web, contact), listOf(plain))
        assertEquals("contact 7 40x40", loader.load(Request(7, 40, 40)).pixels)
        assertFailsWith<NobodyKnows> { loader.load(Request(3.5, 40, 40)) }
    }

    @Test fun `an interceptor can change the request, or answer itself`() = runTest {
        val seen = mutableListOf<String>()
        val smaller = Interceptor { chain ->
            chain.proceed(chain.request.copy(data = "${chain.request.data}?w=${chain.request.width}"))
        }
        val log = Interceptor { chain -> chain.proceed(chain.request).also { seen += "${chain.request.data}" } }
        val memory = Interceptor { chain ->
            if (chain.request.width == 1) Picture("dot", "memory") else chain.proceed(chain.request)
        }
        val loader = ImageLoader(listOf(smaller, log, memory), listOf(web), listOf(plain))
        assertEquals("https://x/a.jpg?w=40 40x40", loader.load(Request("https://x/a.jpg", 40, 40)).pixels)
        assertEquals("memory", loader.load(Request("https://x/a.jpg", 1, 1)).from)
        assertEquals(listOf("https://x/a.jpg?w=40", "https://x/a.jpg?w=1"), seen)
    }
}
