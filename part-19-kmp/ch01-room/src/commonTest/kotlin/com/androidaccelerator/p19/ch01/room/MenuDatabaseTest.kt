package com.androidaccelerator.p19.ch01.room

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class MenuDatabaseTest {
    private fun database() = Room.inMemoryDatabaseBuilder<MenuDatabase>()
        .setDriver(BundledSQLiteDriver())
        .build()

    @Test fun the_new_menu_replaces_the_old_one() = runTest {
        val db = database()
        db.dishes().replaceAll(listOf(DishRow("1", "Soup", 1250), DishRow("2", "Bread", 300)))
        assertEquals(listOf("Bread", "Soup"), db.dishes().watch().first().map { it.name })
        db.dishes().replaceAll(listOf(DishRow("3", "Cake", 450)))
        assertEquals(listOf("Cake"), db.dishes().watch().first().map { it.name })
        db.close()
    }
}
