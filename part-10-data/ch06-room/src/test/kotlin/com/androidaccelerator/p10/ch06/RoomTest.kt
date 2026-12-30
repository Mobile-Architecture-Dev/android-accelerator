package com.androidaccelerator.p10.ch06

import androidx.room3.Room
import androidx.room3.useReaderConnection
import androidx.room3.useWriterConnection
import androidx.room3.withWriteTransaction
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.measureTime
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

class RoomTest {
    private val file = File.createTempFile("cookbook", ".db").apply { delete() }
    private val db = Room.databaseBuilder<Cookbook>(file.path).setDriver(BundledSQLiteDriver()).setQueryCoroutineContext(Dispatchers.IO).build()
    private val dao = db.recipes()
    @AfterTest fun close() { db.close(); file.parentFile.listFiles { f -> f.name.startsWith(file.name) }?.forEach { it.delete() } }

    private fun soup(id: String = "soup", at: Long = 0) = RecipeRow(id, "Soup $id", 30, Instant.fromEpochMilliseconds(at))

    @Test fun `a recipe with its ingredients`() = runBlocking {
        dao.saveAll(soup(at = 1_700_000_000_123), listOf("carrot", "onion"))
        val found = dao.recipe("soup").first()!!
        assertEquals(listOf("carrot", "onion"), found.ingredients.map { it.name }); assertEquals(1_700_000_000_123, found.recipe.createdAt.toEpochMilliseconds())
    }

    @Test fun `no ingredient without a recipe, and none left behind`() = runBlocking {
        assertFailsWith<SQLiteException> { dao.add(listOf(IngredientRow(recipeId = "nobody", name = "salt"))) }
        dao.saveAll(soup(), listOf("carrot")); dao.delete("soup"); assertEquals(0, count("ingredient"))
    }

    @Test fun `all or nothing`() = runBlocking {
        assertFailsWith<IllegalStateException> { db.withWriteTransaction { dao.save(soup()); error("battery empty") } }; assertEquals(emptyList(), dao.recipes().first())
    }

    private suspend fun count(table: String) = db.useReaderConnection { c -> c.usePrepared("SELECT COUNT(*) FROM $table") { it.step(); it.getLong(0).toInt() } }
    private suspend fun plan(sql: String) = db.useWriterConnection { c -> c.usePrepared("EXPLAIN QUERY PLAN $sql") { s -> buildList { while (s.step()) add(s.getText(3)) } } }
    private suspend fun exec(sql: String) = db.useWriterConnection { c -> c.usePrepared(sql) { it.step() } }

    @Test fun `ask SQLite how it's going to search`() = runBlocking {
        val byTime = plan("SELECT * FROM recipe WHERE minutes <= 20"); val sorted = plan("SELECT * FROM recipe ORDER BY created_at DESC")
        println("PLAN $byTime | $sorted")
        assertEquals(listOf("SCAN recipe"), byTime); assertEquals(listOf("SCAN recipe USING INDEX index_recipe_created_at"), sorted)
        exec("CREATE INDEX quick ON recipe(minutes)"); assertEquals(listOf("SEARCH recipe USING INDEX quick (minutes<?)"), plan("SELECT * FROM recipe WHERE minutes <= 20"))
        assertEquals(listOf("SCAN recipe"), plan("SELECT * FROM recipe WHERE minutes + 0 <= 20"))
        println("PLAN order ${plan("SELECT * FROM recipe ORDER BY title")}")
    }

    @Test fun `what an index is worth`() = runBlocking {
        exec("WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i+1 FROM n WHERE i < 200000) INSERT INTO recipe SELECT 'r'||i, 'Recipe '||i, i % 20000, i FROM n")
        suspend fun best() = List(7) { measureTime { dao.quickerThan(0) } }.min()
        val without = best(); exec("CREATE INDEX quick ON recipe(minutes)"); val with = best()
        println("INDEX 200,000 rows, 10 hits: without $without, with $with"); assertTrue(with < without)
    }

    @Test fun `a thousand trips or one`() = runBlocking {
        val single = measureTime { repeat(1_000) { dao.save(soup("a$it")) } }
        val together = measureTime { db.withWriteTransaction { repeat(1_000) { dao.save(soup("b$it")) } } }
        println("INSERT 1,000 rows: single $single, one transaction $together"); assertTrue(together < single)
    }

    @Test fun `the register`() = runBlocking {
        db.articles().add(List(20_000) { ArticleRow(title = "No. $it", body = "Bread needs time and patience, number $it" + if (it % 5_000 == 0) " and saffron" else "") })
        val hits = db.articles().search("saffron"); assertEquals(4, hits.size); assertEquals(4, db.articles().search("saff*").size)
        val fast = List(5) { measureTime { db.articles().search("saffron") } }.min(); val slow = List(5) { measureTime { db.articles().slowSearch("saffron") } }.min()
        println("FTS 20,000 articles: MATCH $fast, LIKE $slow")
    }

    @Test fun `who's told, and how often`() = runBlocking {
        val seen = mutableListOf<Int>(); val soupOnly = mutableListOf<RecipeWithIngredients?>()
        val a = launch(Dispatchers.Default) { dao.recipes().collect { seen += it.size } }; val b = launch(Dispatchers.Default) { dao.recipe("soup").collect { soupOnly += it } }
        delay(300); dao.save(soup()); delay(300); dao.save(soup("other")); delay(300)
        db.withWriteTransaction { dao.save(soup("x")); dao.save(soup("y")) }; delay(300)
        runCatching { db.withWriteTransaction { dao.save(soup("never")); error("rolled back") } }; delay(300)
        println("EMISSIONS list=$seen soup=${soupOnly.size}")
        assertEquals(listOf(0, 1, 2, 4), seen)     // two writes in one transaction: one message. A rollback: none
        assertEquals(4, soupOnly.size)             // 👈 "other" isn't the soup, and the soup is told anyway
        a.cancel(); b.cancel()
    }

    @Test fun `the bells hang where somebody listens`() = runBlocking {
        suspend fun bells() = db.useWriterConnection { c -> c.usePrepared("SELECT name FROM sqlite_temp_master WHERE type='trigger' ORDER BY name") { s -> buildList { while (s.step()) add(s.getText(0)) } } }
        assertEquals(emptyList(), bells()); val job = launch(Dispatchers.Default) { dao.recipes().collect { } }; delay(300)
        println("BELLS ${bells()}"); assertEquals(3, bells().size); job.cancel(); job.join(); delay(300); dao.save(soup()); println("AFTER ${bells()}")
    }

    @Test fun `reading while somebody writes`() = runBlocking {
        dao.save(soup()); val writing = CompletableDeferred<Unit>(); val finish = CompletableDeferred<Unit>()
        val writer = async(Dispatchers.Default) { db.withWriteTransaction { dao.save(soup("second")); writing.complete(Unit); finish.await() } }
        writing.await(); assertEquals(1, withTimeout(2.seconds) { count("recipe") }) // not blocked, and it sees the old state
        finish.complete(Unit); writer.await(); assertEquals(2, count("recipe"))
    }

    @Test fun `settings`() = runBlocking {
        val f = File.createTempFile("settings", ".json").apply { delete() }; var scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val store = settingsStore(f, scope); assertEquals(Settings(), store.data.first())
        List(100) { async(Dispatchers.Default) { store.updateData { it.copy(portions = it.portions + 1) } } }.forEach { it.await() }
        assertEquals(102, store.data.first().portions) // no update got lost
        assertFailsWith<IllegalStateException> { settingsStore(f, scope).data.first() }
        scope.cancel(); delay(100.milliseconds); f.writeText("{ broken"); scope = CoroutineScope(Dispatchers.IO)
        assertEquals(Settings(), settingsStore(f, scope).data.first()); scope.cancel(); f.delete(); Unit
    }
}
