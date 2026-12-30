package com.androidaccelerator.p10.ch08

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.testing.asSnapshot
import androidx.room3.Room
import androidx.room3.useWriterConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.measureTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

@OptIn(ExperimentalPagingApi::class)
class OfflineTest {
    private val db = Room.inMemoryDatabaseBuilder<FeedDb>().setDriver(BundledSQLiteDriver()).setQueryCoroutineContext(Dispatchers.IO).build()
    @AfterTest fun close() = db.close()
    private var requests = mutableListOf<String?>()
    private var online = true
    private val api = FeedApi { cursor, size ->
        if (!online) throw IOException("tunnel"); requests += cursor
        val from = cursor?.toLong() ?: 100L; val posts = (from downTo maxOf(1, from - size + 1)).map { PostRow(it, "Post $it") }
        FeedPage(posts, (from - size).takeIf { it > 0 }?.toString())
    }
    private fun pager() = Pager(PagingConfig(pageSize = 20, initialLoadSize = 20, prefetchDistance = 5), remoteMediator = FeedMediator(db, api)) { db.feed().pages() }

    @Test fun `pages come while scrolling, and stay for offline`() = runBlocking {
        val seen = pager().flow.asSnapshot { scrollTo(50) }; assertTrue(seen.any { it.text == "Post 50" }); assertEquals(listOf(null, "80", "60"), requests.take(3))
        online = false; assertTrue(runCatching { pager().flow.asSnapshot() }.exceptionOrNull() is IOException) // the refresh fails …
        assertTrue(db.feed().bookmark("feed") != null)                                                     // … and nothing was deleted
    }

    @Test fun `a cursor doesn't care how deep it is`() = runBlocking {
        db.useWriterConnection { c -> c.usePrepared("WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i+1 FROM n WHERE i < 300000) INSERT INTO post SELECT i, 'Post '||i FROM n") { it.step() } }
        suspend fun time(sql: String) = db.useWriterConnection { c -> List(5) { measureTime { c.usePrepared(sql) { while (it.step()) Unit } } }.min() }
        val offset = time("SELECT * FROM post ORDER BY id DESC LIMIT 20 OFFSET 290000"); val cursor = time("SELECT * FROM post WHERE id < 10001 ORDER BY id DESC LIMIT 20")
        println("DEEP 300,000 rows: OFFSET $offset, cursor $cursor"); assertTrue(cursor < offset)
    }

    @Test fun `a phone with a wrong clock wins for ever`() {
        val now = 1_000_000L; val phoneFromTomorrow = Stamped("old text", now + 86_400_000)
        assertEquals("old text", lastWriteWins(phoneFromTomorrow, Stamped("new text", now + 60_000)).value)
    }

    private val base = Memo("Trip", "Pack socks", "yellow")
    @Test fun `two people, two fields, no conflict`() = assertEquals(Merged(Memo("Trip to Oslo", "Pack socks", "blue"), emptyList()), merge(base, base.copy(title = "Trip to Oslo"), base.copy(color = "blue")))
    @Test fun `two people, one field`() = assertEquals(listOf("body"), merge(base, base.copy(body = "Pack hats"), base.copy(body = "Pack skis")).conflicts)

    @Test fun `neither knew about the other`() {
        val start = VectorClock().tick("phone"); val phone = start.tick("phone"); val tablet = start.tick("tablet")
        assertEquals(Order.BEFORE, start.compare(phone)); assertEquals(Order.CONCURRENT, phone.compare(tablet)); assertEquals(Order.AFTER, phone.merge(tablet).tick("phone").compare(tablet))
    }

    @Test fun `any order, any number of times`() {
        val start = SharedSet<String>().add("milk", "p1"); val phone = start.remove("milk"); val tablet = start.add("milk", "t1").add("eggs", "t2")
        assertEquals(setOf("milk", "eggs"), phone.merge(tablet).items); assertEquals(phone.merge(tablet), tablet.merge(phone)); assertEquals(phone.merge(tablet), phone.merge(tablet).merge(tablet))
    }
}
