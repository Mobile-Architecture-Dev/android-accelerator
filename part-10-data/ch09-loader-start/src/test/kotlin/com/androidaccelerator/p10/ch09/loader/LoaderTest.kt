package com.androidaccelerator.p10.ch09.loader

import java.io.IOException
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class LoaderTest {
    private val folder = Files.createTempDirectory("images").toFile()
    @AfterTest fun clean() { folder.deleteRecursively() }
    private val fetched = mutableListOf<String>(); private val decoded = mutableListOf<Int>(); private var broken = false
    private val network = Network { url -> fetched += url; delay(url.substringAfter("?ms=", "100").toLong()); if (broken) throw IOException("tunnel"); "4000x3000".encodeToByteArray() }
    private val decoder = object : Decoder {
        override fun size(file: ByteArray) = file.decodeToString().split("x").let { it[0].toInt() to it[1].toInt() }
        override fun decode(url: String, file: ByteArray, sampleSize: Int): Picture { decoded += sampleSize; val (w, h) = size(file); return Picture(url, w / sampleSize, h / sampleSize) }
    }
    private class View : Slot { val shown = mutableListOf<String?>(); override fun show(picture: Picture?) { shown += picture?.url } }
    private fun TestScope.loader(memory: Long = 100_000_000): ImageLoader {
        val d = StandardTestDispatcher(testScheduler); return ImageLoader(CoroutineScope(SupervisorJob() + d), d, d, network, decoder, MemoryCache(memory), DiskCache(folder))
    }
    private fun small(url: String) = ImageRequest(url, 200, 150)

    @Test fun `1 as small as possible, as big as necessary`() {
        assertEquals(16, sampleSize(4000 to 3000, 200, 150)); assertEquals(1, sampleSize(4000 to 3000, 4000, 3000)); assertEquals(1, sampleSize(100 to 100, 500, 500)); assertEquals(2, sampleSize(4000 to 1000, 500, 500))
    }

    @Test fun `2 the second time, it comes from memory`() = runTest { val l = loader(); l.load(small("a")); l.load(small("a")); assertEquals(listOf("a"), fetched); assertEquals(listOf(16), decoded) }

    @Test fun `3 after a restart, it comes from the disk`() = runTest { loader().load(small("a")); loader().load(small("a")); assertEquals(1, fetched.size); assertEquals(2, decoded.size) }

    @Test fun `4 a thumbnail isn't a poster`() = runTest { val l = loader(); l.load(small("a")); assertEquals(4000, l.load(ImageRequest("a", 4000, 3000)).width); assertEquals(1, fetched.size) }

    @Test fun `5 memory is counted in bytes`() = runTest {
        val l = loader(memory = 2 * 4L * 250 * 187); l.load(small("a")); l.load(small("b")); l.load(small("a")); l.load(small("c")); decoded.clear()
        l.load(small("a")); assertEquals(0, decoded.size); l.load(small("b")); assertEquals(1, decoded.size)
    }

    @Test fun `6 ten views, one download`() = runTest { val l = loader(); List(10) { async { l.load(small("a")) } }.awaitAll(); assertEquals(1, fetched.size) }

    @Test fun `7 a reused view never shows the wrong picture`() = runTest {
        val l = loader(); val view = View(); l.into(view, small("slow?ms=500")); runCurrent(); l.into(view, small("fast?ms=10")); advanceUntilIdle()
        assertEquals(listOf(null, null, "fast?ms=10"), view.shown)
        l.into(view, null); advanceUntilIdle(); assertNull(view.shown.last())
    }

    @Test fun `8 one leaves, the other gets its picture`() = runTest {
        val l = loader(); val one = View(); val two = View(); l.into(one, small("a")); runCurrent(); l.into(two, small("a")); runCurrent(); l.into(one, null); advanceUntilIdle()
        assertEquals("a", two.shown.last()); assertNull(one.shown.last()); assertEquals(1, fetched.size)
    }

    @Test fun `9 a failure leaves nothing behind`() = runTest {
        val l = loader(); broken = true; assertFailsWith<IOException> { l.load(small("a")) }; assertEquals(0, folder.listFiles()!!.size)
        val view = View(); l.into(view, small("a")); advanceUntilIdle(); assertNull(view.shown.last()); broken = false; assertEquals("a", l.load(small("a")).url)
    }

    @Test fun `10 a hit is there in the same frame`() = runTest { val l = loader(); l.load(small("a")); val view = View(); l.into(view, small("a")); assertEquals(listOf<String?>("a"), view.shown) }
}
