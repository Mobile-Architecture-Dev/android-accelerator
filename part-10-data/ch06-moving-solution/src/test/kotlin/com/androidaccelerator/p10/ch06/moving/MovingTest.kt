package com.androidaccelerator.p10.ch06.moving

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.nio.file.Files
import kotlin.io.path.Path
import kotlin.io.path.deleteRecursively
import kotlin.io.path.ExperimentalPathApi
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking

@OptIn(ExperimentalPathApi::class)
class MovingTest {
    private val folder = Files.createTempDirectory("moving")
    private val file = folder.resolve("notes.db")
    private val driver = BundledSQLiteDriver()
    private val helper = MigrationTestHelper(Path("schemas"), file, driver, Notebook::class)
    @AfterTest fun clean() = folder.deleteRecursively()

    /** A phone from back then: the real old schema, with the real old data. */
    private suspend fun oldPhone(version: Int, vararg sql: String) = helper.createDatabase(version).use { c -> sql.forEach { c.execSQL(it) } }
    private inline fun <R> SQLiteConnection.use(block: (SQLiteConnection) -> R): R = try { block(this) } finally { close() }
    private suspend fun <R> today(block: suspend (NoteDao) -> R): R { val db = openNotebook(file.toString(), driver); return try { block(db.notes()) } finally { db.close() } }
    private fun List<Note>.tags() = associate { n -> n.row.id to n.tags.map { it.tag }.sorted() }

    @Test fun `1 nothing is lost`() = runBlocking {
        oldPhone(2, "INSERT INTO note VALUES (1, 'Milk', 'home', 1), (2, 'Report', 'work', 0)")
        assertEquals(listOf(NoteRow(1, "Milk", true), NoteRow(2, "Report", false)), today { it.all() }.map { it.row })
    }

    @Test fun `2 a list of words becomes rows`() = runBlocking { oldPhone(2, "INSERT INTO note VALUES (1, 'Milk', 'home,shop', 0)"); assertEquals(mapOf(1L to listOf("home", "shop")), today { it.all() }.tags()) }

    @Test fun `3 people don't type like machines`() = runBlocking {
        oldPhone(2, "INSERT INTO note VALUES (1, 'a', ' home , ,home,', 0), (2, 'b', '', 0), (3, 'c', 'Mom''s, déjà vu 🥛', 0)")
        assertEquals(mapOf(1L to listOf("home"), 2L to emptyList(), 3L to listOf("Mom's", "déjà vu 🥛")), today { it.all() }.tags())
    }

    @Test fun `4 the schema is exactly the one Room expects`() = runBlocking { oldPhone(2); helper.runMigrationsAndValidate(3, listOf(FROM_2_TO_3)).close() }

    @Test fun `5 a phone that skipped a version`() = runBlocking {
        oldPhone(1, "INSERT INTO note VALUES (7, 'From the drawer', 'old')")
        assertEquals(listOf(Note(NoteRow(7, "From the drawer", false), listOf(TagRow("old", 7)))), today { it.all() })
    }

    @Test fun `6 a deleted note takes its tags along`() = runBlocking {
        oldPhone(2, "INSERT INTO note VALUES (1, 'a', 'home', 0), (2, 'b', 'home', 0)")
        assertEquals(listOf(2L), today { it.delete(1); it.withTag("home") })
    }

    @Test fun `7 ten thousand notes`() = runBlocking {
        oldPhone(2, "WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i+1 FROM n WHERE i < 10000) INSERT INTO note SELECT i, 'Note '||i, 'a,b,c', 0 FROM n")
        assertEquals(10_000 to 10_000, today { it.all().size to it.withTag("b").size })
    }

    @Test fun `8 a new phone works, too`() = runBlocking { today { it.add(NoteRow(1, "Hello")); it.tag(TagRow("new", 1)); assertEquals(listOf(1L), it.withTag("new")) } }
}
