package com.androidaccelerator.p13.ch02.inspector

import androidx.room3.ColumnInfo
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/** The books that were found before. Version 2 can also be searched without a network. */
@Entity(tableName = "book")
data class BookRow(
    @PrimaryKey val id: Long,
    val title: String,
    /** The title in small letters. */
    @ColumnInfo(name = "search_title", defaultValue = "") val searchTitle: String,
)

@Dao
interface BookDao {
    @Insert suspend fun add(book: BookRow)
    @Query("SELECT * FROM book ORDER BY id") suspend fun all(): List<BookRow>
    @Query("SELECT * FROM book WHERE search_title LIKE '%' || :words || '%'") suspend fun find(words: String): List<BookRow>
}

@Database(entities = [BookRow::class], version = 2)
abstract class Shelf : RoomDatabase() {
    abstract fun books(): BookDao
}

/** Version 1 had only id and title. */
val FROM_1_TO_2 = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE book ADD COLUMN search_title TEXT NOT NULL DEFAULT ''")
        connection.execSQL("UPDATE book SET search_title = lower(title)")
    }
}
