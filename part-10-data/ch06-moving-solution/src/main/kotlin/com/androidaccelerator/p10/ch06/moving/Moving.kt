package com.androidaccelerator.p10.ch06.moving

import androidx.room3.Room
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.execSQL

val FROM_2_TO_3 = object : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // 1. A new house
        connection.execSQL("CREATE TABLE note_new (id INTEGER NOT NULL, title TEXT NOT NULL, pinned INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(id))")
        connection.execSQL(
            "CREATE TABLE note_tag (tag TEXT NOT NULL, note_id INTEGER NOT NULL, PRIMARY KEY(tag, note_id), " +
                "FOREIGN KEY(note_id) REFERENCES note(id) ON UPDATE NO ACTION ON DELETE CASCADE)",
        )
        // 2. Carry everything over
        connection.execSQL("INSERT INTO note_new (id, title, pinned) SELECT id, title, pinned FROM note")
        val tags = connection.prepare("SELECT id, tags FROM note").use { row ->
            buildList {
                while (row.step()) {
                    val id = row.getLong(0)
                    row.getText(1).split(",").map(String::trim).filter(String::isNotEmpty).distinct().forEach { add(it to id) }
                }
            }
        }
        // 3. The old house goes, the new one gets its name
        connection.execSQL("DROP TABLE note")
        connection.execSQL("ALTER TABLE note_new RENAME TO note")
        connection.prepare("INSERT INTO note_tag (tag, note_id) VALUES (?, ?)").use { insert ->
            for ((tag, id) in tags) { // 👈 bound, and not glued into the SQL: people write "Mom's"
                insert.bindText(1, tag); insert.bindLong(2, id); insert.step(); insert.reset()
            }
        }
        connection.execSQL("CREATE INDEX index_note_tag_note_id ON note_tag (note_id)")
    }
}

fun openNotebook(path: String, driver: SQLiteDriver): Notebook =
    Room.databaseBuilder<Notebook>(path)
        .setDriver(driver)
        .addMigrations(FROM_2_TO_3)
        .build() // 👈 no fallbackToDestructiveMigration: better a crash in a test than an empty notebook
