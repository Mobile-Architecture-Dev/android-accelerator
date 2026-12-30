package com.androidaccelerator.p10.ch06.moving

import androidx.room3.Room
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver

val FROM_2_TO_3 = object : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // TODO: schemas/…/2.json is what you find, 3.json is what Room expects afterwards
    }
}

fun openNotebook(path: String, driver: SQLiteDriver): Notebook =
    Room.databaseBuilder<Notebook>(path)
        .setDriver(driver)
        // "It crashed after the update, and now it doesn't any more!" (git blame: 2 years ago)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
