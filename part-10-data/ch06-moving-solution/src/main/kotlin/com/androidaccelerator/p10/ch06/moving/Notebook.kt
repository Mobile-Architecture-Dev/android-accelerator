package com.androidaccelerator.p10.ch06.moving

import androidx.room3.AutoMigration
import androidx.room3.ColumnInfo
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Relation
import androidx.room3.RoomDatabase
import androidx.room3.Transaction

@Entity(tableName = "note")
data class NoteRow(@PrimaryKey val id: Long, val title: String, @ColumnInfo(defaultValue = "0") val pinned: Boolean = false)

@Entity(
    tableName = "note_tag",
    primaryKeys = ["tag", "note_id"], // 👈 "all notes with this tag" can use it as an index
    foreignKeys = [ForeignKey(NoteRow::class, ["id"], ["note_id"], onDelete = ForeignKey.CASCADE)],
)
data class TagRow(val tag: String, @ColumnInfo(name = "note_id", index = true) val noteId: Long)

data class Note(@Embedded val row: NoteRow, @Relation(parentColumns = ["id"], entityColumns = ["note_id"]) val tags: List<TagRow>)

@Dao
interface NoteDao {
    @Insert suspend fun add(note: NoteRow)
    @Insert suspend fun tag(tag: TagRow)
    @Transaction @Query("SELECT * FROM note ORDER BY id") suspend fun all(): List<Note>
    @Query("SELECT note_id FROM note_tag WHERE tag = :tag ORDER BY note_id") suspend fun withTag(tag: String): List<Long>
    @Query("DELETE FROM note WHERE id = :id") suspend fun delete(id: Long)
}

/** 1: id, title, tags ("work, home"). 2: also pinned. 3: the tags have a table of their own. */
@Database(entities = [NoteRow::class, TagRow::class], version = 3, autoMigrations = [AutoMigration(1, 2)])
abstract class Notebook : RoomDatabase() { abstract fun notes(): NoteDao }
