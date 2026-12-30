package com.androidaccelerator.p13.ch02.inspector

import androidx.room3.Room
import androidx.room3.migration.Migration
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlin.io.path.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking

open class MigrationTest : InspectedTest() {
    /** Always use this one. The inspector puts broken ones in here. */
    open val migration: Migration = FROM_1_TO_2

    /** A phone with the old app: version 1, filled with SQL. The table is called book, with id and title. */
    private suspend fun oldPhone(sql: String) {
        val helper = MigrationTestHelper(Path("schemas"), folder.resolve("shelf.db"), BundledSQLiteDriver(), Shelf::class)
        val connection = helper.createDatabase(version = 1)
        connection.execSQL(sql)
        connection.close()
    }

    /** The same phone after the update. */
    private suspend fun <T> afterUpdate(block: suspend (BookDao) -> T): T {
        val shelf = Room.databaseBuilder<Shelf>(folder.resolve("shelf.db").toString())
            .setDriver(BundledSQLiteDriver())
            .addMigrations(migration)
            .build()
        return try { block(shelf.books()) } finally { shelf.close() }
    }

    @Test fun `every book is still there after the update`() = runBlocking {
        oldPhone("INSERT INTO book VALUES (1, 'Emma'), (2, 'Dune')")
        assertEquals(listOf("Emma", "Dune"), afterUpdate { it.all() }.map { it.title })
    }

    @Test fun `old books can be found, too`() = runBlocking {
        oldPhone("INSERT INTO book VALUES (1, 'Emma'), (2, 'Dune Messiah')")
        assertEquals(listOf(2L), afterUpdate { it.find("dune") }.map { it.id })
        assertEquals("dune messiah", afterUpdate { it.all() }.last().searchTitle)
    }
}
