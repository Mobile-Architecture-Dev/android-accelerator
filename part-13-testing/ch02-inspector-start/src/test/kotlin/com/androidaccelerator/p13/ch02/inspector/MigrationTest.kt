package com.androidaccelerator.p13.ch02.inspector

import androidx.room3.Room
import androidx.room3.migration.Migration
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlin.io.path.Path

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

    // TODO: your tests. Which old data could get lost, or stay wrong?
}
