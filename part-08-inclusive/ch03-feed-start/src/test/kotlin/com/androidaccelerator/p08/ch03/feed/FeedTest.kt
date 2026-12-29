package com.androidaccelerator.p08.ch03.feed

import android.graphics.Bitmap
import app.cash.turbine.test
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FeedTest {
    private val good = Conditions(basicPhone = false, metered = false, dataSaver = false)
    private val old = listOf(Post(1, "Yesterday"))
    private val new = listOf(Post(2, "Today"))

    private class Store(var posts: List<Post>) : FeedStore {
        override suspend fun load() = posts
        override suspend fun save(posts: List<Post>) { this.posts = posts }
    }

    private fun server(answer: () -> List<Post>) = object : FeedServer { override suspend fun posts() = answer() }

    @Test fun `1 no picture is wider than its column`() {
        val all = listOf(good, good.copy(metered = true), good.copy(basicPhone = true), good.copy(dataSaver = true))
        assertTrue(all.all { plan(it, columnWidth = 1080).imageWidth <= 1080 })
        assertEquals(1080, plan(good, columnWidth = 1080).imageWidth)
    }

    @Test fun `2 with the data saver, nothing is loaded that nobody asked for`() {
        val plan = plan(good.copy(dataSaver = true, metered = true), columnWidth = 1080)
        assertEquals(0, plan.preload)
        assertFalse(plan.autoplay)
    }

    @Test fun `3 good phone, good network - no reason to be stingy`() {
        val plan = plan(good, columnWidth = 1080)
        assertTrue(plan.autoplay && plan.preload >= 5)
    }

    @Test fun `4 a large photo becomes a small bitmap`() {
        val photo = ByteArrayOutputStream().also { Bitmap.createBitmap(2000, 1000, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        val bitmap = decode(photo, width = 300)
        assertEquals(300 to 150, bitmap.width to bitmap.height)
        assertEquals(2000, decode(photo, width = 3000).width) // never blown up
    }

    @Test fun `5 first the saved posts, then the new ones`() = runTest {
        val store = Store(old)
        Feed(server { new }, store).posts().test {
            assertEquals(FeedState(old, old = true), awaitItem())
            assertEquals(FeedState(new, old = false), awaitItem())
            awaitComplete()
        }
        assertEquals(new, store.posts)
    }

    @Test fun `6 offline, the saved posts stay, with a word about it`() = runTest {
        Feed(server { throw IOException("offline") }, Store(old)).posts().test {
            awaitItem()
            val last = awaitItem()
            assertEquals(old, last.posts)
            assertTrue(last.old && last.message!!.contains("last time"))
            awaitComplete()
        }
    }

    @Test fun `7 a bug is not an offline message`() = runTest {
        Feed(server { error("bug") }, Store(emptyList())).posts().test { assertTrue(awaitError() is IllegalStateException) }
    }
}
